package com.example.gradebook;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.EtudiantAdapter;
import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Etudiant;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.EtudiantFusion;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/** Liste des étudiants avec recherche, ajout, modification et suppression. */
public class EtudiantsActivity extends RetourActivity {

    private static final int REQUETE_ETUDIANT = 1;

    /** Tous les étudiants reçus de la base. */
    private List<Etudiant> tous = new ArrayList<>();
    /** Les étudiants affichés, après la recherche. */
    private final List<Etudiant> affiches = new ArrayList<>();
    private String recherche = "";

    private EditText editRecherche;
    private ProgressBar progress;
    private TextView textVide;
    private TextView textErreur;
    private EtudiantAdapter adapter;
    private FirebaseManager firebase;
    private ListenerRegistration ecoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etudiants);
        setTitle(R.string.titre_etudiants);
        firebase = new FirebaseManager();

        editRecherche = findViewById(R.id.editRecherche);
        progress = findViewById(R.id.progress);
        textVide = findViewById(R.id.textVide);
        textErreur = findViewById(R.id.textErreur);
        View btnAjouter = findViewById(R.id.btnAjouter);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EtudiantAdapter(affiches, new EtudiantAdapter.OnEtudiantListener() {
            @Override
            public void onModifier(Etudiant etudiant) {
                modifier(etudiant);
            }

            @Override
            public void onSupprimer(Etudiant etudiant) {
                confirmerSuppression(etudiant);
            }
        });
        recyclerView.setAdapter(adapter);

        // La liste est filtrée à chaque caractère saisi
        editRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                recherche = s.toString();
                afficher();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(EtudiantsActivity.this, AjoutEtudiantActivity.class);
                startActivityForResult(intent, REQUETE_ETUDIANT);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        ecoute = firebase.allEtudiants(new Callback<List<Etudiant>>() {
            @Override
            public void onSuccess(List<Etudiant> etudiants) {
                tous = etudiants;
                progress.setVisibility(View.GONE);
                textVide.setText(R.string.aucun_eleve);
                afficher();
            }

            @Override
            public void onError(String message) {
                progress.setVisibility(View.GONE);
                textVide.setText(R.string.erreur_chargement_eleves);
                textVide.setVisibility(affiches.isEmpty() ? View.VISIBLE : View.GONE);
                Erreurs.afficher(textErreur, message, R.string.erreur_chargement_eleves);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        ecoute.remove();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUETE_ETUDIANT && resultCode == RESULT_OK) {
            Toast.makeText(this, R.string.eleve_enregistre, Toast.LENGTH_SHORT).show();
        }
    }

    private void afficher() {
        affiches.clear();
        affiches.addAll(EtudiantFusion.rechercher(tous, recherche));
        adapter.notifyDataSetChanged();
        textVide.setVisibility(affiches.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Intent explicite avec les données de l'étudiant à modifier. */
    private void modifier(Etudiant etudiant) {
        Intent intent = new Intent(this, AjoutEtudiantActivity.class);
        intent.putExtra(AjoutEtudiantActivity.EXTRA_ID, etudiant.getId());
        intent.putExtra(AjoutEtudiantActivity.EXTRA_NOM, etudiant.getNom());
        intent.putExtra(AjoutEtudiantActivity.EXTRA_PRENOM, etudiant.getPrenom());
        intent.putExtra(AjoutEtudiantActivity.EXTRA_NUMERO, etudiant.getNumeroEtudiant());
        intent.putExtra(AjoutEtudiantActivity.EXTRA_CLASSE, etudiant.getClasse());
        intent.putExtra(AjoutEtudiantActivity.EXTRA_UID, etudiant.getUid());
        startActivityForResult(intent, REQUETE_ETUDIANT);
    }

    /** La suppression n'a lieu qu'après confirmation dans une boîte de dialogue. */
    private void confirmerSuppression(final Etudiant etudiant) {
        AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.titre_suppression)
                .setMessage(getString(R.string.confirmation_suppression,
                        etudiant.getPrenom(), etudiant.getNom()))
                .setPositiveButton(R.string.btn_supprimer, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        supprimer(etudiant);
                    }
                })
                .setNegativeButton(R.string.btn_annuler, null)
                .show();
        dialogue.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, R.color.rouge_erreur));
    }

    private void supprimer(Etudiant etudiant) {
        Erreurs.masquer(textErreur);
        firebase.deleteEtudiant(etudiant.getId(), new Callback<Void>() {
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
