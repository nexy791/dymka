package com.ribsky.dialogs.factory.streak

import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.ui.streak.formatFreezeOffer
import com.ribsky.common.ui.streak.show
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.databinding.DialogStreakFreezeBinding
import com.ribsky.domain.model.streak.StreakFreeze
import com.ribsky.domain.model.streak.StreakHistory
import com.ribsky.domain.repository.StreakRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Shows how the ice saved the streak after a missed day. */
class StreakFreezeSheet(
    private val freeze: StreakFreeze? = null,
    private val history: StreakHistory = StreakHistory(),
    private val freezesLimit: Int = StreakRepository.FREEZES,
    /** Null for the users who have Premium. */
    private val onPremium: (() -> Unit)? = null,
) : BaseSheet<DialogStreakFreezeBinding>(DialogStreakFreezeBinding::inflate) {

    override fun initViews() {
        // The system creates the sheet again without its data
        if (freeze == null) dismiss() else showFreeze(freeze)
    }

    private fun showFreeze(freeze: StreakFreeze) = with(binding) {
        tvDays.text = freeze.streak.toString()
        tvDays.contentDescription = "${freeze.streak.formatDays()} поспіль"
        tvDescription.text =
            if (freeze.missedDays > 1) "Пропущено ${freeze.missedDays.formatDays()}, але серія жива" else "Вчора був пропуск, але серія жива"
        daysView.showLast(history, fresh = (1..freeze.missedDays).toSet())
        freezeCard.show(freeze.freezesLeft, freezesLimit, StreakRepository.PREMIUM_FREEZES)
        premium.root.isVisible = onPremium != null
        premium.tvOffer.text = StreakRepository.PREMIUM_FREEZES.formatFreezeOffer()
        premium.root.onTap {
            onPremium?.invoke()
            dismiss()
        }
        btnNext.onTap { dismiss() }
        playMotion()
    }

    // The ice covers the fire, saves the missed day and stays as a small sign
    private fun playMotion() = with(binding) {
        ivIce.alpha = 0f
        viewLifecycleOwner.lifecycleScope.launch {
            delay(FIRE_TIME)
            playSound(commonRaw.sound_streak)
            vibrate()
            ivIce.popIn()
            konfettiView.celebrate(Party.snow)
            daysView.freeze()
            delay(ICE_TIME)
            val shift = (circle.width - ivIce.width * SIGN_SCALE) / 2
            ivIce.animate()
                .scaleX(SIGN_SCALE)
                .scaleY(SIGN_SCALE)
                .translationX(shift)
                .translationY(shift)
                .setStartDelay(0)
                .setDuration(SIGN_TIME)
                .start()
            delay(SIGN_TIME)
            tvDays.pulse(1.12f)
        }
    }

    private companion object {
        const val FIRE_TIME = 500L
        const val ICE_TIME = 900L
        const val SIGN_TIME = 350L
        const val SIGN_SCALE = 0.36f
    }
}
