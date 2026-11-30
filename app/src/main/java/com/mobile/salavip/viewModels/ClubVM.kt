package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.application
import com.google.firebase.firestore.ListenerRegistration
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.data.repository.ClubRepository
import com.mobile.salavip.R
import com.mobile.salavip.data.model.DataError
import com.mobile.salavip.data.model.DataException
import com.mobile.salavip.data.model.RankingItem
import com.mobile.salavip.data.model.Session
import com.mobile.salavip.data.model.UserProfile
import com.mobile.salavip.data.repository.SessionRepository
import com.mobile.salavip.util.RankingBuilder

data class AvatarItem(val uid: String = "", val text: String, val isOverflow: Boolean = false)
data class ClubItem(val club: Club, val nextSession: Session?)
private const val MAX_AVATARS = 4

class ClubVM(application: Application) : AndroidViewModel(application) {
    private val clubRepository = ClubRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<Int?>()
    val error: LiveData<Int?> = _error

    private val _createdClub = MutableLiveData<Club?>()
    val createdClub: LiveData<Club?> = _createdClub

    private val _clubs = MutableLiveData<List<Club>>()
    val clubs: LiveData<List<Club>> = _clubs

    private val _listError = MutableLiveData<Int?>()
    val listError: LiveData<Int?> = _listError

    private val _joining = MutableLiveData(false)
    val joining: LiveData<Boolean> = _joining

    private val _joinError = MutableLiveData<Int?>()
    val joinError: LiveData<Int?> = _joinError

    private val _joinedClub = MutableLiveData<Club?>()
    val joinedClub: LiveData<Club?> = _joinedClub

    private val _club = MutableLiveData<Club>()
    val club: LiveData<Club> = _club

    private val _avatars = MutableLiveData<List<AvatarItem>>()
    val avatars: LiveData<List<AvatarItem>> = _avatars

    private val _clubError = MutableLiveData<Int?>()
    val clubError: LiveData<Int?> = _clubError

    private var clubListener: ListenerRegistration? = null

    private val sessionRepository = SessionRepository()

    private val _clubItems = MutableLiveData<List<ClubItem>>()
    val clubItems: LiveData<List<ClubItem>> = _clubItems

    private val _leaving = MutableLiveData(false)
    val leaving: LiveData<Boolean> = _leaving

    private val _left = MutableLiveData(false)
    val left: LiveData<Boolean> = _left

    private val _leaveError = MutableLiveData<Int?>()
    val leaveError: LiveData<Int?> = _leaveError

    private val _ranking = MutableLiveData<List<RankingItem>>()
    val ranking: LiveData<List<RankingItem>> = _ranking

    private var ratingsListener: ListenerRegistration? = null

    fun isOwner(): Boolean = _club.value?.ownerId == clubRepository.currentUserId()

    fun createClub(name: String) {
        if (_loading.value == true) return   // já está gravando: ignora o segundo clique

        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            _error.value = R.string.club_name_empty_error
            return
        }

        _error.value = null
        _loading.value = true
        clubRepository.createClub(cleanName) { result ->
            _loading.value = false
            result
                .onSuccess { _createdClub.value = it }
                .onFailure { exception ->
                    val dataError: DataError? = if (exception is DataException) exception.error else null
                    _error.value = dataError.toMessageRes()
                }
        }
    }

    fun clubCreatedHandled() {
        _createdClub.value = null
    }

    fun loadMyClubs() {
        clubRepository.getMyClubs { result ->
            result
                .onSuccess { clubs ->
                    if (clubs.isEmpty()) {
                        _clubItems.value = emptyList()
                        return@onSuccess
                    }
                    val sessionsByClub = mutableMapOf<String, Session?>()
                    var pending = clubs.size

                    clubs.forEach { club ->
                        sessionRepository.getOpenSession(club.id) { sessionResult ->
                            sessionsByClub[club.id] = sessionResult.getOrNull()
                            pending--
                            if (pending == 0) {
                                _clubItems.value = clubs.map { ClubItem(it, sessionsByClub[it.id]) }
                            }
                        }
                    }
                }
                .onFailure { _listError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    fun joinClub(code: String) {
        if (_joining.value == true) return

        val cleanCode = code.trim().uppercase()
        if (!cleanCode.matches(Regex("[A-Z0-9]{6}"))) {
            _joinError.value = R.string.error_invalid_code
            return
        }

        _joinError.value = null
        _joining.value = true
        clubRepository.joinClubByCode(cleanCode) { result ->
            _joining.value = false
            result
                .onSuccess { _joinedClub.value = it }
                .onFailure { exception ->
                    val dataError = (exception as? DataException)?.error
                    _joinError.value = when (dataError) {
                        DataError.NOT_FOUND -> R.string.error_invalid_code
                        DataError.NO_PERMISSION -> R.string.error_club_closed
                        else -> dataError.toMessageRes()
                    }
                }
        }
    }

    fun joinedClubHandled() {
        _joinedClub.value = null
    }

    fun startObserving(clubId: String) {
        if (clubListener != null) return   // já está escutando
        clubListener = clubRepository.observeClub(clubId) { result ->
            result
                .onSuccess { club ->
                    _club.value = club
                    loadAvatars(club.memberIds)
                }
                .onFailure { _clubError.value = (it as? DataException)?.error.toMessageRes() }
        }
        ratingsListener = sessionRepository.observeRatings(clubId) { result ->
            result
                .onSuccess { ratings -> _ranking.value = RankingBuilder.build(ratings) }
                .onFailure { _clubError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

    fun stopObserving() {
        clubListener?.remove()
        clubListener = null
        ratingsListener?.remove()
        ratingsListener = null
    }

    override fun onCleared() {
        stopObserving()
    }

    private fun loadAvatars(memberIds: List<String>) {
        val visibleIds = memberIds.take(MAX_AVATARS)
        val extra = memberIds.size - visibleIds.size

        clubRepository.getProfiles(visibleIds) { result ->
            val profiles = result.getOrNull() ?: visibleIds.map { UserProfile(uid = it) }
            val items = profiles.map { AvatarItem(it.uid, initialsOf(it.displayName)) }.toMutableList()
            val label = application.getString(R.string.avatar_extra_clubVM, extra)
            if (extra > 0) items.add(AvatarItem(text = label, isOverflow = true))
            _avatars.value = items
        }
    }

    private fun initialsOf(name: String): String {
        val words = name.trim().split(" ").filter { it.isNotEmpty() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> (words.first().take(1) + words.last().take(1)).uppercase()
        }
    }

    fun leaveClub(clubId: String) {
        if (_leaving.value == true) return
        _leaving.value = true
        clubRepository.leaveClub(clubId) { result ->
            _leaving.value = false
            result
                .onSuccess { _left.value = true }
                .onFailure { _leaveError.value = (it as? DataException)?.error.toMessageRes() }
        }
    }

}