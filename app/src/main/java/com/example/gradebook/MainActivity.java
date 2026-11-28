package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gradebook.adapter.MenuAdapter;
import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Role;
import com.example.gradebook.model.User;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/** Tableau de bord : le menu dépend du rôle de l'utilisateur. */
public class MainActivity extends AppCompatActivity {

    private static final int REQUETE_PROFIL = 1;

    private final List<MenuAdapter.Choix> choix = new ArrayList<>();
    private MenuAdapter adapter;
    private TextView textBonjour;
    private Chip chipRole;
    private View contenu;
    private ProgressBar progress;
    private FirebaseManager firebase;
    private ListenerRegistration ecouteProfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle(R.string.titre_accueil);
        firebase = new FirebaseManager();

        textBonjour = findViewById(R.id.textBonjour);
        chipRole = findViewById(R.id.chipRole);
        contenu = findViewById(R.id.contenu);
        progress = findViewById(R.id.progress);
        GridView grille = findViewById(R.id.grilleMenu);

        adapter = new MenuAdapter(this, choix);
        grille.setAdapter(adapter);
        grille.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ouvrir(choix.get(position).getTitre());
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
                // Le profil est remplacé par un profil minimal en cas d'erreur
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        arreterEcoute();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // L'écran profil retourne RESULT_OK quand l'utilisateur s'est déconnecté
        if (requestCode == REQUETE_PROFIL && resultCode == RESULT_OK) {
            ouvrirConnexion();
        }
    }

    private void afficher(User user) {
        boolean enseignant = user.getRole() == Role.ENSEIGNANT;
        textBonjour.setText(getString(R.string.bonjour, user.getPrenom(), user.getNom()).trim());
        chipRole.setText(enseignant ? R.string.role_enseignant : R.string.role_etudiant);

        choix.clear();
        if (enseignant) {
            choix.add(new MenuAdapter.Choix(R.string.menu_etudiants, R.drawable.ic_people));
            choix.add(new MenuAdapter.Choix(R.string.menu_matieres, R.drawable.ic_book));
            choix.add(new MenuAdapter.Choix(R.string.menu_notes, R.drawable.ic_grade));
        }
        choix.add(new MenuAdapter.Choix(R.string.menu_releve, R.drawable.ic_assessment));
        choix.add(new MenuAdapter.Choix(R.string.menu_profil, R.drawable.ic_person));
        choix.add(new MenuAdapter.Choix(R.string.menu_deconnexion, R.drawable.ic_exit_to_app));
        adapter.notifyDataSetChanged();
        progress.setVisibility(View.GONE);
        contenu.setVisibility(View.VISIBLE);
    }

    private void ouvrir(int titre) {
        if (titre == R.string.menu_etudiants) {
            startActivity(new Intent(this, EtudiantsActivity.class));
        } else if (titre == R.string.menu_matieres) {
            startActivity(new Intent(this, MatieresActivity.class));
        } else if (titre == R.string.menu_notes) {
            startActivity(new Intent(this, NotesActivity.class));
        } else if (titre == R.string.menu_releve) {
            startActivity(new Intent(this, ReleveActivity.class));
        } else if (titre == R.string.menu_profil) {
            startActivityForResult(new Intent(this, ProfilActivity.class), REQUETE_PROFIL);
        } else if (titre == R.string.menu_deconnexion) {
            arreterEcoute();
            firebase.logout();
            ouvrirConnexion();
        }
    }

    private void ouvrirConnexion() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void arreterEcoute() {
        if (ecouteProfil != null) {
            ecouteProfil.remove();
            ecouteProfil = null;
        }
    }
}
