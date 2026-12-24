package com.ribsky.games.adapter.games

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.games.adapter.diff.DiffCallbackGame
import com.ribsky.games.databinding.ItemGameBinding
import com.ribsky.games.model.GameModel

class GamesAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<GameModel, GamesViewHolder>(DiffCallbackGame) {

    fun setPicked(game: GameModel) {
        currentList.forEachIndexed { index, item ->
            val isPicked = item.id == game.id
            if (item.isPicked == isPicked) return@forEachIndexed
            item.isPicked = isPicked
            // With a payload the card stays the same view and does not blink
            notifyItemChanged(index, Unit)
        }
    }

    fun getPicked(): GameModel? = currentList.find { it.isPicked }

    fun interface OnClickListener {
        fun onClick(game: GameModel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GamesViewHolder =
        GamesViewHolder(
            ItemGameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: GamesViewHolder, position: Int) {
        holder.bind(getItem(position), onClickListener)
    }
}
