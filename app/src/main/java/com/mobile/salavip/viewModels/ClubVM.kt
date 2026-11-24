package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.data.repository.ClubRepository
import com.mobile.salavip.R
import com.mobile.salavip.data.model.DataError
import com.mobile.salavip.data.model.DataException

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
                .onSuccess { _clubs.value = it }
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
                    _joinError.value =
                        if (dataError == DataError.NOT_FOUND) R.string.error_invalid_code
                        else dataError.toMessageRes()
                }
        }
    }

    fun joinedClubHandled() {
        _joinedClub.value = null
    }

}