package com.ribsky.settings.adapter.library

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.settings.databinding.ItemLibraryBinding
import com.ribsky.settings.model.LibraryModel

class LibraryAdapter :
    BindingAdapter<LibraryModel, ItemLibraryBinding>(
        ItemLibraryBinding::inflate,
        itemCallback({ it.name })
    ) {

    override fun ItemLibraryBinding.bind(item: LibraryModel) {
        tvName.text = item.name
        tvDescription.text = item.description
    }
}
