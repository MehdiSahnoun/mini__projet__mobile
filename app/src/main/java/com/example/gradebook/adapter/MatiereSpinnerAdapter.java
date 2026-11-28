package com.example.gradebook.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.gradebook.model.Matiere;

import java.util.List;

/** Liste déroulante des matières : seul le nom reste affiché une fois choisie. */
public class MatiereSpinnerAdapter extends ArrayAdapter<Matiere> {

    public MatiereSpinnerAdapter(Context context, List<Matiere> matieres) {
        super(context, android.R.layout.simple_spinner_item, matieres);
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        TextView vue = (TextView) super.getView(position, convertView, parent);
        vue.setText(getItem(position).getNom());
        vue.setTextSize(16);
        return vue;
    }
}
