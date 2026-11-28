package com.example.gradebook;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Role;
import com.example.gradebook.model.User;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;

/** Création d'un compte. Retourne RESULT_OK à l'activité de connexion. */
public class RegisterActivity extends AppCompatActivity {

    private EditText editNom;
    private EditText editPrenom;
    private EditText editEmail;
    private EditText editPassword;
    private EditText editConfirmation;
    private View champClasse;
    private EditText editClasse;
    private TextView textErreur;
    private RadioGroup groupeRole;
    private Button btnInscription;
    private ProgressBar progress;
    private FirebaseManager firebase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        firebase = new FirebaseManager();

        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConfirmation = findViewById(R.id.editConfirmation);
        editClasse = findViewById(R.id.editClasse);
        champClasse = findViewById(R.id.champClasse);
        textErreur = findViewById(R.id.textErreur);
        groupeRole = findViewById(R.id.groupeRole);
        btnInscription = findViewById(R.id.btnInscription);
        progress = findViewById(R.id.progress);
        Button btnConnexion = findViewById(R.id.btnConnexion);

        // La classe n'est demandée qu'aux étudiants
        groupeRole.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                boolean etudiant = checkedId == R.id.radioEtudiant;
                champClasse.setVisibility(etudiant ? View.VISIBLE : View.GONE);
            }
        });

        btnInscription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                inscription();
            }
        });

        btnConnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
    }

    private void inscription() {
        String nom = editNom.getText().toString();
        String prenom = editPrenom.getText().toString();
        String email = editEmail.getText().toString();
        String motDePasse = editPassword.getText().toString();
        String confirmation = editConfirmation.getText().toString();
        String classe = editClasse.getText().toString();
        Role role = groupeRole.getCheckedRadioButtonId() == R.id.radioEnseignant
                ? Role.ENSEIGNANT : Role.ETUDIANT;

        if (!Validators.isNotEmpty(nom, prenom, email, motDePasse, confirmation)) {
            Erreurs.afficher(textErreur, R.string.erreur_champs_obligatoires);
            return;
        }
        if (role == Role.ETUDIANT && classe.trim().isEmpty()) {
            Erreurs.afficher(textErreur, R.string.erreur_classe);
            return;
        }
        if (!Validators.isValidEmail(email)) {
            Erreurs.afficher(textErreur, R.string.erreur_email);
            return;
        }
        if (!motDePasse.equals(confirmation)) {
            Erreurs.afficher(textErreur, R.string.erreur_mots_de_passe);
            return;
        }
        if (motDePasse.length() < 6) {
            Erreurs.afficher(textErreur, R.string.erreur_mot_de_passe_court);
            return;
        }

        Erreurs.masquer(textErreur);
        chargement(true);
        User user = new User("", nom.trim(), prenom.trim(), email.trim(), role, classe.trim());
        firebase.register(user, motDePasse, new Callback<User>() {
            @Override
            public void onSuccess(User resultat) {
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onError(String message) {
                chargement(false);
                Erreurs.afficher(textErreur, message, R.string.erreur_inscription);
            }
        });
    }

    private void chargement(boolean enCours) {
        btnInscription.setEnabled(!enCours);
        btnInscription.setText(enCours ? "" : getString(R.string.btn_inscription));
        progress.setVisibility(enCours ? View.VISIBLE : View.GONE);
    }
}
