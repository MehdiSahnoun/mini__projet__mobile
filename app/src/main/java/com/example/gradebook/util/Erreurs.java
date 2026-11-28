package com.example.gradebook.util;

import android.view.View;
import android.widget.TextView;

/** Affichage du message d'erreur écrit en rouge dans un écran. */
public class Erreurs {

    public static void afficher(TextView zone, int texte) {
        zone.setText(texte);
        zone.setVisibility(View.VISIBLE);
    }

    /** Affiche le message reçu, ou le texte par défaut s'il n'y en a pas. */
    public static void afficher(TextView zone, String message, int texteParDefaut) {
        if (message == null) {
            afficher(zone, texteParDefaut);
        } else {
            zone.setText(message);
            zone.setVisibility(View.VISIBLE);
        }
    }

    public static void masquer(TextView zone) {
        zone.setVisibility(View.GONE);
    }
}
