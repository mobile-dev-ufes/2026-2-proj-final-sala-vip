package com.mobile.salavip.data.model

/**
 * Tipos de erro das operações de clube e de perfil.
 */
enum class DataError {
    NETWORK_FAIL,
    NOT_FOUND,
    ALREADY_MEMBER,
    NO_PERMISSION,
    ALREADY_EXISTS,
    UNKNOWN
}

/**
 * Exceção devolvida dentro de `Result.failure` pelos repositories do Firestore.
 *
 * @property error tipo do erro, usado para escolher a mensagem na interface.
 */
class DataException(val error: DataError) : Exception(error.name)