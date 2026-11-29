package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.databinding.ItemWatchListBinding
import com.mobile.salavip.ui.viewHolder.WatchListVH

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

    fun updateList(newItems: List<WatchListItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}