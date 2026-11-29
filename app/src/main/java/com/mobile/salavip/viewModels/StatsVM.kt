package com.mobile.salavip.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.mobile.salavip.data.model.RatingCount
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.data.repository.DiaryRepository
import com.mobile.salavip.util.GenreNames

/**
 * ViewModel da tela Estatísticas.
 *
 * Calcula as estatisticas do usuário a partir do banco local. Todos os valores são
 * [LiveData] e se atualizam sozinhos quando o usuário avalia ou remove um filme.
 *
 * @param application usada para abrir o banco e ler os nomes dos gêneros.
 */
class StatsVM(application: Application) : AndroidViewModel(application) {

    private val diaryRepository = DiaryRepository(application)

    /** Quantos filmes o usuário tem na aba "Visto", avaliados ou não. */
    val watchedCount: LiveData<Int> = diaryRepository.countByStatus(WatchStatus.WATCHED)

    /** Quantos filmes o usuário avaliou. Decide se o gráfico de notas aparece. */
    val reviewCount: LiveData<Int> = diaryRepository.countReviews()

    /** Média das notas do usuário, ou `null` se ele não tiver avaliações. */
    val averageRating: LiveData<Double?> = diaryRepository.getAverageRating()

    /** Quantos filmes o usuário tem na aba "Quero ver". */
    val wantToWatchCount: LiveData<Int> = diaryRepository.countByStatus(WatchStatus.WANT_TO_WATCH)

    /**
     * Quantas avaliações o usuário deu para cada nota, de 0,5 a 5.
     *
     * Sempre tem as 10 notas possíveis, em ordem crescente. As notas que o usuário nunca
     * deu aparecem com total zero, para o gráfico mostrar todas as barras.
     */
    val ratingDistribution: LiveData<List<RatingCount>> =
        diaryRepository.getRatingDistribution().map { counts ->
            (1..10).map { step ->
                val rating = step * 0.5f
                val total = counts.find { it.rating == rating }?.total ?: 0
                RatingCount(rating, total)
            }
        }

    /**
     * Os 5 gêneros mais frequentes entre os filmes da aba "Visto", do mais para o menos
     * frequente.
     *
     * Cada item tem o nome do gênero no idioma do aparelho e quantos filmes vistos têm esse
     * gênero. Um filme com vários gêneros conta uma vez em cada um deles.
     */
    val topGenres: LiveData<List<Pair<String, Int>>> =
        diaryRepository.getWatchListByStringAndStatus(WatchStatus.WATCHED, "").map { items ->
            items.flatMap { it.movie.genres }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(5)
                .map { GenreNames.getName(getApplication(), it.key) to it.value }
        }
}