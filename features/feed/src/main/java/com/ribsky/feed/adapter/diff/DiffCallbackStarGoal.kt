package com.ribsky.feed.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.feed.model.StarGoalModel

object DiffCallbackStarGoal : DiffUtil.ItemCallback<StarGoalModel>() {

    override fun areItemsTheSame(oldItem: StarGoalModel, newItem: StarGoalModel): Boolean =
        oldItem.nextTopicName == newItem.nextTopicName

    override fun areContentsTheSame(oldItem: StarGoalModel, newItem: StarGoalModel): Boolean =
        oldItem == newItem
}
