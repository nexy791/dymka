package com.ribsky.settings.ui.reminder

import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.isVisible
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ActionExt.Companion.openNotificationSettings
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.allowNotifications
import com.ribsky.domain.model.news.NewsTopic
import com.ribsky.settings.databinding.DialogNotificationsBinding
import com.ribsky.settings.databinding.ItemNotificationBinding
import com.ribsky.settings.model.NotificationsModel
import com.ribsky.settings.model.NotificationsModel.Companion.formatTime
import com.ribsky.settings.ui.settings.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/** The reminder of the streak with its time and the news by topics. */
class NotificationsSheet : BaseSheet<DialogNotificationsBinding>(DialogNotificationsBinding::inflate) {

    private val viewModel: SettingsViewModel by activityViewModel()

    private val state: NotificationsModel get() = viewModel.notifications.value!!

    // The switches show what really happens: without the permission there are no notifications
    private val isAllowed get() = NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()
    private val isReminderOn get() = state.isReminderOn && isAllowed

    private val newsRows = mutableMapOf<NewsTopic, ItemNotificationBinding>()

    override fun initViews() = with(binding) {
        Analytics.logEvent(Analytics.Event.NOTIFICATIONS_OPEN)
        rowReminder.show("Серія днів", "Раз на день, якщо урок ще не пройдено")
        rowReminder.root.onTap { switchReminder() }
        NewsTopic.entries.forEach(::addNews)
        chipAuto.onTap { setTime(null) }
        getPresets().forEach { (chip, time) ->
            chip.text = formatTime(time)
            chip.onTap { setTime(time) }
        }
        chipCustom.onTap {
            // The chip is marked only when the time is really picked
            update()
            pickTime()
        }
        btnSystem.onTap { requireContext().openNotificationSettings() }
        btnDone.onTap { dismiss() }
    }

    private fun getPresets() = with(binding) {
        listOf(chipMorning to MORNING, chipDay to DAY, chipEvening to EVENING)
    }

    override fun initObserves() {
        viewModel.notifications.observe(viewLifecycleOwner) { update() }
    }

    private fun addNews(topic: NewsTopic) {
        val row = ItemNotificationBinding.inflate(layoutInflater, binding.containerNews, true)
        when (topic) {
            NewsTopic.STORIES -> row.show("Добірки", "Цікава добірка, щоб почитати")
            NewsTopic.LESSONS -> row.show("Уроки", "Урок, який варто пройти")
            NewsTopic.TESTS -> row.show("Тести", "Тест, щоб перевірити себе")
        }
        row.root.onTap { switchNews(topic) }
        newsRows[topic] = row
    }

    private fun ItemNotificationBinding.show(title: String, description: String) {
        tvTitle.text = title
        tvDescription.text = description
    }

    private fun ItemNotificationBinding.setOn(isOn: Boolean) {
        switchView.isChecked = isOn
        root.setSpokenState(if (isOn) "Увімкнено" else "Вимкнено")
    }

    private fun switchReminder() {
        val isWanted = !isReminderOn
        Analytics.logEvent(if (isWanted) Analytics.Event.REMINDER_ON else Analytics.Event.REMINDER_OFF)
        viewModel.setReminderOn(isWanted)
        if (isWanted) askPermission()
    }

    private fun switchNews(topic: NewsTopic) {
        val isWanted = !(topic in state.news && isAllowed)
        Analytics.logEvent(Analytics.Event.newsSwitched(topic.key, isWanted))
        viewModel.setNewsOn(topic, isWanted)
        if (isWanted) askPermission()
    }

    private fun askPermission() =
        (requireActivity() as AppCompatActivity).allowNotifications(viewModel::updateNotifications)

    private fun setTime(time: Int?) {
        Analytics.logEvent(Analytics.Event.REMINDER_TIME)
        viewModel.setReminderTime(time)
    }

    private fun update() = with(binding) {
        val time = state.reminderTime
        val presets = getPresets()
        val customTime = time?.takeIf { presets.none { preset -> preset.second == it } }
        rowReminder.setOn(isReminderOn)
        newsRows.forEach { (topic, row) -> row.setOn(topic in state.news && isAllowed) }
        chipAuto.isChecked = time == null
        presets.forEach { (chip, presetTime) -> chip.isChecked = presetTime == time }
        chipCustom.isChecked = customTime != null
        chipCustom.text = customTime?.let { "Свій час: ${formatTime(it)}" } ?: "Свій час"
        containerTime.isVisible = isReminderOn
    }

    private fun pickTime() {
        val time = state.reminderTime ?: EVENING
        val picker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(time / MINUTES_IN_HOUR)
            .setMinute(time % MINUTES_IN_HOUR)
            .setTitleText("Коли нагадувати")
            .setPositiveButtonText("Готово")
            .setNegativeButtonText("Скасувати")
            .build()
        picker.addOnPositiveButtonClickListener {
            setTime(picker.hour * MINUTES_IN_HOUR + picker.minute)
        }
        picker.show(childFragmentManager, "time")
    }

    private companion object {
        const val MINUTES_IN_HOUR = 60
        const val MORNING = 8 * MINUTES_IN_HOUR
        const val DAY = 13 * MINUTES_IN_HOUR
        const val EVENING = 19 * MINUTES_IN_HOUR
    }
}
