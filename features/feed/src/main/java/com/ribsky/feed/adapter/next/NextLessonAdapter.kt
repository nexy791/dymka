package com.ribsky.feed.adapter.next

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.feed.databinding.ItemNextLessonBinding

class NextLessonAdapter(private val onClick: (NextLesson) -> Unit) :
    BindingAdapter<NextLesson, ItemNextLessonBinding>(
        ItemNextLessonBinding::inflate,
        itemCallback({ it.lesson.id }, { it.reason to it.lesson.name })
    ) {

    override fun ItemNextLessonBinding.bind(item: NextLesson) {
        root.onTap { onClick(item) }
        tvReason.text = when (item.reason) {
            NextLesson.Reason.FIRST -> "Почни з першого уроку"
            NextLesson.Reason.STARTED -> "Продовжити урок"
            NextLesson.Reason.NEXT -> "Наступний урок"
        }
        tvName.text = item.lesson.name
    }
}
