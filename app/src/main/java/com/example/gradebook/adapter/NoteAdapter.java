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

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.MyViewHolder> {

    /** Listener des boutons d'une ligne. */
    public interface OnNoteListener {
        void onModifier(Note note);

        void onSupprimer(Note note);
    }

    private final List<Note> notes;
    /** Sert à retrouver le nom de la matière d'une note. */
    private final List<Matiere> matieres;
    private final OnNoteListener listener;

    public NoteAdapter(List<Note> notes, List<Matiere> matieres, OnNoteListener listener) {
        this.notes = notes;
        this.matieres = matieres;
        this.listener = listener;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView titre;
        public TextView valeur;

        public MyViewHolder(View itemView) {
            super(itemView);
            titre = itemView.findViewById(R.id.textTitre);
            valeur = itemView.findViewById(R.id.textValeur);
            View modifier = itemView.findViewById(R.id.btnModifier);
            View supprimer = itemView.findViewById(R.id.btnSupprimer);

            modifier.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onModifier(notes.get(position));
                    }
                }
            });
            supprimer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onSupprimer(notes.get(position));
                    }
                }
            });
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_note, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Note note = notes.get(position);
        String matiere = holder.itemView.getContext().getString(R.string.matiere_inconnue);
        for (Matiere m : matieres) {
            if (m.getId().equals(note.getMatiereId())) {
                matiere = m.getNom();
            }
        }
        holder.titre.setText(holder.itemView.getContext()
                .getString(R.string.note_titre, matiere, note.getType().name()));
        holder.valeur.setText(holder.itemView.getContext()
                .getString(R.string.note_valeur, String.valueOf(note.getValeur())));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }
}
