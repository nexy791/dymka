package com.ribsky.tests.adapter.test

import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.tests.databinding.ItemTestBinding
import com.ribsky.tests.model.TestModel
import org.koin.java.KoinJavaComponent

class TestViewHolder(private val binding: ItemTestBinding) :
    RecyclerView.ViewHolder(binding.root) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)
    fun bind(
        item: TestModel,
        onClickListener: TestAdapter.OnClickListener,
    ) = with(binding) {
        root.onTap {
            onClickListener.onClick(item)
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
        tvIcon.loadImage(storage.getReferenceFromUrl(item.image)) {
            placeholder(null)
            error(null)
        }
        if (item.isActive) {
            tvIcon.setColorFilter(
                item.getPrimaryColor().toColor(),
                PorterDuff.Mode.SRC_IN
            )
            image.setBackgroundColor(item.getBackgroundColor().toColor())
        } else {
            tvIcon.setColorFilter(
                "#989898".toColor(),
                PorterDuff.Mode.SRC_IN
            )
            image.setBackgroundColor(root.context.color(commonColor.placeholder))
        }
    }

    companion object {
        fun create(parent: ViewGroup): TestViewHolder {
            val binding = ItemTestBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return TestViewHolder(binding)
        }
    }
}
