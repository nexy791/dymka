package com.ribsky.tests.adapter.test

import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.tests.databinding.ItemTestBinding
import com.ribsky.tests.model.TestModel
import com.ribsky.tests.model.TestsItem
import org.koin.java.KoinJavaComponent

class TestViewHolder(private val binding: ItemTestBinding) :
    RecyclerView.ViewHolder(binding.root) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    fun bind(item: TestsItem.Test, onClick: (TestModel) -> Unit) = with(binding) {
        val test = item.test
        root.onTap { onClick(test) }
        tvTitle.text = test.title
        root.setSpokenState(
            when {
                test.isInProgress() -> "У розробці"
                !test.isActive -> "Заблоковано"
                else -> null
            }
        )
        icNext.setImageResource(
            when {
                test.isInProgress() -> commonDrawable.ic_outline_draw_24
                test.isActive -> commonDrawable.ic_round_navigate_next_24
                else -> commonDrawable.ic_outline_lock_24
            }
        )
        test.showIcon(storage, tvIcon, image, test.isActive)
        tvShare.text = item.share?.let { "$it\u00A0% правильних" } ?: "Спробуй"
        progressShare.progress = item.share ?: 0
        // A closed test promises nothing: only one of them can be tried
        val isShareShown = !test.isInProgress() && (test.isActive || item.share != null)
        tvShare.isVisible = isShareShown
        progressShare.isVisible = isShareShown
    }
}
