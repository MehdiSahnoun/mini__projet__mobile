# GradeBook - Application Android de Gestion des Notes

**GradeBook** est une application Android native écrite en **Java**, avec des interfaces décrites en **XML**, et alimentée en temps réel par **Firebase Authentication** et **Cloud Firestore**.

Un enseignant y gère les étudiants, les matières et les notes, avec calcul automatique des moyennes pondérées, des mentions et des statistiques de classe. Un étudiant peut s'inscrire et consulter son relevé de notes.

---

## 🚀 Fonctionnalités Principales

### 👨‍🏫 Espace Enseignant (`role = ENSEIGNANT`)
1. **Gestion des Étudiants** : ajout, modification, recherche par nom, prénom, numéro ou classe, suppression (après confirmation) avec suppression en cascade de leurs notes.
2. **Gestion des Matières** : ajout, modification de la matière et de son coefficient, suppression en cascade de ses notes.
3. **Saisie des Notes** : choix de l'étudiant, de la matière et du type d'évaluation (**DS**, **EXAMEN**, **TP**), contrôle de la valeur (0 ≤ note ≤ 20), modification et suppression.
4. **Relevé de Notes & Statistiques** : relevé de n'importe quel étudiant, moyenne générale pondérée, mention (**Admis** / **Ajourné**), moyenne de la classe, meilleure et plus faible note.

### 🎓 Espace Étudiant (`role = ETUDIANT`)
1. **Relevé Personnel** : l'application n'affiche que son propre relevé, sans les écrans d'édition.
2. **Statistiques de Classe** : moyenne de la classe, meilleure et plus faible note.
3. **Profil Personnel** : mise à jour du nom, du prénom et du mot de passe.

---

## 🛠 Stack Technique

- **Langage** : Java 17
- **Interface Utilisateur** : une `Activity` par écran, layouts XML, composants Material 3
- **Navigation** : Intents explicites
- **Données** : Firebase Authentication (Email / Mot de passe) + Cloud Firestore, avec des listeners temps réel
- **Min SDK** : 24 (Android 7.0) | **Target SDK** : 34 | **Compile SDK** : 35

---

## 📚 Correspondance avec le cours

| Chapitre | Notion | Où la trouver |
|---|---|---|
| 1 - Plateforme Android | Structure du projet, `AndroidManifest.xml`, ressources `layout`, `drawable`, `values` | `app/src/main/` |
| 2 - Activités | `onCreate`, `setContentView`, `onStart` / `onStop` pour ajouter et retirer les listeners | toutes les activités |
| 3 - Interfaces graphiques | `LinearLayout`, `RelativeLayout`, `ConstraintLayout`, `ScrollView` | `res/layout/` |
| 3 - Événements | `new View.OnClickListener()`, `getText` / `setText`, `Double.valueOf`, `RadioButton`, `Toast` | activités |
| 4 - Intents | `putExtra` / `getStringExtra`, `startActivityForResult`, `setResult`, `onActivityResult`, `finish`, intent filter `MAIN` / `LAUNCHER` | `LoginActivity`, `MainActivity`, `EtudiantsActivity`, `AjoutEtudiantActivity` |
| 5 - Listes | `GridView`, `Spinner`, `ArrayAdapter`, `RecyclerView` avec adaptateur, `ViewHolder` et `LinearLayoutManager` | `adapter/`, `res/layout/row_*.xml` |
| 6 - Persistance | Une classe par table, une classe *Helper* (noms, conversions) et une classe *Manager* (opérations CRUD) | `model/`, `data/` |

### Ce qui dépasse le cours

- **Firebase** remplace SQLite. L'organisation `FirebaseHelper` / `FirebaseManager` reprend celle de `DataBaseHelper` / `DataBaseManager`. Les réponses arrivent plus tard, elles passent donc par l'interface `Callback`.
- **Composants Material** pour l'apparence : champs à icônes (`TextInputLayout`), cartes (`MaterialCardView`), puces (`Chip`), bouton flottant et boîte de dialogue de confirmation.
- `TextWatcher` pour filtrer la liste pendant la saisie.
- `onSaveInstanceState` pour conserver une modification en cours.

---

## 📋 Installation & Configuration Firebase

### 1. Ouvrir le projet
Ouvrez le dossier du projet dans **Android Studio**.

