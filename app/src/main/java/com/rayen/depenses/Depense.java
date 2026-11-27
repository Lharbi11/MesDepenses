package com.rayen.depenses;

/** Modèle représentant une dépense. */
public class Depense {
    private long id;
    private double montant;
    private String categorie;
    private String date;   // format yyyy-MM-dd
    private String note;

    public Depense(long id, double montant, String categorie, String date, String note) {
        this.id = id;
        this.montant = montant;
        this.categorie = categorie;
        this.date = date;
        this.note = note;
    }

    public long getId() { return id; }
    public double getMontant() { return montant; }
    public String getCategorie() { return categorie; }
    public String getDate() { return date; }
    public String getNote() { return note; }
}