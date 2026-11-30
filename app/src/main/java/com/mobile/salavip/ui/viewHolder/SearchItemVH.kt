package com.mobile.salavip.ui.viewHolder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mobile.salavip.R
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.databinding.ItemResultSearchBinding

/**
 * [RecyclerView.ViewHolder] responsável por gerenciar e exibir os elementos visuais
 * de um item na lista de resultados de busca de filmes.
 *
 * @property binding Referência para os componentes de layout do item ([ItemResultSearchBinding]).
 * @property onClick Callback acionado quando o usuário clica no cartão do filme.
 */
class SearchItemVH(private val binding: ItemResultSearchBinding,  private val onClick: (MovieDto) -> Unit) : RecyclerView.ViewHolder(binding.root){
    /**
     * Preenche os componentes visuais do item com os dados do filme fornecido e configura o clique.
     *
     * @param searchMovie Objeto [MovieDto] contendo título, ano, avaliação, gêneros e pôster do filme.
     */
    fun bindVH(searchMovie: MovieDto){
        binding.textMovieName.text = searchMovie.title
        binding.textMovieYear.text =searchMovie.releaseDate.let { searchMovie.releaseDate?.split("-")[0]} ?: ""
        binding.textRating.text = searchMovie.voting.toString().take(4)
        binding.textMovieGenres.text = searchMovie.genreNames
        Glide.with(itemView.context)
            .load(searchMovie.posterPath?.let { TMDB_IMAGE_URL + it })
            .placeholder(R.drawable.star_svg)
            .error(R.drawable.ic_launcher_background)
            .into(binding.imageMoviePoster)
        binding.root.setOnClickListener {
            onClick(searchMovie)
        }

    }
    companion object {
        /** URL base da API do TMDB para carregamento de imagens de pôster */
        const val TMDB_IMAGE_URL = "https://image.tmdb.org/t/p/w185"
    }
}