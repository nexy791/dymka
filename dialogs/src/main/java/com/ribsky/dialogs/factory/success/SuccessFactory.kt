package com.ribsky.dialogs.factory.success

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.LargeImageDialog
import com.ribsky.dialogs.base.LargeImageDialog.Companion.negativeButton
import com.ribsky.dialogs.base.LargeImageDialog.Companion.positiveButton

/**
 * @param onNextLesson null after the last lesson
 * @param review null when there were no mistakes
 */
class SuccessFactory(
    private val onNextLesson: (() -> Unit)? = null,
    private val review: ReviewAction? = null,
    private var onDismiss: (() -> Unit),
) : DialogFactory {

    override fun createDialog(): LargeImageDialog = LargeImageDialog.create {
        Analytics.logEvent(Analytics.Event.END_LESSON)
        playSound(commonRaw.sound_end)
        title = "Так тримати! \uD83D\uDCDA"
        description = "Урок успішно пройдено.\nВітаю з новими знаннями!"
        image = commonDrawable.cat_book

        actions = listOfNotNull(review?.toButton())
        positiveButton {
            text = if (onNextLesson != null) "Наступний урок" else "Продовжити"
            callback = onNextLesson
        }
        if (onNextLesson != null) {
            negativeButton {
                text = "Закрити"
            }
        }
        onDismiss = this@SuccessFactory.onDismiss
    }
}
