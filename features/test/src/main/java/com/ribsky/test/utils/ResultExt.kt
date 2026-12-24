package com.ribsky.test.utils

import android.app.Activity
import android.content.Intent
import com.ribsky.navigation.features.TestNavigation

fun Activity.finishWithResult(result: TestNavigation.Result) {
    setResult(Activity.RESULT_OK, Intent().putExtra(TestNavigation.KEY_TEST_RESULT, result))
    finish()
}
