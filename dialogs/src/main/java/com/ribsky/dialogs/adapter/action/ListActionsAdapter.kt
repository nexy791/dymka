package com.ribsky.dialogs.adapter.action

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.base.ListDialog
import com.ribsky.dialogs.databinding.ItemDialogListBinding

class ListActionsAdapter(private val dismiss: () -> Unit) :
    BindingAdapter<ListDialog.Item, ItemDialogListBinding>(
        ItemDialogListBinding::inflate,
        itemCallback({ it })
    ) {

    override fun ItemDialogListBinding.bind(item: ListDialog.Item) {
        tvTitle.text = item.text
        root.onTap {
            item.callback?.invoke()
            dismiss()
        }
    }
}
