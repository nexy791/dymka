package com.ribsky.games.ui.games

import android.os.Bundle
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.games.adapter.games.GamesAdapter
import com.ribsky.games.databinding.FragmentGamesBinding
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
        initBtns()
    }

    private fun initBtns() = with(binding) {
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
                    adapter?.setPicked(game)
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

    private fun startGame() {
        val game = adapter?.getPicked() ?: return
        if (internetManager.isOnline() || viewModel.isFileExists(game.content)) {
            gameNavigation.navigate(requireContext(), GameNavigation.Params(game.id))
        } else {
            showConnectionError()
        }
    }

    private fun initRecyclerView() = with(binding.recyclerView) {
        layoutManager = GridLayoutManager(activity, 2)
        adapter = this@GamesFragment.adapter
    }

    override fun initObs() = with(viewModel) {
        getProfile()
        userStatus.observeResource(
            viewLifecycleOwner,
            onLoading = ::loadContent,
            onError = { showErrorAndGoBack(it) }
        ) {
            updateProfile(it)
            getTests()
        }
        testStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndGoBack(it) }) { data ->
            adapter?.submitList(data) {
                // The list is compared in the background, the screen may be closed by then
                if (view == null) return@submitList
                showContent()
                data.firstOrNull { it.isActive && !it.isInProgress() }?.let { adapter?.setPicked(it) }
            }
        }
    }

    private fun loadContent() = with(binding) {
        placeholder.root.show()
        placeholder.shimmerViewContainer.startLoading()
        container.hide()
    }

    private fun showContent() = with(binding) {
        placeholder.root.hide()
        placeholder.shimmerViewContainer.stopLoading()
        recyclerView.showInTurn()
        container.show()
    }

    private fun updateProfile(data: BaseUserModel) = with(binding) {
        ivAccount.loadImage(data.image)
        tvName.text = data.name
    }

    override fun clear() {
        adapter = null
    }
}
