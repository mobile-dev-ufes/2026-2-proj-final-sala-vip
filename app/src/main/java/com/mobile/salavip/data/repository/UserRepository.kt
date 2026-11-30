package com.mobile.salavip.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.R
import com.mobile.salavip.data.model.UserProfile

/**
 * Acesso aos perfis dos usuários no Firestore, em `users/{uid}`.
 *
 * @property context usado para ler as mensagens do `strings.xml`.
 */
class UserRepository(private val context: Context){
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()


    /** Salva [displayName] como nome do usuário logado e devolve o resultado em [result]. */
    fun saveDisplayName(displayName: String, result: (Result<Unit>) -> Unit) {
        val currUserId = auth.currentUser?.uid
        if (currUserId == null) {
            result(Result.failure(Exception(context.getString(R.string.not_logged_in_exception))))
            return
        }
        val userMap = hashMapOf("displayName" to displayName)

        db.collection("users").document(currUserId)
            .set(userMap)
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener {
                result(Result.failure(Exception(context.getString(R.string.unable_to_save_name_exception))))
            }
    }

    /** Acompanha o perfil do usuário logado; devolve o listener, ou `null` se ninguém estiver logado. */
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
    /** Acompanha os perfis dos usuários [uids], como os membros de um clube. */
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