package com.ribsky.bot.adapter.notice

import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.bot.databinding.ItemChatNoticeBinding

/** The first thing in the chat. It moves away with the old messages and leaves the place to the field. */
class NoticeAdapter : RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder>() {

    class NoticeViewHolder(binding: ItemChatNoticeBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.tvNotice.movementMethod = LinkMovementMethod.getInstance()
            binding.tvNotice.text = TEXT.parseAsHtml()
        }
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = NoticeViewHolder(
        ItemChatNoticeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: NoticeViewHolder, position: Int) {}

    private companion object {
        const val TEXT =
            "<b>Тобі відповідає штучний інтелект</b><br>" +
                "Він може помилятися, тож перевіряй важливе. Не надсилай особисті дані<br>" +
                "<a href=\"https://ribsky.com/dymka/privacy/?lang=uk\">Політика конфіденційності</a> та " +
                "<a href=\"https://ribsky.com/dymka/rules/?lang=uk\">правила</a>"
    }
}
