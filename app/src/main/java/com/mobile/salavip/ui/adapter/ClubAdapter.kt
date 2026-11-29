package com.mobile.salavip.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.R
import com.mobile.salavip.data.model.Club
import com.mobile.salavip.databinding.ItemMyClubsBinding
import com.mobile.salavip.viewModels.ClubItem
import java.text.SimpleDateFormat
import java.util.Locale

class ClubAdapter(private val onClubClick: (Club) -> Unit) : RecyclerView.Adapter<ClubAdapter.ClubViewHolder>() {

    private var items: List<ClubItem> = emptyList()
    private val dateFormat = SimpleDateFormat("EEE dd/MM 'às' HH:mm", Locale.forLanguageTag("pt-BR"))

    private val coverColors = intArrayOf(
        R.color.avatar_member_1,
        R.color.avatar_member_2,
        R.color.avatar_member_3,
        R.color.avatar_member_4,
        R.color.avatar_member_5,
        R.color.avatar_member_6
    )

    class ClubViewHolder(val binding: ItemMyClubsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClubViewHolder {
        val binding = ItemMyClubsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ClubViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ClubViewHolder, position: Int) {
        val item = items[position]
        val club = item.club
        val context = holder.itemView.context
        val membersCount = club.memberIds.size

        holder.binding.textClubName.text = club.name
        val colorRes = coverColors[Math.floorMod(club.id.hashCode(), coverColors.size)]
        holder.binding.imageClubCover.background.mutate()
            .setTint(ContextCompat.getColor(context, colorRes))
        holder.binding.textMembers.text = context.resources.getQuantityString(
            R.plurals.club_members_plural, membersCount, membersCount
        )

        val session = item.nextSession
        holder.binding.textNextSession.text = if (session != null) {
            val formattedDate = dateFormat.format(session.date.toDate())
            context.getString(R.string.my_club_next_session, formattedDate)
        } else {
            context.getString(R.string.no_next_session)
        }

        holder.itemView.setOnClickListener { onClubClick(club) }
    }

    fun updateList(newList: List<ClubItem>) {
        items = newList
        notifyDataSetChanged()
    }
}