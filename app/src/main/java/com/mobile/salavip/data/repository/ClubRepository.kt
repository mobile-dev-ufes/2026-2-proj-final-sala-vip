package com.mobile.salavip.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.data.model.DataError
import com.mobile.salavip.data.model.DataException
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.data.model.Suggestion
import com.mobile.salavip.data.model.UserProfile
import com.mobile.salavip.data.model.Vote
import java.security.SecureRandom


private const val MAX_ATTEMPTS = 5

/**
 * Acesso aos dados de clubes, sessões, sugestões, votos e notas no Firestore.
 * (o uid do usuário logado vem de `auth.currentUser`)
 */
class ClubRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    /** uid do usuário logado, ou `null` se ninguém estiver logado. */
    fun currentUserId(): String? = auth.currentUser?.uid

    /** Gera um código de convite de 6 caracteres. */
    private fun generateInviteCode(): String {
        val caracteres = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
        val random = SecureRandom()

        return (1..6)
            .map { caracteres[random.nextInt(caracteres.length)] }
            .joinToString("")
    }

    /** Cria o clube [name] com o usuário logado como dono e único membro, e reserva um código de convite. */
    fun createClub(name: String, result: (Result<Club>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }
        tryCreateClub(name, uid, MAX_ATTEMPTS, result)
    }

    /** Tenta criar o clube com um código novo, repetindo enquanto houver [attemptsLeft]. */
    private fun tryCreateClub(name: String, uid: String, attemptsLeft: Int, result: (Result<Club>) -> Unit) {
        if (attemptsLeft == 0) {
            result(Result.failure(DataException(DataError.UNKNOWN)))
            return
        }

        val inviteCode = generateInviteCode()
        val inviteRef = db.collection("invites").document(inviteCode)

        inviteRef.get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    tryCreateClub(name, uid, attemptsLeft - 1, result)
                    return@addOnSuccessListener
                }

                val clubRef = db.collection("clubs").document()
                val club = Club(clubRef.id, name, uid, inviteCode, listOf(uid), Timestamp.now())

                val batch = db.batch()
                batch.set(clubRef, club)
                batch.set(inviteRef, mapOf("clubId" to clubRef.id))
                batch.commit()
                    .addOnSuccessListener { result(Result.success(club)) }
                    .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /**
     * Coloca o usuário logado no clube do convite [code]; falha com [DataError.NOT_FOUND] se o código
     * não existir.
     */
    fun joinClubByCode(code: String, result: (Result<Club>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }

        db.collection("invites").document(code).get()
            .addOnSuccessListener { invite ->
                val clubId = invite.getString("clubId")
                if (clubId == null) {
                    result(Result.failure(DataException(DataError.NOT_FOUND)))
                    return@addOnSuccessListener
                }
                joinClub(clubId, uid, result)
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Adiciona [uid] aos membros do clube; falha com [DataError.ALREADY_MEMBER] se ele já participar. */
    private fun joinClub(clubId: String, uid: String, result: (Result<Club>) -> Unit) {
        val clubRef = db.collection("clubs").document(clubId)

        clubRef.get()
            .addOnSuccessListener {
                result(Result.failure(DataException(DataError.ALREADY_MEMBER)))
            }
            .addOnFailureListener { e ->
                val error = e.toDataError()
                if (error != DataError.NO_PERMISSION) {
                    result(Result.failure(DataException(error)))
                    return@addOnFailureListener
                }

                clubRef.update("memberIds", FieldValue.arrayUnion(uid))
                    .addOnSuccessListener {
                        clubRef.get()
                            .addOnSuccessListener { snapshot ->
                                val club = snapshot.toObject(Club::class.java)
                                if (club != null) result(Result.success(club))
                                else result(Result.failure(DataException(DataError.NOT_FOUND)))
                            }
                            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
                    }
                    .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
            }
    }

    /** Busca os clubes do usuário logado, do mais novo para o mais antigo. */
    fun getMyClubs(result: (Result<List<Club>>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }

        db.collection("clubs")
            .whereArrayContains("memberIds", uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val clubs = snapshot.toObjects(Club::class.java)
                    .sortedByDescending { it.createdAt }
                result(Result.success(clubs))
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Acompanha os dados do clube [clubId]. */
    fun observeClub(clubId: String, result: (Result<Club>) -> Unit): ListenerRegistration {
        return db.collection("clubs").document(clubId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val club = snapshot?.toObject(Club::class.java)
                if (club == null) {
                    result(Result.failure(DataException(DataError.NOT_FOUND)))
                } else {
                    result(Result.success(club))
                }
            }
    }

    /** Busca os perfis dos usuários [uids], na mesma ordem; quem não tiver perfil vem vazio. */
    fun getProfiles(uids: List<String>, result: (Result<List<UserProfile>>) -> Unit) {
        if (uids.isEmpty()) {
            result(Result.success(emptyList()))
            return
        }
        db.collection("users")
            .whereIn(FieldPath.documentId(), uids)
            .get()
            .addOnSuccessListener { snapshot ->
                val byUid = snapshot.toObjects(UserProfile::class.java).associateBy { it.uid }
                result(Result.success(uids.map { byUid[it] ?: UserProfile(uid = it) }))
            }
            .addOnFailureListener {
                result(Result.failure(DataException(it.toDataError())))
            }
    }

    /** Tira o usuário logado do clube; se ele for o dono, o membro mais antigo vira o dono. */
    fun leaveClub(clubId: String, result: (Result<Unit>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }
        val clubRef = db.collection("clubs").document(clubId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(clubRef)
            val members = (snapshot.get("memberIds") as? List<*>)
                ?.filterIsInstance<String>().orEmpty()
            if (uid !in members) {
                throw FirebaseFirestoreException(
                    "Não é membro", FirebaseFirestoreException.Code.PERMISSION_DENIED
                )
            }

            val remaining = members.filter { it != uid }
            val updates = mutableMapOf<String, Any>("memberIds" to remaining)
            if (snapshot.getString("ownerId") == uid && remaining.isNotEmpty()) {
                updates["ownerId"] = remaining.first()
            }
            transaction.update(clubRef, updates)
            null
        }
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }
}