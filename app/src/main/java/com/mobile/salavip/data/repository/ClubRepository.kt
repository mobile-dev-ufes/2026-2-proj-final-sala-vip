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
import com.mobile.salavip.data.model.Rating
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

    private fun generateInviteCode(): String {
        // Caracteres sem ambiguidade visual (sem 0, O, 1, I, L)
        val caracteres = "23456789ABCDEFGHJKMNPQRSTUVWXYZ"
        val random = SecureRandom()

        return (1..6)
            .map { caracteres[random.nextInt(caracteres.length)] }
            .joinToString("")
    }

    fun createClub(name: String, result: (Result<Club>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }
        tryCreateClub(name, uid, MAX_ATTEMPTS, result)
    }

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
                    // código já usado: tenta de novo com outro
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

    private fun Exception.toDataError(): DataError {
        val code = (this as? FirebaseFirestoreException)?.code
        return when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> DataError.NO_PERMISSION
            FirebaseFirestoreException.Code.NOT_FOUND -> DataError.NOT_FOUND
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> DataError.NETWORK_FAIL
            else -> DataError.UNKNOWN
        }
    }

    fun joinClubByCode(code: String, result: (Result<Club>) -> Unit) {
        val uid = auth.currentUser?.uid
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

    private fun joinClub(clubId: String, uid: String, result: (Result<Club>) -> Unit) {
        val clubRef = db.collection("clubs").document(clubId)

        // As regras só deixam membros lerem o clube: se a leitura funciona, já é membro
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

                // não é membro ainda: entra no clube
                clubRef.update("memberIds", FieldValue.arrayUnion(uid))
                    .addOnSuccessListener {
                        // agora é membro, então já pode ler o clube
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

    fun getMyClubs(result: (Result<List<Club>>) -> Unit) {
        val uid = auth.currentUser?.uid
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

    fun observeMyClubs(result: (Result<List<Club>>) -> Unit): ListenerRegistration {
        TODO("")
    }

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

    fun leaveClub(clubId: String, result: (Result<Unit>) -> Unit) {
        TODO("")
    }

    fun observeNextSession(clubId: String, result: (Result<Session?>) -> Unit): ListenerRegistration {
        TODO("")
    }

    fun createSession(clubId: String, title: String, date: Timestamp, result: (Result<Session>) -> Unit) {
        TODO("")
    }

    fun observeSessions(clubId: String, result: (Result<List<Session>>) -> Unit): ListenerRegistration {
        TODO("")
    }

    fun addSuggestion(clubId: String, sessionId: String, suggestion: Suggestion, result: (Result<Unit>) -> Unit) {
        TODO("")
    }

    fun observeSuggestions(clubId: String, sessionId: String, result: (Result<List<Suggestion>>) -> Unit
    ): ListenerRegistration {
        TODO("")
    }

    fun vote(clubId: String, sessionId: String, suggestionId: String, result: (Result<Unit>) -> Unit) {
        TODO("")
    }

    fun observeVotes(clubId: String, sessionId: String, result: (Result<List<Vote>>) -> Unit): ListenerRegistration {
        TODO("")
    }

    fun closeSession(clubId: String, sessionId: String, result: (Result<Session>) -> Unit) {
        TODO("")
    }

    // Registra a nota do usuário logado para o filme, em
    // `clubs/{clubId}/ratings/{sessionId}_{uid}`.
    fun submitRating(
        clubId: String,
        sessionId: String,
        movieId: Long,
        title: String,
        posterPath: String?,
        rating: Float,
        comment: String?,
        result: (Result<Unit>) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }

        val newRating = Rating(
            uid = uid,
            sessionId = sessionId,
            movieId = movieId,
            title = title,
            posterPath = posterPath,
            rating = rating,
            comment = comment,
            createdAt = Timestamp.now()
        )

        db.collection("clubs").document(clubId)
            .collection("ratings").document("${sessionId}_$uid")
            .set(newRating)
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener {
                result(Result.failure(DataException(it.toDataError())))
            }
    }

    fun observeRatings(clubId: String, result: (Result<List<Rating>>) -> Unit): ListenerRegistration {
        return db.collection("clubs").document(clubId).collection("ratings")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val ratings = snapshot?.toObjects(Rating::class.java) ?: emptyList()
                result(Result.success(ratings))
            }
    }
}