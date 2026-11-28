package com.example.gradebook.data;

import com.example.gradebook.model.Etudiant;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.model.Role;
import com.example.gradebook.model.TypeNote;
import com.example.gradebook.model.User;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Décrit la base de données : noms des collections et des champs, et conversion
 * entre les documents Firestore et les objets Java.
 * Joue le même rôle que la classe DataBaseHelper du cours.
 */
public class FirebaseHelper {

    // Noms des collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_ETUDIANTS = "etudiants";
    public static final String COLLECTION_MATIERES = "matieres";
    public static final String COLLECTION_NOTES = "notes";

    // Noms des champs
    public static final String KEY_UID = "uid";
    public static final String KEY_NOM = "nom";
    public static final String KEY_PRENOM = "prenom";
    public static final String KEY_EMAIL = "email";
    public static final String KEY_ROLE = "role";
    public static final String KEY_CLASSE = "classe";
    public static final String KEY_NUMERO = "numeroEtudiant";
    public static final String KEY_COEFFICIENT = "coefficient";
    public static final String KEY_ETUDIANT_ID = "etudiantId";
    public static final String KEY_MATIERE_ID = "matiereId";
    public static final String KEY_TYPE = "type";
    public static final String KEY_VALEUR = "valeur";
    public static final String KEY_DATE = "date";

    public FirebaseAuth getAuth() {
        return FirebaseAuth.getInstance();
    }

    public FirebaseFirestore getDatabase() {
        return FirebaseFirestore.getInstance();
    }

    public CollectionReference getUsers() {
        return getDatabase().collection(COLLECTION_USERS);
    }

    public CollectionReference getEtudiants() {
        return getDatabase().collection(COLLECTION_ETUDIANTS);
    }

    public CollectionReference getMatieres() {
        return getDatabase().collection(COLLECTION_MATIERES);
    }

    public CollectionReference getNotes() {
        return getDatabase().collection(COLLECTION_NOTES);
    }

    // ---------- Objet -> document ----------

    public static Map<String, Object> toMap(User user) {
        Map<String, Object> valeurs = new HashMap<>();
        valeurs.put(KEY_UID, user.getUid());
        valeurs.put(KEY_NOM, user.getNom());
        valeurs.put(KEY_PRENOM, user.getPrenom());
        valeurs.put(KEY_EMAIL, user.getEmail());
        valeurs.put(KEY_ROLE, user.getRole().name());
        valeurs.put(KEY_CLASSE, user.getClasse());
        return valeurs;
    }

    public static Map<String, Object> toMap(Etudiant etudiant) {
        Map<String, Object> valeurs = new HashMap<>();
        valeurs.put(KEY_NOM, etudiant.getNom());
        valeurs.put(KEY_PRENOM, etudiant.getPrenom());
        valeurs.put(KEY_NUMERO, etudiant.getNumeroEtudiant());
        valeurs.put(KEY_CLASSE, etudiant.getClasse());
        valeurs.put(KEY_UID, etudiant.getUid());
        return valeurs;
    }

    public static Map<String, Object> toMap(Matiere matiere) {
        Map<String, Object> valeurs = new HashMap<>();
        valeurs.put(KEY_NOM, matiere.getNom());
        valeurs.put(KEY_COEFFICIENT, matiere.getCoefficient());
        return valeurs;
    }

    public static Map<String, Object> toMap(Note note) {
        Map<String, Object> valeurs = new HashMap<>();
        valeurs.put(KEY_ETUDIANT_ID, note.getEtudiantId());
        valeurs.put(KEY_MATIERE_ID, note.getMatiereId());
        valeurs.put(KEY_TYPE, note.getType().name());
        valeurs.put(KEY_VALEUR, note.getValeur());
        valeurs.put(KEY_DATE, note.getDate());
        return valeurs;
    }

    // ---------- Document -> objet ----------

    public static User toUser(DocumentSnapshot doc, String uid, String emailParDefaut) {
        Role role = Role.ETUDIANT;
        if (Role.ENSEIGNANT.name().equals(doc.getString(KEY_ROLE))) {
            role = Role.ENSEIGNANT;
        }
        return new User(uid,
                texte(doc, KEY_NOM, ""),
                texte(doc, KEY_PRENOM, ""),
                texte(doc, KEY_EMAIL, emailParDefaut),
                role,
                texte(doc, KEY_CLASSE, ""));
    }

    public static Etudiant toEtudiant(DocumentSnapshot doc) {
        return new Etudiant(doc.getId(),
                texte(doc, KEY_NOM, ""),
                texte(doc, KEY_PRENOM, ""),
                texte(doc, KEY_NUMERO, ""),
                texte(doc, KEY_CLASSE, ""),
                doc.getString(KEY_UID));
    }

    /** Présente un compte de rôle ETUDIANT (collection "users") comme un étudiant. */
    public static Etudiant compteToEtudiant(DocumentSnapshot doc) {
        String uid = doc.getId();
        String debut = uid.substring(0, Math.min(6, uid.length()));
        String numeroParDefaut = "ET-" + debut.toUpperCase(Locale.ROOT);
        return new Etudiant(uid,
                texte(doc, KEY_NOM, ""),
                texte(doc, KEY_PRENOM, ""),
                texte(doc, KEY_NUMERO, numeroParDefaut),
                texte(doc, KEY_CLASSE, ""),
                uid);
    }

    public static Matiere toMatiere(DocumentSnapshot doc) {
        return new Matiere(doc.getId(),
                texte(doc, KEY_NOM, ""),
                nombre(doc, KEY_COEFFICIENT, 1.0));
    }

    public static Note toNote(DocumentSnapshot doc) {
        TypeNote type = TypeNote.DS;
        for (TypeNote t : TypeNote.values()) {
            if (t.name().equals(doc.getString(KEY_TYPE))) {
                type = t;
            }
        }
        Timestamp date = doc.getTimestamp(KEY_DATE);
        return new Note(doc.getId(),
                texte(doc, KEY_ETUDIANT_ID, ""),
                texte(doc, KEY_MATIERE_ID, ""),
                type,
                nombre(doc, KEY_VALEUR, 0.0),
                date != null ? date : Timestamp.now());
    }

    private static String texte(DocumentSnapshot doc, String champ, String parDefaut) {
        String valeur = doc.getString(champ);
        return valeur != null ? valeur : parDefaut;
    }

    /** Firestore peut stocker un entier (ex : 3) ou un réel (ex : 3.0). */
    private static double nombre(DocumentSnapshot doc, String champ, double parDefaut) {
        Object valeur = doc.get(champ);
        if (valeur instanceof Number) {
            return ((Number) valeur).doubleValue();
        }
        return parDefaut;
    }
}
