package com.mobile.salavip.ui.viewHolder

import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.mobile.salavip.R
import com.mobile.salavip.data.model.RankingItem
import com.mobile.salavip.databinding.ItemRankingBinding
import java.util.Locale

/**
 * ViewHolder responsável por exibir um item na lista de ranking de filmes.
 *
 * @property binding Binding do layout do item de ranking.
 */
class RankingVH(
    private val binding: ItemRankingBinding
) : RecyclerView.ViewHolder(binding.root) {

    /**
     * Preenche as views do item com a colocação, título, média de avaliação e pôster do filme.
     *
     * @param item Dados do filme avaliado no ranking.
     * @param position Índice do item na lista (baseado em zero).
     */
    fun bind(item: RankingItem, position: Int) {
        val context = binding.root.context

        binding.textRank.text = context.getString(R.string.ranking_position, position + 1)
        binding.textMovieTitle.text = item.title
        binding.textRating.text = String.format(Locale.getDefault(), "%.1f", item.average)
        binding.imagePoster.load(item.posterPath?.let { WatchListVH.TMDB_IMAGE_URL + it })

        binding.textTmdb.isVisible = false
    }
}