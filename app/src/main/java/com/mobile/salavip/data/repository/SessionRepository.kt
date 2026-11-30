package com.mobile.salavip.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.DataError
import com.mobile.salavip.data.model.DataException
import com.mobile.salavip.data.model.Rating
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.data.model.Suggestion

/** Acesso às sessões de um clube no Firestore, com as sugestões, os votos e as notas. */
class SessionRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /** uid do usuário logado, ou `null` se ninguém estiver logado. */
    fun currentUserId(): String? = auth.currentUser?.uid
    /** Coleção de sessões do clube [clubId]. */
    private fun sessionsRef(clubId: String) =
        db.collection("clubs").document(clubId).collection("sessions")

    /** Cria uma sessão aberta; falha com [DataError.ALREADY_EXISTS] se o clube já tiver uma. */
    fun createSession(clubId: String, title: String, date: Timestamp, result: (Result<Session>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }

        sessionsRef(clubId).whereEqualTo("status", "open").limit(1).get()
            .addOnSuccessListener { open ->
                if (!open.isEmpty) {
                    result(Result.failure(DataException(DataError.ALREADY_EXISTS)))
                    return@addOnSuccessListener
                }
                val ref = sessionsRef(clubId).document()
                val data = mapOf(
                    "title" to title,
                    "date" to date,
                    "status" to "open",
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(data)
                    .addOnSuccessListener {
                        result(Result.success(Session(ref.id, title, date, "open", uid)))
                    }
                    .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Acompanha a sessão aberta do clube; o valor é `null` se não houver. */
    fun observeOpenSession(clubId: String, result: (Result<Session?>) -> Unit): ListenerRegistration {
        return sessionsRef(clubId).whereEqualTo("status", "open")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val session = snapshot?.documents.orEmpty()
                    .mapNotNull { doc ->
                        doc.toObject(Session::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .maxByOrNull { it.createdAt.seconds }
                result(Result.success(session))
            }
    }

    /** Sugere o filme [suggestion] na sessão; falha com [DataError.ALREADY_EXISTS] se ele já foi sugerido. */
    fun addSuggestion(clubId: String, sessionId: String, suggestion: Suggestion, result: (Result<Unit>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }
        val ref = sessionsRef(clubId).document(sessionId).collection("suggestions")

        ref.whereEqualTo("movieId", suggestion.movieId).limit(1).get()
            .addOnSuccessListener { existing ->
                if (!existing.isEmpty) {
                    result(Result.failure(DataException(DataError.ALREADY_EXISTS)))
                    return@addOnSuccessListener
                }
                val data = mapOf(
                    "movieId" to suggestion.movieId,
                    "title" to suggestion.title,
                    "year" to suggestion.year,
                    "posterPath" to suggestion.posterPath,
                    "suggestedBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.add(data)
                    .addOnSuccessListener { result(Result.success(Unit)) }
                    .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Acompanha as sugestões da sessão, da mais antiga para a mais nova. */
    fun observeSuggestions(clubId: String, sessionId: String, result: (Result<List<Suggestion>>) -> Unit): ListenerRegistration {
        return sessionsRef(clubId).document(sessionId).collection("suggestions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty()
                    .mapNotNull { doc ->
                        doc.toObject(Suggestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .sortedBy { it.createdAt.seconds }
                result(Result.success(list))
            }
    }

    /** Busca o pôster do filme [movieId] entre as sugestões da sessão. */
    fun getSuggestionPoster(clubId: String, sessionId: String, movieId: Long, result: (Result<String?>) -> Unit) {
        sessionsRef(clubId).document(sessionId).collection("suggestions")
            .whereEqualTo("movieId", movieId).limit(1).get()
            .addOnSuccessListener { snapshot ->
                val suggestion = snapshot.documents.firstOrNull()?.toObject(Suggestion::class.java)
                result(Result.success(suggestion?.posterPath))
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Acompanha os votos da sessão, como um mapa do uid de quem votou para a sugestão votada. */
    fun observeVotes(clubId: String, sessionId: String, result: (Result<Map<String, String>>) -> Unit
    ): ListenerRegistration {
        return sessionsRef(clubId).document(sessionId).collection("votes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val votes = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.getString("suggestionId")?.let { doc.id to it } }
                    .toMap()
                result(Result.success(votes))
            }
    }

    /** Registra o voto do usuário logado em [suggestionId], substituindo o voto anterior dele. */
    fun vote(clubId: String, sessionId: String, suggestionId: String, result: (Result<Unit>) -> Unit) {
        val uid = currentUserId()
        if (uid == null) {
            result(Result.failure(DataException(DataError.NO_PERMISSION)))
            return
        }
        val data = mapOf(
            "suggestionId" to suggestionId,
            "createdAt" to FieldValue.serverTimestamp()
        )
        sessionsRef(clubId).document(sessionId).collection("votes").document(uid).set(data)
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /** Encerra a votação da sessão e grava o filme vencedor. */
    fun closeSession(clubId: String, sessionId: String, winnerMovieId: Long, winnerTitle: String, result: (Result<Unit>) -> Unit) {
        sessionsRef(clubId).document(sessionId)
            .update(
                mapOf(
                    "status" to "closed",
                    "winnerMovieId" to winnerMovieId,
                    "winnerTitle" to winnerTitle
                )
            )
            .addOnSuccessListener { result(Result.success(Unit)) }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

    /**
     * Grava em `clubs/{clubId}/ratings/{sessionId}_{uid}` a nota do usuário logado, substituindo a
     * anterior.
     */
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

    /** Acompanha todas as notas dadas no clube, usadas no ranking. */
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

    /** Acompanha a última sessão encerrada do clube; o valor é `null` se não houver. */
    fun observeLatestClosedSession(clubId: String, result: (Result<Session?>) -> Unit): ListenerRegistration {
        return sessionsRef(clubId).whereEqualTo("status", "closed")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    result(Result.failure(DataException(error.toDataError())))
                    return@addSnapshotListener
                }
                val latest = snapshot?.documents.orEmpty()
                    .mapNotNull { doc ->
                        doc.toObject(Session::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
                    .maxByOrNull { it.createdAt.seconds }
                result(Result.success(latest))
            }
    }

    /** Busca uma única vez a sessão aberta do clube, ou `null` se não houver. */
    fun getOpenSession(clubId: String, result: (Result<Session?>) -> Unit) {
        sessionsRef(clubId).whereEqualTo("status", "open").limit(1).get()
            .addOnSuccessListener { snapshot ->
                val session = snapshot.documents.firstOrNull()?.toObject(Session::class.java)
                result(Result.success(session))
            }
            .addOnFailureListener { result(Result.failure(DataException(it.toDataError()))) }
    }

}