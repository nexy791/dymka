package com.ribsky.lessons.adapter.sheets

import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.lessons.databinding.ItemSheetBinding
import org.koin.java.KoinJavaComponent.inject

/** The articles that are the cheat sheets of a topic. */
class SheetsAdapter(private val onClick: (BaseArticleModel) -> Unit) :
    BindingAdapter<BaseArticleModel, ItemSheetBinding>(ItemSheetBinding::inflate, itemCallback({ it.id }, { it.name })) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    override fun ItemSheetBinding.bind(item: BaseArticleModel) {
        root.onTap { onClick(item) }
        tvName.text = item.name
        ivCover.loadImage(storage.getReferenceFromUrl(item.image)) {
            error(commonDrawable.placeholder)
            placeholder(commonDrawable.placeholder_content)
        }
    }
}
