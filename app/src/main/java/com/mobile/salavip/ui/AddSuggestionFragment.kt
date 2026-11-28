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
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.databinding.FragmentAddSuggestionBinding
import com.mobile.salavip.ui.adapter.SearchItemAdapter
import com.mobile.salavip.ui.listener.SearchItemListener
import com.mobile.salavip.viewModels.SearchVM
import com.mobile.salavip.viewModels.SessionVM

class AddSuggestionFragment : Fragment() {
    private lateinit var binding: FragmentAddSuggestionBinding
    private lateinit var searchVM: SearchVM
    private lateinit var sessionVM: SessionVM
    private val adapter = SearchItemAdapter()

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
        adapter.setListener(object : SearchItemListener {
            override fun onClick(m: MovieDto) {
                val year = m.releaseDate?.take(4)
                val name = if (year.isNullOrEmpty()) m.title else "${m.title} ($year)"
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.suggest_confirm_title)
                    .setMessage(getString(R.string.suggest_confirm_message, name))
                    .setPositiveButton(R.string.suggest_confirm_yes) { _, _ ->
                        sessionVM.suggest(clubId, sessionId, m)
                    }
                    .setNegativeButton(android.R.string.cancel, null)
                    .show()
            }
        })
        setObservers()
    }

    private fun search() {
        val query = binding.editTextSearch.text.toString().trim()
        if (query.isNotEmpty()) searchVM.searchMoviesWithString(query)
    }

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