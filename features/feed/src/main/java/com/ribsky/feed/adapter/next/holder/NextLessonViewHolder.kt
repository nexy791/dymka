package com.ribsky.feed.adapter.next.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.feed.adapter.next.NextLessonAdapter
import com.ribsky.feed.databinding.ItemNextLessonBinding

class NextLessonViewHolder(private val binding: ItemNextLessonBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: NextLesson, onClickListener: NextLessonAdapter.OnClickListener) = with(binding) {
        root.onTap { onClickListener.onClick(item) }
        tvReason.text = when (item.reason) {
            NextLesson.Reason.FIRST -> "Почни з першого уроку"
            NextLesson.Reason.STARTED -> "Продовжити урок"
            NextLesson.Reason.NEXT -> "Наступний урок"
        }
        tvName.text = item.lesson.name
    }

    companion object {
        fun create(parent: ViewGroup): NextLessonViewHolder = NextLessonViewHolder(
            ItemNextLessonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
}
