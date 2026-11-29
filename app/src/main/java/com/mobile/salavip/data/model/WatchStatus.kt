package com.mobile.salavip.data.model

/**
 * Situação de um filme na Minha lista do usuário. Cada valor corresponde a uma aba da tela.
 */
enum class WatchStatus {

    /** O usuário quer assistir ao filme."Quero ver". */
    WANT_TO_WATCH,

    /** O usuário está assistindo ao filme."Vendo". */
    WATCHING,

    /** O usuário já assistiu ao filme."Visto". */
    WATCHED
}