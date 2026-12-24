package com.ribsky.feed.adapter.next

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.feed.adapter.diff.DiffCallbackNextLesson
import com.ribsky.feed.adapter.next.holder.NextLessonViewHolder

class NextLessonAdapter(private val onClickListener: OnClickListener) :
    ListAdapter<NextLesson, NextLessonViewHolder>(DiffCallbackNextLesson) {

    fun interface OnClickListener {
        fun onClick(item: NextLesson)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NextLessonViewHolder =
        NextLessonViewHolder.create(parent)

    override fun onBindViewHolder(holder: NextLessonViewHolder, position: Int) {
        holder.bind(getItem(position), onClickListener)
    }
}
