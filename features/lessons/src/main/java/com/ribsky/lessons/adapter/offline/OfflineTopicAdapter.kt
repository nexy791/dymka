package com.ribsky.lessons.adapter.offline

import androidx.core.view.isVisible
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatLessons
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.lessons.databinding.ItemOfflineTopicBinding

class OfflineTopicAdapter(private val onClick: (OfflineTopic) -> Unit) :
    BindingAdapter<OfflineTopic, ItemOfflineTopicBinding>(
        ItemOfflineTopicBinding::inflate,
        // The card stays the same, so the switch and the bar move smoothly
        itemCallback({}, payload = { _, _ -> Unit })
    ) {

    override fun ItemOfflineTopicBinding.bind(item: OfflineTopic) {
        root.onTap { onClick(item) }
        root.setSpokenState(if (item.isOn) "Увімкнено" else "Вимкнено")
        switchState.isChecked = item.isOn
        tvDescription.text = when {
            !item.isOn -> "Уроки працюватимуть без інтернету, менше ніж 1 МБ"
            item.isReady -> "Завантажено: ${item.lessons.size.formatLessons()}${if (item.hasClosed) ", без Преміум-уроків" else ""}"
            item.isLoading -> "Завантажуємо: ${item.lessons.size} з ${item.count}"
            else -> "Завантажено ${item.lessons.size} з ${item.count}. Решту докачаємо, коли відкриєш тему з інтернетом"
        }
        progressBar.isVisible = item.isLoading
        progressBar.max = item.count
        progressBar.setProgressCompat(item.lessons.size, true)
    }
}
