package com.ribsky.dialogs.adapter.offline

import androidx.core.view.isVisible
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatLessons
import com.ribsky.dialogs.databinding.ItemOfflineTopicBinding
import com.ribsky.domain.model.offline.OfflineTopic

/** @param isTests the row is for all the tests, not for the lessons of a topic */
class OfflineTopicAdapter(
    private val isTests: Boolean = false,
    private val onClick: (OfflineTopic) -> Unit,
) :
    BindingAdapter<OfflineTopic, ItemOfflineTopicBinding>(
        ItemOfflineTopicBinding::inflate,
        // The card stays the same, so the switch and the bar move smoothly
        itemCallback({}, payload = { _, _ -> Unit })
    ) {

    override fun ItemOfflineTopicBinding.bind(item: OfflineTopic) {
        root.onTap { onClick(item) }
        root.setSpokenState(
            when {
                item.isClosed -> "Вимкнено, потрібен Преміум"
                item.isOn -> "Увімкнено"
                else -> "Вимкнено"
            }
        )
        tvTitle.text = if (isTests) "Завантажити тести" else "Завантажити тему"
        switchState.isChecked = item.isOn
        tvDescription.text = when {
            !item.isOn && isTests -> "Тести й наголоси працюватимуть без інтернету, до 3 МБ"
            !item.isOn -> "Уроки працюватимуть без інтернету, менше ніж 1 МБ"
            item.isReady && isTests -> "Усі тести й наголоси завантажено"
            item.isReady -> "Завантажено: ${item.lessons.size.formatLessons()}"
            item.isLoading -> "Завантажуємо: ${item.lessons.size} з ${item.count}"
            else -> "Завантажено ${item.lessons.size} з ${item.count}. Решту докачаємо, коли відкриєш ${if (isTests) "тести" else "тему"} з інтернетом"
        }
        progressBar.isVisible = item.isLoading
        progressBar.max = item.count
        progressBar.setProgressCompat(item.lessons.size, true)
    }
}
