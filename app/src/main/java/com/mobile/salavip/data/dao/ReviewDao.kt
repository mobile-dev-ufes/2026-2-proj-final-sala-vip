package com.mobile.salavip.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.ReviewEntity

/**
 * Acesso à tabela `review`, que guarda as avaliações pessoais de filmes.
 *
 * Cada avaliação pertence a um usuário, identificado pelo `uid` do Firebase.
 */
@Dao
interface ReviewDao {

    /**
     * Salva uma avaliação. Se o usuário já tiver avaliado o mesmo filme, a avaliação
     * anterior é substituída.
     *
     * @param review avaliação a salvar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(review: ReviewEntity)

    /**
     * Remove uma avaliação.
     *
     * @param review avaliação a remover, identificada por `userId` e `movieId`.
     * @see deleteByMovieId
     */
    @Delete
    fun delete(review: ReviewEntity)

    /**
     * Busca a avaliação que o usuário deu a um filme e acompanha as mudanças nela.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param movieId id do filme no TMDB.
     * @return [LiveData] com a avaliação, ou `null` se o filme ainda não foi avaliado.
     */
    @Query("SELECT * FROM review WHERE userId = :userId AND movieId = :movieId")
    fun getReviewByMovieId(userId: String, movieId: Long): LiveData<ReviewEntity?>

    /**
     * Conta quantos filmes o usuário avaliou.
     *
     * @param userId `uid` do usuário no Firebase.
     * @return [LiveData] com o total de avaliações.
     */
    @Query("SELECT COUNT(*) FROM review WHERE userId = :userId")
    fun countReviews(userId: String): LiveData<Int>

    /**
     * Calcula a média das notas do usuário.
     *
     * @param userId `uid` do usuário no Firebase.
     * @return [LiveData] com a média, ou `null` se o usuário não tiver avaliações.
     */
    @Query("SELECT AVG(rating) FROM review WHERE userId = :userId")
    fun averageRating(userId: String): LiveData<Double?>

    /**
     * Conta quantas avaliações o usuário deu para cada nota, em ordem crescente de nota.
     *
     * @param userId `uid` do usuário no Firebase.
     * @return [LiveData] com uma [RatingCount] por nota usada.
     */
    @Query("SELECT rating, COUNT(movieId) AS total FROM review WHERE userId = :userId GROUP BY rating ORDER BY rating ASC")
    fun ratingDistribution(userId: String): LiveData<List<RatingCount>>

    /**
     * Lista os filmes que o usuário avaliou, com os dados da tabela `movie`.
     *
     * @param userId `uid` do usuário no Firebase.
     * @return [LiveData] com os filmes avaliados; lista vazia se não houver nenhum.
     */
    @Query("SELECT m.* FROM review r INNER JOIN movie m ON m.id = r.movieId WHERE r.userId = :userId")
    fun getReviewedMovies(userId: String): LiveData<List<MovieEntity>>

    /**
     * Remove a avaliação que o usuário deu a um filme.
     *
     * @param userId `uid` do usuário no Firebase.
     * @param movieId id do filme no TMDB.
     */
    @Query("DELETE FROM review WHERE userId = :userId AND movieId = :movieId")
    fun deleteByMovieId(userId: String, movieId: Long)
}