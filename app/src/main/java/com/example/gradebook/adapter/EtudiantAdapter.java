package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Etudiant;

import java.util.List;

public class EtudiantAdapter extends RecyclerView.Adapter<EtudiantAdapter.MyViewHolder> {

    /** Listener des boutons d'une ligne. */
    public interface OnEtudiantListener {
        void onModifier(Etudiant etudiant);

        void onSupprimer(Etudiant etudiant);
    }

    private final List<Etudiant> etudiants;
    private final OnEtudiantListener listener;

    public EtudiantAdapter(List<Etudiant> etudiants, OnEtudiantListener listener) {
        this.etudiants = etudiants;
        this.listener = listener;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView nom;
        public TextView info;

        public MyViewHolder(View itemView) {
            super(itemView);
            nom = itemView.findViewById(R.id.textNom);
            info = itemView.findViewById(R.id.textInfo);
            View modifier = itemView.findViewById(R.id.btnModifier);
            View supprimer = itemView.findViewById(R.id.btnSupprimer);

            modifier.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onModifier(etudiants.get(position));
                    }
                }
            });
            supprimer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onSupprimer(etudiants.get(position));
                    }
                }
            });
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_etudiant, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Etudiant e = etudiants.get(position);
        holder.nom.setText(holder.itemView.getContext()
                .getString(R.string.nom_complet, e.getPrenom(), e.getNom()));
        holder.info.setText(holder.itemView.getContext()
                .getString(R.string.info_etudiant, e.getNumeroEtudiant(), e.getClasse()));
    }

    @Override
    public int getItemCount() {
        return etudiants.size();
    }
}
