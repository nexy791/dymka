package com.ribsky.dialogs.factory.success

import android.content.DialogInterface
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.showSaved
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.dialogs.R
import com.ribsky.dialogs.base.ButtonConfig
import com.ribsky.dialogs.base.LargeImageDialog
import com.ribsky.dialogs.base.bind
import com.ribsky.dialogs.databinding.DialogTestResultBinding
import com.ribsky.dialogs.databinding.ItemResultMistakeBinding

/** The points, the words to repeat and the ways to go on after a test. */
class TestResultDialog(
    private val config: Config? = null,
) : BaseSheet<DialogTestResultBinding>(DialogTestResultBinding::inflate) {

    class Config(
        val title: String,
        /** Grows from zero in the place of the title. */
        val counter: LargeImageDialog.Counter?,
        val description: String?,
        val image: Int,
        val isCelebration: Boolean,
        val mistakesTitle: String,
        val mistakes: List<ResultMistake>,
        val review: ButtonConfig?,
        /** Only after the free questions of a closed test. */
        val onOpenTest: (() -> Unit)?,
        val onDismiss: () -> Unit,
    )

    private val hearts = mutableListOf<Pair<ImageView, ResultMistake>>()

    override fun initViews(): Unit = with(binding) {
        if (config == null) {
            dismiss()
            return
        }
        imageView.setImageResource(config.image)
        if (config.mistakes.isNotEmpty()) {
            imageView.updateLayoutParams {
                width = resources.getDimensionPixelSize(R.dimen.result_cat_width_small)
                height = resources.getDimensionPixelSize(R.dimen.result_cat_height_small)
            }
        }
        imageView.popIn(MOTION_DELAY)
        tvTitle.text = config.title
        config.counter?.let { tvTitle.countUp(it.count, delay = MOTION_DELAY, format = it.format) }
        if (config.isCelebration) konfettiView.celebrate(Party.burst)
        tvDescription.isVisible = config.description != null
        tvDescription.text = config.description

        tvMistakes.isVisible = config.mistakes.isNotEmpty()
        tvMistakes.text = config.mistakesTitle
        config.mistakes.forEachIndexed { index, mistake -> addMistake(mistake, isFirst = index == 0) }

        containerPremium.isVisible = config.onOpenTest != null
        premium.root.onTap {
            config.onOpenTest?.invoke()
            dismiss()
        }
        btnReview.bind(config.review, ::dismiss)
        btnNext.onTap { dismiss() }
    }

    private fun addMistake(mistake: ResultMistake, isFirst: Boolean) {
        val row = ItemResultMistakeBinding.inflate(layoutInflater, binding.containerMistakes, true)
        row.divider.isVisible = !isFirst
        row.tvQuestion.text = mistake.question
        row.tvAnswer.text = mistake.answer
        row.tvAnswer.contentDescription = "Правильна відповідь: ${mistake.answer}"
        row.ivLike.isVisible = mistake.onLike != null
        hearts += row.ivLike to mistake
        row.ivLike.onTap(commonRaw.sound_pick) {
            mistake.onLike?.invoke()
            row.ivLike.pulse(1.25f)
            updateHearts()
        }
    }

    // A word may be removed on the screen with the saved words, which opens above the sheet
    private fun updateHearts() = hearts.forEach { (view, mistake) -> view.showSaved(mistake.isSaved()) }

    override fun onStart() {
        super.onStart()
        updateHearts()
    }

    override fun clear() = hearts.clear()

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        config?.onDismiss?.invoke()
    }

    private companion object {
        // The sheet itself comes first
        const val MOTION_DELAY = 150L
    }
}
