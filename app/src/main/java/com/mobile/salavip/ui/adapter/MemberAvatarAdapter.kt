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

/**
 * Adapter que exibe os avatares com iniciais dos membros de um clube.
 *
 * Define a cor de fundo a partir do `uid` do membro ou usa cor neutra para itens de excedente.
 */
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

    /**
     * Atualiza a lista de avatares e notifica a interface para redesenhar os itens.
     *
     * @param newList Nova lista de [AvatarItem].
     */
    fun updateList(newList: List<AvatarItem>) {
        items = newList
        notifyDataSetChanged()
    }

    /**
     * ViewHolder que armazena o binding de layout de um avatar de membro.
     */
    class AvatarViewHolder(val binding: ItemMemberAvatarBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvatarViewHolder {
       val  binding = ItemMemberAvatarBinding.inflate(LayoutInflater.from(parent.context),
            parent, false)
        return AvatarViewHolder(binding)
    }

    override fun getItemCount() = items.size

    /**
     * Vincula o texto das iniciais e a cor de fundo correspondente ao [AvatarViewHolder].
     *
     * @param holder O [AvatarViewHolder] que deve ser atualizado.
     * @param position A posição do item dentro da lista.
     */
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