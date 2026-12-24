package com.ribsky.lessons.adapter.lessons.item

import androidx.core.view.isGone
import com.google.android.material.button.MaterialButton
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.getInitials
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.lessons.databinding.ItemLessonBinding

class LessonsAdapter(private val onClick: (BaseLessonModel) -> Unit) :
    BindingAdapter<BaseLessonModel, ItemLessonBinding>(
        ItemLessonBinding::inflate,
        itemCallback({ it.id })
    ) {

    override fun ItemLessonBinding.bind(item: BaseLessonModel) {
        root.onTap { onClick(item) }
        imageView.avatarInitials = getInitials(item.name)
        tvTitle.text = item.name
        tvDescription.text = item.description
        btnChecked.updateState(item.isDone)
        btnPrem.isGone = !item.hasPrem
        btnDev.isGone = !item.isInProgress()
        ratingBar.apply {
            stars = item.stars
            isGone = item.isInProgress()
        }
    }

    private fun MaterialButton.updateState(isDone: Boolean) {
        if (isDone) {
            text = "Пройдено"
            setIconResource(commonDrawable.ic_round_check_circle_outline_24)
        } else {
            text = "Не пройдено"
            icon = null
        }
    }
}
