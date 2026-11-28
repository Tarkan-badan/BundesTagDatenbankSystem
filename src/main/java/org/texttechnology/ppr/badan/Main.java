package org.texttechnology.ppr.badan;

import java.util.List;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.database.Factory;
import org.texttechnology.ppr.badan.exceptions.ImportException;

/**
 * Entry point of the application.
 */
public class Main {

    /**
     * Starts the application.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        Factory factory = new Factory(null); // TEMPORARY until the connector exists
        try {
            List<Abgeordneter> liste = factory.ladeAusDatei("data/mdb_speeches.json");
            int reden = 0;
            for (Abgeordneter a : liste) {
                reden += a.getAnzahlReden();
            }
            System.out.println(liste.size() + " Abgeordnete, " + reden + " Reden");
        } catch (ImportException e) {
            System.out.println("Import fehlgeschlagen: " + e.getMessage());
        }
    }
}