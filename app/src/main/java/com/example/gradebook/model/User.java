package com.example.gradebook.model;

/** Profil d'un compte (collection "users"). */
public class User {

    private String uid;
    private String nom;
    private String prenom;
    private String email;
    private Role role;
    private String classe;

    public User(String uid, String nom, String prenom, String email, Role role, String classe) {
        this.uid = uid;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.classe = classe;
    }

    // Getters & Setters

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getClasse() {
        return classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }
}
