package com.ribsky.test.utils

import androidx.core.view.isVisible
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.test.databinding.ItemCheckBinding
import com.ribsky.test.model.CheckItem

fun ItemCheckBinding.show(item: CheckItem, storage: FirebaseStorage, onClick: (CheckItem) -> Unit) {
    root.onTap { onClick(item) }
    root.setSpokenState(
        when {
            item.isClosed -> "Не вибрано, потрібен Преміум"
            item.isChecked -> "Вибрано"
            else -> "Не вибрано"
        }
    )
    checkBox.isChecked = item.isChecked
    tvTitle.text = item.title
    tvDescription.text = item.description
    tvDescription.isVisible = item.description.isNotEmpty()
    ivPremium.isVisible = item.isClosed
    show(item.picture, storage)
}

private fun ItemCheckBinding.show(picture: CheckItem.Picture, storage: FirebaseStorage) {
    ivIcon.isVisible = picture is CheckItem.Picture.Test
    when (picture) {
        is CheckItem.Picture.Test -> {
            tvEmoji.text = null
            picture.test.showIcon(storage, ivIcon, image)
        }

        is CheckItem.Picture.Emoji -> {
            tvEmoji.text = picture.text
            image.setBackgroundColor(picture.background.toColor())
        }
    }
}
