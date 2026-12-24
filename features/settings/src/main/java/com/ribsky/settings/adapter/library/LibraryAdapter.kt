package com.ribsky.settings.adapter.library

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.settings.databinding.ItemLibraryBinding
import com.ribsky.settings.model.LibraryModel

class LibraryAdapter(private val onClick: (LibraryModel) -> Unit) :
    BindingAdapter<LibraryModel, ItemLibraryBinding>(
        ItemLibraryBinding::inflate,
        itemCallback({ it.name }, { it.url })
    ) {

    override fun ItemLibraryBinding.bind(item: LibraryModel) {
        root.onTap { onClick(item) }
        tvName.text = item.name
        tvDescription.text = item.description
    }
}
