package com.ribsky.common.utils.widget

interface StreakWidgetManager {

    fun update()

    fun isAddAllowed(): Boolean

    fun add(streak: Int, isToday: Boolean)
}
