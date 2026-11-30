package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mobile.salavip.R
import com.mobile.salavip.data.model.Suggestion
import com.mobile.salavip.databinding.ItemSuggestionBinding
import com.mobile.salavip.ui.viewHolder.SearchItemVH
import com.mobile.salavip.viewModels.SuggestionItem

/**
 * Adapter que exibe as sugestões de filmes da sessão e gerencia a interação de voto.
 *
 * Carrega o pôster via Glide e atualiza o progresso e o estado do botão conforme os votos.
 *
 * @property onVote Callback acionado ao clicar no botão de votar de uma [Suggestion].
 */
class SuggestionAdapter(
    private val onVote: (Suggestion) -> Unit
) : RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder>() {

    private var items: List<SuggestionItem> = emptyList()

    /**
     * Submete uma nova lista de sugestões e atualiza a exibição.
     *
     * @param newList Lista de [SuggestionItem] a exibir.
     */
    fun submitList(newList: List<SuggestionItem>) {
        items = newList
        notifyDataSetChanged()
    }

    /**
     * ViewHolder que armazena o binding de layout de um card de sugestão.
     */
    class SuggestionViewHolder(val binding: ItemSuggestionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val binding = ItemSuggestionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SuggestionViewHolder(binding)
    }

    override fun getItemCount() = items.size

    /**
     * Vincula os detalhes do filme, pôster, progresso de votos e estado do botão de voto.
     *
     * @param holder O [SuggestionViewHolder] que será atualizado.
     * @param position A posição do item dentro da lista de sugestões.
     */
    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val item = items[position]
        val suggestion = item.suggestion
        val context = holder.itemView.context

        with(holder.binding) {
            textMovieTitle.text = suggestion.title
            textTmdb.text = suggestion.year?.toString().orEmpty()

            Glide.with(context)
                .load(suggestion.posterPath?.let { SearchItemVH.TMDB_IMAGE_URL + it })
                .placeholder(R.color.surface_variant)
                .into(imagePoster)

            progressVotes.progress = item.percent
            textVotesCount.text = context.resources.getQuantityString(
                R.plurals.session_votes_count, item.votes, item.votes
            )

            btnVote.text = context.getString(
                if (item.votedByMe) R.string.session_voted else R.string.session_vote
            )
            btnVote.setTextColor(
                ContextCompat.getColor(
                    context, if (item.votedByMe) R.color.accent else R.color.text_primary
                )
            )
            btnVote.setOnClickListener { onVote(suggestion) }
        }
    }
}