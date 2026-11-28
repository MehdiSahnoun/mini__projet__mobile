package com.example.gradebook.model;

/** Fiche d'un étudiant (collection "etudiants"). */
public class Etudiant {

    private String id;
    private String nom;
    private String prenom;
    private String numeroEtudiant;
    private String classe;
    /** Identifiant du compte lié, ou null si la fiche n'a pas de compte. */
    private String uid;

    public Etudiant(String id, String nom, String prenom, String numeroEtudiant,
                    String classe, String uid) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.numeroEtudiant = numeroEtudiant;
        this.classe = classe;
        this.uid = uid;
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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNumeroEtudiant() {
        return numeroEtudiant;
    }

    public void setNumeroEtudiant(String numeroEtudiant) {
        this.numeroEtudiant = numeroEtudiant;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    /** Texte affiché dans les listes déroulantes (Spinner). */
    @Override
    public String toString() {
        return prenom + " " + nom + " - " + classe;
    }
}
