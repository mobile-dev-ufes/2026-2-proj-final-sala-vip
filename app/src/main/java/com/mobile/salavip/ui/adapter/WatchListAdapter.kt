package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.databinding.ItemWatchListBinding
import com.mobile.salavip.ui.viewHolder.WatchListVH

/**
 * Adapter da lista de filmes da tela Minha lista.
 *
 * Cada item é exibido por um [WatchListVH].
 *
 * @param onItemClick chamada ao tocar num filme; recebe o item tocado.
 * @param onItemLongClick chamada ao segurar o dedo num filme; recebe o item segurado.
 */
class WatchListAdapter(
    private val onItemClick: (WatchListItem) -> Unit,
    private val onItemLongClick: (WatchListItem) -> Unit
) : RecyclerView.Adapter<WatchListVH>() {

    private var items: List<WatchListItem> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchListVH {
        val binding = ItemWatchListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return WatchListVH(binding, onItemClick,onItemLongClick)
    }

    override fun onBindViewHolder(holder: WatchListVH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    /**
     * Troca os filmes exibidos e redesenha a lista inteira.
     *
     * @param newItems filmes a exibir, na ordem em que devem aparecer.
     */
    fun updateList(newItems: List<WatchListItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}