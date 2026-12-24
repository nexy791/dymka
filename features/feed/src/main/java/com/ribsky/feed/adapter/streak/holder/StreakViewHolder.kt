package com.ribsky.feed.adapter.streak.holder

import android.graphics.Color
import android.graphics.drawable.Animatable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AnimExt.Companion.flipTo
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.feed.adapter.streak.StreakAdapter
import com.ribsky.feed.databinding.ItemStreakBinding

class StreakViewHolder(private val binding: ItemStreakBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: StreakAdapter.StreakModel, callback: StreakAdapter.OnClickListener) =
        with(binding) {
            val context = root.context
            cardStreak.onTap {
                callback.onClickInfo()
            }
            cardCalendar.onTap {
                callback.onClickCalendar()
            }
            daysView.showWeek(item.history)
            cardCalendar.contentDescription = "Календар. ${daysView.contentDescription}"

            cardStreak.setCardBackgroundColor(
                context.color(if (item.isFrozen) commonColor.frozen else commonColor.streak)
            )
            imageView3.setImageResource(
                if (item.isFrozen) commonDrawable.ic_round_ac_unit_24 else commonDrawable.anim_fire
            )
            imageView3.setColorFilter(if (item.isFrozen) Color.WHITE else "#FF7043".toColor())
            (imageView3.drawable as? Animatable)?.start()

            tvDay.resetMotion()
            tvDay.text = item.streak.formatDays()
            materialTextView.text = if (item.isFrozen) "Серію заморожено" else "Твої дні поспіль"
            checkbox.contentDescription = if (item.isToday) "Сьогодні виконано" else "Сьогодні ще не виконано"
            checkbox.setImageResource(if (item.isToday) commonDrawable.ic_round_check_circle_24 else commonDrawable.ic_round_check_circle_outline_24)
        }

    fun bindDone(item: StreakAdapter.StreakModel, callback: StreakAdapter.OnClickListener) =
        with(binding) {
            val oldDays = tvDay.text
            bind(item, callback)
            tvDay.text = oldDays
            tvDay.flipTo(item.streak.formatDays())
            checkbox.pulse(1.6f)
            daysView.pulse(1.1f)
        }

    companion object {
        fun create(parent: ViewGroup): StreakViewHolder {
            val binding = ItemStreakBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return StreakViewHolder(binding)
        }
    }
}
