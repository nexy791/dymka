package com.ribsky.dialogs.factory.success

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPoints
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.LargeImageDialog
import com.ribsky.dialogs.base.LargeImageDialog.Companion.positiveButton

/**
 * @param review null when there were no mistakes
 */
class SuccessFactoryTest(
    private val count: Int,
    private val review: ReviewAction? = null,
    private var onDismiss: (() -> Unit),
) : DialogFactory {

    override fun createDialog(): LargeImageDialog = LargeImageDialog.create {
        if (count > 0) {
            Analytics.logEvent(Analytics.Event.END_TEST)
            playSound(commonRaw.sound_end)
            counter = LargeImageDialog.Counter(count) { "+${it.formatPoints()}! \uD83D\uDCDA" }
            isCelebration = review == null
            description = "Вітаю, ти отримав ${count.formatPoints()} за правильні відповіді!"
            image = commonDrawable.cat_book
        } else {
            title = "Цього разу без балів"
            description = "Нічого страшного! Розберемо помилки, і наступного разу вийде краще"
            image = commonDrawable.cat_time
        }

        actions = listOfNotNull(review?.toButton())
        positiveButton {
            text = "Продовжити"
        }
        onDismiss = this@SuccessFactoryTest.onDismiss
    }
}
