package com.ribsky.dialogs.factory.success

import android.content.DialogInterface
import android.view.LayoutInflater
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenAction
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.base.ButtonConfig
import com.ribsky.dialogs.base.bind
import com.ribsky.dialogs.databinding.DialogLessonSummaryBinding
import com.ribsky.dialogs.databinding.ItemLessonSummaryBinding

/** Everything a finished lesson has brought. The details of a row open over the sheet, and the user comes back to it. */
class LessonSummarySheet(
    private val config: Config? = null,
) : BaseSheet<DialogLessonSummaryBinding>(DialogLessonSummaryBinding::inflate) {

    /**
     * @param nextLesson null after the last lesson
     * @param review null when there were no mistakes
     */
    class Config(
        val stars: Int,
        val newStars: Int,
        val rows: List<Row>,
        val nextLesson: ButtonConfig?,
        val review: ReviewAction?,
        val onDismiss: () -> Unit,
    )

    /** @param onDetails null when there is nothing more to show */
    class Row(
        val emoji: String,
        @param:ColorRes val color: Int,
        val title: String,
        val description: String,
        val onDetails: (() -> Unit)?,
    )

    override fun initViews() {
        if (config == null) {
            dismiss()
            return
        }
        celebrate(config)
        with(binding) {
            ratingBar.stars = config.stars
            config.rows.forEach(::addRow)
            btnNext.bind(config.nextLesson ?: ButtonConfig(text = "Продовжити"), ::dismiss)
            btnReview.bind(config.review?.toButton(), ::dismiss)
            btnClose.isGone = config.nextLesson == null
            btnClose.onTap { dismiss() }
        }
    }

    private fun celebrate(config: Config) {
        Analytics.logEvent(Analytics.Event.END_LESSON)
        playSound(if (config.newStars > 0) commonRaw.sound_stars else commonRaw.sound_end)
        if (config.newStars == 0) return
        Analytics.logEvent(Analytics.Event.starsCollected(config.stars))
        vibrate()
        binding.konfettiView.celebrate(Party.burst)
    }

    private fun addRow(row: Row) {
        val item = ItemLessonSummaryBinding.inflate(LayoutInflater.from(requireContext()), binding.containerRows, true)
        with(item) {
            tvIcon.text = row.emoji
            tvIcon.backgroundTintList = ContextCompat.getColorStateList(requireContext(), row.color)
            tvTitle.text = row.title
            tvDescription.text = row.description
            ivArrow.isGone = row.onDetails == null
            row.onDetails?.let { onDetails ->
                root.setSpokenAction("відкрити подробиці")
                root.onTap { onDetails() }
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        config?.onDismiss?.invoke()
    }
}
