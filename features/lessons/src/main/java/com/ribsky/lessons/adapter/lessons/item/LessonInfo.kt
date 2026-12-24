package com.ribsky.lessons.adapter.lessons.item

import com.ribsky.common.utils.ext.ViewExt.Companion.formatTasks
import com.ribsky.domain.model.lesson.BaseLessonModel

/** "9 завдань · 5 хв", empty while the server does not know the numbers. */
fun BaseLessonModel.formatLength(): String = listOfNotNull(
    tasks?.takeIf { it > 0 }?.formatTasks(),
    minutes?.takeIf { it > 0 }?.let { "$it хв" }
).joinToString(" · ")
