package com.example.gradebook;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.EtudiantSpinnerAdapter;
import com.example.gradebook.adapter.ReleveAdapter;
import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Etudiant;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.model.Role;
import com.example.gradebook.model.User;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.MoyenneCalculator;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * Relevé de notes et statistiques de la classe. Un enseignant choisit
 * l'étudiant ; un étudiant ne voit que son propre relevé.
 */
public class ReleveActivity extends RetourActivity {

    private final List<Etudiant> etudiants = new ArrayList<>();
    private final List<Matiere> matieres = new ArrayList<>();
    private final List<Note> toutesLesNotes = new ArrayList<>();
    private final List<Note> notesEtudiant = new ArrayList<>();

    private User utilisateur;
    private Etudiant etudiantSelectionne;
    /** Vrai entre onStart() et onStop(). */
    private boolean visible;

    private Spinner spinnerEtudiant;
    private ProgressBar progress;
    private View contenu;
    private MaterialCardView carteMoyenne;
    private View champEtudiant;
    private TextView textErreur;
    private TextView textEtudiant;
    private TextView textMoyenne;
    private TextView textMention;
    private TextView textMoyenneClasse;
    private TextView textMeilleureNote;
    private TextView textPlusFaibleNote;

    private EtudiantSpinnerAdapter adapterEtudiants;
    private ReleveAdapter adapterReleve;

