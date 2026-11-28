package com.example.gradebook;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.EtudiantSpinnerAdapter;
import com.example.gradebook.adapter.MatiereSpinnerAdapter;
import com.example.gradebook.adapter.NoteAdapter;
import com.example.gradebook.data.Callback;
import com.example.gradebook.data.FirebaseManager;
import com.example.gradebook.model.Etudiant;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.model.TypeNote;
import com.example.gradebook.util.Erreurs;
import com.example.gradebook.util.Validators;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/** Saisie, modification et suppression des notes de l'étudiant sélectionné. */
public class NotesActivity extends RetourActivity {

    // Clés de l'état sauvegardé quand Android recrée l'activité
    private static final String ETAT_ETUDIANT = "idEtudiant";
    private static final String ETAT_MATIERE = "idMatiere";
    private static final String ETAT_NOTE = "idNoteModifiee";

    private final List<Etudiant> etudiants = new ArrayList<>();
    private final List<Matiere> matieres = new ArrayList<>();
    private final List<Note> notes = new ArrayList<>();

    private String idEtudiant;
    private String idMatiere;
    /** Identifiant de la note en cours de modification, null pour une saisie. */
    private String idNoteModifiee;

    private TextView textFormulaire;
    private Spinner spinnerEtudiant;
    private Spinner spinnerMatiere;
    private ChipGroup groupeType;
    private EditText editNote;
    private Button btnEnregistrer;
    private Button btnAnnuler;
    private ProgressBar progress;
    private TextView textVide;
    private TextView textErreur;
    private TextView textSucces;

    private EtudiantSpinnerAdapter adapterEtudiants;
    private MatiereSpinnerAdapter adapterMatieres;
    private NoteAdapter adapterNotes;

