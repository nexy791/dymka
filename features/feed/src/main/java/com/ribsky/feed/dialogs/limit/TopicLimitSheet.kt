package com.ribsky.feed.dialogs.limit

import android.view.LayoutInflater
import androidx.core.view.isVisible
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsV2
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.feed.databinding.DialogTopicLimitBinding
import com.ribsky.feed.databinding.ItemLimitLessonBinding
import com.ribsky.feed.model.TopicLimitModel

/** Says how many stars a closed topic needs and leads to the lessons that give them. */
class TopicLimitSheet(
    private val limit: TopicLimitModel? = null,
    private val onLesson: (BaseLessonModel) -> Unit = {},
    private val onTopic: () -> Unit = {},
    private val onPrem: () -> Unit = {},
) : BaseSheet<DialogTopicLimitBinding>(DialogTopicLimitBinding::inflate) {

    override fun initViews() {
        // The system creates the sheet again without its data
        if (limit == null) dismiss() else showLimit(limit)
    }

    private fun showLimit(limit: TopicLimitModel) = with(binding) {
        val left = (limit.needStars - limit.stars).coerceAtLeast(1)
        val stars = if (left == 1) "Ще одна зірочка" else "Ще ${left.formatStarsV2()}"
        tvTitle.text = "$stars — і тему відкрито ⭐"
        tvOrder.isVisible = limit.isFurther
        tvOrder.text = "Теми відкриваються одна за одною, спершу — «${limit.nextTopicName}»"
        progressBar.max = limit.needStars
        progressBar.progress = limit.stars
        tvCount.text = "${limit.stars} з ${limit.needStars}"
        tvLessons.text = "Ось де їх можна зібрати в темі «${limit.topicName}»"
        tvLessons.isVisible = limit.lessons.isNotEmpty()
        limit.lessons.take(MAX_LESSONS).forEach(::addLesson)
        btnPrem.onTap { close(onPrem) }
        btnNext.onTap { close(onTopic) }
    }

    private fun addLesson(lesson: BaseLessonModel) {
        val item = ItemLimitLessonBinding.inflate(LayoutInflater.from(requireContext()), binding.lessons, true)
        item.tvName.text = lesson.name
        item.starsView.stars = lesson.stars
        item.root.onTap { close { onLesson(lesson) } }
    }

    private fun close(action: () -> Unit) {
        action()
        dismiss()
    }

    private companion object {
        // The others are in the topic, one button below
        const val MAX_LESSONS = 4
    }
}
