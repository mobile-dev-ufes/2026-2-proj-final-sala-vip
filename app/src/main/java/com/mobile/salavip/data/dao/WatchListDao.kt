package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus

/**
 * Acesso à tabela `watch_list`, que guarda os filmes da Minha lista e o status de cada um.
 *
 * Cada entrada pertence a um usuário, identificado pelo `uid` do Firebase.
 */
@Dao
interface WatchListDao {

    /**
     * Adiciona um filme à lista. Se o usuário já tiver o filme na lista, a entrada é
     * substituída, o que serve para trocar o status.
     *
     * @param watchList entrada a salvar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(watchList: WatchListEntity)

    /**
     * Remove uma entrada da lista.
     *
     * @param watchList entrada a remover, identificada por `userId` e `movieId`.
     * @see deleteByMovieId
     */
    @Delete
    fun delete(watchList: WatchListEntity)

    /**
     * Remove um filme da lista do usuário.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param movieId id do filme no TMDB.
     */
    @Query("DELETE FROM watch_list WHERE userId = :userId AND movieId = :movieId")
    fun deleteByMovieId(userId: String, movieId: Long)

    /**
     * Conta quantos filmes o usuário tem com um status.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param status status a contar.
     * @return [LiveData] com o total de filmes nesse status.
     */
    @Query("SELECT COUNT(*) FROM watch_list WHERE userId = :userId AND status = :status")
    fun countByStatus(userId: String, status: WatchStatus): LiveData<Int>

    /**
     * Busca a entrada de um filme na lista do usuário.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param movieId id do filme no TMDB.
     * @return [LiveData] com a entrada, ou `null` se o filme não estiver na lista.
     */
    @Query("SELECT * FROM watch_list WHERE userId = :userId AND movieId = :movieId")
    fun getEntryByMovieId(userId: String, movieId: Long): LiveData<WatchListEntity?>

    /**
     * Lista os filmes do usuário com um status cujo título contém o texto informado,
     * do adicionado mais recentemente para o mais antigo.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param status status da aba aberta.
     * @param string parte do título a procurar.
     * @return [LiveData] com os filmes encontrados, já com os dados da tabela `movie`.
     */
    @Query(
        "SELECT m.*, w.status FROM watch_list w " +
                "INNER JOIN movie m ON m.id = w.movieId " +
                "WHERE w.userId = :userId AND w.status = :status " +
                "AND m.title LIKE '%' || :string || '%' " +
                "ORDER BY w.addedAt DESC"
    )
    fun getWatchListByStringAndStatus(userId: String, status: WatchStatus, string: String): LiveData<List<WatchListItem>>
}