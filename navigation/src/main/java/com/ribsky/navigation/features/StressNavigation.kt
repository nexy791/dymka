package com.ribsky.navigation.features

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.ribsky.navigation.base.NavigationWithResult

/** Gives back [TestNavigation.Result]. */
interface StressNavigation : NavigationWithResult<Context, ActivityResultLauncher<Intent>>
