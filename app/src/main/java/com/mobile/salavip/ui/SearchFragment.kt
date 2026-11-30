package com.mobile.salavip.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.databinding.FragmentSearchBinding
import com.mobile.salavip.ui.adapter.SearchItemAdapter
import com.mobile.salavip.viewModels.SearchVM
import kotlin.getValue

/**
 * Fragmento responsável pela interface de busca de filmes na API do TMDB.
 *
 * Permite pesquisar obras por título, carregar páginas adicionais de resultados por meio
 * da [SearchVM], exibir a listagem via [SearchItemAdapter] e navegar para a tela de detalhes
 * em [MovieScreenFragment] ao selecionar um item.
 */

class SearchFragment : Fragment() {
    private lateinit var binding: FragmentSearchBinding

    private val viewModel: SearchVM by viewModels();

    private val adapter = SearchItemAdapter(onClick = {item -> onClick(item)})


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding =
            FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerSearch.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerSearch.adapter = adapter
        binding.btnSearch.setOnClickListener {
            viewModel.searchMoviesWithString(binding.searchBox.text.toString())
        }
        binding.buttonMoreMovies.setOnClickListener {
            viewModel.searchMoreMoviesWithString(binding.searchBox.text.toString())
        }
        setObservers()

    }

    /**
     * Observa os estados da [SearchVM] e atualiza os componentes da interface.
     *
     * Gerencia a atualização da lista de filmes no [adapter], a exibição da mensagem de lista vazia,
     * a visibilidade do botão de paginação, o indicador de carregamento e os alertas de erro.
     */
    private fun setObservers(){
        viewModel.movies.observe(viewLifecycleOwner) { items ->
            if (items.isEmpty()){
                adapter.updateSearchMovieList(items)
                binding.textEmptyList.visibility =  View.VISIBLE
            }
            else {
                adapter.updateSearchMovieList(items)
                binding.textEmptyList.visibility = View.GONE
            }
        }
        viewModel.results.observe(viewLifecycleOwner) { results ->
            if (results == 0){
                binding.buttonMoreMovies.visibility = View.GONE
            }
            else {
                binding.buttonMoreMovies.visibility = View.VISIBLE
            }
        }

        viewModel.loading.observe(viewLifecycleOwner){ carregando ->
            if(carregando == true){
                binding.loadingContainer.visibility = View.VISIBLE
            }else{
                binding.loadingContainer.visibility = View.GONE
            }
        }
        viewModel.msg.observe(viewLifecycleOwner){ message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

        }
    }
    /**
     * Trata o clique em um item da lista de resultados e navega para [MovieScreenFragment].
     *
     * @param m Objeto [MovieDto] contendo os metadados do filme selecionado a serem enviados via Safe Args.
     */
    fun onClick(m: MovieDto) {
        val action = SearchFragmentDirections.actionSearchFragmentToMovieScreenFragment(m.genres.toIntArray(), id = m.id, title = m.title, releaseDate = m.releaseDate ?: "",
            description = m.description, genres = m.genreNames ?: "", poster = m.posterPath, voting = m.voting)
        findNavController().navigate(action)
    }
}