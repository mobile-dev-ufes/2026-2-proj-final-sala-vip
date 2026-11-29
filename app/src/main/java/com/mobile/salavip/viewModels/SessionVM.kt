package com.mobile.salavip.viewModels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.R
import com.mobile.salavip.data.model.DataError
import com.mobile.salavip.data.model.DataException
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.data.model.Suggestion
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.data.repository.ClubRepository
import com.mobile.salavip.data.repository.SessionRepository
import com.mobile.salavip.notification.ReminderScheduler
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date


// referente à votação
data class SuggestionItem(
    val suggestion: Suggestion,
    val votes: Int,
    val percent: Int,
    val votedByMe: Boolean
)

class SessionVM(application: Application) : AndroidViewModel(application) {

    private val sessionRepository = SessionRepository()
    private val clubRepository = ClubRepository()

    // criar sessão
    private val _creating = MutableLiveData(false)
    val creating: LiveData<Boolean> = _creating

    private val _dateError = MutableLiveData<Int?>()
    val dateError: LiveData<Int?> = _dateError

    private val _timeError = MutableLiveData<Int?>()
    val timeError: LiveData<Int?> = _timeError

    private val _createError = MutableLiveData<Int?>()
    val createError: LiveData<Int?> = _createError

    private val _created = MutableLiveData(false)
    val created: LiveData<Boolean> = _created

    // sessão aberta e sugestões
    private val _session = MutableLiveData<Session?>()
    val session: LiveData<Session?> = _session

    private val _lastClosedSession = MutableLiveData<Session?>()
    val lastClosedSession: LiveData<Session?> = _lastClosedSession

    private var closedSessionListener: ListenerRegistration? = null

    private val _winnerPoster = MutableLiveData<String?>()
    val winnerPoster: LiveData<String?> = _winnerPoster

    private val _suggestions = MutableLiveData<List<Suggestion>>()
    val suggestions: LiveData<List<Suggestion>> = _suggestions

    private val _loadError = MutableLiveData<Int?>()
    val loadError: LiveData<Int?> = _loadError

    private var sessionListener: ListenerRegistration? = null
    private var suggestionsListener: ListenerRegistration? = null
    private var suggestionsSessionId: String? = null
    private var votesSessionId: String? = null

    //  sugerir filme
    private val _suggesting = MutableLiveData(false)
    private val _suggested = MutableLiveData(false)
    val suggested: LiveData<Boolean> = _suggested

    private val _suggestError = MutableLiveData<Int?>()
    val suggestError: LiveData<Int?> = _suggestError

    private val _ownerId = MutableLiveData<String?>()
    private var clubListener: ListenerRegistration? = null

    val canClose = MediatorLiveData<Boolean>().apply {
        addSource(_session) { value = computeCanClose() }
        addSource(_ownerId) { value = computeCanClose() }
    }

    private val _votes = MutableLiveData<Map<String, String>>(emptyMap())   // uid -> suggestionId



    // junta sugestões e votos numa lista pronta para o adapter
    val suggestionItems = MediatorLiveData<List<SuggestionItem>>().apply {
        addSource(_suggestions) { value = buildItems() }
        addSource(_votes) { value = buildItems() }
    }

    private fun buildItems(): List<SuggestionItem> {
        val suggestions = _suggestions.value.orEmpty()
        val votes = _votes.value.orEmpty()
        val myId = sessionRepository.currentUserId()
        val counts = votes.values.groupingBy { it }.eachCount()
        val total = votes.size

        return suggestions.map { s ->
            val n = counts[s.id] ?: 0
            SuggestionItem(
                suggestion = s,
                votes = n,
                percent = if (total == 0) 0 else n * 100 / total,
                votedByMe = myId != null && votes[myId] == s.id
            )
        }
    }

    private var votesListener: ListenerRegistration? = null

