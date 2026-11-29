package org.texttechnology.ppr.badan;

import org.texttechnology.ppr.badan.database.Factory;
import org.texttechnology.ppr.badan.database.MongoDBConnector;
import org.texttechnology.ppr.badan.exceptions.DatenbankException;
import org.texttechnology.ppr.badan.menu.Menu;

/**
 * Entry point of the application.
 */
public class Main {

    /**
     * Connects to MongoDB and starts the menu.
     * @param args command line arguments (not used yet)
     */
    public static void main(String[] args) {
        MongoDBConnector connector = null;
        try {
            connector = new MongoDBConnector(null);
            Factory factory = new Factory(connector);
            String input = connector.getConfigValue("input.default");
            String output = connector.getConfigValue("output.default");
            new Menu(factory, input, output).start();
        } catch (DatenbankException e) {
            System.out.println("Start fehlgeschlagen: " + e.getMessage());
        } finally {
            if (connector != null) {
                connector.close();
            }
        }
    }
}