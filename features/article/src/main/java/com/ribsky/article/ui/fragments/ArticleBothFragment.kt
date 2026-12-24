package com.ribsky.article.ui.fragments

import com.ribsky.article.databinding.FragmentArticleBothBinding
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleBothFragment :
    BaseArticleFragment<FragmentArticleBothBinding>(FragmentArticleBothBinding::inflate) {

    override val viewModel: BaseArticleViewModel by viewModel()

    override val content get() = listOf(binding.text, binding.imageView)

    override fun initView() = with(binding) {
        initPage(text, guideline, guideline2)
        imageView.loadImage(storage.getReferenceFromUrl(image.orEmpty())) {
            // A cheat sheet has words up to its edges
            fitCenter()
            error(commonDrawable.placeholder)
        }
    }
}