    fun observeVotes(clubId: String, sessionId: String) {
        if (votesListener != null && votesSessionId == sessionId) return

        votesListener?.remove()
        _votes.value = emptyMap()

        votesSessionId = sessionId
        votesListener = sessionRepository.observeVotes(clubId, sessionId) { result ->
            result
                .onSuccess { _votes.value = it }
                .onFailure { _loadError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    private val _voteError = MutableLiveData<Int?>()
    val voteError: LiveData<Int?> = _voteError

    fun vote(clubId: String, sessionId: String, suggestionId: String) {
        val myId = sessionRepository.currentUserId() ?: return
        if (_votes.value?.get(myId) == suggestionId) return   // já é o seu voto
        sessionRepository.vote(clubId, sessionId, suggestionId) { result ->
            result.onFailure { _voteError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    private val _closeError = MutableLiveData<Int?>()
    val closeError: LiveData<Int?> = _closeError

    fun closeVoting(clubId: String) {
        val session = _session.value ?: return
        val items = suggestionItems.value.orEmpty()
        val maxVotes = items.maxOfOrNull { it.votes } ?: 0
        if (maxVotes == 0) {
            _closeError.value = R.string.error_no_votes
            return
        }
        // a lista vem da sugestão mais antiga para a mais nova: no empate, vence a mais antiga
        val winner = items.first { it.votes == maxVotes }.suggestion
        sessionRepository.closeSession(clubId, session.id, winner.movieId, winner.title) { result ->
            result.onFailure { _closeError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    // só o criador e o dono do clube podem encerrar a sessao
    private fun computeCanClose(): Boolean {
        val uid = sessionRepository.currentUserId() ?: return false
        val session = _session.value ?: return false
        return uid == session.createdBy || uid == _ownerId.value
    }

    fun createSession(clubId: String, date: LocalDate?, time: LocalTime?) {
        if (_creating.value == true) return

        _dateError.value = if (date == null) R.string.session_date_empty_error else null
        _timeError.value = if (time == null) R.string.session_time_empty_error else null
        if (date == null || time == null) return

        val dateTime = LocalDateTime.of(date, time)
        if (dateTime.isBefore(LocalDateTime.now())) {
            _dateError.value = R.string.session_past_error
            return
        }

        val title = getApplication<Application>().getString(
            R.string.session_default_title, date.format(DateTimeFormatter.ofPattern("dd/MM"))
        )
        val timestamp = Timestamp(Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant()))

        _creating.value = true
        sessionRepository.createSession(clubId, title, timestamp) { result ->
            _creating.value = false
            result
                .onSuccess { session ->
                    ReminderScheduler.schedule(getApplication(), session)
                    _created.value = true
                }
                .onFailure { e ->
                    val err = (e as? DataException)?.error
                    _createError.value =
                        if (err == DataError.ALREADY_EXISTS) R.string.error_session_already_open
                        else err.toMessageRes()
                }
        }
    }

    fun createdHandled() { _created.value = false }

    fun observeSession(clubId: String) {
        if (sessionListener != null) return
        sessionListener = sessionRepository.observeOpenSession(clubId) { result ->
            result
                .onSuccess { session ->
                    _session.value = session
                    if (session != null) {
                        ReminderScheduler.schedule(getApplication(), session)
                    }
                }
                .onFailure { _loadError.value = (it as? DataException)?.error.toMessageRes() }
        }
        closedSessionListener = sessionRepository.observeLatestClosedSession(clubId) { result ->
            result.onSuccess { closed ->
                _lastClosedSession.value = closed
                loadWinnerPoster(clubId, closed)
            }
        }
        clubListener = clubRepository.observeClub(clubId) { result ->
            result.onSuccess { _ownerId.value = it.ownerId }
        }
    }

    private fun loadWinnerPoster(clubId: String, closed: Session?) {
        val movieId = closed?.winnerMovieId
        if (closed == null || movieId == null) {
            _winnerPoster.value = null
            return
        }
        sessionRepository.getSuggestionPoster(clubId, closed.id, movieId) { result ->
            _winnerPoster.value = result.getOrNull()
        }
    }

    fun stopObserving() {
        sessionListener?.remove()
        sessionListener = null
        closedSessionListener?.remove()
        closedSessionListener = null
        suggestionsListener?.remove()
        suggestionsListener = null
        suggestionsSessionId = null
        clubListener?.remove()
        clubListener = null
        votesListener?.remove()
        votesListener = null
        votesSessionId = null
    }

    fun observeSuggestions(clubId: String, sessionId: String) {
        // já está escutando esta mesma sessão: nada a fazer
        if (suggestionsListener != null && suggestionsSessionId == sessionId) return

        // era outra sessão: solta o listener antigo e limpa os dados
        suggestionsListener?.remove()
        _suggestions.value = emptyList()

        suggestionsSessionId = sessionId
        suggestionsListener = sessionRepository.observeSuggestions(clubId, sessionId) { result ->
            result
                .onSuccess { _suggestions.value = it }
                .onFailure { _loadError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    override fun onCleared() { stopObserving() }

    fun suggest(clubId: String, sessionId: String, movie: MovieDto) {
        if (_suggesting.value == true) return
        val suggestion = Suggestion(
            movieId = movie.id,
            title = movie.title,
            year = movie.releaseDate?.take(4)?.toIntOrNull(),
            posterPath = movie.posterPath
        )
        _suggesting.value = true
        sessionRepository.addSuggestion(clubId, sessionId, suggestion) { result ->
            _suggesting.value = false
            result
                .onSuccess { _suggested.value = true }
                .onFailure { e ->
                    val err = (e as? DataException)?.error
                    _suggestError.value =
                        if (err == DataError.ALREADY_EXISTS) R.string.error_already_suggested
                        else err.toMessageRes()
                }
        }
    }

    fun suggestedHandled() { _suggested.value = false }

}