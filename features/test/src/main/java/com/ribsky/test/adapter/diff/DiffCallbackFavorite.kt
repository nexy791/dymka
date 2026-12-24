package com.ribsky.test.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.test.model.FavoriteModel

object DiffCallbackFavorite : DiffUtil.ItemCallback<FavoriteModel>() {

    override fun areItemsTheSame(oldItem: FavoriteModel, newItem: FavoriteModel): Boolean = when {
        oldItem is FavoriteModel.Title && newItem is FavoriteModel.Title -> oldItem.group == newItem.group
        oldItem is FavoriteModel.Word && newItem is FavoriteModel.Word -> oldItem.id == newItem.id
        else -> false
    }

    override fun areContentsTheSame(oldItem: FavoriteModel, newItem: FavoriteModel): Boolean =
        oldItem == newItem

    // The view stays the same, so the heart does not blink
    override fun getChangePayload(oldItem: FavoriteModel, newItem: FavoriteModel): Any = Unit
}
