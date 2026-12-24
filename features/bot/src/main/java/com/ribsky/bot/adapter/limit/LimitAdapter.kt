package com.ribsky.bot.adapter.limit

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.bot.databinding.ItemReplyBinding
import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers

/** The first chip above the field: how many answers are left for today. */
class LimitAdapter(private val onClick: () -> Unit) : RecyclerView.Adapter<LimitAdapter.LimitViewHolder>() {

    /** Null until it is known. */
    var answersLeft: Int? = null
        set(value) {
            val isNew = field == null
            if (field == value) return
            field = value
            if (isNew) notifyItemInserted(0) else notifyItemChanged(0)
        }

    class LimitViewHolder(val binding: ItemReplyBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = LimitViewHolder(
        ItemReplyBinding.inflate(LayoutInflater.from(parent.context), parent, false).apply {
            root.setCardBackgroundColor(parent.context.color(commonColor.md_theme_light_primary))
            root.strokeWidth = 0
            tvReply.setTextColor(Color.WHITE)
            root.onTap { onClick() }
        }
    )

    override fun onBindViewHolder(holder: LimitViewHolder, position: Int) = with(holder.binding) {
        val left = answersLeft?.formatAnswers().orEmpty()
        tvReply.text = "\uD83D\uDCAC $left"
        root.contentDescription = "Залишилось на сьогодні: $left"
    }

    override fun getItemCount(): Int = if (answersLeft == null) 0 else 1
}
