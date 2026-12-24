package com.ribsky.game.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter

class AnswerAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<AnswerAdapter.Item, AnswerViewHolder>(DiffCallback) {

    fun interface OnClickListener {
        fun onClick(answerId: Int)
    }

    data class Item(
        val id: Int,
        val name: String,
        val status: Status,
        val isEnabled: Boolean,
    )

    enum class Status { DEFAULT, CORRECT, WRONG }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnswerViewHolder =
        AnswerViewHolder.create(parent)

    override fun onBindViewHolder(holder: AnswerViewHolder, position: Int) {
        holder.bind(getItem(position), onClickListener)
    }

    private object DiffCallback : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean = oldItem == newItem
    }
}
