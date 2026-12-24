package com.ribsky.domain.usecase.notification

import com.ribsky.domain.repository.NotificationRepository

interface NotificationInteractor {

    fun isReminderOn(): Boolean

    fun setReminderOn(isOn: Boolean)

    /** Minutes from midnight. Null when the app picks the time by the last finished lesson. */
    fun getReminderTime(): Int?

    fun setReminderTime(time: Int?)

    fun isNewsOn(): Boolean

    fun setNewsOn(isOn: Boolean)

    /** Who is in the app today does not need the news of today. */
    fun onAppOpen()

    /** Joins the topic of the news or leaves it. True when the phone has to come back tomorrow. */
    fun updateNews(): Boolean
}

class NotificationInteractorImpl(
    private val notificationRepository: NotificationRepository,
) : NotificationInteractor {

    override fun isReminderOn(): Boolean = notificationRepository.isReminderOn()

    override fun setReminderOn(isOn: Boolean) = notificationRepository.setReminderOn(isOn)

    override fun getReminderTime(): Int? = notificationRepository.getReminderTime()

    override fun setReminderTime(time: Int?) = notificationRepository.setReminderTime(time)

    override fun isNewsOn(): Boolean = notificationRepository.isNewsOn()

    override fun setNewsOn(isOn: Boolean) = notificationRepository.setNewsOn(isOn)

    override fun onAppOpen() {
        if (!notificationRepository.isOpenedToday()) notificationRepository.setOpenedToday()
    }

    override fun updateNews(): Boolean {
        val isOn = notificationRepository.isNewsOn()
        val isOpenedToday = notificationRepository.isOpenedToday()
        notificationRepository.setInNewsTopic(isOn && !isOpenedToday)
        return isOn && isOpenedToday
    }
}
