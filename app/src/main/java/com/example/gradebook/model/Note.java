package com.example.gradebook.model;

import com.google.firebase.Timestamp;

/** Note d'un étudiant dans une matière (collection "notes"). */
public class Note {

    private String id;
    private String etudiantId;
    private String matiereId;
    private TypeNote type;
    private double valeur;
    private Timestamp date;

    public Note(String id, String etudiantId, String matiereId, TypeNote type,
                double valeur, Timestamp date) {
        this.id = id;
        this.etudiantId = etudiantId;
        this.matiereId = matiereId;
        this.type = type;
        this.valeur = valeur;
        this.date = date;
    }

    // Getters & Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(String etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getMatiereId() {
        return matiereId;
    }

    public void setMatiereId(String matiereId) {
        this.matiereId = matiereId;
    }

    public TypeNote getType() {
        return type;
    }

    public void setType(TypeNote type) {
        this.type = type;
    }

    public double getValeur() {
        return valeur;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

    public Timestamp getDate() {
        return date;
    }

    public void setDate(Timestamp date) {
        this.date = date;
    }
}
