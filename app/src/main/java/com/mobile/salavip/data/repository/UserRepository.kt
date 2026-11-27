package com.mobile.salavip.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.R
import com.mobile.salavip.data.model.UserProfile

class UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()


    fun saveDisplayName(displayName: String, result: (Result<Unit>) -> Unit) {
        val currUserId = auth.currentUser?.uid
        if (currUserId == null) {
            result(Result.failure(Exception("Usuário não está logado")))
            return
        }
        val userMap = hashMapOf("displayName" to displayName)

        db.collection("users").document(currUserId)
            .set(userMap)
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener {
                result(Result.failure(Exception("Conta criada, mas não foi possível salvar o nome")))
            }
    }

    fun observeProfile(
        onSuccess: (UserProfile) -> Unit,
        onError: (Int) -> Unit
    ): ListenerRegistration? {
        val currUserId = auth.currentUser?.uid
        val currUserEmail = auth.currentUser?.email.orEmpty()

        if (currUserId == null) {
            onError(R.string.error_user_not_logged)
            return null
        }

        return db.collection("users").document(currUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("UserRepository", "Erro ao carregar perfil", error)
                    onError(R.string.error_load_profile)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val name = snapshot.getString("displayName").orEmpty()
                    onSuccess(UserProfile(currUserId, name, currUserEmail))
                } else {
                    onSuccess(UserProfile(currUserId, "", currUserEmail))
                }
            }
    }
    fun observeProfiles(
        uids: List<String>,
        onSucess: (Result<List<UserProfile>>) -> Unit,
        onError: (Int) -> Unit
    ): ListenerRegistration {
        val cleanUids = uids.filter { it.isNotBlank() }.distinct()

        if (cleanUids.isEmpty()) {
            onSucess(Result.success(emptyList()))
            return ListenerRegistration { }
        }

        return db.collection("users")
            .whereIn(FieldPath.documentId(), cleanUids)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(R.string.error_load_members)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val profiles = snapshot.documents.map { doc ->
                        UserProfile(
                            uid = doc.id,
                            displayName = doc.getString("displayName").orEmpty(),
                            email = doc.getString("email").orEmpty()
                        )
                    }
                   onSucess(Result.success(profiles))
                }
            }
    }
}