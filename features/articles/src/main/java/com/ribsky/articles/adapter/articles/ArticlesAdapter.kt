package com.ribsky.articles.adapter.articles

import androidx.core.view.isGone
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.articles.databinding.ItemArticleBinding
import com.ribsky.articles.model.ArticleItem
import com.ribsky.common.R
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.article.BaseArticleModel
import org.koin.java.KoinJavaComponent.inject

class ArticlesAdapter(private val onClick: (BaseArticleModel) -> Unit) :
    BindingAdapter<ArticleItem, ItemArticleBinding>(
        ItemArticleBinding::inflate,
        itemCallback({ it.article.id }, { listOf(it.isRead, it.article.name, it.article.image, it.article.hasPrem) })
    ) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    override fun ItemArticleBinding.bind(item: ArticleItem) {
        val article = item.article
        root.onTap { onClick(article) }
        tvTitle.text = article.name
        imageView.loadImage(storage.getReferenceFromUrl(article.image)) {
            error(R.drawable.placeholder)
            placeholder(commonDrawable.placeholder_content)
        }
        ivRead.isGone = !item.isRead
        ivPrem.isGone = !article.hasPrem
        ivDev.isGone = !article.isInProgress()
    }
}
