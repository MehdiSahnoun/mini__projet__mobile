package com.example.gradebook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.R;
import com.example.gradebook.model.Matiere;

import java.util.List;

public class MatiereAdapter extends RecyclerView.Adapter<MatiereAdapter.MyViewHolder> {

    /** Listener des boutons d'une ligne. */
    public interface OnMatiereListener {
        void onModifier(Matiere matiere);

        void onSupprimer(Matiere matiere);
    }

    private final List<Matiere> matieres;
    private final OnMatiereListener listener;

    public MatiereAdapter(List<Matiere> matieres, OnMatiereListener listener) {
        this.matieres = matieres;
        this.listener = listener;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView nom;
        public TextView coefficient;

        public MyViewHolder(View itemView) {
            super(itemView);
            nom = itemView.findViewById(R.id.textNom);
            coefficient = itemView.findViewById(R.id.textCoefficient);
            View modifier = itemView.findViewById(R.id.btnModifier);
            View supprimer = itemView.findViewById(R.id.btnSupprimer);

            modifier.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onModifier(matieres.get(position));
                    }
                }
            });
            supprimer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onSupprimer(matieres.get(position));
                    }
                }
            });
        }
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_matiere, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Matiere m = matieres.get(position);
        holder.nom.setText(m.getNom());
        holder.coefficient.setText(holder.itemView.getContext()
                .getString(R.string.coefficient, String.valueOf(m.getCoefficient())));
    }

    @Override
    public int getItemCount() {
        return matieres.size();
    }
}
