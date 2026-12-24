package com.ribsky.article.ui.fragments

import com.google.firebase.storage.StorageReference
import com.ribsky.article.databinding.FragmentArticleImageBinding
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleImageFragment :
    BaseArticleFragment<FragmentArticleImageBinding>(FragmentArticleImageBinding::inflate) {

    override val viewModel: BaseArticleViewModel by viewModel()

    override val content get() = listOf(binding.image, binding.title)

    override fun initView() = with(binding) {
        initPage(title, guideline, guideline2)
        image.loadImage(getReference()) {
            // A cheat sheet has words up to its edges
            fitCenter()
            error(commonDrawable.placeholder)
        }
    }

    private fun getReference(): StorageReference {
        val url = image.orEmpty()
        return if ("://" in url) storage.getReferenceFromUrl(url) else storage.getReference(url)
    }
}
