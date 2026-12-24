package com.ribsky.intro.ui.fragments.notifications

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.askForNotifications
import com.ribsky.intro.databinding.FragmentIntroNotificationsBinding
import com.ribsky.intro.utils.IntroCallback
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroNotificationsFragment :
    BaseFragment<IntroNotificationsViewModel, FragmentIntroNotificationsBinding>(
        FragmentIntroNotificationsBinding::inflate
    ) {

    override val viewModel: IntroNotificationsViewModel by viewModel()

    private var isAnswered = false

    override fun initView() = with(binding) {
        imageView.popIn()
        cardExample.popIn(150)
        btnCancel.onTap { answer(isOn = false) }
        btnNext.onTap { answer(isOn = true) }
    }

    // A second tap would skip the next question
    private fun answer(isOn: Boolean) {
        if (isAnswered) return
        isAnswered = true
        Analytics.logEvent(
            Analytics.Event.INTRO_NOTIFICATIONS_PICK,
            Bundle().apply { putInt("is_on", if (isOn) 1 else 0) }
        )
        if (isOn) (requireActivity() as AppCompatActivity).askForNotifications(::next) else next()
    }

    // The pager resumes only the page on the screen
    override fun onResume() {
        super.onResume()
        viewModel.onShown()
    }

    // The screen can be gone when the system gives the answer
    private fun next() {
        (activity as? IntroCallback)?.next()
    }

    companion object {
        fun newInstance() = IntroNotificationsFragment()
    }
}
