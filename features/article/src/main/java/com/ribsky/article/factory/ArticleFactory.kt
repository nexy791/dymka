package com.ribsky.article.factory

import com.ribsky.article.ui.fragments.ArticleBothFragment
import com.ribsky.article.ui.fragments.ArticleClosedFragment
import com.ribsky.article.ui.fragments.ArticleImageFragment
import com.ribsky.article.ui.fragments.ArticleTextFragment
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleFragment.Companion.withPage
import com.ribsky.domain.model.article.slider.BaseSliderModel

class ArticleFactory {

    companion object {

        fun createArticleFragment(item: BaseSliderModel.BaseSliderType?): BaseArticleFragment<*>? {
            return when (item) {
                is BaseSliderModel.BaseSliderType.Both -> ArticleBothFragment().withPage(item.text, item.background, item.image)
                is BaseSliderModel.BaseSliderType.Image -> ArticleImageFragment().withPage(item.text, item.background, item.image)
                is BaseSliderModel.BaseSliderType.Text -> ArticleTextFragment().withPage(item.text, item.background)
                else -> null
            }
        }

        fun createClosedFragment(item: BaseSliderModel.BaseSliderType?): BaseArticleFragment<*> =
            ArticleClosedFragment().withPage(item?.text, item?.background)

    }

}
