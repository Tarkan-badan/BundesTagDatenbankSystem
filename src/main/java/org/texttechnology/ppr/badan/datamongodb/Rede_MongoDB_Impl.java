package org.texttechnology.ppr.badan.datamongodb;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

import org.bson.Document;
import org.texttechnology.ppr.badan.data.Rede;

public class Rede_MongoDB_Impl implements Rede {

    private String id;
    private int speakerId;
    private String content;
    private LocalDate datum;
    private String top;
    private int wahlperiode;

    /**
     * Part of the deserialization from a MongoDB document.(Creates a speech from it)
     *
     * @param doc the document from the speech collection
     */
    public Rede_MongoDB_Impl(Document doc) {
        this.id = doc.getString("_id");
        this.speakerId = doc.getInteger("speakerId");
        this.content = doc.getString("content");
        this.datum = toLocalDate(doc.getDate("datum"));
        this.top = doc.getString("top");
        this.wahlperiode = doc.getInteger("wahlperiode");
    }

    /**
     * Used to make the LocalDate from MongoDB usable for LocalDate.
     * @param date the date, {@code null} if its unknown.
     * @return the LocalDate, {@code null} if its unknown.
     */
    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public int getSpeakerId() {
        return speakerId;
    }

    @Override
    public String getContent() {
        return content;
    }

    @Override
    public LocalDate getDatum() {
        return datum;
    }

    @Override
    public String getTop() {
        return top;
    }

    @Override
    public int getWahlperiode() {
        return wahlperiode;
    }

    @Override
    public int getWortanzahl() {
        if (content == null || content.isBlank()) {
            return 0;
        }
        return content.trim().split("\\s+").length;
    }

    @Override
    public Document toDocument() {
        return new Document("_id", id)
                .append("speakerId", speakerId)
                .append("content", content)
                .append("datum", datum)
                .append("top", top)
                .append("wahlperiode", wahlperiode);
    }
}
