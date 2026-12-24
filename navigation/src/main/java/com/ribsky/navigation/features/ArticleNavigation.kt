package com.ribsky.navigation.features

import android.content.Context
import android.view.View
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams

interface ArticleNavigation :
    NavigationWithParams<Context, ArticleNavigation.Params> {

    /** The article opens out of the [cover]. */
    data class Params(val articleId: String, val cover: View? = null) : Base.Params

    companion object {
        const val KEY_ARTICLE_ID = "articleId"
    }
}
