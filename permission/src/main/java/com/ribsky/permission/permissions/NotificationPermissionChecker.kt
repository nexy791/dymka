package com.ribsky.permission.permissions

import android.Manifest
import android.os.Build
import com.ribsky.permission.permissions.base.PermissionChecker

class NotificationPermissionChecker : PermissionChecker {

    /** Before Android 13 notifications need no runtime permission, so there is nothing to request. */
    override val permissions: List<String>
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
}
