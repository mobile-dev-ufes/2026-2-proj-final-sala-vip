package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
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
import kotlin.getValue


class MovieScreenFragment : Fragment() {
    private lateinit var binding: FragmentMovieScreenBinding
    private val args: MovieScreenFragmentArgs by navArgs()

    private val movieScreenVm: MovieScreenVM by viewModels()

    private val statusByPosition = listOf(
        WatchStatus.WANT_TO_WATCH,
        WatchStatus.WATCHING,
        WatchStatus.WATCHED
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMovieScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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
            val constant = statusByPosition[binding.watchStatus.selectedItemPosition]
            val movie  = MovieEntity(args.id, args.title, args.voting, args.description, args.releaseDate, args.genresIds.toList(), args.poster, args.genres)
            movieScreenVm.addToWatchList(movie = movie, constant)
        }

        movieScreenVm.loadReview(args.id)
        movieScreenVm.loadStatus(args.id)
        setObservers()

        }
        fun setObservers(){
            movieScreenVm.message.observe(viewLifecycleOwner) { messageId ->
                if (messageId != null) {
                    Toast.makeText(requireContext(), getString(messageId), Toast.LENGTH_SHORT).show()
                }
            }

            movieScreenVm.review.observe((viewLifecycleOwner)){ review ->
                if(review != null){
                    binding.textUnrated.visibility = View.GONE
                    binding.viewYourRating.visibility = View.VISIBLE
                    binding.textPersonalRating.visibility = View.VISIBLE
                    binding.imgStarUser.visibility = View.VISIBLE
                    binding.textPersonalRating.text = review.rating.toString()
                }else{
                    binding.textUnrated.visibility = View.VISIBLE
                    binding.textPersonalRating.visibility = View.GONE
                    binding.imgStarUser.visibility = View.GONE
                }

            }
            movieScreenVm.watchListEntry.observe((viewLifecycleOwner)){ watchListEntry ->
                if(watchListEntry != null){
                    binding.watchStatus.setSelection(statusByPosition.indexOf(watchListEntry.status))
                }else{
                    binding.watchStatus.setSelection(statusByPosition.indexOf( WatchStatus.WANT_TO_WATCH))
                }

            }
        }
    }