### 2. Configurer la console Firebase
Le fichier `app/google-services.json` pointe vers un projet Firebase existant. Pour utiliser le vôtre :
1. Rendez-vous sur la [Console Firebase](https://console.firebase.google.com/).
2. Créez un projet nommé **GradeBook**.
3. Ajoutez une application Android avec le nom de package `com.mehdi.gradebook` (l'`applicationId` du projet).
4. Téléchargez `google-services.json` et remplacez `app/google-services.json`.

### 3. Activer Firebase Authentication
Dans **Build > Authentication**, cliquez sur **Commencer** puis activez le fournisseur **Email / Mot de passe**.

### 4. Activer Cloud Firestore
Dans **Build > Firestore Database**, créez la base, puis copiez le contenu de `firestore.rules` dans l'onglet **Règles**.

### 5. Lancer
Cliquez sur **Sync Project with Gradle Files**, puis lancez l'application sur un émulateur ou un appareil.

---

## 🧪 Tests

Les tests unitaires couvrent le calcul des moyennes, les validations de saisie et la fusion des listes d'étudiants :

```powershell
.\gradlew testDebugUnitTest
```

Pour construire l'APK de débogage :

```powershell
.\gradlew assembleDebug
```

### Jeu de données

Créez un compte enseignant depuis l'écran d'inscription, ou saisissez ces documents dans la console Firestore.

**Matières** (collection `matieres`)

| ID du document | `nom` | `coefficient` (number) |
|---|---|---|
| `mat_math` | Mathématiques | `3.0` |
| `mat_phys` | Physique-Chimie | `2.0` |
| `mat_info` | Informatique & Algo | `3.0` |
| `mat_ang` | Anglais Technique | `1.0` |
| `mat_mgt` | Management de Projet | `1.0` |

**Étudiants** (collection `etudiants`)

| ID du document | `nom` | `prenom` | `numeroEtudiant` | `classe` | `uid` |
|---|---|---|---|---|---|
| `etud_1` | Benali | Youssef | `ET202401` | INFO-3A | *null* |
| `etud_2` | Mansouri | Sarah | `ET202402` | INFO-3A | *null* |
| `etud_3` | Alami | Karim | `ET202403` | INFO-3A | *null* |
| `etud_4` | Trabelsi | Amira | `ET202404` | INFO-3B | *null* |
| `etud_5` | Haddad | Omar | `ET202405` | INFO-3B | *null* |

**Notes** (collection `notes`)

| ID du document | `etudiantId` | `matiereId` | `type` | `valeur` (number) | `date` (Timestamp) |
|---|---|---|---|---|---|
| `note_1` | `etud_1` | `mat_math` | `DS` | `14.0` | *maintenant* |
| `note_2` | `etud_1` | `mat_math` | `EXAMEN` | `16.0` | *maintenant* |
| `note_3` | `etud_1` | `mat_info` | `TP` | `18.5` | *maintenant* |
| `note_4` | `etud_2` | `mat_math` | `DS` | `8.0` | *maintenant* |
| `note_5` | `etud_2` | `mat_phys` | `EXAMEN` | `9.5` | *maintenant* |

---

## 🏛 Structure du Code Source

```
app/src/main/
├── java/com/example/gradebook/
│   ├── LoginActivity            (activité de départ)
│   ├── RegisterActivity
│   ├── MainActivity             (tableau de bord)
│   ├── EtudiantsActivity, AjoutEtudiantActivity
│   ├── MatieresActivity, NotesActivity, ReleveActivity, ProfilActivity
│   ├── RetourActivity           (barre de titre avec flèche de retour)
│   ├── model/     Role, TypeNote, User, Etudiant, Matiere, Note
│   ├── data/      FirebaseHelper, FirebaseManager, Callback
│   ├── adapter/   Menu, Etudiant, Matiere, Note, Releve, EtudiantSpinner, MatiereSpinner
│   └── util/      MoyenneCalculator, Validators, EtudiantFusion, Erreurs
└── res/
    ├── layout/    un activity_*.xml par écran, row_*.xml pour les listes
    ├── drawable/  icônes Material et formes
    ├── color/     couleurs selon l'état d'une puce
    └── values/    strings.xml, colors.xml, themes.xml
```

---

## ⚠️ Limites connues

Ces comportements existaient déjà dans la version Kotlin.

**Sécurité** (à corriger avant tout usage réel)
- Le formulaire d'inscription permet à n'importe qui de créer un compte enseignant.
- `firestore.rules` laisse chaque utilisateur modifier son propre document `users`, rôle compris.
- Tout utilisateur connecté peut lire toutes les notes et tous les profils. La restriction « un étudiant ne voit que son relevé » est faite par l'application seulement.

**Fonctionnement**
- Hors connexion, ou sur un réseau lent, un enseignant peut être traité comme un étudiant.
- Hors connexion, le bouton d'enregistrement reste désactivé jusqu'à la réponse du serveur.
- Changer d'étudiant pendant la modification d'une note déplace la note vers le nouvel étudiant.
- Supprimer l'élément en cours de modification puis enregistrer le recrée.
- Le numéro automatique `ET-0001` peut se répéter après une suppression.
- Modifier son profil ne met pas à jour la fiche étudiant.
- La suppression d'une matière ou d'une note ne demande pas de confirmation.
