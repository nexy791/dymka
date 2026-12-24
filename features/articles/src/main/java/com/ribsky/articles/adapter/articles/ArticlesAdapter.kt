package com.ribsky.articles.adapter.articles

import androidx.core.view.isGone
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.articles.databinding.ItemArticleBinding
import com.ribsky.common.R
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.article.BaseArticleModel
import org.koin.java.KoinJavaComponent.inject

class ArticlesAdapter(private val onClick: (BaseArticleModel) -> Unit) :
    BindingAdapter<BaseArticleModel, ItemArticleBinding>(
        ItemArticleBinding::inflate,
        itemCallback({ it }, { it.name })
    ) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    override fun ItemArticleBinding.bind(item: BaseArticleModel) {
        root.onTap { onClick(item) }
        tvTitle.text = item.name
        tvDescription.text = item.description
        imageView.loadImage(storage.getReferenceFromUrl(item.image)) {
            error(R.drawable.placeholder)
            placeholder(commonDrawable.placeholder_content)
        }
        btnPrem.isGone = !item.hasPrem
        btnDev.isGone = !item.isInProgress()
    }
}
