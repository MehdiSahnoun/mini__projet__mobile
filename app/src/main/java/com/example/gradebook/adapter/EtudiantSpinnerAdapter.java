package com.example.gradebook.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.gradebook.R;
import com.example.gradebook.model.Etudiant;

import java.util.List;

/** Liste déroulante des étudiants : "prénom nom (classe)" une fois choisi. */
public class EtudiantSpinnerAdapter extends ArrayAdapter<Etudiant> {

    public EtudiantSpinnerAdapter(Context context, List<Etudiant> etudiants) {
        super(context, android.R.layout.simple_spinner_item, etudiants);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        TextView vue = (TextView) super.getView(position, convertView, parent);
        Etudiant e = getItem(position);
        vue.setText(getContext().getString(R.string.etudiant_selectionne,
                e.getPrenom(), e.getNom(), e.getClasse()));
        vue.setTextSize(16);
        return vue;
    }
}
