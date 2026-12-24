package com.ribsky.test.adapter.favorite

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.test.R
import com.ribsky.test.databinding.ItemFavoriteTitleBinding
import com.ribsky.test.databinding.ItemFavoriteWordBinding
import com.ribsky.test.model.FavoriteModel

class FavoriteAdapter(
    private val isRepeatVisible: Boolean,
    private val onClickListener: OnClickListener,
) :
    ListAdapter<FavoriteModel, RecyclerView.ViewHolder>(
        itemCallback<FavoriteModel>(
            id = {
                when (it) {
                    is FavoriteModel.Title -> it.group
                    is FavoriteModel.Word -> it.id
                }
            },
            // The view stays the same, so the heart does not blink
            payload = { _, _ -> Unit }
        )
    ) {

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
            R.layout.item_favorite_title -> FavoriteTitleViewHolder(parent.inflateItem(ItemFavoriteTitleBinding::inflate))
            else -> FavoriteWordViewHolder(parent.inflateItem(ItemFavoriteWordBinding::inflate))
        }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is FavoriteModel.Title -> (holder as FavoriteTitleViewHolder).bind(item, isRepeatVisible, onClickListener)
            is FavoriteModel.Word -> (holder as FavoriteWordViewHolder).bind(item, onClickListener)
        }
    }
}
