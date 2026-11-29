package org.texttechnology.ppr.badan.data;

import java.time.LocalDate;

import org.bson.Document;

/**
 * Represents a single speech given in the German Bundestag.
 * The interface is implemented twice: once for data read from the
 * JSON file and once for data loaded from MongoDB.
 */
public interface Rede {

    /**
     * Returns the unique ID of the speech, built from the speaker ID and
     * the position of the speech in the speaker's list (e.g. "11002767_0").
     *
     * @return the unique ID
     */
    public String getId();

    /**
     * Returns the ID of the member who gave the speech.
     *
     * @return the speaker's Bundestag ID
     */
    public int getSpeakerId();

    /**
     * Returns the full text of the speech.
     *
     * @return the text, or an empty string if none
     */
    public String getContent();

    /**
     * Returns the date the Rede was given.
     *
     * @return the date
     */
    public LocalDate getDatum();

    /**
     * Returns the agenda item (Tagesordnungspunkt) of the Rede.
     *
     * @return the agenda item, or {@code null} if unknown.
     */
    public String getTop();

    /**
     * Returns the electoral period (Wahlperiode) of the Rede.
     *
     * @return the period number
     */
    public int getWahlperiode();

    /**
     * Returns the number of words in the Rede.
     *
     * @return the word count, or 0 if the speech is empty
     */
    public int getWortanzahl();

    /**
     * Converts this Rede into a MongoDB document for storage.
     *
     * @return the document representing this Rede
     */
    public Document toDocument();

}