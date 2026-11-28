package com.example.gradebook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.gradebook.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/** Adaptateur de la grille du tableau de bord : une icône et un titre par case. */
public class MenuAdapter extends ArrayAdapter<MenuAdapter.Choix> {

    /** Une case du menu. */
    public static class Choix {

        private final int titre;
        private final int icone;

        public Choix(int titre, int icone) {
            this.titre = titre;
            this.icone = icone;
        }

        public int getTitre() {
            return titre;
        }

        public int getIcone() {
            return icone;
        }
    }

    public MenuAdapter(Context context, List<Choix> choix) {
        super(context, R.layout.item_menu, choix);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View vue = convertView;
        if (vue == null) {
            vue = LayoutInflater.from(getContext()).inflate(R.layout.item_menu, parent, false);
        }
        Choix choix = getItem(position);
        MaterialCardView carte = (MaterialCardView) vue;
        ImageView icone = vue.findViewById(R.id.imageIcone);
        TextView titre = vue.findViewById(R.id.textTitre);

        icone.setImageResource(choix.getIcone());
        titre.setText(choix.getTitre());

        // La déconnexion se distingue par sa couleur
        boolean deconnexion = choix.getTitre() == R.string.menu_deconnexion;
        carte.setCardBackgroundColor(ContextCompat.getColor(getContext(),
                deconnexion ? R.color.fond_carte_deconnexion : R.color.fond_carte_menu));
        titre.setTextColor(ContextCompat.getColor(getContext(),
                deconnexion ? R.color.texte_carte_deconnexion : R.color.texte_carte_menu));
        return vue;
    }
}
