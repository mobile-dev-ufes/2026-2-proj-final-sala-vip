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


/**
 * Item exibido na lista de votação de uma sessão, combinando a sugestão com a contagem de votos.
 *
 * @property suggestion dados do filme sugerido.
 * @property votes quantidade total de votos recebidos pela sugestão.
 * @property percent percentual de votos em relação ao total da sessão (0 a 100).
 * @property votedByMe `true` se o voto atual do usuário logado está nesta sugestão.
 */
data class SuggestionItem(
    val suggestion: Suggestion,
    val votes: Int,
    val percent: Int,
    val votedByMe: Boolean
)

/**
 * ViewModel das telas de sessão (Criar Sessão, Votação da Sessão e Sugerir Filme).
 *
 * Gerencia agendamento de sessões com lembretes locais via [ReminderScheduler], escuta em
 * tempo real da sessão aberta, da última sessão encerrada, das sugestões e dos votos, além
 * do envio de indicações, registro de votos e apuração do filme vencedor.
 *
 * @param application usada para formatar strings e agendar notificações de lembrete.
 */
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

    private val _voteError = MutableLiveData<Int?>()
    val voteError: LiveData<Int?> = _voteError

    /** `true` se o usuário logado puder encerrar a votação (criador da sessão ou dono do clube). */
    val canClose = MediatorLiveData<Boolean>().apply {
        addSource(_session) { value = computeCanClose() }
        addSource(_ownerId) { value = computeCanClose() }
    }

    private val _votes = MutableLiveData<Map<String, String>>(emptyMap())   // uid -> suggestionId

    /** Lista de [SuggestionItem] combinando as sugestões com a contagem e percentual de votos. */
    val suggestionItems = MediatorLiveData<List<SuggestionItem>>().apply {
        addSource(_suggestions) { value = buildItems() }
        addSource(_votes) { value = buildItems() }
    }

    private val _closeError = MutableLiveData<Int?>()
    val closeError: LiveData<Int?> = _closeError

    private var votesListener: ListenerRegistration? = null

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

    /**
     * Inicia a escuta em tempo real dos votos de uma sessão, atualizando [suggestionItems].
     *
     * Ignora a chamada se já estiver escutando a mesma sessão; caso contrário, substitui o
     * listener anterior e reinicia o mapa de votos.
     *
     * @param clubId id do clube ao qual a sessão pertence.
     * @param sessionId id da sessão cujos votos serão observados.
     */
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

    /**
     * Registra ou altera o voto do usuário logado para uma sugestão da sessão.
     *
     * Ignora a chamada caso o usuário não esteja autenticado ou já tenha votado na mesma sugestão.
     *
     * @param clubId id do clube.
     * @param sessionId id da sessão aberta.
     * @param suggestionId id da sugestão escolhida.
     */
    fun vote(clubId: String, sessionId: String, suggestionId: String) {
        val myId = sessionRepository.currentUserId() ?: return
        if (_votes.value?.get(myId) == suggestionId) return   // já é o seu voto
        sessionRepository.vote(clubId, sessionId, suggestionId) { result ->
            result.onFailure { _voteError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    /**
     * Encerra a votação da sessão aberta e define o filme vencedor.
     *
     * Exige ao menos um voto registrado; em caso de empate, vence a sugestão adicionada
     * primeiro. Falhas chegam por [closeError].
     *
     * @param clubId id do clube ao qual a sessão pertence.
     */
    fun closeVoting(clubId: String) {
        val session = _session.value ?: return
        val items = suggestionItems.value.orEmpty()
        val maxVotes = items.maxOfOrNull { it.votes } ?: 0
        if (maxVotes == 0) {
            _closeError.value = R.string.error_no_votes
            return
        }

        val winner = items.first { it.votes == maxVotes }.suggestion
        sessionRepository.closeSession(clubId, session.id, winner.movieId, winner.title) { result ->
            result.onFailure { _closeError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    /**
     * Verifica se o usuário logado é o criador da sessão ou o dono do clube para
     * ter permissão de encerrar a sessão.
     */
    private fun computeCanClose(): Boolean {
        val uid = sessionRepository.currentUserId() ?: return false
        val session = _session.value ?: return false
        return uid == session.createdBy || uid == _ownerId.value
    }

    /**
     * Valida data e horário e agenda uma nova sessão de votação no clube.
     *
     * Rejeita campos vazios ou datas no passado. Ao concluir, agenda o lembrete local via
     * [ReminderScheduler] e sinaliza o sucesso em [created].
     *
     * @param clubId id do clube onde a sessão será criada.
     * @param date data escolhida para a sessão.
     * @param time horário escolhido para a sessão.
     */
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

    /**
     * Reseta [created] para `false` depois que a interface tratou a criação da sessão.
     */
    fun createdHandled() { _created.value = false }

    /**
     * Inicia a escuta em tempo real da sessão aberta (agendando lembrete se existir), da
     * última sessão encerrada (com o pôster do filme vencedor) e dos dados do clube.
     *
     * Ignora chamadas se já estiver observando.
     *
     * @param clubId id do clube a ser observado.
     */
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

    /**
     * Remove todos os listeners ativos de sessão, sugestões, votos e clube.
     */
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

    /**
     * Inicia a escuta em tempo real das sugestões de filmes de uma sessão, atualizando [suggestions].
     *
     * Ignora a chamada se já estiver escutando a mesma sessão; caso contrário, substitui o
     * listener anterior e limpa a lista atual.
     *
     * @param clubId id do clube ao qual a sessão pertence.
     * @param sessionId id da sessão cujas sugestões serão observadas.
     */
    fun observeSuggestions(clubId: String, sessionId: String) {
        if (suggestionsListener != null && suggestionsSessionId == sessionId) return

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

    /**
     * Converte um [MovieDto] em [Suggestion] e envia a indicação do filme para a sessão.
     *
     * O resultado chega por [suggested] ou [suggestError].
     *
     * @param clubId id do clube.
     * @param sessionId id da sessão aberta.
     * @param movie filme selecionado na busca do TMDB.
     */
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

    /**
     * Reseta [suggested] para `false` depois que a interface tratou o envio da sugestão.
     */
    fun suggestedHandled() { _suggested.value = false }

}