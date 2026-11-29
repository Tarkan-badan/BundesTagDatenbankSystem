package org.texttechnology.ppr.badan.database;

import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Field;
import com.mongodb.client.model.Sorts;
import org.apache.commons.io.FileUtils;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.datafile.Abgeordneter_File_Impl;
import org.texttechnology.ppr.badan.exceptions.ImportException;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.json.JsonParseException;

import java.io.IOException;

import org.texttechnology.ppr.badan.data.Rede;
import org.texttechnology.ppr.badan.exceptions.DatenbankException;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import org.bson.conversions.Bson;
import org.texttechnology.ppr.badan.datamongodb.Abgeordneter_MongoDB_Impl;
import org.texttechnology.ppr.badan.datamongodb.Rede_MongoDB_Impl;

/**
 * Access point for Abgeordnete and Rede
 */
public class Factory {
    private final MongoDBConnector connector;

    /**
     * Name of the collection for Abgeordnete.
     */
    public static final String COLL_ABGEORDNETE = "abgeordnete";

    /**
     * Name of the collection for Rede.
     */
    public static final String COLL_REDEN = "reden";

    /**
     * Creates a factory that works with the given database connection.
     *
     * @param connector the connection to MongoDB
     */
    public Factory(MongoDBConnector connector) {
        this.connector = connector;
    }

    /**
     * Reads all relevant objects from the json file (members and speeches)
     *
     * @param path path to the JSON file that we need to get data
     * @return all members found in the file
     * @throws ImportException if the file is missing, unreadable or invalid
     */
    public List<Abgeordneter> ladeAusDatei(String path) throws ImportException {
        File file = new File(path);
        if (!file.isFile()) {
            throw new ImportException("Datei nicht gefunden: " + file.getAbsolutePath());
        }
        String json;
        try {
            json = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ImportException("Datei konnte nicht gelesen werden: " + path, e);
        }

        List<Document> entries;
        try {
            entries = Document.parse("{\"mdbs\": " + json + "}").getList("mdbs", Document.class);
        } catch (JsonParseException e) {
            throw new ImportException("Datei enthält kein gültiges JSON: " + path, e);
        }

        List<Abgeordneter> abgeordnete = new ArrayList<>();
        for (Document entry : entries) {
            try {
                abgeordnete.add(new Abgeordneter_File_Impl(entry));
            } catch (RuntimeException e) {
                throw new ImportException("Fehlerhafter Eintrag mit id " + entry.get("id"), e);
            }
        }
        return abgeordnete;
    }

    /**
     * Stores members and their speeches in MongoDB, each in its own collection.
     * Both of them will have unique IDs.
     * Documents with an existing id are replaced, so importing twice
     * does not create duplicates.
     *
     * @param abgeordnete the members to store, including their speeches
     * @throws DatenbankException if storing fails
     */
    public void speichere(List<Abgeordneter> abgeordnete) throws DatenbankException {
        List<Document> mdbDocs = new ArrayList<>();
        List<Document> redeDocs = new ArrayList<>();
        for (Abgeordneter abgeordneter : abgeordnete) {
            mdbDocs.add(abgeordneter.toDocument());
            for (Rede rede : abgeordneter.getReden()) {
                redeDocs.add(rede.toDocument());
            }
        }
        connector.upsertAll(COLL_ABGEORDNETE, mdbDocs);
        connector.upsertAll(COLL_REDEN, redeDocs);
        connector.createIndex(COLL_REDEN, "speakerId");
    }

    /**
     * Loads one member and all his speeches.
     * Since speeches are tied to specific members.
     *
     * @param id the parlament id
     * @return the member or null
     * @throws DatenbankException if the query fails
     */
    public Abgeordneter getAbgeordneter(int id) throws DatenbankException {
        List<Bson> pipeline = List.of(
                Aggregates.match(Filters.eq("_id", id)),
                Aggregates.lookup(COLL_REDEN, "_id", "speakerId", "reden"));
        List<Document> result = connector.aggregate(COLL_ABGEORDNETE, pipeline);
        return result.isEmpty() ? null : new Abgeordneter_MongoDB_Impl(result.get(0));

    }

