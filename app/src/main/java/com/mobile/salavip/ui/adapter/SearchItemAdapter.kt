package com.mobile.salavip.ui.adapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.databinding.ItemResultSearchBinding
import com.mobile.salavip.ui.viewHolder.SearchItemVH

/**
 * Adaptador de [RecyclerView] responsável por exibir os resultados da busca de filmes.
 *
 * Gerencia a lista de objetos [MovieDto] e delega a vinculação visual de cada item
 * para o [SearchItemVH].
 *
 * @property onClick Callback acionado quando o usuário seleciona um filme da lista.
 */
class SearchItemAdapter(  private val onClick: (MovieDto) -> Unit): RecyclerView.Adapter<SearchItemVH>() {
    private var searchMovieList: List<MovieDto> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchItemVH {
        val item = ItemResultSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,false)
        return SearchItemVH(item, onClick)
    }

    override fun onBindViewHolder(holder: SearchItemVH, position: Int) {
        holder.bindVH(searchMovieList[position])
    }

    override fun getItemCount(): Int {
        return searchMovieList.count()
    }

    /**
     * Atualiza a lista de filmes exibidos e avisa para a tela
     *
     * @param list de filmes
     */
    fun updateSearchMovieList(list: List<MovieDto>) {
        searchMovieList = list
        notifyDataSetChanged()
    }
}