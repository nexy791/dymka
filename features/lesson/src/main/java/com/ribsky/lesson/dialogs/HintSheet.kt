package com.ribsky.lesson.dialogs

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import androidx.fragment.app.setFragmentResult
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.databinding.DialogHintBinding
import com.ribsky.lesson.model.Hint

/** The right answer. The user still gives it, so it is remembered better. */
class HintSheet : BaseSheet<DialogHintBinding>(DialogHintBinding::inflate) {

    override fun initViews() = with(binding) {
        tvHint.text = requireArguments().getString(KEY_TEXT).orEmpty().parseAsHtml()
        tvHint.updateSpokenStress()
        premium.root.isVisible = requireArguments().getBoolean(KEY_FREE)
        premium.tvOffer.text = "⭐️ З Преміумом підказки є в кожному завданні"
        premium.root.onTap {
            setFragmentResult(KEY_PREMIUM, Bundle.EMPTY)
            dismiss()
        }
        btnNext.onTap { dismiss() }
    }

    companion object {
        /** The user wants to know more about Преміум. The screen shows its offer, this sheet is closed. */
        const val KEY_PREMIUM = "hint_premium"

        private const val KEY_TEXT = "text"
        private const val KEY_FREE = "free"

        fun newInstance(hint: Hint) = HintSheet().apply {
            arguments = bundleOf(KEY_TEXT to hint.text, KEY_FREE to hint.isFree)
        }
    }
}
