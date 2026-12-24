package com.ribsky.bot.adapter.reply

import androidx.core.text.parseAsHtml
import com.ribsky.bot.databinding.ItemReplyBinding
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

class ReplyAdapter(private val onClick: (text: String) -> Unit) :
    BindingAdapter<String, ItemReplyBinding>(ItemReplyBinding::inflate, itemCallback({ it })) {

    override fun ItemReplyBinding.bind(item: String) {
        tvReply.text = item.parseAsHtml()
        root.onTap(commonRaw.sound_pick) { onClick(item) }
    }
}
