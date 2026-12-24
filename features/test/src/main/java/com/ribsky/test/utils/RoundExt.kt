package com.ribsky.test.utils

import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadAvatar
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.test.databinding.ViewBlitzPlaceBinding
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

/** The record is the own one from the phone: the ranking may be a few seconds behind it. */
fun ViewBlitzPlaceBinding.show(place: BlitzPlace, record: Int) {
    val number = place.place?.toString() ?: "$LAST_PLACE+"
    tvPlace.text = number
    tvPlaceRecord.text = "$record"
    ivAvatar.loadAvatar(place.image)
    val nextPlace = place.nextPlace
    tvNextPlace.text = when {
        place.place == 1 || nextPlace == null -> "Ти на першому місці! \uD83E\uDD47"
        else -> "До $nextPlace-го місця ще ${place.missing.formatAnswers()}"
    }
    cardPlace.contentDescription = if (place.place == null) {
        "Ти поки нижче $LAST_PLACE-го місця, рекорд — ${record.formatAnswers()}"
    } else {
        "Твоє місце — $number, рекорд — ${record.formatAnswers()}"
    }
}

// The ranking shows so many people
private const val LAST_PLACE = 100

private const val PERCENT_SIZE = 14f
