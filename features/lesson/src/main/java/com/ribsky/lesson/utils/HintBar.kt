package com.ribsky.lesson.utils

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import com.google.android.material.snackbar.Snackbar
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.lesson.databinding.ActivityLessonBinding
import com.ribsky.lesson.databinding.LayoutHintBinding
import com.ribsky.lesson.model.Hint

private const val HINT_TIME = 6_000

fun ActivityLessonBinding.createHintBar(hint: Hint): Snackbar {
    val snackbar = Snackbar.make(root, "", HINT_TIME)
    val bar = snackbar.view as ViewGroup
    val card = LayoutHintBinding.inflate(LayoutInflater.from(root.context), bar, false)
    bar.setBackgroundColor(Color.TRANSPARENT)
    bar.setPadding(0, 0, 0, 0)
    // The empty message of the bar itself would only make it higher
    bar.getChildAt(0).isGone = true
    bar.addView(card.root)
    with(card) {
        tvHint.text = hint.text.parseAsHtml()
        tvHint.updateSpokenStress()
        tvNote.isGone = !hint.isFree
        root.onTap { snackbar.dismiss() }
    }
    return snackbar
}
