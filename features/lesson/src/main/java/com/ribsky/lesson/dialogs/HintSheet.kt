package com.ribsky.lesson.dialogs

import androidx.core.os.bundleOf
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.databinding.DialogHintBinding
import com.ribsky.lesson.model.Hint
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.open
import org.koin.android.ext.android.inject

/** The right answer. The user still gives it, so it is remembered better. */
class HintSheet : BaseSheet<DialogHintBinding>(DialogHintBinding::inflate) {

    private val shopNavigation: ShopNavigation by inject()

    override fun initViews() = with(binding) {
        tvHint.text = requireArguments().getString(KEY_TEXT).orEmpty().parseAsHtml()
        tvHint.updateSpokenStress()
        premium.root.isVisible = requireArguments().getBoolean(KEY_FREE)
        premium.tvOffer.text = "⭐️ З Преміумом підказки є в кожному завданні"
        premium.root.onTap {
            shopNavigation.open(requireContext(), ShopSource.HINT)
            dismiss()
        }
        btnNext.onTap { dismiss() }
    }

    companion object {
        private const val KEY_TEXT = "text"
        private const val KEY_FREE = "free"

        fun newInstance(hint: Hint) = HintSheet().apply {
            arguments = bundleOf(KEY_TEXT to hint.text, KEY_FREE to hint.isFree)
        }
    }
}
