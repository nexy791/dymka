package com.ribsky.settings.ui.text

import android.os.Bundle
import android.util.TypedValue
import androidx.fragment.app.setFragmentResult
import com.google.android.material.button.MaterialButton
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.domain.model.text.TextSize
import com.ribsky.domain.repository.TextSizeRepository
import com.ribsky.settings.databinding.DialogTextSizeBinding
import org.koin.android.ext.android.inject

val TextSize.title: String
    get() = when (this) {
        TextSize.SMALL -> "дрібний"
        TextSize.NORMAL -> "звичайний"
        TextSize.LARGE -> "великий"
        TextSize.HUGE -> "дуже великий"
    }

/** The size of the text in the lessons and in the chat with the cat. A message in the sheet shows it at once. */
class TextSizeSheet : BaseSheet<DialogTextSizeBinding>(DialogTextSizeBinding::inflate) {

    private val repository: TextSizeRepository by inject()

    private val buttons: Map<TextSize, MaterialButton>
        get() = with(binding) {
            mapOf(
                TextSize.SMALL to btnSmall,
                TextSize.NORMAL to btnNormal,
                TextSize.LARGE to btnLarge,
                TextSize.HUGE to btnHuge,
            )
        }

    override fun initViews() = with(binding) {
        buttons.forEach { (size, button) ->
            button.contentDescription = size.title
            button.isSoundEffectsEnabled = false
        }
        showSize(repository.textSize)
        groupSize.check(buttons.getValue(repository.textSize).id)
        groupSize.addOnButtonCheckedListener { _, id, isChecked ->
            val size = buttons.entries.first { it.value.id == id }.key
            if (isChecked && size != repository.textSize) pickSize(size)
        }
        btnDone.onTap { dismiss() }
    }

    private fun pickSize(size: TextSize) {
        binding.root.tapFeedback()
        Analytics.logEvent(Analytics.Event.TEXT_SIZE_CHANGE)
        repository.textSize = size
        showSize(size)
        setFragmentResult(RESULT, Bundle.EMPTY)
    }

    private fun showSize(size: TextSize) = with(binding) {
        tvPreview.setTextSize(TypedValue.COMPLEX_UNIT_SP, size.sp.toFloat())
        tvSize.text = size.title.replaceFirstChar { it.uppercase() }
    }

    companion object {
        const val RESULT = "text_size"
    }
}
