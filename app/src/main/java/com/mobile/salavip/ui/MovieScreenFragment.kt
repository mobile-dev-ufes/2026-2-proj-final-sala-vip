package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.mobile.salavip.R
import com.mobile.salavip.data.model.MovieEntity
import com.mobile.salavip.data.model.WatchStatus
import com.mobile.salavip.databinding.FragmentMovieScreenBinding
import com.mobile.salavip.ui.viewHolder.SearchItemVH
import com.mobile.salavip.util.GenreNames
import com.mobile.salavip.viewModels.MovieScreenVM
import com.mobile.salavip.viewModels.ReviewVM


class MovieScreenFragment : Fragment() {
    private lateinit var binding: FragmentMovieScreenBinding
    private val args: MovieScreenFragmentArgs by navArgs()

    private lateinit var movieScreenVm: MovieScreenVM

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMovieScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        movieScreenVm = ViewModelProvider(this).get(MovieScreenVM::class.java)
        binding.textMovieTitle.text = args.title
        binding.textMovieYear.text = args.releaseDate.take(4)
        binding.textMovieGenres.text = args.genres
        binding.textMovieDescription.text = args.description
        binding.textPublicRating.text = String.format("%.1f", args.voting)

        Glide.with(this)
            .load(args.poster?.let { SearchItemVH.TMDB_IMAGE_URL + it })
            .placeholder(R.drawable.star_svg)
            .error(R.drawable.ic_launcher_background)
            .into(binding.imageMoviePoster)

        binding.arrowBack.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.avaliateButton.setOnClickListener {
            val movie = MovieEntity(args.id, args.title, args.voting, args.description, args.releaseDate, args.genresIds.toList(), args.poster,
                args.genres)
            movieScreenVm.saveMovie(movie)

            val action = MovieScreenFragmentDirections.actionMovieScreenFragmentToReviewFragment(args.poster?:"", args.releaseDate, args.title, args.genres, args.id)
            findNavController().navigate(action)
        }
        binding.addToListButton.setOnClickListener {
            val selectedStatus = binding.watchStatus.selectedItem.toString()
            val constant = when(selectedStatus){
                R.string.watchlist_status_want_to_watch.toString() -> WatchStatus.WANT_TO_WATCH
                R.string.watchlist_status_want_to_watch.toString() -> WatchStatus.WATCHING
                R.string.watchlist_status_watched.toString() -> WatchStatus.WATCHED
                else -> WatchStatus.WANT_TO_WATCH
            }
            val movie  = MovieEntity(args.id, args.title, args.voting, args.description, args.releaseDate, args.genresIds.toList(), args.poster, args.genres)
            movieScreenVm.addToWatchList(movie = movie, constant)
        }
        setObservers()

        }
        fun setObservers(){
            movieScreenVm.message.observe(viewLifecycleOwner) { messageId ->
                if (messageId != null) {
                    Toast.makeText(requireContext(), getString(messageId), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
