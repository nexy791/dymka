package com.ribsky.test.adapter.check

import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.test.databinding.ItemCheckBinding
import com.ribsky.test.model.CheckItem
import com.ribsky.test.utils.show
import org.koin.java.KoinJavaComponent

class CheckAdapter(private val onClick: (CheckItem) -> Unit) : BindingAdapter<CheckItem, ItemCheckBinding>(
    ItemCheckBinding::inflate,
    // The row stays the same, so the mark appears smoothly
    itemCallback({ it.id }, payload = { _, _ -> Unit })
) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    override fun ItemCheckBinding.bind(item: CheckItem) = show(item, storage, onClick)
}
