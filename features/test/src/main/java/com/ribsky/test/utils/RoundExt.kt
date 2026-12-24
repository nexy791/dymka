package com.ribsky.test.utils

import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.test.databinding.ViewRoundBinding

/** Nothing is shown before the first round. */
fun ViewRoundBinding.showRecord(record: Int) {
    cardProgress.isVisible = record > 0
    cardProgress.setCardBackgroundColor(root.context.color(commonColor.stars_background))
    cardProgress.strokeWidth = 0
    progressLearned.isInvisible = true
    tvProgressIcon.text = "\uD83C\uDFC6"
    tvProgressTitle.text = "Твій рекорд"
    tvProgress.text = record.formatAnswers()
}

fun ViewRoundBinding.showLearned(learnedCount: Int, totalCount: Int) {
    progressLearned.max = totalCount
    progressLearned.setProgressCompat(learnedCount, true)
    tvProgressIcon.text = "${learnedCount * 100 / totalCount.coerceAtLeast(1)}%"
    tvProgressIcon.textSize = PERCENT_SIZE
    tvProgressTitle.text = "Вивчено слів"
    tvProgress.text = "$learnedCount з $totalCount"
}

private const val PERCENT_SIZE = 14f
