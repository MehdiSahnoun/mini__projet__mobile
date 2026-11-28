package com.example.gradebook.util;

import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MoyenneCalculator {

    public static final String MENTION_ADMIS = "Admis";
    public static final String MENTION_AJOURNE = "Ajourné";
    public static final String MENTION_NON_EVALUE = "Non évalué";

    /**
     * Calcule la moyenne simple des notes d'une matière donnée.
     * Retourne null si aucune note n'est présente pour cette matière.
     */
    public static Double calculerMoyenneMatiere(List<Note> notesMatiere) {
        if (notesMatiere.isEmpty()) {
            return null;
        }
        double somme = 0;
        for (Note note : notesMatiere) {
            somme += note.getValeur();
        }
        return arrondir(somme / notesMatiere.size());
    }

    /**
     * Calcule la moyenne générale pondérée d'un étudiant.
     * Uniquement sur les matières ayant au moins une note.
     * Retourne null si aucune matière n'a de note.
     */
    public static Double calculerMoyenneGenerale(List<Note> notes, List<Matiere> matieres) {
        double sommePonderee = 0;
        double sommeCoefficients = 0;

        for (Matiere matiere : matieres) {
            Double moyenne = calculerMoyenneMatiere(notesDeLaMatiere(notes, matiere.getId()));
            if (moyenne != null) {
                sommePonderee += moyenne * matiere.getCoefficient();
                sommeCoefficients += matiere.getCoefficient();
            }
        }

        if (sommeCoefficients == 0) {
            return null;
        }
        return arrondir(sommePonderee / sommeCoefficients);
    }

    /** Moyenne des moyennes générales de tous les étudiants ayant des notes. */
    public static Double calculerMoyenneClasse(List<Note> notes, List<Matiere> matieres) {
        Set<String> etudiantIds = new LinkedHashSet<>();
        for (Note note : notes) {
            etudiantIds.add(note.getEtudiantId());
        }

        double somme = 0;
        int nombre = 0;
        for (String etudiantId : etudiantIds) {
            Double moyenne = calculerMoyenneGenerale(notesDeLEtudiant(notes, etudiantId), matieres);
            if (moyenne != null) {
                somme += moyenne;
                nombre++;
            }
        }

        if (nombre == 0) {
            return null;
        }
        return arrondir(somme / nombre);
    }

    public static Double meilleureNote(List<Note> notes) {
        Double meilleure = null;
        for (Note note : notes) {
            if (meilleure == null || note.getValeur() > meilleure) {
                meilleure = note.getValeur();
            }
        }
        return meilleure;
    }

    public static Double plusFaibleNote(List<Note> notes) {
        Double plusFaible = null;
        for (Note note : notes) {
            if (plusFaible == null || note.getValeur() < plusFaible) {
                plusFaible = note.getValeur();
            }
        }
        return plusFaible;
    }

    public static List<Note> notesDeLaMatiere(List<Note> notes, String matiereId) {
        List<Note> resultat = new ArrayList<>();
        for (Note note : notes) {
            if (note.getMatiereId().equals(matiereId)) {
                resultat.add(note);
            }
        }
        return resultat;
    }

    public static List<Note> notesDeLEtudiant(List<Note> notes, String etudiantId) {
        List<Note> resultat = new ArrayList<>();
        for (Note note : notes) {
            if (note.getEtudiantId().equals(etudiantId)) {
                resultat.add(note);
            }
        }
        return resultat;
    }

    /** Détermine la mention en fonction de la moyenne générale. */
    public static String obtenirMention(Double moyenneGenerale) {
        if (moyenneGenerale == null) {
            return MENTION_NON_EVALUE;
        }
        return moyenneGenerale >= 10 ? MENTION_ADMIS : MENTION_AJOURNE;
    }

    /** Arrondit une valeur à 2 décimales. */
    public static double arrondir(double valeur) {
        return Math.rint(valeur * 100.0) / 100.0;
    }
}
