package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.WatchListItem
import com.mobile.salavip.databinding.ItemWatchListBinding
import com.mobile.salavip.ui.viewHolder.WatchListViewHolder

class WatchListAdapter(
    private val onItemClick: (WatchListItem) -> Unit
) : RecyclerView.Adapter<WatchListViewHolder>() {

    private var items: List<WatchListItem> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchListViewHolder {
        val binding = ItemWatchListBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return WatchListViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: WatchListViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<WatchListItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}