package com.mobile.salavip.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mobile.salavip.R
import com.mobile.salavip.databinding.ItemMemberAvatarBinding
import com.mobile.salavip.viewModels.AvatarItem
import androidx.core.graphics.toColorInt

class MemberAvatarAdapter : RecyclerView.Adapter<MemberAvatarAdapter.AvatarViewHolder>() {

    private var items: List<AvatarItem> = emptyList()

    private val palette = intArrayOf(
        R.color.avatar_member_1,
        R.color.avatar_member_2,
        R.color.avatar_member_3,
        R.color.avatar_member_4,
        R.color.avatar_member_5,
        R.color.avatar_member_6
    )

    fun updateList(newList: List<AvatarItem>) {
        items = newList
        notifyDataSetChanged()
    }

    class AvatarViewHolder(val binding: ItemMemberAvatarBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
       val  binding = ItemMemberAvatarBinding.inflate(LayoutInflater.from(parent.context),
            parent, false)
        return AvatarViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: AvatarViewHolder, position: Int) {
        val item = items[position]
        val colorRes = if (item.isOverflow) {
            R.color.surface_variant
        } else {
            palette[Math.floorMod(item.uid.hashCode(), palette.size)]
        }
        val color = ContextCompat.getColor(holder.itemView.context, colorRes)

        holder.binding.textInitials.text = item.text
        holder.binding.textInitials.background.mutate().setTint(color)
    }
}