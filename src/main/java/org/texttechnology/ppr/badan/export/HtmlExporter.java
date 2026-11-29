package org.texttechnology.ppr.badan.export;

import java.io.File;
import java.util.List;

import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.exceptions.ExportException;

/**
 * Exports member and all their informations as a static HTML page: an overview and one visitenkarte for each member
 * This is HTML Serialization
 */
public class HtmlExporter implements Exporter {

    @Override
    public void exportiere(List<Abgeordneter> abgeordnete, String ausgabePath) throws ExportException {
        File ordner = new File(ausgabePath, "abgeordnete");
        if (!ordner.isDirectory() && !ordner.mkdirs()) {
            throw new ExportException("Ordner konnte nicht angelegt werden: " + ordner.getAbsolutePath());
        }

        HtmlService.schreibeDatei(new File(ausgabePath, "index.html"),
                HtmlService.seite("Abgeordnete", HtmlService.uebersicht(abgeordnete)));

        for (Abgeordneter member : abgeordnete) {
            HtmlService.schreibeDatei(new File(ordner, member.getId() + ".html"),
                    HtmlService.seite(member.getVorname() + " " + member.getName(),
                            HtmlService.visitenkarte(member)));
        }
    }
}
