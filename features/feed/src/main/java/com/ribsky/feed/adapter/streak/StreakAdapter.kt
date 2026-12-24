package com.ribsky.feed.adapter.streak

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.feed.adapter.diff.DiffCallbackStreak
import com.ribsky.feed.adapter.streak.holder.StreakViewHolder

class StreakAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<StreakAdapter.StreakModel, StreakViewHolder>(DiffCallbackStreak) {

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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StreakViewHolder =
        StreakViewHolder.create(parent)

    override fun onBindViewHolder(holder: StreakViewHolder, position: Int) {
        holder.bind(getItem(position), onClickListener)
    }

    override fun onBindViewHolder(
        holder: StreakViewHolder,
        position: Int,
        payloads: List<Any>,
    ) {
        if (payloads.isEmpty()) onBindViewHolder(holder, position)
        else holder.bindDone(getItem(position), onClickListener)
    }
}
