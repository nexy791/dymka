package com.ribsky.domain.usecase.notification

import com.ribsky.domain.model.news.NewsTopic
import com.ribsky.domain.repository.NotificationRepository

interface NotificationInteractor {

    fun isReminderOn(): Boolean

    fun setReminderOn(isOn: Boolean)

    /** Minutes from midnight. Null when the app picks the time by the last finished lesson. */
    fun getReminderTime(): Int?

    fun setReminderTime(time: Int?)

    fun isNewsOn(topic: NewsTopic): Boolean

    fun setNewsOn(topic: NewsTopic, isOn: Boolean)

    /** Who is in the app today does not need the news of today. */
    fun onAppOpen()

    /** Joins the topics of the news or leaves them. True when the phone has to come back tomorrow. */
    fun updateNews(): Boolean
}

class NotificationInteractorImpl(
    private val notificationRepository: NotificationRepository,
) : NotificationInteractor {

    override fun isReminderOn(): Boolean = notificationRepository.isReminderOn()

    override fun setReminderOn(isOn: Boolean) = notificationRepository.setReminderOn(isOn)

    override fun getReminderTime(): Int? = notificationRepository.getReminderTime()

    override fun setReminderTime(time: Int?) = notificationRepository.setReminderTime(time)

    override fun isNewsOn(topic: NewsTopic): Boolean = notificationRepository.isNewsOn(topic)

    override fun setNewsOn(topic: NewsTopic, isOn: Boolean) = notificationRepository.setNewsOn(topic, isOn)

    override fun onAppOpen() {
        if (!notificationRepository.isOpenedToday()) notificationRepository.setOpenedToday()
    }

    override fun updateNews(): Boolean {
        val isOpenedToday = notificationRepository.isOpenedToday()
        val topicsOn = NewsTopic.entries.filter(notificationRepository::isNewsOn)
        NewsTopic.entries.forEach {
            notificationRepository.setInNewsTopic(it, isIn = it in topicsOn && !isOpenedToday)
        }
        return topicsOn.isNotEmpty() && isOpenedToday
    }
}
