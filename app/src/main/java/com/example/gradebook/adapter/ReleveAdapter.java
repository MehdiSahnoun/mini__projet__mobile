package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.util.MoyenneCalculator;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** Une ligne par matière : sa moyenne et le détail de ses notes. */
public class ReleveAdapter extends RecyclerView.Adapter<ReleveAdapter.MyViewHolder> {

    private final List<Matiere> matieres;
    /** Notes de l'étudiant affiché. */
    private final List<Note> notes;

    public ReleveAdapter(List<Matiere> matieres, List<Note> notes) {
        this.matieres = matieres;
        this.notes = notes;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView matiere;
        public TextView moyenne;
        public ChipGroup groupeNotes;

        public MyViewHolder(View itemView) {
            super(itemView);
            matiere = itemView.findViewById(R.id.textMatiere);
            moyenne = itemView.findViewById(R.id.textMoyenne);
            groupeNotes = itemView.findViewById(R.id.groupeNotes);
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_releve, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Matiere m = matieres.get(position);
        List<Note> notesMatiere = MoyenneCalculator.notesDeLaMatiere(notes, m.getId());
        Double moyenne = MoyenneCalculator.calculerMoyenneMatiere(notesMatiere);

        holder.matiere.setText(holder.itemView.getContext().getString(R.string.releve_matiere,
                m.getNom(), String.valueOf(m.getCoefficient())));

        if (moyenne == null) {
            holder.moyenne.setText(R.string.pas_de_note);
        } else {
            holder.moyenne.setText(holder.itemView.getContext()
                    .getString(R.string.moyenne_sur_20, String.valueOf(moyenne)));
        }

        // La ligne est réutilisée : on retire d'abord les anciennes puces
        holder.groupeNotes.removeAllViews();
        for (Note note : notesMatiere) {
            Chip puce = (Chip) LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.puce_note, holder.groupeNotes, false);
            puce.setText(holder.itemView.getContext().getString(R.string.puce_note,
                    note.getType().name(), String.valueOf(note.getValeur())));
            holder.groupeNotes.addView(puce);
        }
        holder.groupeNotes.setVisibility(notesMatiere.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public int getItemCount() {
        return matieres.size();
    }
}
