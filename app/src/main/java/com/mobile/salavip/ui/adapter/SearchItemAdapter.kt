package com.mobile.salavip.ui.adapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.data.model.response.MovieDto
import com.mobile.salavip.databinding.ItemResultSearchBinding
import com.mobile.salavip.ui.listener.SearchItemListener
import com.mobile.salavip.ui.viewHolder.SearchItemVH

class SearchItemAdapter: RecyclerView.Adapter<SearchItemVH>() {
    private lateinit var listener: SearchItemListener;
    private var searchMovieList: List<MovieDto> = listOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchItemVH {
        val item = ItemResultSearchBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,false)
        return SearchItemVH(item, listener)
    }

    override fun onBindViewHolder(holder: SearchItemVH, position: Int) {
        holder.bindVH(searchMovieList[position])
    }

    override fun getItemCount(): Int {
        return searchMovieList.count()
    }

    fun updateSearchMovieList(list: List<MovieDto>) {
        searchMovieList = list
        notifyDataSetChanged()
    }
    fun setListener(searchListener: SearchItemListener) {
        listener = searchListener
    }
}