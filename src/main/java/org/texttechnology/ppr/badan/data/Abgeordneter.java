package org.texttechnology.ppr.badan.data;

import java.time.LocalDate;
import java.util.List;
import org.bson.Document;

/**
 * Represents a member of the German Bundestag (Abgeordneter).
 * The interface is implemented twice: once for data read from the
 * JSON file and once for data loaded from MongoDB.
 */
public interface Abgeordneter {

    /**
     * Returns the official Bundestag ID of the member.
     *
     * @return the unique ID
     */
    public int getId();

    /**
     * Returns the first name of the Abgeordneter.
     *
     * @return the first name
     */
    public String getVorname();

    /**
     * Returns the family name of the Abgeordneter.
     *
     * @return the family name
     */
    public String getName();

    /**
     * Returns the academic title of the Abgeordneter.
     *
     * @return the academic title, or an empty string if none
     */
    public String getAkademischerTitel();

    /**
     * Returns the title used when addressing the member (e.g. "Dr.").
     *
     * @return the title of address, or an empty string if none
     */
    public String getAnredeTitel();

    /**
     * Returns the profession of the member.
     *
     * @return the profession, or an empty string if unknown
     */
    public String getBeruf();

    /**
     * Returns the date of birth of the member.
     *
     * @return the date of birth, or {@code null} if unknown
     */
    public LocalDate getGeburtsdatum();

    /**
     * Returns the date of death.
     *
     * @return the date, or {@code null} if the person is still alive
     */
    public LocalDate getSterbedatum();

    /**
     * Returns the place of birth.
     *
     * @return the place of birth, or empty string if unknown
     */
    public String getGeburtsort();

    /**
     * Checks whether the member is still alive.
     *
     * @return {@code true} if the member is alive, otherwise {@code false}
     */
    public boolean isLebend();

    /**
     * Returns the gender of the member.
     *
     * @return the gender, or an empty string if unknown
     */
    public String getGeschlecht();

    /**
     * Returns the party of the member.
     *
     * @return the party, or an empty string if unknown
     */
    public String getPartei();

    /**
     * Returns the Fraktion of the member, derived from the party.
     * The mapping works one to one. (CDU and CSU are separate)
     * @return the Fraktion, or empty string if none can be derived
     */
    public String getFraktion();

    /**
     * Returns the electoral periods the member was part of the parliament.
     *
     * @return the periods, or an empty list if unknown
     */
    public List<Integer> getPerioden();

    /**
     * Returns the number of periods the member was part of the parliament.
     *
     * @return the count, or 0 if unknown
     */
    public int getAnzahlPerioden();

    /**
     * Returns all speeches given by the member.
     *
     * @return a read-only list of speeches, empty if there are none
     */
    public List<Rede> getReden();

    /**
     * Returns the number of speeches given by the member.
     *
     * @return the count, or 0 if there are none
     */
    public int getAnzahlReden();

    /**
     * Converts this member into a MongoDB document for storage.
     *
     * @return the document representing this member
     */
    public Document toDocument();

}