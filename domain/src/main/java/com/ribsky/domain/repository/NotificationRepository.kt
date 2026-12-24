package com.ribsky.domain.repository

/** What the user allows this phone to show. The choice stays after a sign-out. */
interface NotificationRepository {

    fun isReminderOn(): Boolean

    fun setReminderOn(isOn: Boolean)

    /** Minutes from midnight. Null when the app picks the time by the last finished lesson. */
    fun getReminderTime(): Int?

    fun setReminderTime(time: Int?)

    /** The messages that are sent to everybody: new stories, lessons and tests. */
    fun isNewsOn(): Boolean

    fun setNewsOn(isOn: Boolean)

    fun isOpenedToday(): Boolean

    fun setOpenedToday()

    /** Only the phones in the topic get the news. */
    fun setInNewsTopic(isIn: Boolean)
}
