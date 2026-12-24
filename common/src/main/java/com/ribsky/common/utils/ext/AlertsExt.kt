package com.ribsky.common.utils.ext

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.TapExt.Companion.onAlertTap

class AlertsExt {

    companion object {

        // The server and the store may answer after the screen is closed, a dialog would crash there
        private val Context.isClosed: Boolean
            get() = this is Activity && (isFinishing || isDestroyed)

        fun Context.showAlert(
            title: String,
            message: String,
            positiveButton: String,
            negativeButton: String,
            positiveAction: () -> Unit,
            negativeAction: () -> Unit,
            cancelable: Boolean = true,
        ) {
            if (isClosed) return
            MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveButton, onAlertTap { positiveAction() })
                .setNegativeButton(negativeButton, onAlertTap { negativeAction() })
                .setCancelable(cancelable)
                .show()
        }

        fun Context.showChoiceAlert(
            title: String,
            items: List<String>,
            selectedIndex: Int,
            onSelected: (Int) -> Unit,
        ) {
            if (isClosed) return
            MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setSingleChoiceItems(items.toTypedArray(), selectedIndex) { dialog, index ->
                    onAlertTap().onClick(dialog, index)
                    dialog.dismiss()
                    onSelected(index)
                }
                .setNegativeButton("Скасувати", onAlertTap())
                .show()
                .listView.isSoundEffectsEnabled = false
        }

        /** An answer of the model, it goes away from the screen after the report. */
        fun Context.showAnswerReportAlert(onReport: () -> Unit) = showAlert(
            title = "Поскаржитись на відповідь?",
            message = "Повідом нам, якщо вона порушує правила, ображає або містить помилку. Ми її перевіримо, а з екрана вона зникне",
            positiveButton = "Надіслати скаргу",
            positiveAction = onReport,
            negativeButton = "Скасувати",
            negativeAction = {}
        )

        fun Context.showReportResult(
            isSent: Boolean,
            emailSubject: String,
            emailText: String,
            retry: () -> Unit,
        ) {
            if (isSent) {
                Toast.makeText(this, "Дякуємо, скаргу надіслано", Toast.LENGTH_SHORT).show()
                return
            }
            showAlert(
                title = "Не вдалося надіслати скаргу",
                message = "Перевір підключення до інтернету та спробуй ще раз або напиши нам на пошту",
                positiveButton = "Спробувати ще раз",
                positiveAction = retry,
                negativeButton = "Написати",
                negativeAction = { sendEmail(subject = emailSubject, text = emailText) },
            )
        }

        fun Context.showGuestStartAlert(onStart: () -> Unit) = showAlert(
            title = "Увійти як гість?",
            message = "Якщо вийти з гостьового акаунта або видалити застосунок, увесь прогрес зникне назавжди.\n\n" +
                "Щоб зберегти його, прив’яжи акаунт у налаштуваннях. Це можна зробити будь-коли",
            positiveButton = "Увійти",
            positiveAction = onStart,
            negativeButton = "Назад",
            negativeAction = {},
        )

        fun Context.showGuestExitAlert(
            onExit: () -> Unit,
            onStay: () -> Unit = {},
        ) = showAlert(
            title = "Вийти з гостьового акаунта?",
            message = "Ти користуєшся dymka як гість. Після виходу ми видалимо цей акаунт і весь прогрес: " +
                "уроки, зірочки, бали, дні поспіль, збережені слова та конспект.\n\n" +
                "Щоб зберегти його, залишся та прив’яжи акаунт у налаштуваннях",
            positiveButton = "Залишитися",
            positiveAction = onStay,
            negativeButton = "Вийти",
            negativeAction = onExit,
            cancelable = false,
        )

        /** The account of a guest could not be deleted, so the guest is still signed in. */
        fun Context.showGuestExitError(
            onRetry: () -> Unit,
            onCancel: () -> Unit = {},
        ) = showAlert(
            title = "Не вдалося вийти",
            message = "Разом із виходом ми видаляємо акаунт гостя, а для цього потрібен інтернет. " +
                "Перевір підключення та спробуй ще раз",
            positiveButton = "Спробувати ще раз",
            positiveAction = onRetry,
            negativeButton = "Скасувати",
            negativeAction = onCancel,
            cancelable = false,
        )

        fun Context.showExitAlert(
            positiveAction: () -> Unit,
            negativeAction: () -> Unit,
            onDismiss: () -> Unit = {},
        ) {
            if (isClosed) return
            MaterialAlertDialogBuilder(this)
                .setTitle("Вихід")
                .setMessage("Ти дійсно хочеш вийти?")
                .setPositiveButton("Вийти", onAlertTap { positiveAction() })
                .setNegativeButton("Відхилити", onAlertTap { negativeAction() })
                .setOnDismissListener { onDismiss() }
                .setCancelable(true)
                .show()
        }
    }
}
