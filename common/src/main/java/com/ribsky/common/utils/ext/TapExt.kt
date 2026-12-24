package com.ribsky.common.utils.ext

import android.content.DialogInterface
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.children
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.feedback.Feedback
import com.ribsky.common.utils.sound.SoundHelper.playSound

/**
 * What the user hears and feels after a tap.
 *
 * Both can be switched off in the settings, see [Feedback].
 * The light vibration also follows the phone setting for touch feedback.
 */
class TapExt {

    companion object {

        /**
         * Use it instead of setOnClickListener.
         *
         * @param sound null when the action has a sound of its own
         */
        fun View.onTap(sound: Int? = commonRaw.sound_tap, action: (View) -> Unit) {
            // The click of the system would be the second sound
            isSoundEffectsEnabled = false
            setOnClickListener {
                it.tapFeedback(sound)
                action(it)
            }
        }

        fun Toolbar.onBackTap(action: () -> Unit) {
            setNavigationOnClickListener {
                it.tapFeedback()
                action()
            }
            // The arrow is a child of the toolbar and has no id
            children.forEach { it.isSoundEffectsEnabled = false }
        }

        /** For the buttons and the choices of an alert: they have no click listener of their own. */
        fun onAlertTap(action: (Int) -> Unit = {}) = DialogInterface.OnClickListener { dialog, which ->
            (dialog as? AlertDialog)?.run {
                if (which < 0) getButton(which)?.tapFeedback() else listView?.tapFeedback(commonRaw.sound_pick)
            }
            action(which)
        }

        fun View.tapFeedback(sound: Int? = commonRaw.sound_tap) {
            touch(HapticFeedbackConstantsCompat.VIRTUAL_KEY)
            sound?.let(::playSound)
        }

        /** An answer was checked. */
        fun View.resultFeedback(isCorrect: Boolean) {
            if (isCorrect) {
                touch(HapticFeedbackConstantsCompat.CONFIRM)
                playSound(commonRaw.sound_success)
            } else {
                context.vibrate()
                playSound(commonRaw.sound_error)
            }
        }

        /** Every second of a countdown. */
        fun View.tick() {
            touch(HapticFeedbackConstantsCompat.CLOCK_TICK)
        }

        private fun View.touch(constant: Int) {
            if (Feedback.VIBRATION.isOn(context)) ViewCompat.performHapticFeedback(this, constant)
        }
    }
}
