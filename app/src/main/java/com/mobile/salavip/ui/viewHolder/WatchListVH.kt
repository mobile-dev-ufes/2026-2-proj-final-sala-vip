package com.mobile.salavip.ui.viewHolder

import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.mobile.salavip.R
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.databinding.ItemWatchListBinding

class WatchListVH(
    private val binding: ItemWatchListBinding,
    private val onItemClick: (WatchListItem) -> Unit,
    private val onItemLongClick: (WatchListItem) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(item: WatchListItem) {
        val context = binding.root.context

        binding.textMovieName.text = item.movie.title
        binding.textMovieYear.text = item.movie.releaseDate?.take(4) ?: ""
        binding.imageMoviePoster.load(item.movie.posterPath?.let { TMDB_IMAGE_URL + it })

        val statusText = when (item.status) {
            WatchStatus.WANT_TO_WATCH -> R.string.watchlist_status_want_to_watch
            WatchStatus.WATCHING -> R.string.watchlist_status_watching
            WatchStatus.WATCHED -> R.string.watchlist_status_watched
        }
        binding.textItemStatus.text = context.getString(statusText)

        binding.root.setOnClickListener { onItemClick(item) }

        binding.root.setOnLongClickListener {
            onItemLongClick(item)
            true
        }

    }

    companion object {
        const val TMDB_IMAGE_URL = "https://image.tmdb.org/t/p/w185"
    }
}