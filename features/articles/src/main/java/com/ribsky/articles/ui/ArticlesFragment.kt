package com.ribsky.articles.ui

import android.content.res.Configuration
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.articles.R
import com.ribsky.articles.adapter.articles.ArticlesAdapter
import com.ribsky.articles.adapter.categories.CategoriesAdapter
import com.ribsky.articles.databinding.FragmentArticlesBinding
import com.ribsky.articles.dialogs.info.ArticleInfoDialog
import com.ribsky.articles.model.ArticleItem
import com.ribsky.articles.model.ArticleList
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.domain.model.article.BaseArticleModel
import com.ribsky.navigation.features.ArticleNavigation
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticlesFragment :
    BaseFragment<ArticlesViewModel, FragmentArticlesBinding>(FragmentArticlesBinding::inflate) {

    override val viewModel: ArticlesViewModel by viewModel()

    private val betaNavigation: BetaNavigation by inject()
    private val articleNavigation: ArticleNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()

    private var adapter: ArticlesAdapter? = null
    private var adapterCategories: CategoriesAdapter? = null

    private val internetManager: InternetManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateMarks()
    }

    // The screen of a tablet turns without a new fragment
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (view != null) (binding.recyclerView.layoutManager as GridLayoutManager).spanCount = columns
    }

    /** With a very big font the long words need more place. */
    private val columns: Int
        get() {
            val columns = resources.getInteger(R.integer.article_columns)
            return if (resources.configuration.fontScale < BIG_FONT) columns else columns - 1
        }

    override fun initView() {
        initAdapter()
        initRecyclerView()
    }

    private fun initAdapter() {
        adapter = ArticlesAdapter { article ->
            processArticleClick(article)
        }
        adapterCategories = CategoriesAdapter { category ->
            if (viewModel.isOpen(category)) viewModel.getArticlesByCategory(category)
            else showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(requireContext(), ShopSource.SAVED) })
        }
    }

    private fun initRecyclerView() {
        with(binding.recyclerView) {
            layoutManager = GridLayoutManager(requireActivity(), columns)
            adapter = this@ArticlesFragment.adapter
        }
        with(binding.rvCategories) {
            layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
            adapter = this@ArticlesFragment.adapterCategories
        }
    }

    // A notification asks for one story. It opens once, not every time the list is updated
    private fun openPickedArticle(articles: List<BaseArticleModel>) {
        val id = arguments?.getString(ArticleNavigation.KEY_ARTICLE_ID) ?: return
        arguments?.remove(ArticleNavigation.KEY_ARTICLE_ID)
        articles.firstOrNull { it.id == id }?.let { processArticleClick(it, isPicked = true) }
    }

    private fun processArticleClick(model: BaseArticleModel, isPicked: Boolean = false) {
        if (internetManager.isOnline() || viewModel.isFileExists(model.content)) {
            val dialog = if (model.isInProgress()) {
                ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog()
            } else if (isPicked) {
                return articleNavigation.navigate(requireContext(), ArticleNavigation.Params(model.id))
            } else {
                // The beginning of a closed article is open for everyone
                ArticleInfoDialog.newInstance(model.id) { articleId, cover ->
                    articleNavigation.navigate(
                        requireContext(),
                        ArticleNavigation.Params(articleId, cover)
                    )
                }
            }
            showBottomSheetDialog(dialog)
        } else {
            showConnectionError()
        }
    }

    override fun initObs() = with(viewModel) {
        viewModel.getArticles()
        articles.observeResource(viewLifecycleOwner, onLoading = ::loadContent, onError = { showErrorAndGoBack(it, ::getArticles) }) {
            adapter?.submitList(it.items) {
                // The list is compared in the background, the screen may be closed by then
                if (view == null) return@submitList
                showContent(it)
                if (!it.isUpdate) binding.recyclerView.scrollToPosition(0)
            }
            openPickedArticle(it.items.map(ArticleItem::article))
        }
        categories.observeResource(
            viewLifecycleOwner,
            onError = { showErrorAndGoBack(it, ::getArticles) }
        ) { adapterCategories?.submitList(it) }

    }

    private fun loadContent() = with(binding) {
        recyclerView.hide()
        rvCategories.hide()
        containerEmpty.isVisible = false
        placeholder.root.startLoading()
    }

    private fun showContent(list: ArticleList) = with(binding) {
        placeholder.root.stopLoading()
        recyclerView.showInTurn()
        rvCategories.show()
        containerEmpty.isVisible = list.items.isEmpty()
        tvEmpty.text = viewModel.emptyMessage
    }

    override fun clear() {
        adapter = null
        adapterCategories = null
    }

    private companion object {
        const val BIG_FONT = 1.5f
    }

}
