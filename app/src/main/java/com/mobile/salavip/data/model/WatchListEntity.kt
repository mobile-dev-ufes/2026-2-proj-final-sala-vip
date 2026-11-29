package com.mobile.salavip.data.model

import androidx.room.Entity

/**
 * Filme na Minha lista de um usuário, guardado na tabela `watch_list`.
 *
 * A chave é a combinação de [userId] e [movieId]: cada filme aparece no máximo uma vez
 * na lista de cada usuário, e salvar de novo substitui a entrada, o que troca o [status].
 *
 * @property userId `uid` do usuário no Firebase, dono da lista.
 * @property movieId id do filme no TMDB. Os dados do filme ficam na tabela `movie`.
 * @property status situação do filme para o usuário: quero ver, vendo ou visto.
 * @property addedAt momento em que o filme entrou na lista.
 */
@Entity(tableName = "watch_list", primaryKeys = ["userId", "movieId"])
data class WatchListEntity (
    val userId: String,
    val movieId: Long,
    val status: WatchStatus,
    val addedAt: Long
)