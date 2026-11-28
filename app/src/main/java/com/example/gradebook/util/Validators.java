package com.example.gradebook.util;

public class Validators {

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";

    /** Une note est un nombre compris entre 0 et 20. */
    public static boolean isValidNote(String texte) {
        try {
            double valeur = Double.parseDouble(texte);
            return valeur >= 0 && valeur <= 20;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Un coefficient est un nombre strictement positif. */
    public static boolean isValidCoefficient(String texte) {
        try {
            double valeur = Double.parseDouble(texte);
            return valeur > 0 && !Double.isInfinite(valeur);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidEmail(String email) {
        return email.trim().matches(EMAIL_REGEX);
    }

    /** Vrai si aucun des champs n'est vide. */
    public static boolean isNotEmpty(String... champs) {
        for (String champ : champs) {
            if (champ.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
