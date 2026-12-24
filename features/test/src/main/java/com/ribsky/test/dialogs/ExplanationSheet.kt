package com.ribsky.test.dialogs

import android.text.TextUtils
import androidx.core.text.parseAsHtml
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.animateChanges
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.test.databinding.DialogExplanationBinding
import com.ribsky.test.ui.TestDetailsViewModel
import com.ribsky.test.ui.TestDetailsViewModel.Explanation
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/** The cat explains a wrong answer. */
class ExplanationSheet : BaseSheet<DialogExplanationBinding>(DialogExplanationBinding::inflate) {

    private val viewModel: TestDetailsViewModel by activityViewModel()
    private val botNavigation: BotNavigation by inject()

    override fun initViews() = with(binding) {
        tvCorrect.text = "Правильна відповідь: <b>${TextUtils.htmlEncode(viewModel.correctAnswer)}</b>".parseAsHtml()
        btnRetry.onTap { viewModel.explain() }
        btnReport.onTap { report() }
        btnChat.onTap { openChat() }
        viewModel.explain()
    }

    override fun initObserves() = viewModel.explanation.observe(viewLifecycleOwner) {
        when (it) {
            // The question has changed, or the screen tells about the limit
            is Explanation.Offer, is Explanation.Limit, null -> dismiss()
            else -> update(it)
        }
    }

    private fun update(explanation: Explanation) = with(binding) {
        root.animateChanges()
        typingDots.isInvisible = explanation !is Explanation.Loading
        tvWords.isVisible = explanation !is Explanation.Loading
        containerReport.isVisible = explanation is Explanation.Text
        btnChat.isVisible = explanation is Explanation.Text
        btnRetry.isVisible = explanation is Explanation.Error
        tvWords.text = when (explanation) {
            is Explanation.Text -> explanation.text.toText()
            is Explanation.Error -> "Зараз не можу відповісти. Перевір підключення до інтернету та спробуй ще раз"
            is Explanation.Refused -> "Тут я не можу допомогти"
            else -> null
        }
        if (explanation is Explanation.Text) playSound(commonRaw.sound_message)
    }

    private fun openChat() {
        val talk = viewModel.talk ?: return
        Analytics.logEvent(Analytics.Event.BOT_OPEN_FROM_EXPLANATION)
        botNavigation.navigate(requireContext(), BotNavigation.Params(talk = talk))
        dismiss()
    }

    private fun report() {
        val text = (viewModel.explanation.value as? Explanation.Text)?.text ?: return
        requireContext().showAlert(
            title = "Поскаржитись на відповідь?",
            message = "Її створив AI, тому в ній може бути помилка. Надіслати відповідь нам на перевірку?",
            positiveButton = "Поскаржитись",
            positiveAction = {
                Analytics.logEvent(Analytics.Event.BOT_REPORT)
                viewModel.reportExplanation(text)
            },
            negativeButton = "Скасувати",
            negativeAction = {}
        )
    }

    /** The model marks the main word with stars. */
    private fun String.toText(): CharSequence =
        TextUtils.htmlEncode(trim()).replace(BOLD, "<b>$1</b>").replace("\n", "<br>").parseAsHtml()

    private companion object {
        val BOLD = Regex("""\*\*(.+?)\*\*""")
    }
}
