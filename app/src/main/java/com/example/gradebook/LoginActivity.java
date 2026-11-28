package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.User;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;

/** Activité de départ : connexion à un compte existant. */
public class LoginActivity extends AppCompatActivity {

    private static final int REQUETE_INSCRIPTION = 1;

    private EditText editEmail;
    private EditText editPassword;
    private Button btnConnexion;
    private ProgressBar progress;
    private TextView textErreur;
    private FirebaseManager firebase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebase = new FirebaseManager();
        setContentView(R.layout.activity_login);

        // Un utilisateur déjà connecté va directement au tableau de bord.
        // On attend que la fenêtre soit affichée avant de la terminer, sinon
        // l'écran de démarrage d'Android peut rester bloqué devant l'application.
        if (firebase.getCurrentUser() != null) {
            View racine = findViewById(R.id.racine);
            racine.setVisibility(View.INVISIBLE);
            racine.post(new Runnable() {
                @Override
                public void run() {
                    ouvrirAccueil();
                }
            });
            return;
        }

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnConnexion = findViewById(R.id.btnConnexion);
        progress = findViewById(R.id.progress);
        textErreur = findViewById(R.id.textErreur);
        Button btnInscription = findViewById(R.id.btnInscription);

        btnConnexion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                connexion();
            }
        });

        btnInscription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivityForResult(intent, REQUETE_INSCRIPTION);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUETE_INSCRIPTION && resultCode == RESULT_OK) {
            ouvrirAccueil();
        }
    }

    private void connexion() {
        String email = editEmail.getText().toString();
        String motDePasse = editPassword.getText().toString();

        if (!Validators.isNotEmpty(email, motDePasse)) {
            Erreurs.afficher(textErreur, R.string.erreur_champs_vides);
            return;
        }
        if (!Validators.isValidEmail(email)) {
            Erreurs.afficher(textErreur, R.string.erreur_email);
            return;
        }

        Erreurs.masquer(textErreur);
        chargement(true);
        firebase.login(email.trim(), motDePasse, new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (!isFinishing()) {
                    ouvrirAccueil();
                }
            }

            @Override
            public void onError(String message) {
                chargement(false);
                Erreurs.afficher(textErreur, message, R.string.erreur_connexion);
            }
        });
    }

    private void chargement(boolean enCours) {
        btnConnexion.setEnabled(!enCours);
        btnConnexion.setText(enCours ? "" : getString(R.string.btn_connexion));
        progress.setVisibility(enCours ? View.VISIBLE : View.GONE);
    }

    /** Ouvre le tableau de bord et termine : on ne revient pas à la connexion. */
    private void ouvrirAccueil() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
