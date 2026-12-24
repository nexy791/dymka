package com.ribsky.dymka.ui

import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.core.content.IntentCompat
import androidx.core.os.bundleOf
import androidx.core.view.forEach
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeNewPremium
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadAvatar
import com.ribsky.common.utils.party.ProfileBalloonFactory
import com.ribsky.common.utils.party.ProfileWelcomeBalloonFactory
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.dialogs.factory.streak.StreakFreezeSheet
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.dymka.R
import com.ribsky.dymka.databinding.ActivityMainBinding
import com.ribsky.navigation.features.AccountNavigation
import com.ribsky.navigation.features.ArticleNavigation
import com.ribsky.navigation.features.AuthNavigation
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.IntroNavigation
import com.ribsky.navigation.features.LessonsNavigation
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.navigation.features.MainNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.navigation.features.createPayWallCallback
import com.ribsky.navigation.features.offer
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import com.skydoves.balloon.balloon
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity :
    BaseActivity<MainViewModel, ActivityMainBinding>(ActivityMainBinding::inflate) {

    override val viewModel: MainViewModel by viewModel()

    private val betaNavigation: BetaNavigation by inject()
    private val authNavigation: AuthNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()
    private val introNavigation: IntroNavigation by inject()
    private val botNavigation: BotNavigation by inject()
    private val topDialogsNavigation: TopDialogsNavigation by inject()

    private val accountNavigation: AccountNavigation by inject()
    private val payWallNavigation: PayWallNavigation by inject()

    private val lessonsNavigation: LessonsNavigation by inject()
    private val loaderNavigation: LoaderNavigation by inject()

    private val streakReminderManager: StreakReminderManager by inject()

    private val navController by lazy {
        (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
    }

    private val balloon by balloon<ProfileBalloonFactory>()
    private val balloonWelcome by balloon<ProfileWelcomeBalloonFactory>()

    // What a notification or another screen has asked to open. It comes alone: no other dialogs before it is closed
    private var params: MainNavigation.Params? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        // A restored screen has already opened it
        if (savedInstanceState == null) {
            params = IntentCompat.getParcelableExtra(
                intent,
                MainNavigation.KEY_PARAMS,
                MainNavigation.Params::class.java
            )
        }
        super.onCreate(savedInstanceState)
        params?.let(::openTarget)
    }

    private fun openTarget(params: MainNavigation.Params) {
        when (params.type) {
            MainNavigation.Type.STORY -> viewModel.getNewsStory {
                navController.navigate(R.id.nav_articles, bundleOf(ArticleNavigation.KEY_ARTICLE_ID to it?.id))
            }

            MainNavigation.Type.TEST -> viewModel.getNewsTest {
                navController.navigate(R.id.nav_tests, bundleOf(TestNavigation.KEY_TEST_ID to it?.id))
            }

            MainNavigation.Type.LESSON -> viewModel.getNewsLesson { it?.let(::openLesson) }

            MainNavigation.Type.NEXT_LESSON -> {
                streakReminderManager.hide()
                // When all the lessons are done, the answers in a test keep the streak too
                viewModel.getNextLesson { if (it != null) openLesson(it) else navController.navigate(R.id.nav_tests) }
            }
        }
    }

    private fun openLesson(lesson: BaseLessonModel) = lessonsNavigation.navigate(
        navController,
        LessonsNavigation.Params(lesson.paragraphId, lesson.id)
    )

    override fun initView() {
        initToolbar()
        initNavigation()
        initBackPressed()
        initCallback()
        // The system forgets the alarm when the app is stopped by force
        streakReminderManager.update()
        // The paywall comes alone, the other dialogs wait for the next launch
        if (showFreeze() || viewModel.isReturnPayWall || params != null || !viewModel.takeStart()) return
        checkRateDialog()
        checkBioDialog()
        checkTopDownDialog()
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initNavigation() = with(binding) {
        setSupportActionBar(toolBar)
        // The click of the system would be the second sound
        bottomBar.menu.forEach { bottomBar.findViewById<View>(it.itemId).isSoundEffectsEnabled = false }
        bottomBar.setOnItemSelectedListener {
            bottomBar.tapFeedback()
            if (it.itemId != R.id.nav_bot) {
                // Only the first tab stays below, else every tap keeps one more screen in the memory
                navController.navigate(it.itemId, null, navOptions {
                    launchSingleTop = true
                    popUpTo(navController.graph.findStartDestination().id)
                })
            } else {
                botNavigation.navigate(this@MainActivity, BotNavigation.Params())
            }
            return@setOnItemSelectedListener it.itemId != R.id.nav_bot
        }
        // Without it a tap on the current tab opens one more copy of the screen
        bottomBar.setOnItemReselectedListener { }
        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomBar.menu.findItem(
                destination.parent?.id ?: destination.id
            )?.isChecked = true
        }
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            if (!navController.navigateUp()) finish()
        }
    }

    private fun initCallback() = with(binding) {
        ivAvatar.onTap {
            accountNavigation.navigate(navController)
        }

        btnPremium.onTap {
            shopNavigation.open(this@MainActivity, ShopSource.MENU)
        }
    }

    /** The app may stay open for days, so it is asked on every return too. */
    private fun showFreeze(): Boolean {
        if (params != null) return false
        val freeze = viewModel.takeFreeze() ?: return false
        Analytics.logEvent(Analytics.Event.STREAK_FREEZE_SHOW)
        showBottomSheetDialog(
            StreakFreezeSheet(
                freeze = freeze,
                history = viewModel.streakHistory,
                freezesLimit = viewModel.freezesLimit,
                onPremium = { shopNavigation.offer(this, viewModel, ShopSource.FREEZE) }.takeUnless { viewModel.isSub }
            )
        )
        return true
    }

    override fun onResume() {
        super.onResume()
        showFreeze()
        viewModel.saveAwards()
        viewModel.onAppOpen()
    }

    override fun onStop() {
        super.onStop()
        params = null
    }

    private fun showReturnPayWall() {
        if (params != null) return
        val date = viewModel.getReturnPayWallDate() ?: return
        payWallNavigation.navigate(
            supportFragmentManager,
            PayWallNavigation.Params(date, viewModel.discount is BillingState.WelcomeDiscount),
            shopNavigation.createPayWallCallback(this)
        )
    }


    private fun checkRateDialog() {
        if (viewModel.isShouldShowRateDialog) {
            betaNavigation.navigate(this)
        }
    }

    private fun checkBioDialog() {
        if (viewModel.isNeedToFillBio) {
            introNavigation.navigate(this)
        }
    }

    private fun checkTopDownDialog() {
        val random = (0..1).random()
        if (random == 0) {
            checkTopDownTestsDialog {
                if (!it) checkTopDownStarsDialog {}
            }
        } else {
            checkTopDownStarsDialog {
                if (!it) checkTopDownTestsDialog {}
            }
        }
    }

    private fun checkTopDownTestsDialog(callback: (Boolean) -> Unit) =
        viewModel.getUsersForDownByTests { callback(showTopDownDialog(TopDialogsNavigation.Type.TESTS, it)) }

    private fun checkTopDownStarsDialog(callback: (Boolean) -> Unit) =
        viewModel.getUsersForDownByStars { callback(showTopDownDialog(TopDialogsNavigation.Type.STARS, it)) }

    private fun showTopDownDialog(type: TopDialogsNavigation.Type, users: List<BaseTopModel>): Boolean =
        topDialogsNavigation.show(supportFragmentManager, TopDialogsNavigation.Status.DOWN, type, users)

    override fun initObs() = with(viewModel) {
        // The screens have been drawn without Premium, so the app starts again
        observeNewPremium(this) { loaderNavigation.navigate(this@MainActivity) }
        getProfile()
        userStatus.observeResource(
            this@MainActivity,
            onError = {
                when (it) {
                    is Exceptions.AuthException -> authNavigation.navigate(this@MainActivity)
                    else -> showErrorDialog(it, ::getProfile) { finish() }
                }
            }
        ) {
            updateUi(it)
        }
        discountStatus.observe(this@MainActivity) { result ->
            when (result.status) {
                Resource.Status.SUCCESS -> {
                    showReturnPayWall()
                    binding.btnPremium.post {
                        if (!viewModel.isSub) {
                            when (result.data) {
                                is BillingState.Discount -> balloon.showAlignBottom(
                                    binding.btnPremium,
                                    yOff = 8
                                )

                                is BillingState.Infinite -> balloon.showAlignBottom(
                                    binding.btnPremium,
                                    yOff = 8
                                )

                                is BillingState.WelcomeDiscount -> balloonWelcome.showAlignBottom(
                                    binding.btnPremium,
                                    yOff = 8
                                )

                                is BillingState.NoDiscount -> {}

                                else -> {}
                            }
                        }
                    }
                }

                else -> {}
            }
        }
    }

    private fun updateUi(user: BaseUserModel) = with(binding) {
        btnPremium.setPremium(viewModel.isSub)
        ivAvatar.loadAvatar(user.image)
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp() || super.onSupportNavigateUp()
}
