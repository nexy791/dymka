package com.ribsky.domain.repository

import com.ribsky.domain.model.news.NewsTopic

/** What the user allows this phone to show. The choice stays after a sign-out. */
interface NotificationRepository {

    fun isReminderOn(): Boolean

    fun setReminderOn(isOn: Boolean)

    /** Minutes from midnight. Null when the app picks the time by the last finished lesson. */
    fun getReminderTime(): Int?

    fun setReminderTime(time: Int?)

    /** The messages that are sent to everybody. */
    fun isNewsOn(topic: NewsTopic): Boolean

    fun setNewsOn(topic: NewsTopic, isOn: Boolean)

    fun isOpenedToday(): Boolean

    fun setOpenedToday()

    /** Only the phones in the topic get its news. */
    fun setInNewsTopic(topic: NewsTopic, isIn: Boolean)
}
