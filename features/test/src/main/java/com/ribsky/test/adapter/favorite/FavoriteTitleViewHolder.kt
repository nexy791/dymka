package com.ribsky.test.adapter.favorite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.test.databinding.ItemFavoriteTitleBinding
import com.ribsky.test.model.FavoriteModel

class FavoriteTitleViewHolder(private val binding: ItemFavoriteTitleBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: FavoriteModel.Title, onClickListener: FavoriteAdapter.OnClickListener) = with(binding) {
        tvTitle.text = when (item.group) {
            FavoriteModel.Group.WORDS -> "Слова з тестів"
            FavoriteModel.Group.STRESSES -> "Наголоси"
        }
        btnRepeat.contentDescription = "Повторити: ${tvTitle.text}"
        btnRepeat.isEnabled = item.isRepeatEnabled
        btnRepeat.onTap { onClickListener.onRepeatClick(item.group) }
    }

    companion object {
        fun create(parent: ViewGroup): FavoriteTitleViewHolder = FavoriteTitleViewHolder(
            ItemFavoriteTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
}
