package com.ribsky.common.utils.ext

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat

class KeyboardExt {

    companion object {

        /**
         * The bottom of the screen goes up and down together with the keyboard, not in one jump.
         *
         * @param root its paddings are the system bars and the keyboard, so it must not have fitsSystemWindows
         */
        fun Activity.followKeyboard(root: View) {
            // Before Android 15 the system moves the screen by itself, and at once
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val follower = KeyboardFollower(root)
            ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
                follower.onInsets(insets)
                insets
            }
            ViewCompat.setWindowInsetsAnimationCallback(root, follower)
        }
    }

    private class KeyboardFollower(private val root: View) :
        WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_STOP) {

        private var isMoving = false
        private var lastInsets: WindowInsetsCompat? = null

        // The system tells the final place first and only then moves the keyboard
        fun onInsets(insets: WindowInsetsCompat) {
            lastInsets = insets
            if (!isMoving) show(insets)
        }

        override fun onPrepare(animation: WindowInsetsAnimationCompat) {
            if (animation.isKeyboard) isMoving = true
        }

        override fun onProgress(
            insets: WindowInsetsCompat,
            runningAnimations: MutableList<WindowInsetsAnimationCompat>,
        ): WindowInsetsCompat {
            if (isMoving) show(insets)
            return insets
        }

        override fun onEnd(animation: WindowInsetsAnimationCompat) {
            if (!animation.isKeyboard) return
            isMoving = false
            lastInsets?.let(::show)
        }

        private fun show(insets: WindowInsetsCompat) {
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            root.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
        }

        private val WindowInsetsAnimationCompat.isKeyboard
            get() = typeMask and WindowInsetsCompat.Type.ime() != 0
    }
}
