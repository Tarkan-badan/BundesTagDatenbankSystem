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
 * Class of a member from one entry of the JSON file.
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
    public boolean isLebend() {
        if (sterbeDatum != null) {
            return false;
        }
        else {
            return true;
        }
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
        return partei;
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
    public List<Rede> getReden(){
        return Collections.unmodifiableList(reden);
    }

    @Override
    public int getAnzahlReden(){
        return reden.size();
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
                .append("fraktion", getFraktion())
                .append("perioden", perioden);
    }

}
