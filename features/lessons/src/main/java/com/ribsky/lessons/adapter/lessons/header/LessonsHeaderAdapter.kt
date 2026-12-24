package com.ribsky.lessons.adapter.lessons.header

import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.lessons.databinding.ItemLessonHeaderBinding
import org.koin.java.KoinJavaComponent.inject

class LessonsHeaderAdapter(private val onClick: () -> Unit) :
    BindingAdapter<BaseParagraphModel, ItemLessonHeaderBinding>(
        ItemLessonHeaderBinding::inflate,
        itemCallback({ it.id })
    ) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    override fun ItemLessonHeaderBinding.bind(item: BaseParagraphModel) {
        root.onTap { onClick() }
        circularProgressBar.setProgressWithAnimation(item.percent)
        circularProgressBar.contentDescription = "Пройдено ${item.percent.toInt()}%"
        tvTitle.text = item.name
        tvDescription.text = item.description
        imageView.loadImage(storage.getReferenceFromUrl(item.image)) {
            placeholder(commonDrawable.placeholder_content)
        }
    }
}
