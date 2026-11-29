package com.mobile.salavip.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.LiveData
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.ReviewEntity
import com.mobile.salavip.data.model.WatchListEntity
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.room.AppDatabase
import java.time.LocalDate

/**
 * Repositório do diário pessoal do usuário: Minha lista, avaliações e filmes salvos.
 *
 * @param context contexto usado para abrir o banco.
 */
class DiaryRepository(context: Context) {

    private val database = AppDatabase.getDatabase(context)

    private val reviewDao = database.reviewDAO()

    private val watchListDao = database.watchListDAO()

    private val movieDao = database.movieDAO()

    /**
     * `uid` do usuário logado no Firebase, lido a cada uso para acompanhar trocas de conta.
     * Fica vazio se ninguém estiver logado.
     */
    private val userId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    /**
     * Salva o filme e o coloca na lista do usuário com o status informado.
     *
     * Se o filme já estiver na lista, o status é trocado e o filme volta ao topo da lista.
     *
     * @param movie filme a adicionar.
     * @param status status do filme na lista.
     * @param onSuccess chamada quando o filme foi salvo.
     * @param onFailure chamada se o banco falhar.
     */
    fun addToWatchList(movie: MovieEntity, status: WatchStatus, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            val watchList = WatchListEntity(userId, movie.id, status, addedAt = System.currentTimeMillis())
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    /**
     * Tira o filme da lista do usuário e apaga a avaliação dele, se houver.
     *
     * A avaliação é apagada junto para as Estatísticas não contarem um filme que saiu da lista.
     *
     * @param movieId id do filme no TMDB.
     * @param onSuccess chamada quando o filme foi removido.
     * @param onFailure chamada se o banco falhar.
     */
    fun removeFromWatchList(movieId: Long, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            watchListDao.deleteByMovieId(userId, movieId)
            reviewDao.deleteByMovieId(userId, movieId)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    /**
     * Busca a entrada do filme na lista do usuário.
     *
     * @param movieId id do filme no TMDB.
     * @return [LiveData] com a entrada, ou `null` se o filme não estiver na lista.
     */
    fun getWatchListEntry(movieId: Long): LiveData<WatchListEntity?> {
        return watchListDao.getEntryByMovieId(userId, movieId)
    }

    /**
     * Salva a avaliação do usuário e marca o filme como visto na lista.
     *
     * Se o filme já tiver avaliação, ela é substituída.
     *
     * @param movieId id do filme no TMDB. O filme precisa estar salvo na tabela `movie`
     * para aparecer na lista e nas Estatísticas.
     * @param rating nota de 0,5 a 5.
     * @param comment comentário do usuário, ou `null`.
     * @param watchedAt data gravada na avaliação; por padrão, o dia de hoje.
     * @param onSuccess chamada quando a avaliação foi salva.
     * @param onFailure chamada se o banco falhar.
     * @see saveMovie
     */
    fun saveReview(
        movieId: Long,
        rating: Float,
        comment: String?,
        watchedAt: LocalDate = LocalDate.now(),
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        try {
            val review = ReviewEntity(userId, movieId, rating, comment, watchedAt)
            val watchList = WatchListEntity(userId, movieId, WatchStatus.WATCHED, addedAt = System.currentTimeMillis())
            reviewDao.insert(review)
            watchListDao.insert(watchList)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }

    /**
     * Busca a avaliação do usuário para o filme.
     *
     * @param movieId id do filme no TMDB.
     * @return [LiveData] com a avaliação, ou `null` se o filme ainda não foi avaliado.
     */
    fun getReview(movieId: Long): LiveData<ReviewEntity?>{
        return reviewDao.getReviewByMovieId(userId, movieId)
    }

    /**
     * Conta quantos filmes o usuário avaliou.
     *
     * @return [LiveData] com o total de avaliações.
     */
    fun countReviews(): LiveData<Int>{
        return reviewDao.countReviews(userId)
    }

    /**
     * Calcula a média das notas do usuário.
     *
     * @return [LiveData] com a média, ou `null` se o usuário não tiver avaliações.
     */
    fun getAverageRating(): LiveData<Double?>{
        return reviewDao.averageRating(userId)
    }

    /**
     * Conta quantos filmes o usuário tem com um status.
     *
     * @param status status a contar.
     * @return [LiveData] com o total de filmes nesse status.
     */
    fun countByStatus(status: WatchStatus): LiveData<Int>{
        return watchListDao.countByStatus(userId, status)
    }

    /**
     * Busca um filme salvo e acompanha as mudanças nele.
     *
     * @param movieId id do filme no TMDB.
     * @return [LiveData] com o filme, ou `null` se ele não estiver salvo.
     */
    fun getMovie(movieId: Long): LiveData<MovieEntity?> {
        return movieDao.getMovieById(movieId)
    }

    /**
     * Conta quantas avaliações o usuário deu para cada nota, em ordem crescente de nota.
     *
     * Notas que o usuário nunca deu não aparecem na lista.
     *
     * @return [LiveData] com uma [RatingCount] por nota usada.
     */
    fun getRatingDistribution(): LiveData<List<RatingCount>>{
        return reviewDao.ratingDistribution(userId)
    }

    /**
     * Lista os filmes que o usuário avaliou.
     *
     * @return [LiveData] com os filmes avaliados; lista vazia se não houver nenhum.
     */
    fun getReviewedMovies():LiveData<List<MovieEntity>>{
        return reviewDao.getReviewedMovies(userId)
    }

    /**
     * Salva os dados de um filme sem colocá-lo na lista.
     *
     * Usada antes de abrir a tela Avaliar, para a avaliação ter um filme a que se ligar.
     *
     * @param movie filme a salvar. Se já existir, os dados são substituídos.
     * @param onSuccess chamada quando o filme foi salvo.
     * @param onFailure chamada se o banco falhar.
     */
    fun saveMovie(movie: MovieEntity, onSuccess: () -> Unit, onFailure: () -> Unit) {
        try {
            movieDao.insert(movie)
            onSuccess()
        } catch (e: Exception) {
            onFailure()
        }
    }
    /**
     * Lista os filmes do usuário com um status cujo título contém o texto informado,
     * do mais recente para o mais antigo.
     *
     * Com o texto vazio, retorna todos os filmes do status.
     *
     * @param status status da aba aberta.
     * @param string parte do título a procurar.
     * @return [LiveData] com os filmes encontrados.
     */
    fun getWatchListByStringAndStatus(status: WatchStatus, string: String): LiveData<List<WatchListItem>> {
        return watchListDao.getWatchListByStringAndStatus(userId, status, string)
    }


}