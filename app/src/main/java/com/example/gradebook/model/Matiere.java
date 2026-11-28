package com.example.gradebook.model;

/** Matière et son coefficient (collection "matieres"). */
public class Matiere {

    private String id;
    private String nom;
    private double coefficient;

    public Matiere(String id, String nom, double coefficient) {
        this.id = id;
        this.nom = nom;
        this.coefficient = coefficient;
    }

    // Getters & Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(double coefficient) {
        this.coefficient = coefficient;
    }

    /** Texte affiché dans les listes déroulantes (Spinner). */
    @Override
    public String toString() {
        return nom + " (Coeff: " + coefficient + ")";
    }
}
