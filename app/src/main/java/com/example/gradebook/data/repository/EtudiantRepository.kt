package com.example.gradebook.data.repository

import com.example.gradebook.data.firebase.FirebaseRefs
import com.example.gradebook.data.model.Etudiant
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

class EtudiantRepository {

    private val etudiantsRef = FirebaseRefs.etudiantsRef
    private val usersRef = FirebaseRefs.usersRef
    private val notesRef = FirebaseRefs.notesRef

    /**
     * Liste des étudiants = toutes les fiches de la collection 'etudiants'
     * + les comptes utilisateurs ayant le rôle ETUDIANT qui n'ont pas encore de fiche.
     *
     * Les deux collections sont écoutées en temps réel : un ajout, une modification
     * ou une suppression est immédiatement répercuté dans la liste.
     */
    fun getEtudiantsFlow(): Flow<List<Etudiant>> = combine(
        observeFichesEtudiants(),
        observeComptesEtudiants()
    ) { fiches, comptes ->
        val fusion = LinkedHashMap<String, Etudiant>()

        // 1. Les fiches présentes dans la collection 'etudiants'
        fiches.forEach { fiche ->
            fusion[fiche.uid?.takeIf { it.isNotBlank() } ?: fiche.id] = fiche
        }

        // 2. Les comptes ETUDIANT qui n'ont pas encore de fiche
        comptes.forEach { compte ->
            val dejaAffiche = fusion.values.any { it.uid == compte.uid || it.id == compte.uid }
            if (!dejaAffiche) {
                fusion[compte.uid ?: compte.id] = compte
            }
        }

        fusion.values.sortedWith(
            compareBy({ it.nom.lowercase() }, { it.prenom.lowercase() })
        )
    }

    private fun observeFichesEtudiants(): Flow<List<Etudiant>> = callbackFlow {
        val listener = etudiantsRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val nom = doc.getString("nom") ?: return@mapNotNull null
                Etudiant(
                    id = doc.id,
                    nom = nom,
                    prenom = doc.getString("prenom") ?: "",
                    numeroEtudiant = doc.getString("numeroEtudiant") ?: "",
                    classe = doc.getString("classe") ?: "",
                    uid = doc.getString("uid")
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    private fun observeComptesEtudiants(): Flow<List<Etudiant>> = callbackFlow {
        val listener = usersRef.whereEqualTo("role", "ETUDIANT")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { doc ->
                    Etudiant(
                        id = doc.id,
                        nom = doc.getString("nom") ?: "",
                        prenom = doc.getString("prenom") ?: "",
                        numeroEtudiant = doc.getString("numeroEtudiant")
                            ?: "ET-" + doc.id.take(6).uppercase(),
                        classe = doc.getString("classe") ?: "",
                        uid = doc.id
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addEtudiant(etudiant: Etudiant): Result<String> {
        return try {
            val docRef = etudiantsRef.add(etudiant.toMap()).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEtudiant(etudiant: Etudiant): Result<Unit> {
        return try {
            etudiantsRef.document(etudiant.id).set(etudiant.toMap()).await()
            // Mettre également à jour le profil du compte lié, s'il existe
            val uid = etudiant.uid
            if (!uid.isNullOrEmpty()) {
                usersRef.document(uid).set(
                    mapOf(
                        "nom" to etudiant.nom,
                        "prenom" to etudiant.prenom,
                        "classe" to etudiant.classe
                    ),
                    SetOptions.merge()
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEtudiant(etudiantId: String): Result<Unit> {
        return try {
            // La ligne affichée peut venir d'une fiche 'etudiants' ou directement
            // d'un compte 'users' (id = uid). Il faut supprimer les deux, sinon
            // l'élève réapparaît dans la liste fusionnée.
            val fiche = etudiantsRef.document(etudiantId).get().await()
            val uid = fiche.getString("uid")?.takeIf { it.isNotBlank() } ?: etudiantId

            val notesSnapshot = notesRef.whereEqualTo("etudiantId", etudiantId).get().await()
            val batch = FirebaseRefs.db.batch()
            notesSnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            if (fiche.exists()) {
                batch.delete(fiche.reference)
            }
            // Profil du compte lié : supprimé pour que l'élève ne soit pas
            // réinjecté dans la liste par la fusion avec la collection 'users'.
            val profil = usersRef.document(uid).get().await()
            if (profil.exists() && profil.getString("role") == "ETUDIANT") {
                batch.delete(profil.reference)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEtudiantByUid(uid: String): Result<Etudiant?> {
        return try {
            val snapshot = etudiantsRef.whereEqualTo("uid", uid).get().await()
            val doc = snapshot.documents.firstOrNull()
                ?: etudiantsRef.document(uid).get().await().takeIf { it.exists() }

            if (doc != null) {
                val etudiant = Etudiant(
                    id = doc.id,
                    nom = doc.getString("nom") ?: "",
                    prenom = doc.getString("prenom") ?: "",
                    numeroEtudiant = doc.getString("numeroEtudiant") ?: "",
                    classe = doc.getString("classe") ?: "",
                    uid = doc.getString("uid") ?: uid
                )
                Result.success(etudiant)
            } else {
                // Tenter de récupérer depuis 'users'
                val userDoc = usersRef.document(uid).get().await()
                if (userDoc.exists() && userDoc.getString("role") == "ETUDIANT") {
                    val etudiant = Etudiant(
                        id = uid,
                        nom = userDoc.getString("nom") ?: "",
                        prenom = userDoc.getString("prenom") ?: "",
                        numeroEtudiant = userDoc.getString("numeroEtudiant")
                            ?: "ET-" + uid.take(6).uppercase(),
                        classe = userDoc.getString("classe") ?: "",
                        uid = uid
                    )
                    Result.success(etudiant)
                } else {
                    Result.success(null)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
