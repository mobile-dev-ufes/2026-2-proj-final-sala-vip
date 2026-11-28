package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentSessionBinding
import com.mobile.salavip.viewModels.SessionVM
import java.text.SimpleDateFormat
import java.util.Locale

class SessionFragment : Fragment() {
    private lateinit var binding: FragmentSessionBinding
    private lateinit var sessionVM: SessionVM
    private var clubId = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentSessionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionVM = ViewModelProvider(this).get(SessionVM::class.java)
        clubId = arguments?.getString("clubId") ?: run {
            findNavController().popBackStack()
            return
        }

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnSuggestMovie.setOnClickListener {
            val sessionId = sessionVM.session.value?.id ?: return@setOnClickListener
            findNavController().navigate(
                R.id.addSuggestionFragment,
                Bundle().apply {
                    putString("clubId", clubId)
                    putString("sessionId", sessionId)
                }
            )
        }

        setObservers()
        sessionVM.observeSession(clubId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sessionVM.stopObserving()
    }

    private fun setObservers() {
        sessionVM.session.observe(viewLifecycleOwner) { session ->
            if (session == null) {
                binding.textSessionStatus.setText(R.string.session_voting_closed)
                binding.btnSuggestMovie.isEnabled = false
                binding.btnCloseVoting.visibility = View.GONE
                return@observe
            }
            val format = SimpleDateFormat("EEEE, dd/MM 'às' HH:mm", Locale.forLanguageTag("pt-BR"))
            binding.textSessionDate.text = session.date?.toDate()
                ?.let { format.format(it).replaceFirstChar { c -> c.uppercase() } } ?: ""
            binding.textSessionStatus.setText(R.string.session_voting_open)
            binding.btnSuggestMovie.isEnabled = true
            sessionVM.observeSuggestions(clubId, session.id)
        }
        sessionVM.suggestions.observe(viewLifecycleOwner) { list ->
            binding.textEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            // TODO: entregar a lista ao adapter das sugestões (próxima etapa)
        }
        sessionVM.loadError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.canClose.observe(viewLifecycleOwner) { canClose ->
            binding.btnCloseVoting.visibility = if (canClose) View.VISIBLE else View.GONE
        }
    }

}