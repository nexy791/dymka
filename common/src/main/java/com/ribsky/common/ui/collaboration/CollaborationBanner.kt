package com.ribsky.common.ui.collaboration

import android.view.View
import android.widget.Button
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.ribsky.common.databinding.ItemCollaborationBinding
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

/** The banner that opens the screen about working together. */
fun ItemCollaborationBinding.onOpen(action: () -> Unit) {
    ViewCompat.setAccessibilityDelegate(root, buttonAccess)
    root.onTap { action() }
}

// TalkBack reads the whole banner as one button
private val buttonAccess = object : AccessibilityDelegateCompat() {
    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
        super.onInitializeAccessibilityNodeInfo(host, info)
        info.className = Button::class.java.name
    }
}