    /**
     * Loads members, optionally filtering for fraktions, needed for the Menu later on
     *
     * @param fraktion
     * @return the matching members
     * @throws DatenbankException
     */
    public List<Abgeordneter> getAbgeordnete(String fraktion) throws DatenbankException {
        List<Bson> pipeline = new ArrayList<>();
        if (fraktion != null) {
            pipeline.add(Aggregates.match(Filters.eq("fraktion", fraktion)));
        }
        pipeline.add(Aggregates.lookup(COLL_REDEN, "_id", "speakerId", "tmp"));
        pipeline.add(Aggregates.addFields(new Field<>("anzahlReden", new Document("$size", "$tmp"))));
        pipeline.add(Aggregates.project(Projections.exclude("tmp")));
        pipeline.add(Aggregates.sort(Sorts.orderBy(
                Sorts.descending("anzahlReden"), Sorts.ascending("name", "vorname"))));
        return toAbgeordnete(connector.aggregate(COLL_ABGEORDNETE, pipeline));

    }


    /**
     * Loads members for the HTML export sorted by Fraktion then by number of speeches in descending order,
     * all speeches are included.
     *
     * @return all members with their speeches
     * @throws DatenbankException if the query fails
     */
    public List<Abgeordneter> getAbgeordneterExport() throws DatenbankException {
        List<Bson> pipeline = List.of(
                Aggregates.lookup(COLL_REDEN, "_id", "speakerId", "tmp"),
                Aggregates.addFields(new Field<>("anzahlReden", new Document("$size", "$tmp"))),
                Aggregates.project(Projections.exclude("tmp")),
                Aggregates.sort(Sorts.orderBy(Sorts.ascending("fraktion"), Sorts.descending("anzahlReden"),
                        Sorts.ascending("name", "vorname"))),
                Aggregates.lookup(COLL_REDEN, "_id", "speakerId", "reden"));
        return toAbgeordnete(connector.aggregate(COLL_ABGEORDNETE, pipeline));
    }

    /**
     * Returns all Fraktionen or based on the implementation parties in alphabetical order
     * As mentioned in the interface mapping here is 1 to 1 to every party.
     * CDU and CSU are observed seperately.
     *
     * @return the names of the Fraktionen
     * @throws DatenbankException if the query fails
     */
    public List<String> getFraktionen() throws DatenbankException {
        List<Bson> pipeline = List.of(
                Aggregates.group("$fraktion"),
                Aggregates.sort(Sorts.ascending("_id")));
        List<String> fraktionen = new ArrayList<>();
        for (Document d : connector.aggregate(COLL_ABGEORDNETE, pipeline)) {
            fraktionen.add(d.getString("_id"));
        }
        return fraktionen;
    }

    /**
     * Loads all speeches from a specific member.
     *
     * @param speakerId the Bundestag ID of the member
     * @return the speeches, empty if unknown
     * @throws DatenbankException if the query fails
     */

    public List<Rede> getReden(int speakerId) throws DatenbankException {
        List<Rede> reden = new ArrayList<>();
        for (Document d : connector.find(COLL_REDEN, Filters.eq("speakerId", speakerId))) {
            reden.add(new Rede_MongoDB_Impl(d));
        }
        return reden;
    }

    /**
     * Converts entries in the documents to Abgeordneten objects.
     *
     * @param docs documents from the member collection or an aggregation
     * @return members
     */
    private List<Abgeordneter> toAbgeordnete(List<Document> docs) {
        List<Abgeordneter> list = new ArrayList<>();
        for (Document d : docs) {
            list.add(new Abgeordneter_MongoDB_Impl(d));
        }
        return list;
    }
}


