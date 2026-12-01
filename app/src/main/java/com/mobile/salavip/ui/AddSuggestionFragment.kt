package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobile.salavip.R
import com.mobile.salavip.databinding.FragmentAddSuggestionBinding
import com.mobile.salavip.ui.adapter.SearchItemAdapter
import com.mobile.salavip.viewModels.SearchVM
import com.mobile.salavip.viewModels.SessionVM

/**
 * Tela de busca e indicação de filmes para uma sessão de votação do clube.
 *
 * Permite pesquisar filmes no catálogo via [SearchVM], carregar páginas adicionais de
 * resultados e confirmar a escolha em um diálogo antes de registrar a sugestão pelo [SessionVM].
 * Recebe pela navegação os ids do clube (`clubId`) e da sessão (`sessionId`).
 * Volta para a tela anterior assim que a sugestão é salva com sucesso.
 */
class AddSuggestionFragment : Fragment() {
    private lateinit var binding: FragmentAddSuggestionBinding
    private lateinit var searchVM: SearchVM
    private lateinit var sessionVM: SessionVM
    private lateinit var adapter: SearchItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddSuggestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        searchVM = ViewModelProvider(this).get(SearchVM::class.java)
        sessionVM = ViewModelProvider(this).get(SessionVM::class.java)

        val clubId = arguments?.getString("clubId")
        val sessionId = arguments?.getString("sessionId")
        if (clubId == null || sessionId == null) {
            findNavController().popBackStack()
            return
        }

        adapter = SearchItemAdapter { m ->
            val year = m.releaseDate?.take(4)
            val name = if (year.isNullOrEmpty()) m.title else getString(R.string.movie_info_suggestion, m.title, year)
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.suggest_confirm_title)
                .setMessage(getString(R.string.suggest_confirm_message, name))
                .setPositiveButton(R.string.suggest_confirm_yes) { _, _ ->
                    sessionVM.suggest(clubId, sessionId, m)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        binding.recyclerResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerResults.adapter = adapter

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnSearch.setOnClickListener { search() }
        binding.editTextSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { search(); true } else false
        }
        binding.btnMoreResults.setOnClickListener {
            searchVM.searchMoreMoviesWithString(binding.editTextSearch.text.toString().trim())
        }

        binding.recyclerResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerResults.adapter = adapter
        setObservers()
    }

    /**
     * Lê o texto digitado no campo de busca, remove espaços extras e aciona a pesquisa no
     * [SearchVM] apenas se houver algum termo preenchido.
     */
    private fun search() {
        val query = binding.editTextSearch.text.toString().trim()
        if (query.isNotEmpty()) searchVM.searchMoviesWithString(query)
    }

    /**
     * Observa o [SearchVM] e o [SessionVM]: atualiza a lista de filmes encontrados, alterna
     * a visibilidade da mensagem de lista vazia e do botão de carregar mais resultados, exibe
     * mensagens de erro via [Toast] e retorna à tela anterior quando a sugestão é concluída.
     */
    private fun setObservers() {
        searchVM.movies.observe(viewLifecycleOwner) { items ->
            adapter.updateSearchMovieList(items)
            binding.textEmptyResults.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }
        searchVM.results.observe(viewLifecycleOwner) { count ->
            binding.btnMoreResults.visibility = if (count == 0) View.GONE else View.VISIBLE
        }
        searchVM.msg.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
        sessionVM.suggestError.observe(viewLifecycleOwner) { resId ->
            if (resId != null) Toast.makeText(requireContext(), resId, Toast.LENGTH_SHORT).show()
        }
        sessionVM.suggested.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                sessionVM.suggestedHandled()
                findNavController().popBackStack()
            }
        }
    }
}