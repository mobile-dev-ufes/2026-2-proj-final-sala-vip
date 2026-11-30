package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentSessionBinding
import com.mobile.salavip.ui.adapter.SuggestionAdapter
import com.mobile.salavip.util.DateFormater
import com.mobile.salavip.viewModels.SessionVM

/**
 * Tela de votação da sessão ativa de um clube.
 *
 * Exibe os filmes sugeridos e seus votos ([SuggestionAdapter]), permitindo votar,
 * sugerir novos filmes ([AddSuggestionFragment]) ou encerrar a votação. Recebe o
 * `clubId` pela navegação e encerra os listeners do [SessionVM] em [onDestroyView].
 */
class SessionFragment : Fragment() {
    private lateinit var binding: FragmentSessionBinding
    private lateinit var sessionVM: SessionVM
    private lateinit var adapter: SuggestionAdapter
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
        adapter = SuggestionAdapter { suggestion ->
            sessionVM.session.value?.let { sessionVM.vote(clubId, it.id, suggestion.id) }
        }
        binding.recyclerSuggestions.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerSuggestions.adapter = adapter
        binding.btnCloseVoting.setOnClickListener { confirmCloseVoting() }

        setObservers()
        sessionVM.observeSession(clubId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sessionVM.stopObserving()
    }

    /**
     * Observa o [SessionVM]: atualiza a interface conforme a sessão está aberta ou
     * encerrada, inicia a escuta de sugestões e votos, preenche a lista de filmes,
     * controla a visibilidade do botão de encerrar votação e exibe erros via [Toast].
     */
    private fun setObservers() {
        sessionVM.session.observe(viewLifecycleOwner) { session ->
            if (session == null) {
                binding.textSessionStatus.setText(R.string.session_voting_closed)
                binding.btnSuggestMovie.isEnabled = false
                binding.btnCloseVoting.visibility = View.GONE
                return@observe
            }
            binding.textSessionDate.text = session.date?.toDate()
                ?.let { DateFormater.dateTime(requireContext(), it.time).replaceFirstChar { c -> c.uppercase() } }
                ?: ""
            binding.textSessionStatus.setText(R.string.session_voting_open)
            binding.btnSuggestMovie.isEnabled = true
            sessionVM.observeSuggestions(clubId, session.id)
            sessionVM.observeVotes(clubId, session.id)
        }
        sessionVM.suggestionItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.textEmpty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
        sessionVM.voteError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.closeError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.loadError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.canClose.observe(viewLifecycleOwner) { canClose ->
            binding.btnCloseVoting.visibility = if (canClose) View.VISIBLE else View.GONE
        }
    }

    /**
     * Exibe um diálogo de confirmação antes de encerrar a votação e definir o filme vencedor
     * da sessão através do [SessionVM].
     */
    private fun confirmCloseVoting() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.close_voting_title)
            .setMessage(R.string.close_voting_message)
            .setPositiveButton(R.string.close_voting_yes) { _, _ -> sessionVM.closeVoting(clubId) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

}