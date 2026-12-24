package com.ribsky.feed.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.domain.model.lesson.NextLesson

object DiffCallbackNextLesson : DiffUtil.ItemCallback<NextLesson>() {

    override fun areItemsTheSame(oldItem: NextLesson, newItem: NextLesson): Boolean =
        oldItem.lesson.id == newItem.lesson.id

    override fun areContentsTheSame(oldItem: NextLesson, newItem: NextLesson): Boolean =
        oldItem.reason == newItem.reason && oldItem.lesson.name == newItem.lesson.name
}
