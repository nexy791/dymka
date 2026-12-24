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
import com.ribsky.settings.databinding.DialogReminderBinding
import com.ribsky.settings.model.NotificationsModel
import com.ribsky.settings.model.NotificationsModel.Companion.formatTime
import com.ribsky.settings.ui.settings.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/** The reminder of the streak: on or off and the time of the day. */
class ReminderSheet : BaseSheet<DialogReminderBinding>(DialogReminderBinding::inflate) {

    private val viewModel: SettingsViewModel by activityViewModel()

    private val state: NotificationsModel get() = viewModel.notifications.value!!

    // The switch shows what really happens: without the permission there are no reminders
    private val isOn: Boolean
        get() = state.isReminderOn &&
            NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()

    override fun initViews() = with(binding) {
        rowReminder.onTap { switchReminder() }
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

    private fun switchReminder() {
        Analytics.logEvent(Analytics.Event.REMINDER_CHANGE)
        val isWanted = !isOn
        viewModel.setReminderOn(isWanted)
        if (isWanted) (requireActivity() as AppCompatActivity).allowNotifications(viewModel::updateNotifications)
    }

    private fun setTime(time: Int?) {
        Analytics.logEvent(Analytics.Event.REMINDER_TIME)
        viewModel.setReminderTime(time)
    }

    private fun update() = with(binding) {
        val time = state.reminderTime
        val presets = getPresets()
        val customTime = time?.takeIf { presets.none { preset -> preset.second == it } }
        switchReminder.isChecked = isOn
        rowReminder.setSpokenState(if (isOn) "Увімкнено" else "Вимкнено")
        chipAuto.isChecked = time == null
        presets.forEach { (chip, presetTime) -> chip.isChecked = presetTime == time }
        chipCustom.isChecked = customTime != null
        chipCustom.text = customTime?.let { "Свій час: ${formatTime(it)}" } ?: "Свій час"
        containerTime.isVisible = isOn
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
