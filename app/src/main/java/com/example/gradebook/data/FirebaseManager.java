package com.example.gradebook.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.gradebook.model.Etudiant;
import com.example.gradebook.model.Matiere;
import com.example.gradebook.model.Note;
import com.example.gradebook.model.Role;
import com.example.gradebook.model.User;
import com.example.gradebook.util.EtudiantFusion;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.SuccessContinuation;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Gestion de la base de données : connexion aux comptes et toutes les opérations
 * d'ajout, de modification, de suppression et de recherche.
 * Joue le même rôle que la classe DataBaseManager du cours.
 *
 * Les méthodes "all..." et "observe..." installent un listener qui est rappelé à
 * chaque changement des données. Il faut appeler remove() pour le retirer.
 */
public class FirebaseManager {

    private static final long DELAI_LECTURE_SECONDES = 4;
    private static final long DELAI_ECRITURE_SECONDES = 5;

    private final FirebaseHelper dbHelper;

    public FirebaseManager() {
        dbHelper = new FirebaseHelper();
    }

    // =================== Comptes ===================

    public FirebaseUser getCurrentUser() {
        return dbHelper.getAuth().getCurrentUser();
    }

    public void logout() {
        dbHelper.getAuth().signOut();
    }

    public void login(final String email, String motDePasse, final Callback<User> callback) {
        dbHelper.getAuth().signInWithEmailAndPassword(email, motDePasse)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult resultat) {
                        FirebaseUser compte = resultat.getUser();
                        if (compte == null) {
                            callback.onError("Utilisateur introuvable");
                            return;
                        }
                        lireProfil(compte.getUid(), email, compte.getDisplayName(), callback);
                    }
                })
                .addOnFailureListener(echec(callback));
    }

    public void getCurrentUserProfile(Callback<User> callback) {
        FirebaseUser compte = getCurrentUser();
        if (compte == null) {
            callback.onSuccess(null);
            return;
        }
        lireProfil(compte.getUid(), compte.getEmail(), null, callback);
    }

    /**
     * Lit le profil d'un compte. S'il est illisible ou absent, un profil
     * étudiant minimal est retourné.
     */
    private void lireProfil(final String uid, final String email, final String nomParDefaut,
                            final Callback<User> callback) {
        Task<DocumentSnapshot> lecture = dbHelper.getUsers().document(uid).get();
        Tasks.withTimeout(lecture, DELAI_LECTURE_SECONDES, TimeUnit.SECONDS)
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful() && task.getResult().exists()) {
                            callback.onSuccess(FirebaseHelper.toUser(task.getResult(), uid, email));
                        } else {
                            callback.onSuccess(profilMinimal(uid, nomParDefaut, email));
                        }
                    }
                });
    }

    private User profilMinimal(String uid, String nom, String email) {
        return new User(uid, nom != null ? nom : "", "", email != null ? email : "",
                Role.ETUDIANT, "");
    }

    /**
     * Crée le compte puis son profil. Pour un étudiant, sa fiche est aussi créée.
     * L'identifiant (uid) de l'objet user est rempli par cette méthode.
     */
    public void register(final User user, String motDePasse, final Callback<User> callback) {
        dbHelper.getAuth().createUserWithEmailAndPassword(user.getEmail(), motDePasse)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult resultat) {
                        FirebaseUser compte = resultat.getUser();
                        if (compte == null) {
                            callback.onError("Erreur lors de la création du compte");
                            return;
                        }
                        user.setUid(compte.getUid());
                        enregistrerNouveauProfil(compte, user, callback);
                    }
                })
                .addOnFailureListener(echec(callback));
    }

    private void enregistrerNouveauProfil(final FirebaseUser compte, final User user,
                                          final Callback<User> callback) {
        // Le délai dépassé n'arrête pas les écritures en cours : on les prévient
        final AtomicBoolean abandonnee = new AtomicBoolean(false);

        Task<Void> ecriture = dbHelper.getUsers().document(user.getUid())
                .set(FirebaseHelper.toMap(user))
                .onSuccessTask(new SuccessContinuation<Void, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(Void resultat) {
                        if (user.getRole() == Role.ETUDIANT) {
                            return creerFiche(user, abandonnee);
                        }
                        return Tasks.forResult(null);
                    }
                });

        Tasks.withTimeout(ecriture, DELAI_ECRITURE_SECONDES, TimeUnit.SECONDS)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void resultat) {
                        callback.onSuccess(user);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        abandonnee.set(true);
                        annulerInscription(compte, e, callback);
                    }
                });
    }

    /** Crée la fiche d'un nouvel étudiant avec un numéro automatique (ET-0001...). */
    private Task<Void> creerFiche(final User user, final AtomicBoolean abandonnee) {
        return dbHelper.getEtudiants().get()
                .onSuccessTask(new SuccessContinuation<QuerySnapshot, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(QuerySnapshot existants) {
                        if (abandonnee.get()) {
                            return Tasks.forResult(null);
                        }
                        String numero = String.format(Locale.ROOT, "ET-%04d", existants.size() + 1);
                        Etudiant etudiant = new Etudiant(user.getUid(), user.getNom(),
                                user.getPrenom(), numero, user.getClasse(), user.getUid());
                        return dbHelper.getEtudiants().document(user.getUid())
                                .set(FirebaseHelper.toMap(etudiant));
                    }
                });
    }

    /**
     * Un compte sans profil perdrait son rôle : on le supprime si le profil
     * n'a pas pu être enregistré.
     */
    private void annulerInscription(FirebaseUser compte, Exception erreur,
                                    final Callback<User> callback) {
        final String message;
        if (baseInexistante(texteErreur(erreur))) {
            message = "La base Firestore n'existe pas encore pour le projet gradebook-60c0a. "
                    + "Créez-la dans la Console Firebase (Build > Firestore Database), puis réessayez.";
        } else {
            message = "Impossible d'enregistrer le profil. Vérifiez que la base Firestore existe "
                    + "et que les règles sont publiées, puis réessayez.";
        }
        compte.delete().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                callback.onError(message);
            }
        });
    }

    public ListenerRegistration observeUserProfile(final Callback<User> callback) {
        final FirebaseUser compte = getCurrentUser();
        if (compte == null) {
            return null;
        }
        return dbHelper.getUsers().document(compte.getUid())
                .addSnapshotListener(new EventListener<DocumentSnapshot>() {
                    @Override
                    public void onEvent(@Nullable DocumentSnapshot doc,
                                        @Nullable FirebaseFirestoreException erreur) {
                        if (erreur != null || doc == null || !doc.exists()) {
                            callback.onSuccess(profilMinimal(compte.getUid(), null, compte.getEmail()));
                        } else {
                            callback.onSuccess(FirebaseHelper.toUser(doc, compte.getUid(), ""));
                        }
                    }
                });
    }

    public void updateUserProfile(String nom, String prenom, Callback<Void> callback) {
        FirebaseUser compte = getCurrentUser();
        if (compte == null) {
            callback.onError("Non connecté");
            return;
        }
        Map<String, Object> valeurs = new HashMap<>();
        valeurs.put(FirebaseHelper.KEY_NOM, nom);
        valeurs.put(FirebaseHelper.KEY_PRENOM, prenom);
        Task<Void> ecriture = dbHelper.getUsers().document(compte.getUid()).update(valeurs);
        terminer(Tasks.withTimeout(ecriture, DELAI_ECRITURE_SECONDES, TimeUnit.SECONDS), callback);
    }

    public void updatePassword(String nouveauMotDePasse, Callback<Void> callback) {
        FirebaseUser compte = getCurrentUser();
        if (compte == null) {
            callback.onError("Non connecté");
            return;
        }
        terminer(compte.updatePassword(nouveauMotDePasse), callback);
    }

    // =================== Étudiants ===================

    /**
     * Écoute les deux collections "etudiants" et "users" et retourne la liste
     * fusionnée à chaque changement.
     */
    public ListenerRegistration allEtudiants(final Callback<List<Etudiant>> callback) {
        // Dernière valeur reçue de chaque collection (null : pas encore reçue)
        final List<List<Etudiant>> fiches = new ArrayList<>();
        final List<List<Etudiant>> comptes = new ArrayList<>();
        fiches.add(null);
        comptes.add(null);

        final ListenerRegistration ecouteFiches = dbHelper.getEtudiants()
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot resultat,
                                        @Nullable FirebaseFirestoreException erreur) {
                        if (erreur != null || resultat == null) {
                            callback.onError(erreur != null ? erreur.getLocalizedMessage() : null);
                            return;
                        }
                        List<Etudiant> liste = new ArrayList<>();
                        for (DocumentSnapshot doc : resultat.getDocuments()) {
                            if (doc.getString(FirebaseHelper.KEY_NOM) != null) {
                                liste.add(FirebaseHelper.toEtudiant(doc));
                            }
                        }
                        fiches.set(0, liste);
                        publierEtudiants(fiches.get(0), comptes.get(0), callback);
                    }
                });

        final ListenerRegistration ecouteComptes = dbHelper.getUsers()
                .whereEqualTo(FirebaseHelper.KEY_ROLE, Role.ETUDIANT.name())
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot resultat,
                                        @Nullable FirebaseFirestoreException erreur) {
                        if (erreur != null || resultat == null) {
                            callback.onError(erreur != null ? erreur.getLocalizedMessage() : null);
                            return;
                        }
                        List<Etudiant> liste = new ArrayList<>();
                        for (DocumentSnapshot doc : resultat.getDocuments()) {
                            liste.add(FirebaseHelper.compteToEtudiant(doc));
                        }
                        comptes.set(0, liste);
                        publierEtudiants(fiches.get(0), comptes.get(0), callback);
                    }
                });

        return new ListenerRegistration() {
            @Override
            public void remove() {
                ecouteFiches.remove();
                ecouteComptes.remove();
            }
        };
    }

    private void publierEtudiants(List<Etudiant> fiches, List<Etudiant> comptes,
                                  Callback<List<Etudiant>> callback) {
        if (fiches != null && comptes != null) {
            callback.onSuccess(EtudiantFusion.fusionner(fiches, comptes));
        }
    }

    public void addEtudiant(Etudiant etudiant, Callback<Void> callback) {
        terminer(dbHelper.getEtudiants().add(FirebaseHelper.toMap(etudiant)), callback);
    }

    /** Met à jour la fiche et, s'il existe, le profil du compte lié. */
    public void updateEtudiant(final Etudiant etudiant, Callback<Void> callback) {
        Task<Void> ecriture = dbHelper.getEtudiants().document(etudiant.getId())
                .set(FirebaseHelper.toMap(etudiant))
                .onSuccessTask(new SuccessContinuation<Void, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(Void resultat) {
                        String uid = etudiant.getUid();
                        if (uid == null || uid.isEmpty()) {
                            return Tasks.forResult(null);
                        }
                        Map<String, Object> valeurs = new HashMap<>();
                        valeurs.put(FirebaseHelper.KEY_NOM, etudiant.getNom());
                        valeurs.put(FirebaseHelper.KEY_PRENOM, etudiant.getPrenom());
                        valeurs.put(FirebaseHelper.KEY_CLASSE, etudiant.getClasse());
                        return dbHelper.getUsers().document(uid).set(valeurs, SetOptions.merge());
                    }
                });
        terminer(ecriture, callback);
    }

    /**
     * Supprime les notes, la fiche et le profil du compte lié. Il faut supprimer
     * les deux, sinon l'étudiant réapparaît dans la liste fusionnée.
     */
    public void deleteEtudiant(final String etudiantId, Callback<Void> callback) {
        Task<Void> suppression = dbHelper.getEtudiants().document(etudiantId).get()
                .onSuccessTask(new SuccessContinuation<DocumentSnapshot, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(DocumentSnapshot fiche) {
                        return supprimerNotesFicheEtProfil(etudiantId, fiche);
                    }
                });
        terminer(suppression, callback);
    }

    private Task<Void> supprimerNotesFicheEtProfil(String etudiantId, final DocumentSnapshot fiche) {
        String uidFiche = fiche.getString(FirebaseHelper.KEY_UID);
        final String uid = uidFiche != null && !uidFiche.trim().isEmpty() ? uidFiche : etudiantId;

        return dbHelper.getNotes().whereEqualTo(FirebaseHelper.KEY_ETUDIANT_ID, etudiantId).get()
                .onSuccessTask(new SuccessContinuation<QuerySnapshot, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(final QuerySnapshot notes) {
                        return dbHelper.getUsers().document(uid).get()
                                .onSuccessTask(new SuccessContinuation<DocumentSnapshot, Void>() {
                                    @NonNull
                                    @Override
                                    public Task<Void> then(DocumentSnapshot profil) {
                                        WriteBatch lot = dbHelper.getDatabase().batch();
                                        for (DocumentSnapshot note : notes.getDocuments()) {
                                            lot.delete(note.getReference());
                                        }
                                        if (fiche.exists()) {
                                            lot.delete(fiche.getReference());
                                        }
                                        if (profil.exists() && estEtudiant(profil)) {
                                            lot.delete(profil.getReference());
                                        }
                                        return lot.commit();
                                    }
                                });
                    }
                });
    }

    /**
     * Cherche la fiche d'un compte : d'abord par le champ uid, puis par
     * l'identifiant du document, enfin dans "users". Retourne null si introuvable.
     */
    public void searchEtudiantByUid(final String uid, final Callback<Etudiant> callback) {
        dbHelper.getEtudiants().whereEqualTo(FirebaseHelper.KEY_UID, uid).get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot resultat) {
                        if (resultat.isEmpty()) {
                            searchFicheById(uid, callback);
                        } else {
                            callback.onSuccess(ficheDuCompte(resultat.getDocuments().get(0), uid));
                        }
                    }
                })
                .addOnFailureListener(echec(callback));
    }

    private void searchFicheById(final String uid, final Callback<Etudiant> callback) {
        dbHelper.getEtudiants().document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (doc.exists()) {
                            callback.onSuccess(ficheDuCompte(doc, uid));
                        } else {
                            searchCompteEtudiant(uid, callback);
                        }
                    }
                })
                .addOnFailureListener(echec(callback));
    }

    private void searchCompteEtudiant(String uid, final Callback<Etudiant> callback) {
        dbHelper.getUsers().document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (doc.exists() && estEtudiant(doc)) {
                            callback.onSuccess(FirebaseHelper.compteToEtudiant(doc));
                        } else {
                            callback.onSuccess(null);
                        }
                    }
                })
                .addOnFailureListener(echec(callback));
    }

    private Etudiant ficheDuCompte(DocumentSnapshot doc, String uid) {
        Etudiant etudiant = FirebaseHelper.toEtudiant(doc);
        if (etudiant.getUid() == null) {
            etudiant.setUid(uid);
        }
        return etudiant;
    }

    private boolean estEtudiant(DocumentSnapshot profil) {
        return Role.ETUDIANT.name().equals(profil.getString(FirebaseHelper.KEY_ROLE));
    }

    // =================== Matières ===================

    public ListenerRegistration allMatieres(final Callback<List<Matiere>> callback) {
        return dbHelper.getMatieres().addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot resultat,
                                @Nullable FirebaseFirestoreException erreur) {
                if (erreur != null || resultat == null) {
                    callback.onError(erreur != null ? erreur.getLocalizedMessage() : null);
                    return;
                }
                List<Matiere> liste = new ArrayList<>();
                for (DocumentSnapshot doc : resultat.getDocuments()) {
                    liste.add(FirebaseHelper.toMatiere(doc));
                }
                callback.onSuccess(liste);
            }
        });
    }

    public void addMatiere(Matiere matiere, Callback<Void> callback) {
        terminer(dbHelper.getMatieres().add(FirebaseHelper.toMap(matiere)), callback);
    }

    public void updateMatiere(Matiere matiere, Callback<Void> callback) {
        terminer(dbHelper.getMatieres().document(matiere.getId())
                .set(FirebaseHelper.toMap(matiere)), callback);
    }

    /** Supprime la matière et toutes ses notes. */
    public void deleteMatiere(final String matiereId, Callback<Void> callback) {
        Task<Void> suppression = dbHelper.getNotes()
                .whereEqualTo(FirebaseHelper.KEY_MATIERE_ID, matiereId).get()
                .onSuccessTask(new SuccessContinuation<QuerySnapshot, Void>() {
                    @NonNull
                    @Override
                    public Task<Void> then(QuerySnapshot notes) {
                        WriteBatch lot = dbHelper.getDatabase().batch();
                        for (DocumentSnapshot note : notes.getDocuments()) {
                            lot.delete(note.getReference());
                        }
                        lot.delete(dbHelper.getMatieres().document(matiereId));
                        return lot.commit();
                    }
                });
        terminer(suppression, callback);
    }

    // =================== Notes ===================

    public ListenerRegistration allNotes(Callback<List<Note>> callback) {
        return dbHelper.getNotes().addSnapshotListener(listenerNotes(callback));
    }

    public ListenerRegistration notesByEtudiant(String etudiantId, Callback<List<Note>> callback) {
        return dbHelper.getNotes()
                .whereEqualTo(FirebaseHelper.KEY_ETUDIANT_ID, etudiantId)
                .addSnapshotListener(listenerNotes(callback));
    }

    private EventListener<QuerySnapshot> listenerNotes(final Callback<List<Note>> callback) {
        return new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot resultat,
                                @Nullable FirebaseFirestoreException erreur) {
                if (erreur != null || resultat == null) {
                    callback.onError(erreur != null ? erreur.getLocalizedMessage() : null);
                    return;
                }
                List<Note> liste = new ArrayList<>();
                for (DocumentSnapshot doc : resultat.getDocuments()) {
                    liste.add(FirebaseHelper.toNote(doc));
                }
                callback.onSuccess(liste);
            }
        };
    }

    public void addNote(Note note, Callback<Void> callback) {
        terminer(dbHelper.getNotes().add(FirebaseHelper.toMap(note)), callback);
    }

    public void updateNote(Note note, Callback<Void> callback) {
        terminer(dbHelper.getNotes().document(note.getId())
                .set(FirebaseHelper.toMap(note)), callback);
    }

    public void deleteNote(String noteId, Callback<Void> callback) {
        terminer(dbHelper.getNotes().document(noteId).delete(), callback);
    }

    // =================== Réponses et erreurs ===================

    /** Prévient le callback quand une écriture réussit ou échoue. */
    private <T> void terminer(Task<T> tache, final Callback<Void> callback) {
        tache.addOnSuccessListener(new OnSuccessListener<T>() {
            @Override
            public void onSuccess(T resultat) {
                callback.onSuccess(null);
            }
        }).addOnFailureListener(echec(callback));
    }

    private OnFailureListener echec(final Callback<?> callback) {
        return new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                callback.onError(formaterErreur(e));
            }
        };
    }

    private String texteErreur(Exception e) {
        String message = e.getLocalizedMessage();
        return message != null ? message : "";
    }

    private boolean contient(String texte, String recherche) {
        return texte.toLowerCase(Locale.ROOT).contains(recherche.toLowerCase(Locale.ROOT));
    }

    private boolean baseInexistante(String message) {
        return contient(message, "The database (default) does not exist")
                || contient(message, "NOT_FOUND");
    }

    /** Remplace les messages techniques de Firebase les plus courants. */
    private String formaterErreur(Exception e) {
        String message = texteErreur(e);
        if (baseInexistante(message)) {
            return "La base Cloud Firestore n'existe pas encore pour le projet gradebook-60c0a. "
                    + "Veuillez la créer sur console.firebase.google.com > Build > "
                    + "Firestore Database > Créer une base de données.";
        }
        if (contient(message, "API key not valid") || contient(message, "API_KEY_INVALID")) {
            return "Clé API Firebase non valide : vérifiez 'app/google-services.json'.";
        }
        if (contient(message, "Firestore API has not been used")
                || contient(message, "PERMISSION_DENIED")) {
            return "Cloud Firestore n'est pas activé dans votre projet Firebase. Allez sur "
                    + "console.firebase.google.com > Build > Firestore Database > "
                    + "Créer une base de données.";
        }
        if (contient(message, "The email address is already in use")) {
            return "Cette adresse email est déjà utilisée par un autre compte.";
        }
        return message.isEmpty() ? null : message;
    }
}
