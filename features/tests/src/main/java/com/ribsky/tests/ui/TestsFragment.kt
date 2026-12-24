package com.ribsky.tests.ui

import android.app.Activity
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.ActionExt.Companion.openWifiSettings
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.offerReminders
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.score.ScoreFactory
import com.ribsky.dialogs.factory.streak.StreakPassedFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.dialogs.factory.success.ReviewAction
import com.ribsky.dialogs.factory.success.SuccessFactoryTest
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BlitzNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.FavoritesNavigation
import com.ribsky.navigation.features.GamesNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.StressNavigation
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.tests.adapter.header.TestHeaderAdapter
import com.ribsky.tests.adapter.lm.TestsSpanSizeLookup
import com.ribsky.tests.adapter.test.TestAdapter
import com.ribsky.tests.databinding.FragmentTestsBinding
import com.ribsky.tests.dialogs.info.TestInfoDialog
import com.ribsky.tests.model.TestModel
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

    private var testAdapter: TestAdapter? = null
    private var testHeaderAdapter: TestHeaderAdapter? = null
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

        // The buttons of the dialog change what comes after it, the passed streak is shown anyway
        var next: () -> Unit = {
            if (result.score > 0) showWillUp { showPayWall() }
        }

        showBottomSheetDialog(SuccessFactoryTest(
            count = result.score,
            review = result.review?.let { ReviewAction(it.mistakes.size, it.count) { next = { openReview(it) } } }
        ) {
            if (result.isStreakPassed) {
                showBottomSheetDialog(StreakPassedFactory.create(viewModel.currentStreak, ::openStreak) {
                    offerReminders(viewModel::takeReminderOffer) { next() }
                })
            } else {
                next()
            }
        }.createDialog())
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
    }

    override fun initView() {
        initAdapter()
        initRecycler()
    }


    private fun initAdapter() {
        testAdapter = TestAdapter { test ->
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
                if (viewModel.isSub) favoritesNavigation.navigate(requireContext(), testListener)
                else openPremium(Analytics.Event.PREMIUM_FROM_WORDS, Analytics.Event.PREMIUM_BUY_FROM_WORDS)
            }

            override fun onScoreInfoClick() {
                showBottomSheetDialog(
                    ScoreFactory(
                        onPremium = {
                            openPremium(Analytics.Event.PREMIUM_FROM_SCORE, Analytics.Event.PREMIUM_BUY_FROM_SCORE)
                        }.takeIf { !viewModel.isSub },
                    ).createDialog()
                )
            }
        })
        adapter = ConcatAdapter(testHeaderAdapter, testAdapter)
    }

    private fun openPremium(from: Analytics.Event, buyFrom: Analytics.Event) =
        showBottomSheetDialog(navigateSub(viewModel.discount) {
            Analytics.logEvent(from)
            shopNavigation.navigate(requireContext(), ShopNavigation.Params(buyFrom))
        })

    private fun processTestClick(test: TestModel) {
        if (internetManager.isOnline() || viewModel.isFileExists(test.content)) {
            val dialog = if (test.isInProgress()) {
                ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog()
            } else if (!test.isActive) {
                navigateSub(viewModel.discount) {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_WORDS)
                    shopNavigation.navigate(
                        requireContext(),
                        ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_WORDS)
                    )
                }
            } else {
                TestInfoDialog.newInstance(test.id) {
                    testNavigation.navigate(
                        requireContext(),
                        TestNavigation.Params(test.id),
                        testListener
                    )
                }
            }
            showBottomSheetDialog(dialog)
        } else {
            showBottomSheetDialog(ConnectionErrorFactory({ openWifiSettings() }).createDialog())
        }
    }

    private fun initRecycler() = with(binding) {
        recyclerView.apply {
            layoutManager = GridLayoutManager(activity, 2).apply {
                spanSizeLookup = TestsSpanSizeLookup()
            }
            adapter = this@TestsFragment.adapter
        }
    }

    override fun initObs() = with(viewModel) {
        headerStatus.observe(viewLifecycleOwner) { result ->
            when (result.status) {
                Resource.Status.LOADING -> loadContent()
                Resource.Status.SUCCESS -> {
                    testHeaderAdapter?.submitList(listOf(result.data!!))
                    getTests()
                }

                Resource.Status.ERROR -> {
                    showErrorDialog(result.exception?.localizedMessage) { findNavController().navigateUp() }
                }
            }
        }
        testStatus.observe(viewLifecycleOwner) { result ->
            when (result.status) {
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> {
                    testAdapter?.submitList(result.data) {
                        // The list is compared in the background, the screen may be closed by then
                        if (view != null) showContent()
                    }
                }

                Resource.Status.ERROR -> showErrorDialog(result.exception?.localizedMessage) { findNavController().navigateUp() }
            }
        }
    }

    private fun showWillUp(callback: () -> Unit) {
        viewModel.isNeedToShowWillUp {
            // The screen was recreated while the dialog was open
            if (!isAdded) return@isNeedToShowWillUp
            if (it.isSuccess) {
                val users = it.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.score,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }
                topDialogsNavigation.navigate(
                    childFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.UP,
                        TopDialogsNavigation.Type.TESTS,
                        users,
                        callback
                    )
                )
            } else {
                showWillMore(callback)
            }
        }
    }

    private fun showWillMore(callback: () -> Unit) {
        viewModel.isNeedToShowMore {
            if (!isAdded) return@isNeedToShowMore
            if (it.isSuccess) {
                val users = it.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.score,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }
                topDialogsNavigation.navigate(
                    childFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.MORE,
                        TopDialogsNavigation.Type.TESTS,
                        users,
                        callback
                    )
                )
            } else {
                callback()
            }
        }
    }

    private fun showPayWall() {
        viewModel.isNeedToShowPayWall {
            if (!isAdded) return@isNeedToShowPayWall
            if (it.isSuccess) {
                val param = PayWallNavigation.Params(
                    it.getOrNull()!!,
                    viewModel.discount is BillingState.WelcomeDiscount
                )
                payWallNavigation.navigate(
                    childFragmentManager,
                    param,
                    object : PayWallNavigation.Callback {
                        override fun onDiscount() {
                            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL)
                            shopNavigation.navigate(
                                requireContext(),
                                ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL)
                            )
                        }

                        override fun onWelcome() {
                            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL_WELCOME)
                            shopNavigation.navigate(
                                requireContext(),
                                ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL_WELCOME)
                            )
                        }
                    })
            }
        }
    }

    private fun loadContent() {
        if (isLoaded) return
        binding.recyclerView.hide()
        binding.placeholder.root.apply {
            startShimmer()
            show()
        }
    }

    private fun showContent() {
        binding.placeholder.root.apply {
            stopShimmer()
            hide()
        }
        binding.recyclerView.showInTurn()
    }

    override fun clear() {
        adapter = null
        testAdapter = null
        testHeaderAdapter = null
    }
}
