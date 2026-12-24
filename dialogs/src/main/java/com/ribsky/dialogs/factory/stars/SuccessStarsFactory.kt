package com.ribsky.dialogs.factory.stars

import android.content.DialogInterface
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStars
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.databinding.DialogStarsBinding

class SuccessStarsFactory(
    private val stars: Float = 0f,
    private var onDismiss: (() -> Unit)? = null,
) :
    BaseSheet<DialogStarsBinding>(DialogStarsBinding::inflate) {

    override fun initViews(): Unit = with(binding) {
        if (onDismiss == null) {
            dismiss()
            return@with
        }
        Analytics.logEvent(Analytics.Event.starsCollected(stars.toInt()))
        playSound(commonRaw.sound_stars)
        vibrate()
        btnNext.onTap {
            dismiss()
        }
        if (stars.toInt() != 0) {
            konfettiView.celebrate(Party.burst)
            tvTitle.text = "Ще більше зірок! ⭐"
            tvDescription.text = "Урок пройдено на ${stars.toInt().formatStars()}!"
        } else {
            tvTitle.text = "Давай ще раз! ⭐"
            tvDescription.text = "Пройди цей урок без помилок і отримай зірки!"
        }
        ratingBar.stars = stars.toInt()
    }

    override fun initObserves() {

    }

    override fun clear() {

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss?.invoke()
    }

    companion object {

        fun create(stars: Float, onDismiss: (() -> Unit)): SuccessStarsFactory =
            SuccessStarsFactory(stars, onDismiss)
    }

}