    private FirebaseManager firebase;
    private ListenerRegistration ecouteEtudiants;
    private ListenerRegistration ecouteMatieres;
    private ListenerRegistration ecouteNotes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_releve);
        setTitle(R.string.titre_releve);
        firebase = new FirebaseManager();

        spinnerEtudiant = findViewById(R.id.spinnerEtudiant);
        progress = findViewById(R.id.progress);
        contenu = findViewById(R.id.contenu);
        carteMoyenne = findViewById(R.id.carteMoyenne);
        champEtudiant = findViewById(R.id.champEtudiant);
        textErreur = findViewById(R.id.textErreur);
        textEtudiant = findViewById(R.id.textEtudiant);
        textMoyenne = findViewById(R.id.textMoyenne);
        textMention = findViewById(R.id.textMention);
        textMoyenneClasse = findViewById(R.id.textMoyenneClasse);
        textMeilleureNote = findViewById(R.id.textMeilleureNote);
        textPlusFaibleNote = findViewById(R.id.textPlusFaibleNote);

        adapterEtudiants = new EtudiantSpinnerAdapter(this, etudiants);
        spinnerEtudiant.setAdapter(adapterEtudiants);
        spinnerEtudiant.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                etudiantSelectionne = etudiants.get(position);
                afficher();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                etudiantSelectionne = null;
                afficher();
            }
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapterReleve = new ReleveAdapter(matieres, notesEtudiant);
        recyclerView.setAdapter(adapterReleve);

        chargerUtilisateur();
    }

    @Override
    protected void onStart() {
        super.onStart();
        visible = true;
        // Au premier affichage, on attend d'abord de connaître le rôle
        if (utilisateur != null) {
            ecouterDonnees();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        visible = false;
        arreterEcoutes();
    }

    private void chargerUtilisateur() {
        firebase.getCurrentUserProfile(new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                utilisateur = user;
                if (user != null && visible) {
                    ecouterDonnees();
                }
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });
    }

    private void ecouterDonnees() {
        arreterEcoutes();

        ecouteNotes = firebase.allNotes(new Callback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> resultat) {
                toutesLesNotes.clear();
                toutesLesNotes.addAll(resultat);
                afficher();
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });

        ecouteMatieres = firebase.allMatieres(new Callback<List<Matiere>>() {
            @Override
            public void onSuccess(List<Matiere> resultat) {
                matieres.clear();
                matieres.addAll(resultat);
                afficher();
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });

        if (utilisateur.getRole() == Role.ENSEIGNANT) {
            champEtudiant.setVisibility(View.VISIBLE);
            ecouteEtudiants = firebase.allEtudiants(new Callback<List<Etudiant>>() {
                @Override
                public void onSuccess(List<Etudiant> resultat) {
                    afficherEtudiants(resultat);
                }

                @Override
                public void onError(String message) {
                    erreurChargement(message);
                }
            });
        } else {
            chercherMaFiche();
        }
    }

    private void chercherMaFiche() {
        firebase.searchEtudiantByUid(utilisateur.getUid(), new Callback<Etudiant>() {
            @Override
            public void onSuccess(Etudiant etudiant) {
                etudiantSelectionne = etudiant;
                if (etudiant == null) {
                    progress.setVisibility(View.GONE);
                    Erreurs.afficher(textErreur, R.string.erreur_aucun_profil_etudiant);
                }
                afficher();
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });
    }

    private void afficherEtudiants(List<Etudiant> resultat) {
        String idAvant = etudiantSelectionne != null ? etudiantSelectionne.getId() : null;
        etudiants.clear();
        etudiants.addAll(resultat);
        adapterEtudiants.notifyDataSetChanged();
        progress.setVisibility(View.GONE);

        if (etudiants.isEmpty()) {
            etudiantSelectionne = null;
        } else {
            // Garder le même étudiant sélectionné après une mise à jour de la liste
            int position = 0;
            for (int i = 0; i < etudiants.size(); i++) {
                if (etudiants.get(i).getId().equals(idAvant)) {
                    position = i;
                }
            }
            spinnerEtudiant.setSelection(position);
            etudiantSelectionne = etudiants.get(position);
        }
        afficher();
    }

    /** Recalcule tout le relevé à partir des dernières données reçues. */
    private void afficher() {
        if (etudiantSelectionne == null) {
            contenu.setVisibility(View.GONE);
            return;
        }
        progress.setVisibility(View.GONE);
        contenu.setVisibility(View.VISIBLE);

        notesEtudiant.clear();
        notesEtudiant.addAll(MoyenneCalculator.notesDeLEtudiant(
                toutesLesNotes, etudiantSelectionne.getId()));
        adapterReleve.notifyDataSetChanged();

        Double moyenne = MoyenneCalculator.calculerMoyenneGenerale(notesEtudiant, matieres);
        String mention = MoyenneCalculator.obtenirMention(moyenne);
        boolean admis = MoyenneCalculator.MENTION_ADMIS.equals(mention);
        int couleur = ContextCompat.getColor(this, admis ? R.color.vert : R.color.rouge);

        textEtudiant.setText(getString(R.string.releve_de,
                etudiantSelectionne.getPrenom(), etudiantSelectionne.getNom()));
        if (moyenne == null) {
            textMoyenne.setText(R.string.moyenne_absente);
        } else {
            textMoyenne.setText(getString(R.string.moyenne_sur_20, String.valueOf(moyenne)));
        }
        textMoyenne.setTextColor(couleur);
        textMention.setText(mention);
        textMention.getBackground().mutate().setTint(couleur);
        carteMoyenne.setCardBackgroundColor(ContextCompat.getColor(this,
                admis ? R.color.fond_admis : R.color.fond_ajourne));

        afficherStatistique(textMoyenneClasse,
                MoyenneCalculator.calculerMoyenneClasse(toutesLesNotes, matieres));
        afficherStatistique(textMeilleureNote, MoyenneCalculator.meilleureNote(toutesLesNotes));
        afficherStatistique(textPlusFaibleNote, MoyenneCalculator.plusFaibleNote(toutesLesNotes));
    }

    private void afficherStatistique(TextView vue, Double valeur) {
        if (valeur == null) {
            vue.setText(R.string.valeur_absente);
        } else {
            vue.setText(getString(R.string.note_sur_20, String.valueOf(valeur)));
        }
    }

    private void erreurChargement(String message) {
        progress.setVisibility(View.GONE);
        Erreurs.afficher(textErreur, message, R.string.erreur_chargement);
    }

    private void arreterEcoutes() {
        if (ecouteEtudiants != null) {
            ecouteEtudiants.remove();
            ecouteEtudiants = null;
        }
        if (ecouteMatieres != null) {
            ecouteMatieres.remove();
            ecouteMatieres = null;
        }
        if (ecouteNotes != null) {
            ecouteNotes.remove();
            ecouteNotes = null;
        }
    }
}
