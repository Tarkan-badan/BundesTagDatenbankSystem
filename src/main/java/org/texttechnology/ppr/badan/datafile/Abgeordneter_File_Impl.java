package org.texttechnology.ppr.badan.datafile;


import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.data.Rede;



import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bson.Document;

/**
 * This is the implemented instance of an Abgeordneten created from the JSON file.
 */
public class Abgeordneter_File_Impl implements Abgeordneter {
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

    /**
     * Creates a member from one entry of the JSON file.
     * This is our deserialization.
     * @param doc the parsed JSON object of one member
     */
    public Abgeordneter_File_Impl(Document doc){
        this.id = doc.getInteger("id");
        this.vorname = doc.getString("vorname");
        this.name = doc.getString("name");
        this.akademischerTitel = doc.getString("akademischer_titel");
        this.anredeTitel = doc.getString("anrede_titel");
        this.beruf = doc.getString("beruf");
        this.geburtsOrt = doc.getString("geburtsort");
        this.geschlecht = doc.getString("geschlecht");
        this.partei = doc.getString("partei");
        this.geburtsDatum = parseDatum(doc.getString("geburtsdatum"));
        this.sterbeDatum = parseDatum(doc.getString("sterbedatum"));

        this.perioden = new ArrayList<>();
        for (String p : doc.getList("perioden", String.class)){
            this.perioden.add(Integer.parseInt(p));
        }
        this.reden = new ArrayList<>();
        List<Document> speeches = doc.getList("speeches", Document.class);
        for (int sp = 0; sp < speeches.size(); sp++) {
            this.reden.add(new Rede_File_Impl(speeches.get(sp), this.id, sp));
        }
    }
    /**
     * Converts a date in the format dd.MM.yyyy into a LocalDate.
     * @param date the date as text, may be empty
     * @return the date, or {@code null} if the text is empty
     */
    private static LocalDate parseDatum(String date){
        if (date == null || date.isBlank()){
            return null;
        }
        return LocalDate.parse(date, DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getId() {
        return id;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getVorname() {
        return vorname;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAkademischerTitel() {
        return akademischerTitel;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAnredeTitel() {
        return anredeTitel;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getBeruf() {
        return beruf;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LocalDate getGeburtsdatum() {
        return geburtsDatum;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LocalDate getSterbedatum() {
        return sterbeDatum;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isLebend() {
        if (sterbeDatum != null) {
            return false;
        }
        else {
            return true;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getGeschlecht() {
        return geschlecht;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getPartei() {
        return partei;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getFraktion() {
        return partei;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Integer> getPerioden() {
        return Collections.unmodifiableList(perioden);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getAnzahlPerioden() {
        return perioden.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Rede> getReden(){
        return Collections.unmodifiableList(reden);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getAnzahlReden(){
        return reden.size();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getGeburtsort(){
        return geburtsOrt;
    }

    /**
     * {@inheritDoc}
     * Storing the ID  as a key  {@code_id}. Speeches have their own space.
     */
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
                .append("fraktion", getFraktion())
                .append("perioden", perioden);
    }

}
