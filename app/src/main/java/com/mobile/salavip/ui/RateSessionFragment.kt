package com.mobile.salavip.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import coil3.load
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentRateSessionBinding
import com.mobile.salavip.ui.viewHolder.WatchListVH
import com.mobile.salavip.viewModels.RateSessionVM


class RateSessionFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentRateSessionBinding
    private lateinit var rateSessionVM: RateSessionVM

    private val clubId: String get() = arguments?.getString("clubId") ?: ""
    private val sessionId: String get() = arguments?.getString("sessionId") ?: ""
    private val movieId: Long get() = arguments?.getLong("movieId") ?: 0L
    private val movieTitle: String get() = arguments?.getString("title") ?: ""
    private val posterPath: String? get() = arguments?.getString("posterPath")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentRateSessionBinding.inflate(inflater, container, false)
        rateSessionVM = ViewModelProvider(this).get(RateSessionVM::class.java)

        binding.textMovieName.text = movieTitle
        binding.imageMoviePoster.load(posterPath?.let { WatchListVH.TMDB_IMAGE_URL + it })

        binding.ratingReview.setOnRatingBarChangeListener { _, rating, _ ->
            binding.textRatingValue.text = getString(R.string.review_rating_value, rating)
        }

        binding.buttonSaveReview.setOnClickListener(this)
        setObservers()

        return binding.root
    }

    override fun onClick(v: View) {
        if (v.id == R.id.button_save_review) {
            val comment = binding.editTextComment.text.toString().ifBlank { null }
            rateSessionVM.save(
                clubId, sessionId, movieId, movieTitle, posterPath,
                binding.ratingReview.rating, comment
            )
        }
    }

    private fun setObservers() {
        rateSessionVM.error.observe(viewLifecycleOwner) { errorId ->
            if (errorId != null) {
                Toast.makeText(requireContext(), getString(errorId), Toast.LENGTH_SHORT).show()
            }
        }

        rateSessionVM.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), R.string.rate_session_saved, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }
}