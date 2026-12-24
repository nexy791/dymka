package com.ribsky.dymka.ui

import android.view.View
import androidx.activity.addCallback
import androidx.core.view.forEach
import androidx.navigation.fragment.NavHostFragment
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.common.utils.party.ProfileBalloonFactory
import com.ribsky.common.utils.party.ProfileWelcomeBalloonFactory
import com.ribsky.common.utils.reminder.StreakReminderManager
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.dialogs.factory.streak.StreakFreezeFactory
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.repository.StreakRepository
import com.ribsky.dymka.R
import com.ribsky.dymka.databinding.ActivityMainBinding
import com.ribsky.navigation.features.AccountNavigation
import com.ribsky.navigation.features.AuthNavigation
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.IntroNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.StreakCalendarNavigation
import com.ribsky.navigation.features.TopDialogsNavigation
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
    private val streakCalendarNavigation: StreakCalendarNavigation by inject()

    private val accountNavigation: AccountNavigation by inject()
    private val payWallNavigation: PayWallNavigation by inject()

    private val streakReminderManager: StreakReminderManager by inject()

    private val navController by lazy {
        (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
    }

    private val balloon by balloon<ProfileBalloonFactory>()
    private val balloonWelcome by balloon<ProfileWelcomeBalloonFactory>()

    override fun initView() {
        initToolbar()
        initNavigation()
        initBackPressed()
        initCallback()
        // The system forgets the alarm when the app is stopped by force
        streakReminderManager.update()
        // The paywall comes alone, the other dialogs wait for the next launch
        if (showFreeze() || viewModel.isReturnPayWall || !viewModel.takeStart()) return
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
                navController.navigate(it.itemId)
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
            if (!navController.navigateUp()) {
                showExitAlert(
                    positiveAction = { finish() },
                    negativeAction = {}
                )
            }
        }
    }

    private fun initCallback() = with(binding) {
        ivAvatar.onTap {
            accountNavigation.navigate(navController)
        }

        btnPremium.onTap {
            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_MENU)
            openShop(Analytics.Event.PREMIUM_BUY_FROM_MENU)
        }
    }

    /** The app may stay open for days, so it is asked on every return too. */
    private fun showFreeze(): Boolean {
        val freeze = viewModel.takeFreeze() ?: return false
        Analytics.logEvent(Analytics.Event.STREAK_FREEZE_SHOW)
        showBottomSheetDialog(
            StreakFreezeFactory(
                streak = freeze.streak,
                missedDays = freeze.missedDays,
                freezesLeft = freeze.freezesLeft,
                premiumFreezes = StreakRepository.PREMIUM_FREEZES.takeUnless { viewModel.isSub },
                onPremium = {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_FREEZE)
                    openShop(Analytics.Event.PREMIUM_BUY_FROM_FREEZE)
                },
                onCalendar = { streakCalendarNavigation.navigate(supportFragmentManager) }
            ).createDialog()
        )
        return true
    }

    override fun onResume() {
        super.onResume()
        showFreeze()
    }

    private fun showReturnPayWall() {
        val date = viewModel.getReturnPayWallDate() ?: return
        payWallNavigation.navigate(
            supportFragmentManager,
            PayWallNavigation.Params(date, viewModel.discount is BillingState.WelcomeDiscount),
            object : PayWallNavigation.Callback {
                override fun onDiscount() {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL)
                    openShop(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL)
                }

                override fun onWelcome() {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL_WELCOME)
                    openShop(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL_WELCOME)
                }
            }
        )
    }

    private fun openShop(source: Analytics.Event) =
        shopNavigation.navigate(this, ShopNavigation.Params(source))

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

    private fun checkTopDownTestsDialog(callback: (Boolean) -> Unit) {
        viewModel.isNeedToShowDownTests { rTests ->
            if (rTests.isSuccess) {
                val users = rTests.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.score,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }
                topDialogsNavigation.navigate(
                    supportFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.DOWN,
                        TopDialogsNavigation.Type.TESTS,
                        users
                    ) {}
                )
            }
            callback(rTests.isSuccess)
        }
    }

    private fun checkTopDownStarsDialog(callback: (Boolean) -> Unit) {
        viewModel.isNeedToShowDownStars { rStars ->
            if (rStars.isSuccess) {

                val users = rStars.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.starsCount,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }

                topDialogsNavigation.navigate(
                    supportFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.DOWN,
                        TopDialogsNavigation.Type.STARS,
                        users
                    ) {}
                )
            }
            callback(rStars.isSuccess)
        }
    }


    override fun initObs() = with(viewModel) {
        getProfile()
        userStatus.observe(this@MainActivity) { result ->
            when (result.status) {
                Resource.Status.SUCCESS -> updateUi(result.data!!)
                Resource.Status.ERROR -> {
                    when (result.exception) {
                        is Exceptions.AuthException -> authNavigation.navigate(this@MainActivity)
                        else -> showErrorDialog(result.exception?.localizedMessage) { finish() }
                    }
                }

                Resource.Status.LOADING -> {}
            }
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
        ivAvatar.loadImage(user.image) {
            placeholder(commonDrawable.cat)
            error(commonDrawable.cat)
        }
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp() || super.onSupportNavigateUp()

    override fun clear() {
    }
}
