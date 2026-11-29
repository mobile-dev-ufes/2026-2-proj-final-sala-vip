package com.mobile.salavip.viewModels

import com.mobile.salavip.R
import com.mobile.salavip.data.model.DataError

fun DataError?.toMessageRes(): Int = when (this) {
    DataError.NETWORK_FAIL -> R.string.error_network
    DataError.NO_PERMISSION -> R.string.error_no_permission
    DataError.NOT_FOUND -> R.string.error_not_found
    DataError.ALREADY_MEMBER -> R.string.error_already_member
    DataError.ALREADY_EXISTS -> R.string.error_already_exists
    else -> R.string.error_unknown
}