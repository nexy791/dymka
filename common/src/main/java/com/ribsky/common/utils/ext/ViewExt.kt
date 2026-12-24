package com.ribsky.common.utils.ext

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.ribsky.common.ui.snackbar.CustomSnackbar
import com.ribsky.common.utils.feedback.Feedback

class ViewExt {

    companion object {

        fun Context.toast(message: String) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        fun ViewBinding.snackbar(message: String): Snackbar = CustomSnackbar.create {
            description { message }
            viewGroup { root as ViewGroup }
        }

        fun ViewBinding.snackbar(
            image: Int? = null,
            title: String? = null,
            message: String? = null,
        ): Snackbar = CustomSnackbar.create {
            message?.let { description { it } }
            title?.let { title { it } }
            image?.let { image { it } }
            viewGroup { root as ViewGroup }
        }

        fun Context.hideKeyboard(view: View) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        fun Fragment.hideKeyboard(view: View) = context?.hideKeyboard(view)

        fun Context.showKeyboard(view: View) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(view, 0)
        }

        fun Context.vibrate(time: Long = 150) {
            if (!Feedback.VIBRATION.isOn(this)) return
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                getSystemService(Vibrator::class.java)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(time, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                // The only API available on 24-25
                @Suppress("DEPRECATION")
                vibrator?.vibrate(time)
            }
        }

        fun Fragment.vibrate(time: Long = 150) = context?.vibrate(time)

        fun Context.copy(string: String) {
            try {
                val clipboardManager =
                    getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboardManager.setPrimaryClip(ClipData.newPlainText("", string))
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                    Toast.makeText(this, "Скопійовано", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Помилка", Toast.LENGTH_SHORT).show()
            }
        }

        fun getInitials(name: String): String {
            val names = name.split(" ").filter { it.isNotEmpty() }
            return when (names.size) {
                0 -> ""
                1 -> "${names[0].first()}${names[0].last()}"
                else -> "${names[0].first()}${names[1].first()}"
            }
        }

        fun String.formatUserName(isPrem: Boolean): String =
            if (isPrem) "$this \uD83C\uDDFA\uD83C\uDDE6" else this

        // 1 день, 2 дні, 5 днів, 11 днів, 21 день
        private fun Int.plural(one: String, few: String, many: String): String = when {
            this % 100 in 11..14 -> "$this $many"
            this % 10 == 1 -> "$this $one"
            this % 10 in 2..4 -> "$this $few"
            else -> "$this $many"
        }

        fun Int.formatHours(): String = plural("година", "години", "годин")

        fun Int.formatDays(): String = plural("день", "дні", "днів")

        fun Int.formatStarsV2(): String = plural("зірочку", "зірочки", "зірочок")

        fun Int.formatStarsV3(): String = plural("зірочка", "зірочки", "зірочок")

        /** 1-ше, 2-ге, 3-тє, 7-ме, 12-те, 40-ве (місце) */
        fun Int.formatPlace(): String {
            val ending = when {
                this % 100 in 11..19 -> "те"
                this % 100 == 40 -> "ве"
                this % 10 == 1 -> "ше"
                this % 10 == 2 -> "ге"
                this % 10 == 3 -> "тє"
                this % 10 in 7..8 -> "ме"
                else -> "те"
            }
            return "$this-$ending"
        }

        fun Int.formatPoints(): String = plural("бал", "бали", "балів")

        fun Int.formatAnswers(): String = plural("відповідь", "відповіді", "відповідей")

        fun Int.formatTasks(): String = plural("завдання", "завдання", "завдань")

        fun Int.formatLessons(): String = plural("урок", "уроки", "уроків")

        fun Int.formatNotes(): String = plural("запис", "записи", "записів")

        fun Int.formatTests(): String = plural("тест", "тести", "тестів")

        fun Int.formatWords(): String = plural("слово", "слова", "слів")

        fun Int.formatQuestions(): String = plural("запитання", "запитання", "запитань")

        fun Int.formatSlides(): String = plural("слайд", "слайди", "слайдів")

        /** Not after a verb: 1 зірка, but [formatStars] is for "отримати 1 зірку". */
        fun Int.formatStarsCount(): String = plural("зірка", "зірки", "зірок")

        fun Fragment.showBottomSheetDialog(dialog: BottomSheetDialogFragment) {
            activity?.let { a ->
                (a as? AppCompatActivity?)?.showBottomSheetDialog(dialog)
            }
        }

        fun AppCompatActivity.showBottomSheetDialog(dialog: BottomSheetDialogFragment) {
            runCatching {
                if (supportFragmentManager.isDestroyed) return
                if (supportFragmentManager.findFragmentByTag(dialog.tag) != null) return
                if (dialog.isAdded) return
                dialog.show(supportFragmentManager, dialog.tag)
            }
        }

        // RecyclerView lays out and recycles its items itself: when a transition moves them
        // at the same time, it crashes with "Tmp detached view should be removed"
        fun ViewGroup.animateChanges() {
            TransitionManager.beginDelayedTransition(
                this,
                AutoTransition().excludeChildren(RecyclerView::class.java, true)
            )
        }

        fun ViewGroup.show() {
            // A fade-out that still runs would hide the view at its end
            TransitionManager.endTransitions(this)
            animateChanges()
            visibility = View.VISIBLE
        }

        fun ViewGroup.hide() {
            animateChanges()
            visibility = View.GONE
        }

    }
}
