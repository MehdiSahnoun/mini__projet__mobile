package com.example.gradebook;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.MatiereAdapter;
import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/** Gestion des matières : le même formulaire sert à l'ajout et à la modification. */
public class MatieresActivity extends RetourActivity {

    /** Clé de l'état sauvegardé quand Android recrée l'activité. */
    private static final String ETAT_MATIERE = "idEnModification";

    private final List<Matiere> matieres = new ArrayList<>();
    /** Identifiant de la matière en cours de modification, null pour un ajout. */
    private String idEnModification;

    private TextView textFormulaire;
    private EditText editNom;
    private EditText editCoefficient;
    private Button btnEnregistrer;
    private Button btnAnnuler;
    private ProgressBar progress;
    private TextView textVide;
    private TextView textErreur;
    private MatiereAdapter adapter;
    private FirebaseManager firebase;
    private ListenerRegistration ecoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matieres);
        setTitle(R.string.titre_matieres);
        firebase = new FirebaseManager();

        textFormulaire = findViewById(R.id.textFormulaire);
        editNom = findViewById(R.id.editNom);
        editCoefficient = findViewById(R.id.editCoefficient);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnAnnuler = findViewById(R.id.btnAnnuler);
        progress = findViewById(R.id.progress);
        textVide = findViewById(R.id.textVide);
        textErreur = findViewById(R.id.textErreur);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MatiereAdapter(matieres, new MatiereAdapter.OnMatiereListener() {
            @Override
            public void onModifier(Matiere matiere) {
                modifier(matiere);
            }

            @Override
            public void onSupprimer(Matiere matiere) {
                supprimer(matiere);
            }
        });
        recyclerView.setAdapter(adapter);

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enregistrer();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viderFormulaire();
            }
        });

        // Les textes saisis sont restaurés par Android, pas cette variable
        if (savedInstanceState != null) {
            idEnModification = savedInstanceState.getString(ETAT_MATIERE);
            if (idEnModification != null) {
                afficherModeModification();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ETAT_MATIERE, idEnModification);
    }

    @Override
    protected void onStart() {
        super.onStart();
        ecoute = firebase.allMatieres(new Callback<List<Matiere>>() {
            @Override
            public void onSuccess(List<Matiere> resultat) {
                matieres.clear();
                matieres.addAll(resultat);
                adapter.notifyDataSetChanged();
                progress.setVisibility(View.GONE);
                textVide.setVisibility(matieres.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                Erreurs.afficher(textErreur, message, R.string.erreur_chargement);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        ecoute.remove();
    }

    private void modifier(Matiere matiere) {
        idEnModification = matiere.getId();
        editNom.setText(matiere.getNom());
        editCoefficient.setText(String.valueOf(matiere.getCoefficient()));
        afficherModeModification();
    }

    private void afficherModeModification() {
        textFormulaire.setText(R.string.titre_modif_matiere);
        btnEnregistrer.setText(R.string.btn_enregistrer);
        btnAnnuler.setVisibility(View.VISIBLE);
    }

    private void viderFormulaire() {
        idEnModification = null;
        textFormulaire.setText(R.string.titre_ajout_matiere);
        editNom.setText("");
        editCoefficient.setText(R.string.coefficient_par_defaut);
        btnEnregistrer.setText(R.string.btn_ajouter);
        btnAnnuler.setVisibility(View.GONE);
    }

    private void enregistrer() {
        String nom = editNom.getText().toString();
        String coefficient = editCoefficient.getText().toString();

        if (!Validators.isNotEmpty(nom, coefficient)) {
            Erreurs.afficher(textErreur, R.string.erreur_champs_matiere);
            return;
        }
        if (!Validators.isValidCoefficient(coefficient)) {
            Erreurs.afficher(textErreur, R.string.erreur_coefficient);
            return;
        }

        Matiere matiere = new Matiere(idEnModification, nom.trim(), Double.valueOf(coefficient));

        Callback<Void> reponse = new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                btnEnregistrer.setEnabled(true);
                viderFormulaire();
            }

            @Override
            public void onError(String message) {
                btnEnregistrer.setEnabled(true);
                Erreurs.afficher(textErreur, message, R.string.erreur_enregistrement);
            }
        };

        Erreurs.masquer(textErreur);
        btnEnregistrer.setEnabled(false);
        if (idEnModification == null) {
            firebase.addMatiere(matiere, reponse);
        } else {
            firebase.updateMatiere(matiere, reponse);
        }
    }

    private void supprimer(Matiere matiere) {
        Erreurs.masquer(textErreur);
        firebase.deleteMatiere(matiere.getId(), new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                // La liste est mise à jour par le listener
            }

            @Override
            public void onError(String message) {
                Erreurs.afficher(textErreur, message, R.string.erreur_suppression);
            }
        });
    }
}
