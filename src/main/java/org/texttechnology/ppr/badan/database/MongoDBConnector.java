package org.texttechnology.ppr.badan.database;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.MongoException;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.WriteModel;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.texttechnology.ppr.badan.exceptions.DatenbankException;

/**
* Communication with the Database will be handled here. Included are creating, reading, counting
 * and aggregating documents.
*/
public class MongoDBConnector {

    private final MongoClient client;
    private final MongoDatabase database;
    private final Properties config;

    /**
     * Connects to MongoDB using the given configuration file.
     * @param configPath path to the configuration file, or {@code null}
     *                   to use config.properties from the resources
     * @throws DatenbankException if the configuration cannot be read
     *                            or the connection cannot be set up
     */
    public MongoDBConnector(String configPath) throws DatenbankException {
        this.config = loadConfiguration(configPath);
        try {
            String host = config.getProperty("mongodb.host");
            int port = Integer.parseInt(config.getProperty("mongodb.port"));
            String user = config.getProperty("mongodb.username");
            String passwort = config.getProperty("mongodb.password");
            String authSource = config.getProperty("mongodb.authSource");
            String dbName = config.getProperty("mongodb.database");

            MongoCredential credential = MongoCredential.createCredential(user, authSource, passwort.toCharArray());

            MongoClientSettings settings = MongoClientSettings.builder().applyToClusterSettings(b -> b.hosts(List.of(new ServerAddress(host, port)))).credential(credential).build();

            this.client = MongoClients.create(settings);
            this.database = client.getDatabase(dbName);
        } catch (RuntimeException e) {
            throw new DatenbankException("Verbindung konnte nicht aufgebaut werden." + "Prüfe die Konfiguration und ob das VPN aktiv ist.", e);
        }
    }

    /**
     * Reads the configuration, either from the given path or from the resources.
     * @param path path to the file, or {@code null} for the default
     * @return the loaded properties
     * @throws DatenbankException if the file cannot be found or read
     */
     private static Properties loadConfiguration(String path) throws DatenbankException {
         Properties props = new Properties();
         try (InputStream in = (path != null)
              ? new FileInputStream(path): MongoDBConnector.class.getResourceAsStream("/config.properties")) {
             if (in == null) {
                 throw new DatenbankException("config.properties nicht in den Ressourcen gefunden.");
             }
             props.load(in);
             } catch (IOException e){
                 throw new DatenbankException("Konfiguration konnte nicht gelesen werden: " + path, e);
        }
        return props;

    }

    /**
     * Returns a value from the configuration file, e.g. a default path.
     * @param key the key, e.g. "input.default"
     * @return the value, or {@code null} if the key does not exist
     */
    public String getConfigValue(String key) {
         return config.getProperty(key);

    }

    /**
     * Checks whether a document with the given id exists.
     * @param collection name of the collection
     * @param id the value of {@code _id}
     * @return {@code true} if the document exists
     * @throws DatenbankException if the operation fails
     */
    public boolean exists(String collection, Object id) throws DatenbankException {
        return findById(collection, id) != null;
    }

    /**
     * Inserts a single document.
     * @param collection name of the collection
     * @param doc        the document to insert
     * @throws DatenbankException if the operation fails
     */
    public void insert(String collection, Document doc) throws DatenbankException {
        try {
            database.getCollection(collection).insertOne(doc);
        } catch (MongoException e) {
            throw new DatenbankException("Einfügen in " + collection + " fehlgeschlagen.", e);
        }
    }

    /**
     * Inserts or replaces many documents, identified by their {@code _id}.
     * Documents that already exist are overwritten instead of duplicated.
     * @param collection name of the collection
     * @param docs       the documents to store
     * @throws DatenbankException if the operation fails
     */

    public void upsertAll(String collection, List<Document> docs) throws DatenbankException {
         if (docs.isEmpty()){
             return;
         }
         List<WriteModel<Document>> ops = new ArrayList<>();
         ReplaceOptions upsert = new ReplaceOptions().upsert(true);
         for (Document d :docs) {
             ops.add(new ReplaceOneModel<>(Filters.eq("_id", d.get("_id")), d, upsert));
         }
         try {
             database.getCollection(collection).bulkWrite(ops);
         } catch (MongoException e) {
             throw new DatenbankException("Speichern in" + collection + " fehlgeschlage.", e);

    }
}
    /**
     * Finds a document by its id.
     * @param collection name of the collection
     * @param id         the value of {@code _id}
     * @return the document, or {@code null} if none exists
     * @throws DatenbankException if the operation fails
     */
    public Document findById(String collection, Object id) throws DatenbankException {
         try {
             return database.getCollection(collection).find(Filters.eq("_id", id)).first();
         } catch (MongoException e) {
             throw new DatenbankException("Lesen aus " + collection + " fehlgeschlagen.", e);
         }
    }

    /**
     * Finds all documents matching a filter.
     * @param collection name of the collection
     * @param filter     the filter, e.g. {@code Filters.eq("fraktion", "SPD")}
     * @return the matching documents
     * @throws DatenbankException if the operation fails
     */

    public List<Document> find(String collection, Bson filter) throws  DatenbankException{
         try{
             return database.getCollection(collection).find(filter).into(new ArrayList<>());
         } catch (MongoException e) {
             throw new DatenbankException("Lesen aus " + collection + "fehlgeschlagen.", e);
         }
    }

    /**
     * Counts the documents matching a filter.
     * @param collection name of the collection
     * @param filter     the filter; {@code new Document()} counts all
     * @return the number of matching documents
     * @throws DatenbankException if the operation fails
     */
    public long count(String collection, Bson filter) throws DatenbankException {
         try{
             return database.getCollection(collection).countDocuments(filter);
         } catch (MongoException e) {
             throw new DatenbankException("Zählen in" + collection + "fehlgeschlagen.", e);

         }
    }

    /**
     * Runs an aggregation pipeline.
     * @param collection name of the collection
     * @param pipeline   the stages, e.g. $group and $sort
     * @return the resulting documents
     * @throws DatenbankException if the operation fails
     */
    public List<Document> aggregate( String collection, List<Bson> pipeline) throws DatenbankException {
         try{
             return database.getCollection(collection).aggregate(pipeline).into(new ArrayList<>());
         } catch (MongoException e) {
             throw new DatenbankException("Aggregation in " + collection + "fehlgeschlagen.", e);

         }
    }


    /**
     * Closes the connection to the database.
     */

    public void close() {
        client.close();
    }

    /**
     * Sorts an ascending order for looks ups.
     * @param collection name of the collection
     * @param field the field to index
     * @throws DatenbankException if the operation fails
     */
    public void createIndex(String collection, String field) throws DatenbankException {
        try {
            database.getCollection(collection).createIndex(new Document(field, 1));
        } catch (MongoException e) {
            throw new DatenbankException("Index auf" + collection + ". " + field + " fehlgeschlagen", e);
        }

    }
}

