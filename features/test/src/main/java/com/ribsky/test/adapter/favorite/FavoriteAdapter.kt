package com.ribsky.test.adapter.favorite

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.test.R
import com.ribsky.test.adapter.diff.DiffCallbackFavorite
import com.ribsky.test.model.FavoriteModel

class FavoriteAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<FavoriteModel, RecyclerView.ViewHolder>(DiffCallbackFavorite) {

    interface OnClickListener {
        fun onLikeClick(id: String)
        fun onRepeatClick(group: FavoriteModel.Group)
    }

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is FavoriteModel.Title -> R.layout.item_favorite_title
        is FavoriteModel.Word -> R.layout.item_favorite_word
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
        when (viewType) {
            R.layout.item_favorite_title -> FavoriteTitleViewHolder.create(parent)
            else -> FavoriteWordViewHolder.create(parent)
        }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is FavoriteModel.Title -> (holder as FavoriteTitleViewHolder).bind(item, onClickListener)
            is FavoriteModel.Word -> (holder as FavoriteWordViewHolder).bind(item, onClickListener)
        }
    }
}
