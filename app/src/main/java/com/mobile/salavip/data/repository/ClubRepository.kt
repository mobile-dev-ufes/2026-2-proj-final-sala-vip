package com.mobile.salavip.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.data.model.Rating
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.data.model.Suggestion
import com.mobile.salavip.data.model.Vote

/**
 * Acesso aos dados de clubes, sessões, sugestões, votos e notas no Firestore.
 * (o uid do usuário logado vem de `auth.currentUser`)
 */
class ClubRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun createClub(name: String, result: (Result<Club>) -> Unit) {
        TODO("")
    }

    fun joinClubByCode(code: String, result: (Result<Club>) -> Unit) {
        TODO("")
    }

    fun observeMyClubs(result: (Result<List<Club>>) -> Unit): ListenerRegistration {
        TODO("")
    }

    fun observeClub(clubId: String, result: (Result<Club>) -> Unit): ListenerRegistration {
        TODO("")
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
        movieId: Int,
        title: String,
        posterPath: String?,
        rating: Float,
        comment: String?,
        result: (Result<Unit>) -> Unit
    ) {
        TODO("")
    }

    fun observeRatings(clubId: String, result: (Result<List<Rating>>) -> Unit): ListenerRegistration {
        TODO("")
    }
}