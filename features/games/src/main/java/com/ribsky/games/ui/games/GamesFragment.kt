package com.ribsky.games.ui.games

import android.content.res.Configuration
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.games.R
import com.ribsky.games.adapter.games.GamesAdapter
import com.ribsky.games.databinding.FragmentGamesBinding
import com.ribsky.games.databinding.ItemGameRuleBinding
import com.ribsky.games.model.GameModel
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.GameNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class GamesFragment :
    BaseFragment<GamesViewModel, FragmentGamesBinding>(FragmentGamesBinding::inflate) {

    override val viewModel: GamesViewModel by viewModel()

    private val shopNavigation: ShopNavigation by inject()
    private val betaNavigation: BetaNavigation by inject()
    private val gameNavigation: GameNavigation by inject()

    private var adapter: GamesAdapter? = null

    private val internetManager: InternetManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
    }

    override fun initView() {
        initAdapter()
        initRecyclerView()
        initRules()
        initBtns()
    }

    private fun initRules() = with(binding) {
        rulePlace.show("\uD83D\uDCF1", "Покладіть пристрій між собою")
        rulePoint.show("⚡", "Хто першим відповів правильно, той отримує бал")
        ruleTime.show("\uD83C\uDFC1", "10 запитань по 20 секунд")
    }

    private fun ItemGameRuleBinding.show(icon: String, text: String) {
        tvRuleIcon.text = icon
        tvRule.text = text
    }

    private fun initBtns() = with(binding) {
        containerStart.limitContentWidth()
        btnStart.onTap { startGame() }
    }

    private fun initAdapter() {
        adapter = GamesAdapter { game ->
            processGameClick(game)
        }
    }

    private fun processGameClick(game: GameModel) {
        if (internetManager.isOnline() || viewModel.isFileExists(game.content)) {
            if (!game.isInProgress()) {
                if (game.isActive) {
                    pickGame(game)
                } else {
                    showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(requireContext(), ShopSource.GAME) })
                }
            } else {
                showBottomSheetDialog(ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog())
            }
        } else {
            showConnectionError()
        }
    }

    private fun pickGame(game: GameModel) {
        adapter?.setPicked(game)
        binding.btnStart.text = "Почати: ${game.title}"
        binding.btnStart.isVisible = true
    }

    private fun startGame() {
        val game = adapter?.getPicked() ?: return
        if (internetManager.isOnline() || viewModel.isFileExists(game.content)) {
            gameNavigation.navigate(requireContext(), GameNavigation.Params(game.id))
        } else {
            showConnectionError()
        }
    }

    private fun initRecyclerView() = with(binding.recyclerView) {
        layoutManager = GridLayoutManager(activity, gamesInRow)
        adapter = this@GamesFragment.adapter
    }

    private val gamesInRow get() = resources.getInteger(R.integer.games_in_row)

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (view != null) (binding.recyclerView.layoutManager as? GridLayoutManager)?.spanCount = gamesInRow
    }

    override fun initObs() = with(viewModel) {
        getTests()
        testStatus.observeResource(
            viewLifecycleOwner,
            onLoading = ::loadContent,
            onError = { showErrorAndGoBack(it, ::getTests) }
        ) { data ->
            adapter?.submitList(data) {
                // The list is compared in the background, the screen may be closed by then
                if (view == null) return@submitList
                showContent()
                data.firstOrNull { it.isActive && !it.isInProgress() }?.let(::pickGame)
            }
        }
    }

    private fun loadContent() = with(binding) {
        placeholder.root.show()
        placeholder.shimmerViewContainer.startLoading()
        container.hide()
        btnStart.isVisible = false
    }

    private fun showContent() = with(binding) {
        placeholder.root.hide()
        placeholder.shimmerViewContainer.stopLoading()
        recyclerView.showInTurn()
        container.show()
    }

    override fun clear() {
        adapter = null
    }
}
