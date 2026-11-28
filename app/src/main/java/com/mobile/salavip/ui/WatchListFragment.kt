package com.mobile.salavip.ui

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobile.salavip.R
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.databinding.FragmentWatchListBinding
import com.mobile.salavip.ui.adapter.WatchListAdapter
import com.mobile.salavip.util.GenreNames
import com.mobile.salavip.viewModels.WatchListVM


class WatchListFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentWatchListBinding
    private lateinit var watchListVM: WatchListVM

    private val adapter = WatchListAdapter(
        onItemClick = { item ->
            openMoviePage(item)
        },
        onItemLongClick = { item ->
            confirmRemove(item)
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentWatchListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        watchListVM = ViewModelProvider(this).get(WatchListVM::class.java)

        binding.buttonWantWatch.setOnClickListener(this)
        binding.buttonWatching.setOnClickListener(this)
        binding.buttonWatched.setOnClickListener(this)
        binding.buttonAddMovie.setOnClickListener(this)

        binding.editWatchlistSearch.doAfterTextChanged { text ->
            watchListVM.search(text.toString())
        }

        binding.recyclerWatchlist.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerWatchlist.adapter = adapter

        setObservers()
    }

    override fun onClick(v: View) {
        if (v.id == binding.buttonWantWatch.id) {
            watchListVM.selectStatus(WatchStatus.WANT_TO_WATCH)
        } else if (v.id == binding.buttonWatching.id) {
            watchListVM.selectStatus(WatchStatus.WATCHING)
        } else if (v.id == binding.buttonWatched.id) {
            watchListVM.selectStatus(WatchStatus.WATCHED)
        } else if (v.id == binding.buttonAddMovie.id) {
            findNavController().navigateUp()
        }
    }

    private fun setObservers() {
        watchListVM.selectedStatus.observe(viewLifecycleOwner) { status ->
            updateTabs(status)
        }

        watchListVM.wantToWatchCount.observe(viewLifecycleOwner) { count ->
            binding.buttonWantWatch.text = getString(R.string.watchlist_tab_want_to_watch, count)
        }
        watchListVM.watchingCount.observe(viewLifecycleOwner) { count ->
            binding.buttonWatching.text = getString(R.string.watchlist_tab_watching, count)
        }
        watchListVM.watchedCount.observe(viewLifecycleOwner) { count ->
            binding.buttonWatched.text = getString(R.string.watchlist_tab_watched, count)
        }

        watchListVM.message.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                watchListVM.clearMessage()
            }
        }
        watchListVM.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
                watchListVM.clearError()
            }
        }

        watchListVM.items.observe(viewLifecycleOwner) { items ->
            adapter.updateList(items)
            binding.textWatchlistEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun updateTabs(selected: WatchStatus) {
        paintTab(binding.buttonWantWatch, selected == WatchStatus.WANT_TO_WATCH)
        paintTab(binding.buttonWatching, selected == WatchStatus.WATCHING)
        paintTab(binding.buttonWatched, selected == WatchStatus.WATCHED)
    }

    private fun paintTab(button: Button, isSelected: Boolean) {
        val color = if (isSelected) R.color.accent else R.color.surface
        button.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), color))
    }

    private fun confirmRemove(item: WatchListItem) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.watchlist_remove_title)
            .setMessage(getString(R.string.watchlist_remove_message, item.movie.title))
            .setPositiveButton(R.string.watchlist_remove_confirm) { _, _ ->
                watchListVM.removeFromWatchList(item.movie.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openMoviePage(item: WatchListItem){
        val movie = item.movie

        var genres = ""
        for (genreId in movie.genres) {
            if (genres.isNotEmpty()) genres += ", "
            genres += GenreNames.getName(requireContext(), genreId)
        }

        val action = WatchListFragmentDirections.actionWatchListFragment3ToMovieScreenFragment(
            genresIds = movie.genres.toIntArray(),
            id = movie.id,
            title = movie.title,
            releaseDate = movie.releaseDate ?: "",
            description = movie.description,
            genres = genres,
            poster = movie.posterPath,
            voting = movie.voting
        )
        findNavController().navigate(action)
    }
}