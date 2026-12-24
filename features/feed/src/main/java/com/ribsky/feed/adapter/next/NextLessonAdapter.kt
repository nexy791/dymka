package com.ribsky.feed.adapter.next

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatTasks
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.feed.databinding.ItemNextLessonBinding

class NextLessonAdapter(private val onClick: (NextLesson) -> Unit) :
    BindingAdapter<NextLesson, ItemNextLessonBinding>(
        ItemNextLessonBinding::inflate,
        itemCallback({ it.lesson.id }, { Triple(it.reason, it.lesson.name, it.tasksLeft) })
    ) {

    override fun ItemNextLessonBinding.bind(item: NextLesson) {
        root.onTap { onClick(item) }
        tvReason.text = when (item.reason) {
            NextLesson.Reason.FIRST -> "Почни з першого уроку"
            NextLesson.Reason.STARTED ->
                if (item.tasksLeft > 0) "Залишилось ${item.tasksLeft.formatTasks()}" else "Продовжити урок"
            NextLesson.Reason.NEXT -> "Наступний урок"
        }
        tvName.text = item.lesson.name
    }
}
