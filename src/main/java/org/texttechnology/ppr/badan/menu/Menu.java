package org.texttechnology.ppr.badan.menu;

import java.util.List;
import java.util.Scanner;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.database.Factory;
import org.texttechnology.ppr.badan.exceptions.DatenbankException;
import org.texttechnology.ppr.badan.exceptions.ImportException;
import org.texttechnology.ppr.badan.exceptions.UngueltigeEingabeException;
import java.io.File;
import org.texttechnology.ppr.badan.exceptions.ExportException;
import org.texttechnology.ppr.badan.export.Exporter;
import org.texttechnology.ppr.badan.export.HtmlExporter;

public class Menu {
    private final Scanner scanner = new Scanner(System.in);
    private final Factory factory;
    private final String standardInputPath;
    private final String standardOutputPath;

    public Menu(Factory factory, String standardInputPath, String standardOutputPath) {
        this.factory = factory;
        this.standardInputPath = standardInputPath;
        this.standardOutputPath = standardOutputPath;
    }

    public void start() {
        while(true) {
            System.out.println("1) Daten importieren 2) Abgeordnete auflisten 3) HTML exportieren 0) Beenden");
            try{
                int wahl = leseZahl(0, 3);
                if (wahl == 0) {
                    return;
                } else if (wahl == 1) {
                    datenImportieren();
                } else if (wahl == 2){
                    abgeordneteAuflisten();
                } else {
                    htmlExportieren();

                }
            } catch (UngueltigeEingabeException e){
                System.out.println("Ungültige Eingabe: " + e.getMessage());
            } catch (ImportException e) {
                System.out.println("Import fehlgeschlagen: " + e.getMessage());
            } catch (DatenbankException e) {
                System.out.println("Datenbankfehler: " + e.getMessage());
            } catch (ExportException e) {
                System.out.println("Export fehlgeschlagen: " + e.getMessage());
            }
        }
    }

    private void htmlExportieren() throws DatenbankException, ExportException {
        System.out.print("Ausgabeordner [Enter =" + standardOutputPath + "]: ");
        String input = scanner.nextLine().trim();
        String path = input.isEmpty() ? standardOutputPath : input;

        System.out.println("Lade Daten aus MongoDB...");
        List<Abgeordneter> liste = factory.getAbgeordneterExport();

        Exporter exporter = new HtmlExporter();
        exporter.exportiere(liste, path);
        System.out.println(liste.size() + "Visitenkarten exportiert: " + new File(path, "index.html").getAbsolutePath());
    }


    private void datenImportieren() throws ImportException, DatenbankException {
        System.out.println("Pfad zur JSON-Datei [Enter = " + standardInputPath + " ]: ");
        String input = scanner.nextLine().trim();
        String path = input.isEmpty() ? standardInputPath : input;
        List<Abgeordneter> liste = factory.ladeAusDatei(path);
        factory.speichere(liste);
        System.out.println(liste.size() + "Abgeordnete importiert.");
    }

    private void abgeordneteAuflisten() throws DatenbankException, UngueltigeEingabeException {
        List<String> fraktionen = factory.getFraktionen();
        System.out.println("0) alle");
        for (int i = 0; i < fraktionen.size(); i++){
            String f = fraktionen.get(i);
            System.out.println((i + 1) + ") " + (f.isEmpty() ? "parteilos" : f));
        }
        int wahl = leseZahl(0, fraktionen.size());
        String fraktion = (wahl == 0) ? null : fraktionen.get(wahl - 1);

        for (Abgeordneter a : factory.getAbgeordnete(fraktion)) {
            System.out.println(a.getVorname() + " " + a.getName() + "("
                    + a.getPartei() + "):" + a.getAnzahlReden() + "Reden");
        }
    }

    private int leseZahl(int min, int max) throws UngueltigeEingabeException {
        System.out.print("Auswahl: ");
        String eingabe = scanner.nextLine().trim();
        try{
            int zahl = Integer.parseInt(eingabe);
            if (zahl < min || zahl > max) {
                throw new UngueltigeEingabeException("Bitte eine Zahl von" + min + "bis" + max + ".");

            }
            return zahl;
        } catch (NumberFormatException e) {
            throw new UngueltigeEingabeException("\"" + eingabe + "\" ist keine Zahl.", e);
        }
    }
}

