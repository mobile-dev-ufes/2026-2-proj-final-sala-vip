package com.mobile.salavip.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentCreateSessionBinding
import com.mobile.salavip.viewModels.SessionVM
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class CreateSessionFragment : Fragment(), View.OnClickListener {
    private lateinit var binding: FragmentCreateSessionBinding
    private lateinit var sessionVM: SessionVM
    private var clubId = ""
    private var date: LocalDate? = null
    private var time: LocalTime? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentCreateSessionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionVM = ViewModelProvider(this).get(SessionVM::class.java)
        clubId = arguments?.getString("clubId") ?: run {
            findNavController().popBackStack()
            return
        }

        binding.btnBack.setOnClickListener(this)
        binding.editTextDate.setOnClickListener(this)
        binding.editTextTime.setOnClickListener(this)
        binding.btnCreateSession.setOnClickListener(this)
        setObservers()
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.btn_back -> findNavController().popBackStack()
            R.id.edit_text_date -> showDatePicker()
            R.id.edit_text_time -> showTimePicker()
            R.id.btn_create_session -> sessionVM.createSession(clubId, date, time)
        }
    }

    private fun showDatePicker() {
        val today = LocalDate.now()
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val chosen = LocalDate.of(year, month + 1, day)   // o mês do Android começa em 0
            date = chosen
            binding.editTextDate.setText(chosen.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
        }, today.year, today.monthValue - 1, today.dayOfMonth).apply {
            datePicker.minDate = System.currentTimeMillis() - 1000
        }.show()
    }

    private fun showTimePicker() {
        TimePickerDialog(requireContext(), { _, hour, minute ->
            time = LocalTime.of(hour, minute)
            binding.editTextTime.setText(String.format("%02d:%02d", hour, minute))
        }, 20, 0, true).show()
    }

    private fun setObservers() {
        sessionVM.dateError.observe(viewLifecycleOwner) { resId ->
            showError(binding.textDateError, resId)
        }
        sessionVM.timeError.observe(viewLifecycleOwner) { resId ->
            showError(binding.textTimeError, resId)
        }
        sessionVM.creating.observe(viewLifecycleOwner) { binding.btnCreateSession.isEnabled = !it }
        sessionVM.createError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.created.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                sessionVM.createdHandled()
                findNavController().popBackStack()   // volta ao clube, onde o card mostra a sessão
            }
        }
    }

    private fun showError(view: TextView, resId: Int?) {
        if (resId == null) {
            view.visibility = View.GONE
        } else {
            view.setText(resId)
            view.visibility = View.VISIBLE
        }
    }
}