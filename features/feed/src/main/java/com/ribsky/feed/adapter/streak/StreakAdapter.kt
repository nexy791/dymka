package com.ribsky.feed.adapter.streak

import android.graphics.Color
import android.graphics.drawable.Animatable
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.BindingHolder
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AnimExt.Companion.flipTo
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.feed.databinding.ItemStreakBinding

class StreakAdapter(private val callback: OnClickListener) :
    BindingAdapter<StreakAdapter.StreakModel, ItemStreakBinding>(
        ItemStreakBinding::inflate,
        itemCallback(
            id = {},
            // The card shows how the day was counted
            payload = { old, new -> Unit.takeIf { new.isToday && !old.isToday } }
        )
    ) {

    data class StreakModel(
        val streak: Int,
        val isToday: Boolean,
        val isFrozen: Boolean,
        val history: StreakHistory,
    )

    interface OnClickListener {
        fun onClickInfo()
        fun onClickCalendar()
    }

    override fun onBindViewHolder(
        holder: BindingHolder<ItemStreakBinding>,
        position: Int,
        payloads: List<Any>,
    ) {
        if (payloads.isEmpty()) onBindViewHolder(holder, position)
        else holder.binding.bindDone(getItem(position))
    }

    override fun ItemStreakBinding.bind(item: StreakModel) {
        val context = root.context
        cardStreak.onTap { callback.onClickInfo() }
        cardCalendar.onTap { callback.onClickCalendar() }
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

    private fun ItemStreakBinding.bindDone(item: StreakModel) {
        val oldDays = tvDay.text
        bind(item)
        tvDay.text = oldDays
        tvDay.flipTo(item.streak.formatDays())
        checkbox.pulse(1.6f)
        daysView.pulse(1.1f)
    }
}
