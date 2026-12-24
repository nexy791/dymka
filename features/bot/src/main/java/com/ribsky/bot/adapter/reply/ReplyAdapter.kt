package com.ribsky.bot.adapter.reply

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.bot.adapter.reply.diff.DiffCallbackReply

class ReplyAdapter(
    private val callback: OnReplyClickListener,
) : ListAdapter<String, ReplyViewHolder>(DiffCallbackReply) {

    fun interface OnReplyClickListener {
        fun onReplyClick(text: String)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReplyViewHolder =
        ReplyViewHolder.create(parent)

    override fun onBindViewHolder(holder: ReplyViewHolder, position: Int) {
        holder.bind(getItem(position), callback)
    }
}
