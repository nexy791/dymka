package com.ribsky.dialogs.factory.error

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.ribsky.analytics.Analytics
import com.ribsky.dialogs.base.DialogFactory
import com.ribsky.dialogs.base.FullScreenDialog
import com.ribsky.domain.exceptions.Exceptions
import org.koin.java.KoinJavaComponent.inject

/** With [onRetry] the main button does again what has failed, without it the button only closes the screen. */
class ErrorFactory(
    private val message: String,
    private val error: Throwable? = null,
    private val onRetry: (() -> Unit)? = null,
    private val onDismiss: () -> Unit = {},
) : DialogFactory {

    private val crashlytics: FirebaseCrashlytics by inject(FirebaseCrashlytics::class.java)

    override fun createDialog(): FullScreenDialog = FullScreenDialog.create {
        Analytics.logEvent(Analytics.Event.ERROR)
        crashlytics.recordException(error ?: Exception(message))
        title = funnyErrors.random()
        description = message
        // Only the support needs the technical text
        details = error?.toString() ?: message
        onRetry = this@ErrorFactory.onRetry?.let { retry ->
            {
                Analytics.logEvent(Analytics.Event.ERROR_RETRY)
                retry()
            }
        }
        onDismiss = this@ErrorFactory.onDismiss
    }

    companion object {
        private val funnyErrors =
            listOf(
                "От халепа! \uD83D\uDE3F",
                "Ну як так! \uD83D\uDC08\u200D⬛",
                "Я заплутався! \uD83D\uDE48",
                "Що це було? \uD83D\uDC7B",
                "От я нестелепа! \uD83D\uDE40",
            )

        private const val DEFAULT_TEXT = "Щось пішло не так. Спробуй ще раз, прогрес не зник"
        private const val CONNECTION_TEXT = "Перевір підключення до інтернету та спробуй ще раз"

        /** The texts of the app are in Ukrainian, everything else is for developers. */
        internal fun getText(error: Throwable?): String {
            val text = error?.message.orEmpty()
            return when {
                error is Exceptions.NoInternetException -> CONNECTION_TEXT
                text.any { it in 'а'..'я' } -> text
                else -> DEFAULT_TEXT
            }
        }

        fun AppCompatActivity.showErrorDialog(
            message: String,
            error: Throwable? = null,
            onRetry: (() -> Unit)? = null,
            onDismiss: () -> Unit = {},
        ) {
            if (supportFragmentManager.isDestroyed) return
            runCatching {
                ErrorFactory(message, error, onRetry, onDismiss).createDialog().show(supportFragmentManager, "error")
            }
        }

        fun AppCompatActivity.showErrorDialog(
            error: Throwable?,
            onRetry: (() -> Unit)? = null,
            onDismiss: () -> Unit = {},
        ) = showErrorDialog(getText(error), error, onRetry, onDismiss)

        fun Fragment.showErrorDialog(
            message: String,
            error: Throwable? = null,
            onRetry: (() -> Unit)? = null,
            onDismiss: () -> Unit = {},
        ) {
            (activity as? AppCompatActivity)?.showErrorDialog(message, error, onRetry, onDismiss)
        }

        // Without the data there is nothing to do on the screen
        fun Fragment.showErrorAndGoBack(error: Throwable?, onRetry: (() -> Unit)? = null) =
            showErrorDialog(getText(error), error, onRetry) { findNavController().navigateUp() }

        fun DialogFragment.showErrorAndDismiss(error: Throwable?, onRetry: (() -> Unit)? = null) =
            showErrorDialog(getText(error), error, onRetry) { dismiss() }

        fun AppCompatActivity.showErrorAndFinish(error: Throwable?, onRetry: (() -> Unit)? = null) =
            showErrorDialog(error, onRetry) { finish() }
    }
}
