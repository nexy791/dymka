package com.ribsky.permission.manager

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.fondesa.kpermissions.allGranted
import com.fondesa.kpermissions.anyPermanentlyDenied
import com.ribsky.permission.permissions.base.PermissionChecker
import com.ribsky.permission.utils.PermissionsHelper.Companion.hasPermissions
import com.ribsky.permission.utils.PermissionsHelper.Companion.requestPermissions

class PermissionManagerImpl(
    private val activity: AppCompatActivity,
    private val permissionChecker: PermissionChecker,
) : PermissionManager {

    // kpermissions reports a permanent denial only in the result of a request, not in a status check.
    private var isBlocked = false

    override fun hasPermissions(): Boolean =
        activity.hasPermissions(permissionChecker.permissions)

    override fun hasBlockedPermissions(): Boolean = isBlocked && !hasPermissions()

    override fun requestPermission(callback: PermissionManager.PermissionCallback?) {
        if (hasPermissions()) {
            callback?.onPermissionGranted()
            return
        }
        activity.requestPermissions(permissionChecker.permissions) { result ->
            isBlocked = result.anyPermanentlyDenied()
            if (result.allGranted()) {
                callback?.onPermissionGranted()
            } else {
                callback?.onPermissionDenied()
            }
        }
    }

    override fun openAppSettings() {
        Toast.makeText(activity, "Надай дозволи", Toast.LENGTH_SHORT).show()
        activity.startActivity(
            Intent.createChooser(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", activity.packageName, null)
                },
                ""
            )
        )
    }
}
