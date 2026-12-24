package com.ribsky.dialogs.factory.notification

import android.Manifest
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.ext.ActionExt.Companion.openNotificationSettings
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.permission.manager.PermissionManager
import com.ribsky.permission.manager.PermissionManagerImpl
import com.ribsky.permission.permissions.NotificationPermissionChecker

/** Asks to allow notifications when the daily goal is done: then it is clear what they are for. */
class ReminderOffer private constructor(private val activity: AppCompatActivity) {

    private val permissionManager = PermissionManagerImpl(activity, NotificationPermissionChecker())

    private fun show(onDone: () -> Unit) = activity.showBottomSheetDialog(
        NotificationPermissionFactory { isConfirmed ->
            if (isConfirmed) request(onDone = onDone) else onDone()
        }.createDialog()
    )

    private fun request(canOpenSettings: Boolean = true, onDone: () -> Unit) {
        val isRationaleShown =
            activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        permissionManager.requestPermission(object : PermissionManager.PermissionCallback {
            override fun onPermissionGranted() {
                Analytics.logEvent(Analytics.Event.NOTIFICATION_PERMISSION_GRANTED)
                onDone()
            }

            override fun onPermissionDenied() {
                Analytics.logEvent(Analytics.Event.NOTIFICATION_PERMISSION_DENIED)
                // The system showed no dialog, so only the settings can help
                if (canOpenSettings && !isRationaleShown && permissionManager.hasBlockedPermissions()) {
                    permissionManager.openAppSettings()
                }
                onDone()
            }
        })
    }

    companion object {

        /** For a switch in the settings: the user has already said yes, so only the system asks. */
        fun AppCompatActivity.allowNotifications(onDone: () -> Unit) {
            val offer = ReminderOffer(this)
            when {
                NotificationManagerCompat.from(this).areNotificationsEnabled() -> onDone()
                offer.permissionManager.hasPermissions() -> openNotificationSettings()
                else -> offer.request(onDone = onDone)
            }
        }

        /** False before Android 13: there notifications need no permission. */
        fun AppCompatActivity.hasToAskForNotifications(): Boolean =
            !ReminderOffer(this).permissionManager.hasPermissions()

        /** For the first steps in the app: a "no" is just a "no" there, it does not lead to the settings. */
        fun AppCompatActivity.askForNotifications(onDone: () -> Unit) =
            ReminderOffer(this).request(canOpenSettings = false, onDone = onDone)

        /** [takeOffer] is asked only when the offer can really be shown. */
        fun Fragment.offerReminders(takeOffer: () -> Boolean, onDone: (isShown: Boolean) -> Unit) {
            // The dialog before this one also closes when the screen itself is closed
            val activity = activity as? AppCompatActivity ?: return
            if (!activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
            val offer = ReminderOffer(activity)
            if (!offer.permissionManager.hasPermissions() && takeOffer()) {
                offer.show { onDone(true) }
            } else {
                onDone(false)
            }
        }
    }
}
