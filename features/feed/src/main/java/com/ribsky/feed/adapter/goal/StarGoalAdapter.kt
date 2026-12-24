package com.ribsky.feed.adapter.goal

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.feed.adapter.diff.DiffCallbackStarGoal
import com.ribsky.feed.adapter.goal.holder.StarGoalViewHolder
import com.ribsky.feed.model.StarGoalModel

class StarGoalAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<StarGoalModel, StarGoalViewHolder>(DiffCallbackStarGoal) {

    fun interface OnClickListener {
        fun onClick(item: StarGoalModel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StarGoalViewHolder =
        StarGoalViewHolder.create(parent)

    override fun onBindViewHolder(holder: StarGoalViewHolder, position: Int) {
        holder.bind(getItem(position), onClickListener)
    }
}
