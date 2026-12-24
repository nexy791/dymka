package com.ribsky.feed.adapter.streak

import android.graphics.Color
import android.graphics.drawable.Animatable
import androidx.core.view.isVisible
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
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.feed.databinding.ItemStreakBinding

class StreakAdapter(private val callback: OnClickListener) :
    BindingAdapter<StreakAdapter.StreakModel, ItemStreakBinding>(
        ItemStreakBinding::inflate,
        itemCallback(
            id = {},
            // The card shows how the day was counted and how the bar grows
            payload = { old, new ->
                when {
                    new.isToday && !old.isToday -> Change.DONE
                    new == old.copy(answers = new.answers) -> Change.ANSWERS
                    else -> null
                }
            }
        )
    ) {

    data class StreakModel(
        val streak: Int,
        val isToday: Boolean,
        val isFrozen: Boolean,
        val history: StreakHistory,
        val answers: Int = 0,
    )

    private enum class Change { DONE, ANSWERS }

    interface OnClickListener {
        fun onClickInfo()
        fun onClickCalendar()
    }

    override fun onBindViewHolder(
        holder: BindingHolder<ItemStreakBinding>,
        position: Int,
        payloads: List<Any>,
    ) {
        val item = getItem(position)
        when {
            payloads.isEmpty() -> onBindViewHolder(holder, position)
            Change.DONE in payloads -> holder.binding.bindDone(item)
            else -> holder.binding.bindAnswers(item, isAnimated = true)
        }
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
        bindAnswers(item, isAnimated = false)
        checkbox.isVisible = item.isToday
    }

    // A finished lesson completes the day too, so a done day shows no bar
    private fun ItemStreakBinding.bindAnswers(item: StreakModel, isAnimated: Boolean) {
        val count = "${item.answers} з ${StreakRepository.RIGHT_ANSWERS} відповідей"
        materialTextView.text = when {
            item.isToday -> "Твої дні поспіль"
            item.isFrozen -> "Серію заморожено\n$count"
            else -> "Сьогодні $count"
        }
        progressBar.isVisible = !item.isToday
        progressBar.max = StreakRepository.RIGHT_ANSWERS
        progressBar.setProgressCompat(item.answers, isAnimated)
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
