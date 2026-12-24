package com.ribsky.dialogs.factory.streak

import android.content.DialogInterface
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Bundle
import android.transition.TransitionManager
import androidx.core.view.isGone
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.transition.platform.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AnimExt.Companion.flipTo
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.databinding.DialogStreakPassedBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StreakPassedFactory(
    private val onShare: (() -> Unit)? = null,
    private val isDetails: Boolean = false,
    private var onDismiss: (() -> Unit) = {},
) :
    BaseSheet<DialogStreakPassedBinding>(DialogStreakPassedBinding::inflate) {

    override fun initViews(): Unit = with(binding) {
        if (!isDetails) Analytics.logEvent(Analytics.Event.STREAK_DONE)
        playSound(commonRaw.sound_streak)
        vibrate()
        val days = arguments?.getInt(KEY_DAYS) ?: 0
        // Yesterday's number turns into the new one when the ring is full
        tvDays.text = (days - 1).coerceAtLeast(0).toString()
        tvDays.contentDescription = days.toString()
        if (days > 1) {
            tvTitle.text = "${days.formatDays()} поспіль! \uD83D\uDD25"
        } else {
            tvTitle.text = "Серію розпочато! \uD83D\uDD25"
        }
        (imageView.drawable as AnimatedVectorDrawable).apply {
            start()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                for (i in 0..10) {
                    progressIndicator.setProgressCompat(i * 10, true)
                    delay(100)
                    if (i == 10) {
                        TransitionManager.beginDelayedTransition(
                            root,
                            MaterialSharedAxis(MaterialSharedAxis.Y, true)
                        )
                        imageView.isGone = true
                        image.isGone = false
                        image2.isGone = false
                        tvDays.isGone = false
                        delay(FLIP_DELAY)
                        tvDays.flipTo(days.toString())
                        image2.pulse(1.12f)
                        konfettiView.celebrate(Party.burst)
                    }
                }
            }
        }
        // The sheet stays open: the user comes back to it and goes on
        btnShare.isGone = onShare == null
        btnShare.onTap { onShare?.invoke() }
        btnNext.onTap {
            dismiss()
        }
    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss.invoke()
    }

    companion object {

        private const val KEY_DAYS = "days"
        private const val FLIP_DELAY = 450L

        fun create(days: Int, onShare: () -> Unit, onDismiss: () -> Unit): StreakPassedFactory =
            StreakPassedFactory(onShare, onDismiss = onDismiss).apply {
                arguments = Bundle().apply { putInt(KEY_DAYS, days) }
            }

        /** Opened from the summary of a lesson, which has already counted the day. */
        fun createDetails(days: Int, onShare: () -> Unit): StreakPassedFactory =
            StreakPassedFactory(onShare, isDetails = true).apply {
                arguments = Bundle().apply { putInt(KEY_DAYS, days) }
            }

    }
}
