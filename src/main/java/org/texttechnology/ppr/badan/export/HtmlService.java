package org.texttechnology.ppr.badan.export;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.commons.io.FileUtils;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.data.Rede;
import org.texttechnology.ppr.badan.exceptions.ExportException;


public class HtmlService {

    public static String seite(String title, String content) {
        return "<!DOCTYPE html><html><head><meta charset =\"UTF-8\"><title>"
                + escape(title) + "</title></head><body>" + content + "</body></html>";
    }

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

    public static String visitenkarte(Abgeordneter member){
        StringBuilder sb = new StringBuilder();
        sb.append("<p><a href=\"../index.html\">Zur Übersicht</a></p>");
        sb.append("<h1>").append(escape(member.getVorname() + " " + member.getName())).append("</h1>");
        sb.append("<p>Partei: ").append(escape(member.getPartei())).append("<br>");
        sb.append("Beruf: ").append(escape(member.getBeruf())).append("<br>");
        sb.append("Geboren: ").append(member.getGeburtsdatum()).append("<br>");
        sb.append("Wahlperioden: ").append(member.getPerioden()).append("<br>");
        sb.append("Reden: ").append(member.getAnzahlReden()).append("</p>");

        for (Rede speech : member.getReden()) {
            sb.append("<details><summary>").append(speech.getDatum()).append(" - ")
                    .append(escape(speech.getTop())).append("</summary><p>")
                    .append(escape(speech.getContent())).append("</p></details>");

        }
        return sb.toString();
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");

    }

    public static void schreibeDatei(File datei, String inhalt) throws ExportException {
        try {
            FileUtils.writeStringToFile(datei, inhalt, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ExportException("Datei konnte nicht geschrieben werden" + datei.getAbsolutePath(), e);
        }
    }
}
