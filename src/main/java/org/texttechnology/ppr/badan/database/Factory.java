package org.texttechnology.ppr.badan.database;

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

/**
 * Access point for memebers and speeches
 */
public class Factory {
    private final MongoDBConnector connector;

    /**
     * Creates a factory that works with the given database connection.
     * @param connector the connection to MongoDB
     */
    public Factory(MongoDBConnector connector) {
        this.connector = connector;
    }

    /**
     * Reads all relevant objects from the json file (members and speeches)
     * @param path path to the JSON file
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
            // the file is a JSON list; Document.parse needs an object, so we wrap it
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
    }


