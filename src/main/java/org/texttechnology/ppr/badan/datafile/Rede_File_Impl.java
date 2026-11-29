package org.texttechnology.ppr.badan.datafile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.bson.Document;
import org.texttechnology.ppr.badan.data.Rede;

/**
 * Represents the implementation of a single speech given in the German Bundestag.
 */
public class Rede_File_Impl implements Rede {
    private String id;
    private int speakerId;
    private String content;
    private LocalDate datum;
    private String top;
    private int wahlperiode;

    /**
     * Creates a speech from one entry of a member's speech list.
     * This is our deserialization.
     *
     * @param doc       the parsed JSON object of one speech
     * @param speakerId the ID of the member who gave the speech
     * @param index     the position of the speech in the member's list
     */
    public Rede_File_Impl(Document doc, int speakerId, int index) {
        this.speakerId = speakerId;
        this.id = speakerId + "_" + index;
        this.content = doc.getString("content");
        this.top = doc.getString("top");
        this.wahlperiode = doc.getInteger("wp");
        this.datum = parseDatum(doc.getString("datum"));
    }

    /**
     * Returns the unique ID of the speech, built from the speaker ID and
     * the position of the speech in the speaker's list (e.g. "11002767_0").
     *
     * @return the unique ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the ID of the member who gave the speech.
     *
     * @return the speaker's Bundestag ID
     */
    @Override
    public int getSpeakerId() {
        return speakerId;
    }

    /**
     * Returns the full text of the speech.
     *
     * @return the text, or an empty string if none
     */
    @Override
    public String getContent() {
        return content;
    }

    /**
     * Returns the date the speech was given.
     *
     * @return the date, or {@code null} if unknown
     */
    @Override
    public LocalDate getDatum() {
        return datum;
    }

    /**
     * Returns the agenda item (Tagesordnungspunkt) of the speech.
     *
     * @return the agenda item, or an empty string if unknown
     */
    @Override
    public String getTop() {
        return top;
    }

    /**
     * Returns the electoral period (Wahlperiode) of the speech.
     *
     * @return the period number
     */
    @Override
    public int getWahlperiode() {
        return wahlperiode;
    }

    /**
     * Returns the number of words in the speech.
     *
     * @return the word count, or 0 if the speech is empty
     */
    @Override
    public int getWortanzahl() {
        if (content == null || content.isBlank()) {
            return 0;
        } else {
            return content.trim().split("\\s+").length;
        }
    }

    /**
     * Converts a given speech into a MongoDB document for storage.
     *
     * @return the document representing this speech
     */
    @Override
    public Document toDocument() {
        return new Document("_id", id)
                .append("speakerId", speakerId)
                .append("content", content)
                .append("datum", datum)
                .append("top", top)
                .append("wahlperiode", wahlperiode);
    }

    /**
     * Converts a date in the format dd.MM.yyyy into a LocalDate.
     *
     * @param date the date as text, may be empty
     * @return the date, or {@code null} if the text is empty
     */
    private static LocalDate parseDatum(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

}
