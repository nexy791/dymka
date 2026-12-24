package com.ribsky.dialogs.factory.success

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPoints
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.LargeImageDialog

/**
 * @param total all the answers, zero when they are not counted
 * @param review null when there were no mistakes
 * @param onOpenTest null when the test is open anyway
 */
class SuccessFactoryTest(
    private val count: Int,
    private val total: Int = 0,
    private val mistakes: List<ResultMistake> = emptyList(),
    private val review: ReviewAction? = null,
    private val onOpenTest: (() -> Unit)? = null,
    private val onDismiss: () -> Unit,
) : DialogFactory {

    override fun createDialog(): TestResultDialog {
        val hasPoints = count > 0
        if (hasPoints) {
            Analytics.logEvent(Analytics.Event.END_TEST)
            playSound(commonRaw.sound_end)
        }
        return TestResultDialog(
            TestResultDialog.Config(
                title = "Цього разу без балів",
                counter = if (hasPoints) LargeImageDialog.Counter(count, ::getTitle) else null,
                description = getDescription(),
                image = if (hasPoints) commonDrawable.cat_book else commonDrawable.cat_time,
                isCelebration = hasPoints && review == null,
                mistakesTitle = review?.title ?: "Варто повторити",
                mistakes = mistakes,
                review = review?.toButton(),
                onOpenTest = onOpenTest,
                onDismiss = onDismiss
            )
        )
    }

    private fun getTitle(points: Int): String {
        val share = if (total > 0) "$points з $total. " else ""
        return "$share+${points.formatPoints()}! \uD83D\uDCDA"
    }

    // The list with the mistakes speaks for itself
    private fun getDescription(): String? = when {
        count == 0 -> "Нічого страшного! Розберемо помилки, і наступного разу вийде краще"
        review != null -> null
        total > 0 -> "Жодної помилки, чудова робота!"
        else -> "Бали за правильні відповіді йдуть у твій рейтинг"
    }
}
