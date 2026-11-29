package org.texttechnology.ppr.badan.datamongodb;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.data.Rede;

/**
 * An instance of the member coming from MongoDB
 */
public class Abgeordneter_MongoDB_Impl implements Abgeordneter {

    private int id;
    private String vorname;
    private String name;
    private String akademischerTitel;
    private String anredeTitel;
    private String beruf;
    private LocalDate geburtsDatum;
    private LocalDate sterbeDatum;
    private String partei;
    private List<Integer> perioden;
    private List<Rede> reden;
    private String geburtsOrt;
    private String geschlecht;
    private String fraktion;
    private int anzahlReden;

    /**
     * Creates a member from a MongoDB document.
     * This is our deserialization.
     * @param doc the document or an aggregation where the information of the member is.
     */
    public Abgeordneter_MongoDB_Impl(Document doc) {
        this.id = doc.getInteger("_id");
        this.vorname = doc.getString("vorname");
        this.name = doc.getString("name");
        this.akademischerTitel = doc.getString("akademischerTitel");
        this.anredeTitel = doc.getString("anredeTitel");
        this.beruf = doc.getString("beruf");
        this.geburtsDatum = toLocalDate(doc.getDate("geburtsdatum"));
        this.sterbeDatum = toLocalDate((doc.getDate("sterbedatum")));
        this.geburtsOrt = doc.getString("geburtsort");
        this.geschlecht = doc.getString("geschlecht");
        this.partei = doc.getString("partei");
        this.fraktion = doc.getString("fraktion");
        this.perioden = new ArrayList<>(doc.getList("perioden", Integer.class, new ArrayList<>()));

        this.reden = new ArrayList<>();
        List<Document> redenDocs = doc.getList("reden", Document.class);
        if (redenDocs != null) {
            for (Document r : redenDocs) {
                this.reden.add(new Rede_MongoDB_Impl(r));
            }
            this.anzahlReden = reden.size();
        } else {
            this.anzahlReden = doc.getInteger("anzahlReden", 0);
        }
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
    public int getId() {
        return id;
    }

    @Override
    public String getVorname() {
        return vorname;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getAkademischerTitel() {
        return akademischerTitel;
    }

    @Override
    public String getAnredeTitel() {
        return anredeTitel;
    }

    @Override
    public String getBeruf() {
        return beruf;
    }

    @Override
    public LocalDate getGeburtsdatum() {
        return geburtsDatum;
    }

    @Override
    public LocalDate getSterbedatum() {
        return sterbeDatum;
    }

    @Override
    public String getGeburtsort() {
        return geburtsOrt;
    }

    @Override
    public boolean isLebend() {
        return sterbeDatum == null;
    }

    @Override
    public String getGeschlecht() {
        return geschlecht;
    }

    @Override
    public String getPartei() {
        return partei;
    }

    @Override
    public String getFraktion() {
        return fraktion;
    }

    @Override
    public List<Integer> getPerioden() {
        return Collections.unmodifiableList(perioden);
    }

    @Override
    public int getAnzahlPerioden() {
        return perioden.size();
    }

    @Override
    public List<Rede> getReden() {
        return Collections.unmodifiableList(reden);
    }

    @Override
    public int getAnzahlReden() {
        return anzahlReden;
    }

    @Override
    public Document toDocument() {
        return new Document("_id", id)
                .append("vorname", vorname)
                .append("name", name)
                .append("akademischerTitel", akademischerTitel)
                .append("anredeTitel", anredeTitel)
                .append("beruf", beruf)
                .append("geburtsdatum", geburtsDatum)
                .append("geburtsort", geburtsOrt)
                .append("sterbedatum", sterbeDatum)
                .append("geschlecht", geschlecht)
                .append("partei", partei)
                .append("fraktion", fraktion)
                .append("perioden", perioden);
    }
}
