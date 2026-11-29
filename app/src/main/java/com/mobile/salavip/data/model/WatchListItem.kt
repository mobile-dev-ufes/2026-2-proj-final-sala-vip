package com.mobile.salavip.data.model

import androidx.room.Embedded

/**
 * Item exibido na Minha lista: os dados do filme junto com o status que o usuário deu a ele.
 *
 * @property movie dados do filme, preenchidos a partir das colunas da tabela `movie`.
 * @property status situação do filme na lista do usuário.
 */
data class WatchListItem(
    @Embedded val movie: MovieEntity,
    val status: WatchStatus
)