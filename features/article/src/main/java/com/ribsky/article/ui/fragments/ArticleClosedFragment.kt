package com.ribsky.article.ui.fragments

import androidx.core.text.parseAsHtml
import com.ribsky.article.databinding.FragmentArticleClosedBinding
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import dev.chrisbanes.insetter.applyInsetter
import org.koin.androidx.viewmodel.ext.android.viewModel

/** The first slide that is only for Premium: the text can be seen but not read. */
class ArticleClosedFragment :
    BaseArticleFragment<FragmentArticleClosedBinding>(FragmentArticleClosedBinding::inflate) {

    override val viewModel: BaseArticleViewModel by viewModel()

    override val content get() = listOf(binding.blurredText)

    override fun initView(): Unit = with(binding) {
        root.setBackgroundColor(background)
        blurredText.setText(text.orEmpty().parseAsHtml())
        guideline.applyInsetter { type(statusBars = true) { padding() } }
    }
}
