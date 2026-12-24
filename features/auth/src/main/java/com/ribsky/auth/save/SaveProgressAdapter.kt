package com.ribsky.auth.save

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.auth.R
import com.ribsky.auth.databinding.ItemSaveProgressBinding
import com.ribsky.common.ui.recycler.BindingHolder
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

/** The banner that asks a guest to link a Google account. The main screen and the settings show the same one. */
class SaveProgressAdapter(private val onClick: () -> Unit) :
    RecyclerView.Adapter<BindingHolder<ItemSaveProgressBinding>>() {

    var isShown = false
        set(value) {
            if (field == value) return
            field = value
            if (value) notifyItemInserted(0) else notifyItemRemoved(0)
        }

    override fun getItemCount(): Int = if (isShown) 1 else 0

    override fun getItemViewType(position: Int): Int = R.layout.item_save_progress

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder<ItemSaveProgressBinding> =
        BindingHolder(parent.inflateItem(ItemSaveProgressBinding::inflate))

    override fun onBindViewHolder(holder: BindingHolder<ItemSaveProgressBinding>, position: Int) = with(holder.binding) {
        root.onTap { onClick() }
        btnSave.onTap { onClick() }
    }
}
