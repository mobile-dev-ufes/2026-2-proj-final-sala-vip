package com.mobile.salavip.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentReviewBinding
import com.mobile.salavip.viewModels.ReviewViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class ReviewFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentReviewBinding

    private lateinit var reviewVm: ReviewViewModel

    private val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
    private var selectedDate: LocalDate = LocalDate.now()

    //Quando entrar as navegações mudar isso aqui para pegar da mainactivity
    private val movieId: Int get() = arguments?.getInt("movieId") ?: 680

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        reviewVm = ViewModelProvider(this).get(ReviewViewModel::class.java)

        binding.editTextWatched.setText(selectedDate.format(formatter))

        binding.ratingReview.setOnRatingBarChangeListener { _, rating, _ ->
            binding.textRatingValue.text = getString(R.string.review_rating_value, rating)
        }

        binding.buttonSaveReview.setOnClickListener(this)
        binding.editTextWatched.setOnClickListener(this)

        reviewVm.loadReview(movieId)

        setObservers()
    }

    private fun setObservers() {
        reviewVm.error.observe(viewLifecycleOwner) { errorId ->
            if (errorId != null) {
                Toast.makeText(requireContext(), getString(errorId), Toast.LENGTH_SHORT).show()
            }
        }
        reviewVm.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), R.string.review_saved, Toast.LENGTH_SHORT).show()
            }
        }
        reviewVm.review.observe(viewLifecycleOwner) { review ->
            if (review != null) {
                binding.ratingReview.rating = review.rating
                binding.editTextComment.setText(review.comment)
                selectedDate = review.watchedAt
                binding.editTextWatched.setText(selectedDate.format(formatter))
            }
        }
    }

    override fun onClick(v: View) {
        if (v.id == binding.buttonSaveReview.id) {
            reviewVm.save(
                movieId,
                binding.ratingReview.rating,
                binding.editTextComment.text.toString(),
                selectedDate
            )
        } else if (v.id == binding.editTextWatched.id) {
            openDatePicker()
        }
    }

    private fun openDatePicker() {
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.review_date_picker_title)
            .setSelection(selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { millis ->
            selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            binding.editTextWatched.setText(selectedDate.format(formatter))
        }

        picker.show(childFragmentManager, "review_date_picker")
    }

}