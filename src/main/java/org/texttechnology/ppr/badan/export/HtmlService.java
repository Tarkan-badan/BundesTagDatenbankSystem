package org.texttechnology.ppr.badan.export;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.commons.io.FileUtils;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.data.Rede;
import org.texttechnology.ppr.badan.exceptions.ExportException;

/**
 * Builds the static HTML site for the export
 *
 */

public class HtmlService {

    /**
     * Wraps it all up into a HTML page
     * @param title the page title
     * @param content the body content
     * @return the HTML
     */
    public static String seite(String title, String content) {
        return "<!DOCTYPE html><html><head><meta charset =\"UTF-8\"><title>"
                + escape(title) + "</title></head><body>" + content + "</body></html>";
    }

    /**
     *  Builds a overview: one header per Fraktion and their members.
     * @param abgeordnete the sorted members
     * @return the HTML overview
     */
    public static String uebersicht(List<Abgeordneter> abgeordnete) {
        StringBuilder sb = new StringBuilder("<h1>Abgeordnete</h1>");
        String letzteFraktion = null;
        for(Abgeordneter a : abgeordnete) {
            if (!a.getFraktion().equals(letzteFraktion)) {
                String titel = a.getFraktion().isEmpty() ? "parteilos" : a.getFraktion();
                sb.append("<h2>").append(escape(titel)).append("</h2>");
                letzteFraktion = a.getFraktion();
            }
            sb.append("<p><a href = \"abgeordnete/").append(a.getId()).append(".html\">")
                    .append(escape(a.getVorname() + " " + a.getName())).append("</a> - ")
                    .append(a.getAnzahlReden()).append(" Reden</p>");
        }
        return sb.toString();
    }

    /**
     * Builds the buisness card with all variable details
     * and all speeches
     * @param member the member, with his speeches loaded.
     * @return the buisness card in the html.
     */
    public static String visitenkarte(Abgeordneter member){
        StringBuilder sb = new StringBuilder();
        sb.append("<p><a href=\"../index.html\">Zur Übersicht</a></p>");
        sb.append("<h1>").append(escape(member.getVorname() + " " + member.getName())).append("</h1>");
        sb.append("<p>Partei: ").append(escape(member.getPartei())).append("<br>");
        sb.append("Beruf: ").append(escape(member.getBeruf())).append("<br>");
        sb.append("Wahlperioden: ").append(member.getPerioden()).append("<br>");
        sb.append("Geschlecht: ").append(escape(member.getGeschlecht())).append("<br>");
        sb.append("Geburtsdatum: ").append(datum(member.getGeburtsdatum())).append("<br>");
        sb.append("Sterbedatum. ").append(member.getSterbedatum()).append("<br>");
        sb.append("Geburtsort: ").append(member.getGeburtsort()).append("<br>");
        sb.append("Fraktion: ").append(escape(member.getFraktion())).append("<br>");

        if (!member.isLebend()) {
            sb.append("Gestorben: ").append(datum(member.getSterbedatum())).append("<br>");
        }
        sb.append("Reden: ").append(member.getAnzahlReden()).append("</p>");

        for (Rede speech : member.getReden()) {
            sb.append("<details><summary>").append(speech.getDatum()).append(" - ")
                    .append(escape(speech.getTop())).append("</summary><p>")
                    .append(escape(speech.getContent())).append("</p></details>");

        }
        return sb.toString();
    }

    /**
     * Formats a date for display.
     * @param date the date
     * @return the date as dd.MM.yyyy, or an empty string if {@code null}
     */
    private static String datum(LocalDate date){
        return date == null ? "" : date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    /**
     * In case a character for has a special meaning in HTML
     * @param text the tex, may be {@code null}
     * @return the safe text, empty if it was {@code null}
     */
    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

    }



    /**
     *  Writes a text into the file
     * @param datei the file we write into
     * @param inhalt the content
     * @throws ExportException if the file cannot be written properly
     */
    public static void schreibeDatei(File datei, String inhalt) throws ExportException {
        try {
            FileUtils.writeStringToFile(datei, inhalt, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ExportException("Datei konnte nicht geschrieben werden" + datei.getAbsolutePath(), e);
        }
    }
}
