package com.ribsky.tests.adapter.test

import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.tests.databinding.ItemTestBinding
import com.ribsky.tests.model.TestModel
import org.koin.java.KoinJavaComponent

class TestAdapter(private val onClick: (TestModel) -> Unit) :
    BindingAdapter<TestModel, ItemTestBinding>(ItemTestBinding::inflate, itemCallback({ it.id })) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    override fun ItemTestBinding.bind(item: TestModel) {
        root.onTap {
            onClick(item)
        }
        tvTitle.text = item.title
        root.setSpokenState(
            when {
                item.isInProgress() -> "У розробці"
                !item.isActive -> "Заблоковано"
                else -> null
            }
        )
        if (!item.isInProgress()) {
            icNext.loadImage(
                when (item.isActive) {
                    true -> commonDrawable.ic_round_navigate_next_24
                    false -> commonDrawable.ic_outline_lock_24
                }
            )
        } else {
            icNext.loadImage(commonDrawable.ic_outline_draw_24)
        }
        item.showIcon(storage, tvIcon, image, item.isActive)
    }
}
