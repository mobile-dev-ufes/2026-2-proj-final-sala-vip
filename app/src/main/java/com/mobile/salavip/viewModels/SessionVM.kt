package com.mobile.salavip.viewModels

import android.app.Application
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

    private val _suggestions = MutableLiveData<List<Suggestion>>()
    val suggestions: LiveData<List<Suggestion>> = _suggestions

    private val _loadError = MutableLiveData<Int?>()
    val loadError: LiveData<Int?> = _loadError

    private var sessionListener: ListenerRegistration? = null
    private var suggestionsListener: ListenerRegistration? = null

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
        sessionListener = sessionRepository.observeSession(clubId) { result ->
            result
                .onSuccess { session ->
                    _session.value = session
                    if (session != null) {
                        ReminderScheduler.schedule(getApplication(), session)
                    }
                }
                .onFailure { _loadError.value = (it as? DataException)?.error.toMessageRes() }
        }
        clubListener = clubRepository.observeClub(clubId) { result ->
            result.onSuccess { _ownerId.value = it.ownerId }
        }
    }

    fun stopObserving() {
        sessionListener?.remove()
        sessionListener = null
        suggestionsListener?.remove()
        suggestionsListener = null
        clubListener?.remove()
        clubListener = null
    }

    fun observeSuggestions(clubId: String, sessionId: String) {
        if (suggestionsListener != null) return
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