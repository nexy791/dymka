package com.ribsky.paywall.adapter.more

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.paywall.databinding.ItemCatsMoreBinding

class CatsViewHolderMore(private val binding: ItemCatsMoreBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(
        item: Unit,
        onMoreClick: () -> Unit,
    ): Unit = with(binding) {
        root.onTap {
            onMoreClick()
        }
    }

    companion object {
        fun create(parent: ViewGroup): CatsViewHolderMore {
            val binding = ItemCatsMoreBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return CatsViewHolderMore(binding)
        }
    }

}