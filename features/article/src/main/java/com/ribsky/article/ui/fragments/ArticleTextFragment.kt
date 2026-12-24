package com.ribsky.article.ui.fragments

import com.ribsky.article.databinding.FragmentArticleTextBinding
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleTextFragment :
    BaseArticleFragment<FragmentArticleTextBinding>(FragmentArticleTextBinding::inflate) {

    override val viewModel: BaseArticleViewModel by viewModel()

    override val content get() = listOf(binding.text)

    override fun initView() = with(binding) {
        initPage(text, guideline, guideline2)
    }
}
