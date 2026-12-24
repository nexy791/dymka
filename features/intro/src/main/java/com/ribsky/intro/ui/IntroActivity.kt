package com.ribsky.intro.ui

import android.os.Bundle
import androidx.activity.addCallback
import androidx.core.view.isInvisible
import androidx.viewpager2.widget.ViewPager2
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AlertsExt.Companion.showExitAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.hasToAskForNotifications
import com.ribsky.intro.adapter.ViewPagerAdapter
import com.ribsky.intro.databinding.ActivityIntroBinding
import com.ribsky.intro.ui.fragments.from.IntroFromFragment
import com.ribsky.intro.ui.fragments.goal.IntroGoalFragment
import com.ribsky.intro.ui.fragments.level.IntroLevelFragment
import com.ribsky.intro.ui.fragments.notifications.IntroNotificationsFragment
import com.ribsky.intro.ui.fragments.success.IntroSuccessFragment
import com.ribsky.intro.utils.IntroCallback
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroActivity :
    BaseActivity<IntroViewModel, ActivityIntroBinding>(ActivityIntroBinding::inflate),
    IntroCallback {
    override val viewModel: IntroViewModel by viewModel()

    private var viewPagerAdapter: ViewPagerAdapter? = null

    override fun initView() {
        Analytics.logEvent(Analytics.Event.INTRO_OPEN)
        initViewPager()
        initSkip()
        initBackPressed()
    }

    private fun initViewPager() {
        viewPagerAdapter = ViewPagerAdapter(this).apply {
            if (viewModel.getGoal() == null) addFragment(IntroGoalFragment.newInstance())
            if (viewModel.getLevel() == null) addFragment(IntroLevelFragment.newInstance())
            if (hasToAskForNotifications()) addFragment(IntroNotificationsFragment.newInstance())
            if (viewModel.getFrom() == null) addFragment(IntroFromFragment.newInstance())
            addFragment(IntroSuccessFragment.newInstance())
        }
        binding.viewPager.apply {
            adapter = viewPagerAdapter
            isUserInputEnabled = false
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) = showStep(position)
            })
        }
    }

    private fun showStep(position: Int) = with(binding) {
        val count = viewPagerAdapter!!.itemCount
        progressBar.setProgressCompat((position + 1) * 100 / count, true)
        btnSkip.isInvisible = position == count - 1
        speak("Крок ${position + 1} з $count")
    }

    private fun initSkip() = with(binding) {
        btnSkip.onTap {
            Analytics.logEvent(
                Analytics.Event.INTRO_SKIP,
                Bundle().apply { putInt("step", viewPager.currentItem) }
            )
            viewModel.skip()
            finish()
        }
    }


    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            showExitAlert(
                positiveAction = { finish() },
                negativeAction = { }
            )
        }
    }

    override fun next() {
        if (binding.viewPager.currentItem == viewPagerAdapter!!.itemCount - 1) finish()
        else binding.viewPager.setCurrentItem(binding.viewPager.currentItem + 1, true)
    }
}
