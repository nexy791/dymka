package com.ribsky.settings.adapter.collaboration

import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.ui.recycler.BindingHolder
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.settings.databinding.ItemCollaborationBinding

/** The banner above the settings that opens the screen about working together. */
class CollaborationAdapter(private val onClick: () -> Unit) :
    RecyclerView.Adapter<BindingHolder<ItemCollaborationBinding>>() {

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder<ItemCollaborationBinding> =
        BindingHolder(parent.inflateItem(ItemCollaborationBinding::inflate)).apply {
            ViewCompat.setAccessibilityDelegate(binding.root, buttonAccess)
        }

    override fun onBindViewHolder(holder: BindingHolder<ItemCollaborationBinding>, position: Int) =
        holder.binding.root.onTap { onClick() }

    // TalkBack reads the whole banner as one button
    private val buttonAccess = object : AccessibilityDelegateCompat() {
        override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
            super.onInitializeAccessibilityNodeInfo(host, info)
            info.className = Button::class.java.name
        }
    }
}
