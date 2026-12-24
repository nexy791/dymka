package com.ribsky.bot.adapter.reply

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ribsky.bot.databinding.ItemReplyBinding
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

class ReplyViewHolder(private val binding: ItemReplyBinding) :
    ViewHolder(binding.root) {

    fun bind(
        item: String,
        callback: ReplyAdapter.OnReplyClickListener,
    ): Unit = with(binding) {
        tvReply.text = item.parseAsHtml()
        root.onTap(commonRaw.sound_pick) {
            callback.onReplyClick(item)
        }
    }

    companion object {
        fun create(parent: ViewGroup): ReplyViewHolder {
            val binding = ItemReplyBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ReplyViewHolder(binding)
        }
    }
}