    private FirebaseManager firebase;
    private ListenerRegistration ecouteEtudiants;
    private ListenerRegistration ecouteMatieres;
    private ListenerRegistration ecouteNotes;
    /** Étudiant dont les notes sont écoutées. */
    private String idEtudiantEcoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);
        setTitle(R.string.titre_notes);
        firebase = new FirebaseManager();

        textFormulaire = findViewById(R.id.textFormulaire);
        spinnerEtudiant = findViewById(R.id.spinnerEtudiant);
        spinnerMatiere = findViewById(R.id.spinnerMatiere);
        groupeType = findViewById(R.id.groupeType);
        editNote = findViewById(R.id.editNote);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnAnnuler = findViewById(R.id.btnAnnuler);
        progress = findViewById(R.id.progress);
        textVide = findViewById(R.id.textVide);
        textErreur = findViewById(R.id.textErreur);
        textSucces = findViewById(R.id.textSucces);

        preparerListesDeroulantes();
        preparerListeDesNotes();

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

        // Les textes saisis sont restaurés par Android, pas ces variables
        if (savedInstanceState != null) {
            idEtudiant = savedInstanceState.getString(ETAT_ETUDIANT);
            idMatiere = savedInstanceState.getString(ETAT_MATIERE);
            idNoteModifiee = savedInstanceState.getString(ETAT_NOTE);
            if (idNoteModifiee != null) {
                afficherModeModification();
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(ETAT_ETUDIANT, idEtudiant);
        outState.putString(ETAT_MATIERE, idMatiere);
        outState.putString(ETAT_NOTE, idNoteModifiee);
    }

    private void preparerListesDeroulantes() {
        adapterEtudiants = new EtudiantSpinnerAdapter(this, etudiants);
        spinnerEtudiant.setAdapter(adapterEtudiants);
        spinnerEtudiant.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                choisirEtudiant(etudiants.get(position).getId());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                idEtudiant = null;
            }
        });

        adapterMatieres = new MatiereSpinnerAdapter(this, matieres);
        spinnerMatiere.setAdapter(adapterMatieres);
        spinnerMatiere.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                idMatiere = matieres.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                idMatiere = null;
            }
        });
    }

    private void preparerListeDesNotes() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapterNotes = new NoteAdapter(notes, matieres, new NoteAdapter.OnNoteListener() {
            @Override
            public void onModifier(Note note) {
                modifier(note);
            }

            @Override
            public void onSupprimer(Note note) {
                supprimer(note);
            }
        });
        recyclerView.setAdapter(adapterNotes);
    }

    @Override
    protected void onStart() {
        super.onStart();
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
        ecouteMatieres = firebase.allMatieres(new Callback<List<Matiere>>() {
            @Override
            public void onSuccess(List<Matiere> resultat) {
                afficherMatieres(resultat);
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        ecouteEtudiants.remove();
        ecouteMatieres.remove();
        arreterEcouteNotes();
    }

    private void afficherEtudiants(List<Etudiant> resultat) {
        etudiants.clear();
        etudiants.addAll(resultat);
        adapterEtudiants.notifyDataSetChanged();

        if (etudiants.isEmpty()) {
            idEtudiant = null;
            arreterEcouteNotes();
            notes.clear();
            adapterNotes.notifyDataSetChanged();
            progress.setVisibility(View.GONE);
            textVide.setVisibility(View.VISIBLE);
            return;
        }

        // Garder le même étudiant sélectionné après une mise à jour de la liste
        int position = 0;
        for (int i = 0; i < etudiants.size(); i++) {
            if (etudiants.get(i).getId().equals(idEtudiant)) {
                position = i;
            }
        }
        spinnerEtudiant.setSelection(position);
        choisirEtudiant(etudiants.get(position).getId());
    }

    private void afficherMatieres(List<Matiere> resultat) {
        matieres.clear();
        matieres.addAll(resultat);
        adapterMatieres.notifyDataSetChanged();
        adapterNotes.notifyDataSetChanged();

        if (matieres.isEmpty()) {
            idMatiere = null;
            return;
        }
        int position = Math.max(positionMatiere(idMatiere), 0);
        spinnerMatiere.setSelection(position);
        idMatiere = matieres.get(position).getId();
    }

    private int positionMatiere(String id) {
        for (int i = 0; i < matieres.size(); i++) {
            if (matieres.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private void choisirEtudiant(String id) {
        idEtudiant = id;
        if (ecouteNotes != null && id.equals(idEtudiantEcoute)) {
            return;
        }
        arreterEcouteNotes();
        notes.clear();
        adapterNotes.notifyDataSetChanged();
        textVide.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);

        idEtudiantEcoute = id;
        ecouteNotes = firebase.notesByEtudiant(id, new Callback<List<Note>>() {
            @Override
            public void onSuccess(List<Note> resultat) {
                notes.clear();
                notes.addAll(resultat);
                adapterNotes.notifyDataSetChanged();
                progress.setVisibility(View.GONE);
                textVide.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                erreurChargement(message);
            }
        });
    }

    private void arreterEcouteNotes() {
        if (ecouteNotes != null) {
            ecouteNotes.remove();
            ecouteNotes = null;
        }
    }

    private void erreurChargement(String message) {
        progress.setVisibility(View.GONE);
        Erreurs.afficher(textErreur, message, R.string.erreur_chargement);
    }

    private void modifier(Note note) {
        idNoteModifiee = note.getId();
        int position = positionMatiere(note.getMatiereId());
        if (position >= 0) {
            spinnerMatiere.setSelection(position);
            idMatiere = note.getMatiereId();
        }
        groupeType.check(puceDuType(note.getType()));
        editNote.setText(String.valueOf(note.getValeur()));
        afficherModeModification();
    }

    private void afficherModeModification() {
        textFormulaire.setText(R.string.titre_modif_note);
        btnEnregistrer.setText(R.string.btn_modifier);
        btnAnnuler.setVisibility(View.VISIBLE);
    }

    private void viderFormulaire() {
        idNoteModifiee = null;
        editNote.setText("");
        textFormulaire.setText(R.string.titre_saisie_note);
        btnEnregistrer.setText(R.string.btn_enregistrer_note);
        btnAnnuler.setVisibility(View.GONE);
    }

    private TypeNote typeChoisi() {
        int puce = groupeType.getCheckedChipId();
        if (puce == R.id.chipExamen) {
            return TypeNote.EXAMEN;
        }
        if (puce == R.id.chipTp) {
            return TypeNote.TP;
        }
        return TypeNote.DS;
    }

    private int puceDuType(TypeNote type) {
        if (type == TypeNote.EXAMEN) {
            return R.id.chipExamen;
        }
        if (type == TypeNote.TP) {
            return R.id.chipTp;
        }
        return R.id.chipDs;
    }

    private void enregistrer() {
        if (idEtudiant == null || idMatiere == null) {
            Erreurs.afficher(textErreur, R.string.erreur_selection);
            return;
        }
        String texte = editNote.getText().toString();
        if (!Validators.isValidNote(texte)) {
            Erreurs.afficher(textErreur, R.string.erreur_note);
            return;
        }

        Note note = new Note(idNoteModifiee, idEtudiant, idMatiere, typeChoisi(),
                Double.valueOf(texte), Timestamp.now());

        Callback<Void> reponse = new Callback<Void>() {
            @Override
            public void onSuccess(Void resultat) {
                btnEnregistrer.setEnabled(true);
                viderFormulaire();
                textSucces.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(String message) {
                btnEnregistrer.setEnabled(true);
                Erreurs.afficher(textErreur, message, R.string.erreur_enregistrement);
            }
        };

        Erreurs.masquer(textErreur);
        textSucces.setVisibility(View.GONE);
        btnEnregistrer.setEnabled(false);
        if (idNoteModifiee == null) {
            firebase.addNote(note, reponse);
        } else {
            firebase.updateNote(note, reponse);
        }
    }

    private void supprimer(Note note) {
        firebase.deleteNote(note.getId(), new Callback<Void>() {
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
