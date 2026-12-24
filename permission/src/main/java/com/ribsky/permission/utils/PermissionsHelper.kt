package com.ribsky.permission.utils

import androidx.appcompat.app.AppCompatActivity
import com.fondesa.kpermissions.PermissionStatus
import com.fondesa.kpermissions.allGranted
import com.fondesa.kpermissions.extension.checkPermissionsStatus
import com.fondesa.kpermissions.extension.permissionsBuilder
import com.fondesa.kpermissions.extension.send

class PermissionsHelper {

    companion object {

        fun AppCompatActivity.hasPermissions(permissions: List<String>): Boolean =
            checkPermissionsStatus(permissions).allGranted()

        fun AppCompatActivity.requestPermissions(
            permissions: List<String>,
            callback: (List<PermissionStatus>) -> Unit,
        ) {
            permissionsBuilder(permissions).build().send { callback(it) }
        }
    }
}
