package com.ribsky.auth.save

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.auth.R
import com.ribsky.auth.databinding.ItemSaveProgressBinding
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

/** The banner that asks a guest to link a Google account. The main screen and the settings show the same one. */
class SaveProgressAdapter(private val onClick: () -> Unit) :
    RecyclerView.Adapter<SaveProgressAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSaveProgressBinding) : RecyclerView.ViewHolder(binding.root)

    var isShown = false
        set(value) {
            if (field == value) return
            field = value
            if (value) notifyItemInserted(0) else notifyItemRemoved(0)
        }

    override fun getItemCount(): Int = if (isShown) 1 else 0

    override fun getItemViewType(position: Int): Int = R.layout.item_save_progress

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemSaveProgressBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = with(holder.binding) {
        root.onTap { onClick() }
        btnSave.onTap { onClick() }
    }
}
