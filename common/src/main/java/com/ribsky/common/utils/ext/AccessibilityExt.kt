package com.ribsky.common.utils.ext

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.ribsky.common.R

/** What TalkBack says in the places where the screen shows it only with a color, an icon or a movement. */
class AccessibilityExt {

    companion object {

        private const val SPEECH_TIME = 5_000L
        private const val VOWELS = "аеєиіїоуюя"
        private val WORD = Regex("[\\p{L}'’ʼ]+")

        private val Context.isScreenReaderOn: Boolean
            get() = (getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager)
                .run { isEnabled && isTouchExplorationEnabled }

        /** Says what has changed on the screen without moving the user to another place of it. */
        fun Activity.speak(text: CharSequence) {
            if (text.isBlank() || !isScreenReaderOn) return
            val speaker = findViewById<TextView>(R.id.speaker) ?: createSpeaker()
            (speaker.tag as? Runnable)?.let(speaker::removeCallbacks)
            // An empty text is not a stop for a swipe
            val clear = Runnable { speaker.text = "" }
            speaker.tag = clear
            // Only a view that already has its place on the screen is heard
            speaker.post { speaker.text = text }
            speaker.postDelayed(clear, SPEECH_TIME)
        }

        private fun Activity.createSpeaker(): TextView = TextView(this).also { speaker ->
            speaker.id = R.id.speaker
            speaker.setTextColor(Color.TRANSPARENT)
            speaker.maxLines = 1
            speaker.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            findViewById<ViewGroup>(android.R.id.content).addView(speaker, FrameLayout.LayoutParams(1, 1))
        }

        /** For example "Вибрано". TalkBack says it together with the element and again when it changes. */
        fun View.setSpokenState(state: String?) = ViewCompat.setStateDescription(this, state)

        /** "Двічі торкніться, щоб [action]" instead of "щоб активувати". */
        fun View.setSpokenAction(action: String) =
            ViewCompat.replaceAccessibilityAction(this, AccessibilityActionCompat.ACTION_CLICK, action, null)

        /** The stress is shown with a capital letter (вИпадок), and TalkBack reads all such words alike. */
        fun TextView.updateSpokenStress() {
            contentDescription = text.withSpokenStress().takeIf { it != text.toString() }
        }

        fun CharSequence.withSpokenStress(): String = WORD.replace(this) { match ->
            val word = match.value
            val capitals = word.indices.filter { it > 0 && word[it].isUpperCase() }
            if (capitals.isEmpty() || capitals.any { word[it].lowercaseChar() !in VOWELS }) word
            else (word.first() + word.drop(1).lowercase()).withSpokenStress(capitals)
        }

        fun String.withSpokenStress(positions: List<Int>): String {
            val syllables = positions.joinToString(" та ") { position ->
                "${take(position + 1).count { it.lowercaseChar() in VOWELS }}-й"
            }
            return "$this (наголос на $syllables склад)"
        }
    }
}
