package com.ribsky.test.utils

import android.text.TextUtils
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenAction
import com.ribsky.test.databinding.ViewExplanationBinding
import com.ribsky.test.ui.TestDetailsViewModel.Explanation

private val BOLD = Regex("""\*\*(.+?)\*\*""")

/** The model marks the main word with stars. */
private fun String.toText(): CharSequence =
    TextUtils.htmlEncode(trim()).replace(BOLD, "<b>$1</b>").replace("\n", "<br>").parseAsHtml()

fun ViewExplanationBinding.show(explanation: Explanation?) {
    root.isVisible = explanation != null
    // Another try is possible after an error
    btnExplain.isVisible = explanation is Explanation.Offer ||
        explanation is Explanation.Error || explanation is Explanation.Limit
    containerWords.isVisible = explanation is Explanation.Loading || explanation is Explanation.Text ||
        explanation is Explanation.Error || explanation is Explanation.Refused
    tvLabel.isVisible = explanation is Explanation.Text
    bubble.isClickable = explanation is Explanation.Text
    tvWords.text = when (explanation) {
        is Explanation.Loading -> "Думаю…"
        is Explanation.Text -> explanation.text.toText()
        is Explanation.Error -> "Зараз не можу відповісти. Перевір підключення до інтернету та спробуй ще раз"
        is Explanation.Refused -> "Тут я не можу допомогти. Правильна відповідь виділена вище"
        else -> null
    }
    if (explanation is Explanation.Text) bubble.setSpokenAction("поскаржитись на відповідь")
}
