package com.ribsky.lessons.dialogs.free

import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.lessons.adapter.lessons.item.formatLength
import com.ribsky.lessons.databinding.DialogFreeLessonBinding

/** Offers to open the [lesson] with Преміум for free. Everybody has one such lesson. */
class FreeLessonSheet(
    private val lesson: BaseLessonModel? = null,
    private val onOpen: () -> Unit = {},
) : BaseSheet<DialogFreeLessonBinding>(DialogFreeLessonBinding::inflate) {

    override fun initViews() {
        // The system creates the sheet again without the lesson
        if (lesson == null) dismiss() else showLesson(lesson)
    }

    private fun showLesson(lesson: BaseLessonModel) = with(binding) {
        Analytics.logEvent(Analytics.Event.FREE_LESSON_SHOW)
        tvLesson.text = lesson.name
        tvLessonDescription.text = lesson.description
        tvLessonInfo.text = lesson.formatLength()
        tvLessonInfo.isVisible = tvLessonInfo.text.isNotEmpty()
        btnCancel.onTap { dismiss() }
        btnNext.onTap(commonRaw.sound_celebration) {
            Analytics.logEvent(Analytics.Event.FREE_LESSON_OPEN)
            onOpen()
            dismiss()
        }
    }
}
