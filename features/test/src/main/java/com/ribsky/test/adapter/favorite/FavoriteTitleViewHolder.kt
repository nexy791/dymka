package com.ribsky.test.adapter.favorite

import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.test.databinding.ItemFavoriteTitleBinding
import com.ribsky.test.model.FavoriteModel

class FavoriteTitleViewHolder(private val binding: ItemFavoriteTitleBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(
        item: FavoriteModel.Title,
        isRepeatVisible: Boolean,
        onClickListener: FavoriteAdapter.OnClickListener,
    ) = with(binding) {
        tvTitle.text = when (item.group) {
            FavoriteModel.Group.WORDS -> "Слова з тестів"
            FavoriteModel.Group.STRESSES -> "Наголоси"
        }
        btnRepeat.contentDescription = "Повторити: ${tvTitle.text}"
        btnRepeat.isVisible = isRepeatVisible
        btnRepeat.isEnabled = item.isRepeatEnabled
        btnRepeat.onTap { onClickListener.onRepeatClick(item.group) }
    }
}
