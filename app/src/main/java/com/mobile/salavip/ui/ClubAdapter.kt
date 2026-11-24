package com.mobile.salavip.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.R
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.databinding.ItemMyClubsBinding

class ClubAdapter(
    private val onClubClick: (Club) -> Unit   // quem usa o adapter decide o que fazer no clique
) : RecyclerView.Adapter<ClubAdapter.ClubViewHolder>() {

    private var clubs: List<Club> = emptyList()

    // O ViewHolder só guarda o binding (as views) de uma linha
    class ClubViewHolder(val binding: ItemMyClubsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClubViewHolder {
        val binding = ItemMyClubsBinding.inflate(LayoutInflater.from(parent.context),
            parent, false
        )
        return ClubViewHolder(binding)
    }

    override fun getItemCount() = clubs.size

    override fun onBindViewHolder(holder: ClubViewHolder, position: Int) {
        val club = clubs[position]
        val context = holder.itemView.context
        val membersCount = club.memberIds.size

        holder.binding.textClubName.text = club.name
        holder.binding.textMembers.text = context.resources.getQuantityString(
            R.plurals.club_members_plural, membersCount, membersCount
        )
        holder.binding.textNextSession.text = context.getString(R.string.no_next_session)

        holder.itemView.setOnClickListener { onClubClick(club) }
    }

    fun updateList(newList: List<Club>) {
        clubs = newList
        notifyDataSetChanged()
    }
}