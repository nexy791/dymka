package com.ribsky.tests.ui

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.adapter.offline.OfflineTopicAdapter
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.favorite.SaveLimitFactory
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.offerReminders
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.score.ScoreFactory
import com.ribsky.dialogs.factory.streak.StreakPassedFactory
import com.ribsky.dialogs.factory.success.ResultMistake
import com.ribsky.dialogs.factory.success.ReviewAction
import com.ribsky.dialogs.factory.success.SuccessFactoryTest
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BlitzNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.FavoritesNavigation
import com.ribsky.navigation.features.GamesNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import com.ribsky.navigation.features.StressNavigation
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.navigation.features.createPayWallCallback
import com.ribsky.navigation.features.showProgress
import com.ribsky.tests.R
import com.ribsky.tests.adapter.header.TestHeaderAdapter
import com.ribsky.tests.adapter.lm.TestsSpanSizeLookup
import com.ribsky.tests.adapter.test.TestsAdapter
import com.ribsky.tests.databinding.FragmentTestsBinding
import com.ribsky.tests.dialogs.info.TestInfoDialog
import com.ribsky.tests.model.TestModel
import com.ribsky.tests.model.TestsItem
import com.ribsky.tests.utils.askStoreReview
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class TestsFragment :
    BaseFragment<TestsViewModel, FragmentTestsBinding>(FragmentTestsBinding::inflate) {

    override val viewModel: TestsViewModel by viewModel()
    private val betaNavigation: BetaNavigation by inject()
    private val testNavigation: TestNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()
    private val payWallNavigation: PayWallNavigation by inject()
    private val topDialogsNavigation: TopDialogsNavigation by inject()
    private val shareStreakNavigation: ShareStreakNavigation by inject()
    private val gamesNavigation: GamesNavigation by inject()
    private val botNavigation: BotNavigation by inject()
    private val blitzNavigation: BlitzNavigation by inject()
    private val stressNavigation: StressNavigation by inject()
    private val favoritesNavigation: FavoritesNavigation by inject()

    private var testAdapter: TestsAdapter? = null
    private var testHeaderAdapter: TestHeaderAdapter? = null
    private var offlineAdapter: OfflineTopicAdapter? = null
    private var adapter: ConcatAdapter? = null

    // A finished test changes the cards in place
    private val isLoaded get() = (testAdapter?.itemCount ?: 0) > 0

    private val internetManager: InternetManager by inject()

    private val testListener =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val result = it.data?.let { data ->
                IntentCompat.getParcelableExtra(
                    data,
                    TestNavigation.KEY_TEST_RESULT,
                    TestNavigation.Result::class.java
                )
            }
            if (it.resultCode == Activity.RESULT_OK && result != null) processResult(result)
            viewModel.getHeader()
        }

    private fun processResult(result: TestNavigation.Result) {
        if (result.score == 0 && result.review == null) return
        if (result.score > 0) viewModel.prepareUsersForUp()

        // An offer of the subscription and a request of the system never come together with the window of the store
        var isOfferShown = result.isTrialOver
        // The buttons of the dialog change what comes after it, the passed streak is shown anyway
        var next: () -> Unit = {
            if (result.score > 0) {
                showWillUp {
                    // The offer after the free questions was on the sheet with the result
                    if (!result.isTrialOver) showPayWall { if (!isOfferShown) askStoreReview(result) }
                }
            }
        }

        showBottomSheetDialog(SuccessFactoryTest(
            count = result.score,
            total = result.total,
            mistakes = result.review?.mistakes.orEmpty().map { createMistake(it) { isOfferShown = true } },
            review = result.review?.let { ReviewAction(it.mistakes.size, it.count) { next = { openReview(it) } } },
            onOpenTest = if (result.isTrialOver) {
                { next = { shopNavigation.offer(this, viewModel, ShopSource.TRIAL) } }
            } else {
                null
            }
        ) {
            if (result.isStreakPassed) {
                showBottomSheetDialog(StreakPassedFactory.create(viewModel.currentStreak, ::openStreak) {
                    offerReminders(viewModel::takeReminderOffer) { isShown ->
                        if (isShown) isOfferShown = true
                        next()
                    }
                })
            } else {
                next()
            }
        }.createDialog())
    }

    private fun createMistake(mistake: BotNavigation.Mistake, onOffer: () -> Unit) = ResultMistake(
        question = mistake.question,
        answer = mistake.correct,
        isSaved = { mistake.wordId?.let(viewModel::isWordSaved) == true },
        onLike = mistake.wordId?.let { id ->
            {
                if (viewModel.canToggleWord(id)) {
                    viewModel.toggleWord(id)
                    viewModel.getHeader()
                } else {
                    onOffer()
                    showSaveLimit()
                }
            }
        }
    )

    private fun showSaveLimit() = showBottomSheetDialog(
        SaveLimitFactory(
            onPremium = { shopNavigation.offer(this, viewModel, ShopSource.LIKE) },
            onRemove = { favoritesNavigation.openList(requireContext()) }
        ).createDialog()
    )

    private fun askStoreReview(result: TestNavigation.Result) {
        if (viewModel.isStoreReviewNeeded(result)) activity?.askStoreReview(viewModel::onStoreReviewAsked)
    }

    private fun openReview(review: BotNavigation.Review) {
        Analytics.logEvent(Analytics.Event.BOT_OPEN_FROM_TEST)
        botNavigation.navigate(requireContext(), BotNavigation.Params(review = review))
    }

    private fun openStreak() = shareStreakNavigation.navigate(
        requireContext(),
        ShareStreakNavigation.Params(
            count = viewModel.currentStreak,
            isDone = viewModel.isTodayStreak
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
    }

    override fun onResume() {
        super.onResume()
        // The matches change it for themselves
        setTabMotion()
        // The internet or the subscription may be back
        if (internetManager.isOnline()) viewModel.updateOfflineTests()
    }

    override fun initView() {
        initAdapter()
        initRecycler()
    }

    private fun initAdapter() {
        testAdapter = TestsAdapter { test ->
            processTestClick(test)
        }
        testHeaderAdapter = TestHeaderAdapter(object : TestHeaderAdapter.OnClickListener {
            override fun onGameClick() {
                exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
                reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
                gamesNavigation.navigate(findNavController())
            }

            override fun onBlitzClick() {
                blitzNavigation.navigate(requireContext(), testListener)
            }

            override fun onStressClick() {
                stressNavigation.navigate(requireContext(), testListener)
            }

            override fun onFavoritesClick() {
                favoritesNavigation.navigate(requireContext(), testListener)
            }

            override fun onScoreInfoClick() {
                showBottomSheetDialog(
                    ScoreFactory(
                        onPremium = { shopNavigation.offer(this@TestsFragment, viewModel, ShopSource.SCORE) }.takeIf { !viewModel.isSub },
                    ).createDialog()
                )
            }
        })
        offlineAdapter = OfflineTopicAdapter(isTests = true, onClick = ::processOfflineClick)
        adapter = ConcatAdapter(testHeaderAdapter, offlineAdapter, testAdapter)
    }

    private fun processOfflineClick(tests: OfflineTopic) {
        if (tests.isClosed) return shopNavigation.offer(this, viewModel, ShopSource.DOWNLOAD)
        if (!tests.isOn && !internetManager.isOnline()) return showConnectionError { processOfflineClick(tests) }
        Analytics.logEvent(if (tests.isOn) Analytics.Event.TESTS_DOWNLOAD_OFF else Analytics.Event.TESTS_DOWNLOAD_ON)
        viewModel.setOffline(!tests.isOn)
    }

    // A notification asks for one test. It opens once, not every time the list is updated
    private fun openPickedTest(tests: List<TestModel>) {
        val id = arguments?.getString(TestNavigation.KEY_TEST_ID) ?: return
        arguments?.remove(TestNavigation.KEY_TEST_ID)
        tests.firstOrNull { it.id == id }?.let(::processTestClick)
    }

    private fun createInfoDialog(test: TestModel) = TestInfoDialog.newInstance(
        test.id,
        onPremium = { shopNavigation.offer(this, viewModel, ShopSource.TRIAL) }
    ) {
        testNavigation.navigate(requireContext(), TestNavigation.Params(test.id), testListener)
    }

    private fun processTestClick(test: TestModel) {
        if (internetManager.isOnline() || viewModel.isFileExists(test.content)) {
            when {
                test.isInProgress() ->
                    showBottomSheetDialog(ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog())

                !test.isActive && !viewModel.hasTrial(test) -> shopNavigation.offer(this, viewModel, ShopSource.WORDS)
                else -> showBottomSheetDialog(createInfoDialog(test))
            }
        } else {
            showConnectionError()
        }
    }

    private fun initRecycler() = with(binding) {
        recyclerView.apply {
            layoutManager = createLayoutManager()
            adapter = this@TestsFragment.adapter
        }
    }

    private fun createLayoutManager(): GridLayoutManager {
        val columns = resources.getInteger(R.integer.tests_in_row)
        return GridLayoutManager(activity, columns).apply {
            spanSizeLookup = TestsSpanSizeLookup(columns) { position ->
                val rowsAbove = (testHeaderAdapter?.itemCount ?: 0) + (offlineAdapter?.itemCount ?: 0)
                testAdapter?.isTile(position - rowsAbove) == true
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (view != null) binding.recyclerView.layoutManager = createLayoutManager()
    }

    override fun initObs() = with(viewModel) {
        headerStatus.observeResource(
            viewLifecycleOwner,
            onLoading = ::loadContent,
            onError = { showErrorAndGoBack(it, ::getHeader) }
        ) {
            testHeaderAdapter?.submitList(listOf(it))
            getTests()
        }
        testStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndGoBack(it, ::getHeader) }) {
            testAdapter?.submitList(it) {
                // The list is compared in the background, the screen may be closed by then
                if (view != null) showContent()
            }
            openPickedTest(it.filterIsInstance<TestsItem.Test>().map { item -> item.test })
        }
        observeOfflineTests()
    }

    private fun observeOfflineTests() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getOfflineTests().collect {
                    offlineAdapter?.submitList(listOf(it))
                    testAdapter?.downloaded = it.lessons
                }
            }
        }
    }

    private fun showWillUp(callback: () -> Unit) = topDialogsNavigation.showProgress(
        this,
        TopDialogsNavigation.Type.TESTS,
        viewModel::getUsersForUp,
        viewModel::getUsersForMoreUp,
        callback
    )

    private fun showPayWall(onNothing: () -> Unit) = viewModel.isNeedToShowPayWall {
        if (!isAdded) return@isNeedToShowPayWall
        val date = it.getOrNull() ?: return@isNeedToShowPayWall onNothing()
        payWallNavigation.navigate(
            childFragmentManager,
            PayWallNavigation.Params(date, viewModel.discount is BillingState.WelcomeDiscount),
            shopNavigation.createPayWallCallback(requireContext())
        )
    }

    private fun loadContent() {
        if (isLoaded) return
        binding.recyclerView.hide()
        binding.placeholder.root.startLoading()
    }

    private fun showContent() {
        binding.placeholder.root.stopLoading()
        binding.recyclerView.showInTurn()
    }

    override fun clear() {
        adapter = null
        testAdapter = null
        testHeaderAdapter = null
        offlineAdapter = null
    }
}
