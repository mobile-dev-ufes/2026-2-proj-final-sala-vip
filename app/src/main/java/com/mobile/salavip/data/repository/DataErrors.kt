package com.mobile.salavip.data.repository

import com.google.firebase.firestore.FirebaseFirestoreException
import com.mobile.salavip.data.model.DataError

fun Exception.toDataError(): DataError {
    val code = (this as? FirebaseFirestoreException)?.code
    return when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> DataError.NO_PERMISSION
        FirebaseFirestoreException.Code.NOT_FOUND -> DataError.NOT_FOUND
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> DataError.NETWORK_FAIL
        else -> DataError.UNKNOWN
    }
}