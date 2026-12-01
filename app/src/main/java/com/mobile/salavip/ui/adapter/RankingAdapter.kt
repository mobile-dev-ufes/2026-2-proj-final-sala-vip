package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.RankingItem
import com.mobile.salavip.databinding.ItemRankingBinding
import com.mobile.salavip.ui.viewHolder.RankingVH

/**
 * Adapter da lista de classificação (ranking) dos participantes.
 *
 * Delega a exibição de cada posição para o [RankingVH].
 */
class RankingAdapter : RecyclerView.Adapter<RankingVH>() {

    private var items: List<RankingItem> = emptyList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingVH{
        val binding = ItemRankingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RankingVH(binding)
    }

    override fun onBindViewHolder(holder: RankingVH, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    /**
     * Atualiza os itens do ranking e notifica a tela sobre a mudança.
     *
     * @param newItems Lista ordenada de [RankingItem].
     */
    fun updateList(newItems: List<RankingItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}