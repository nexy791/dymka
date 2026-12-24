package com.ribsky.feed.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.feed.adapter.streak.StreakAdapter


object DiffCallbackStreak : DiffUtil.ItemCallback<StreakAdapter.StreakModel>() {
    override fun areItemsTheSame(
        oldItem: StreakAdapter.StreakModel,
        newItem: StreakAdapter.StreakModel,
    ): Boolean = true

    override fun areContentsTheSame(
        oldItem: StreakAdapter.StreakModel,
        newItem: StreakAdapter.StreakModel,
    ): Boolean = oldItem == newItem

    // The card shows how the day was counted
    override fun getChangePayload(
        oldItem: StreakAdapter.StreakModel,
        newItem: StreakAdapter.StreakModel,
    ): Any? = Unit.takeIf { newItem.isToday && !oldItem.isToday }
}
