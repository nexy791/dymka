package com.ribsky.lessons.ui.sheets

import androidx.fragment.app.Fragment
import com.ribsky.analytics.Analytics
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.lessons.adapter.sheets.SheetsAdapter
import com.ribsky.navigation.features.ArticleNavigation
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/** The cards with the cheat sheets of a topic. Without them the list looks as before. */
fun Fragment.createSheetsAdapter(paragraphId: String): SheetsAdapter {
    val viewModel: SheetsViewModel by viewModel()
    val internetManager: InternetManager by inject()
    val articleNavigation: ArticleNavigation by inject()

    val adapter = SheetsAdapter { article ->
        if (internetManager.isOnline() || viewModel.isFileExists(article.content)) {
            Analytics.logEvent(Analytics.Event.ARTICLE_FROM_TOPIC)
            articleNavigation.navigate(requireContext(), ArticleNavigation.Params(article.id))
        } else {
            showConnectionError()
        }
    }
    viewModel.getSheets(paragraphId)
    viewModel.sheets.observe(viewLifecycleOwner) { adapter.submitList(it) }
    return adapter
}
