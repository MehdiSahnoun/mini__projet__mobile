package com.example.gradebook;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.User;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;
import com.google.firebase.firestore.ListenerRegistration;

/**
 * Modification du nom, du prénom et du mot de passe.
 * Retourne RESULT_OK si l'utilisateur s'est déconnecté.
 */
public class ProfilActivity extends RetourActivity {

    private EditText editNom;
    private EditText editPrenom;
    private EditText editEmail;
    private EditText editPassword;
    private EditText editConfirmation;
    private TextView textRole;
    private TextView textErreur;
    private TextView textSucces;
    private Button btnEnregistrer;
    private ProgressBar progress;
    private FirebaseManager firebase;
    private ListenerRegistration ecouteProfil;
    /** Dernier profil reçu de la base. */
    private User profil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);
        setTitle(R.string.menu_profil);
        firebase = new FirebaseManager();

        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConfirmation = findViewById(R.id.editConfirmation);
        textRole = findViewById(R.id.textRole);
        textErreur = findViewById(R.id.textErreur);
        textSucces = findViewById(R.id.textSucces);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        progress = findViewById(R.id.progress);
        Button btnDeconnexion = findViewById(R.id.btnDeconnexion);

        // Le formulaire reste désactivé tant que le profil n'est pas arrivé
        btnEnregistrer.setText("");

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                enregistrer();
            }
        });

        btnDeconnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                deconnexion();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        ecouteProfil = firebase.observeUserProfile(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                afficher(user);
            }

            @Override
            public void onError(String message) {
                Erreurs.afficher(textErreur, message, R.string.erreur_chargement);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        arreterEcoute();
    }

    private void afficher(User user) {
        // Ne pas écraser la saisie en cours si le profil n'a pas changé
        boolean change = profil == null
                || !profil.getNom().equals(user.getNom())
                || !profil.getPrenom().equals(user.getPrenom())
                || !profil.getEmail().equals(user.getEmail())
                || profil.getRole() != user.getRole();
        if (profil == null) {
            chargement(false);
        }
        profil = user;
        if (change) {
            editNom.setText(user.getNom());
            editPrenom.setText(user.getPrenom());
            editEmail.setText(user.getEmail());
            textRole.setText(getString(R.string.role_actuel, user.getRole().name()));
        }
    }

    private void enregistrer() {
        String nom = editNom.getText().toString();
        String prenom = editPrenom.getText().toString();

        if (!Validators.isNotEmpty(nom, prenom)) {
            Erreurs.afficher(textErreur, R.string.erreur_nom_prenom);
            return;
        }

        Erreurs.masquer(textErreur);
        textSucces.setVisibility(View.GONE);
        chargement(true);
        firebase.updateUserProfile(nom.trim(), prenom.trim(), new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                changerMotDePasse();
            }

            @Override
            public void onError(String message) {
                chargement(false);
                Erreurs.afficher(textErreur, message, R.string.erreur_mise_a_jour);
            }
        });
    }

    /** Le mot de passe est optionnel : il n'est changé que s'il est saisi. */
    private void changerMotDePasse() {
        String motDePasse = editPassword.getText().toString();
        String confirmation = editConfirmation.getText().toString();

        if (motDePasse.isEmpty()) {
            terminer();
            return;
        }
        if (!motDePasse.equals(confirmation)) {
            chargement(false);
            Erreurs.afficher(textErreur, R.string.erreur_nouveaux_mots_de_passe);
            return;
        }
        if (motDePasse.length() < 6) {
            chargement(false);
            Erreurs.afficher(textErreur, R.string.erreur_nouveau_mot_de_passe_court);
            return;
        }

        firebase.updatePassword(motDePasse, new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                terminer();
            }

            @Override
            public void onError(String message) {
                chargement(false);
                Erreurs.afficher(textErreur, message,
                        R.string.erreur_mise_a_jour_mot_de_passe);
            }
        });
    }

    private void terminer() {
        chargement(false);
        editPassword.setText("");
        editConfirmation.setText("");
        textSucces.setVisibility(View.VISIBLE);
    }

    private void chargement(boolean enCours) {
        btnEnregistrer.setEnabled(!enCours);
        btnEnregistrer.setText(enCours ? "" : getString(R.string.btn_enregistrer_modifications));
        progress.setVisibility(enCours ? View.VISIBLE : View.GONE);
    }

    private void deconnexion() {
        arreterEcoute();
        firebase.logout();
        setResult(RESULT_OK);
        finish();
    }

    private void arreterEcoute() {
        if (ecouteProfil != null) {
            ecouteProfil.remove();
            ecouteProfil = null;
        }
    }
}
