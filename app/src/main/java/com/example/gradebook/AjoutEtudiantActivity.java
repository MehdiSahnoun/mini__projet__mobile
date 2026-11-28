package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Etudiant;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;

/**
 * Ajout d'un étudiant, ou modification si l'Intent contient un identifiant.
 * Retourne RESULT_OK après un enregistrement.
 */
public class AjoutEtudiantActivity extends RetourActivity {

    public static final String EXTRA_ID = "etudiantId";
    public static final String EXTRA_NOM = "nom";
    public static final String EXTRA_PRENOM = "prenom";
    public static final String EXTRA_NUMERO = "numeroEtudiant";
    public static final String EXTRA_CLASSE = "classe";
    public static final String EXTRA_UID = "uid";

    private String etudiantId;
    private EditText editNom;
    private EditText editPrenom;
    private EditText editNumero;
    private EditText editClasse;
    private EditText editUid;
    private Button btnEnregistrer;
    private ProgressBar progress;
    private TextView textErreur;
    private FirebaseManager firebase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_etudiant);
        firebase = new FirebaseManager();

        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editNumero = findViewById(R.id.editNumero);
        editClasse = findViewById(R.id.editClasse);
        editUid = findViewById(R.id.editUid);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        progress = findViewById(R.id.progress);
        textErreur = findViewById(R.id.textErreur);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);

        Intent intent = getIntent();
        etudiantId = intent.getStringExtra(EXTRA_ID);
        if (etudiantId == null) {
            setTitle(R.string.titre_ajout_etudiant);
        } else {
            setTitle(R.string.titre_modif_etudiant);
            editNom.setText(intent.getStringExtra(EXTRA_NOM));
            editPrenom.setText(intent.getStringExtra(EXTRA_PRENOM));
            editNumero.setText(intent.getStringExtra(EXTRA_NUMERO));
            editClasse.setText(intent.getStringExtra(EXTRA_CLASSE));
            editUid.setText(intent.getStringExtra(EXTRA_UID));
        }

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enregistrer();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
    }

    private void enregistrer() {
        String nom = editNom.getText().toString();
        String prenom = editPrenom.getText().toString();
        String numero = editNumero.getText().toString();
        String classe = editClasse.getText().toString();
        String uid = editUid.getText().toString().trim();

        if (!Validators.isNotEmpty(nom, prenom, numero, classe)) {
            Erreurs.afficher(textErreur, R.string.erreur_champs_etudiant);
            return;
        }

        Etudiant etudiant = new Etudiant(etudiantId, nom.trim(), prenom.trim(), numero.trim(),
                classe.trim(), uid.isEmpty() ? null : uid);

        Callback<Void> reponse = new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onError(String message) {
                chargement(false);
                Erreurs.afficher(textErreur, message, R.string.erreur_enregistrement);
            }
        };

        Erreurs.masquer(textErreur);
        chargement(true);
        if (etudiantId == null) {
            firebase.addEtudiant(etudiant, reponse);
        } else {
            firebase.updateEtudiant(etudiant, reponse);
        }
    }

    private void chargement(boolean enCours) {
        btnEnregistrer.setEnabled(!enCours);
        btnEnregistrer.setText(enCours ? "" : getString(R.string.btn_enregistrer));
        progress.setVisibility(enCours ? View.VISIBLE : View.GONE);
    }
}
