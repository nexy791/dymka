package com.ribsky.account.dialog.account

import androidx.core.view.isGone
import com.ribsky.account.dialog.base.BaseProfileDialog
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.navigation.features.ShareStreakNavigation
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class AccountDialog : BaseProfileDialog() {

    override val viewModel: AccountViewModel by viewModel()

    private val shareStreakNavigation: ShareStreakNavigation by inject()

    override fun initObserves() {
        super.initObserves()
        load()
    }

    override fun load() = viewModel.getProfile()

    override fun initViews() = with(binding) {
        super.initViews()
        Analytics.logEvent(Analytics.Event.ACCOUNT_OPEN)
        fabSettings.isGone = false
        fabFlag.isGone = true
        fabBlock.isGone = true
    }

    override fun updateDaysInfo(days: Int, isChecked: Boolean) = with(binding.container) {
        tvDay.showNumber(days) { it.formatDays() }
        checkbox.contentDescription = if (isChecked) "Сьогодні виконано" else "Сьогодні ще не виконано"
        checkbox.setImageResource(if (isChecked) commonDrawable.ic_round_check_circle_24 else commonDrawable.ic_round_check_circle_outline_24)
        checkbox.isGone = false
        materialTextView.text = "Твої дні поспіль"
        materialCardView2.onTap {
            shareStreakNavigation.navigate(
                requireContext(),
                ShareStreakNavigation.Params(
                    days,
                    isChecked
                )
            )
        }
    }

    override fun updatePremInfo(isPrem: Boolean) = with(binding.container) {
        tvDescriptionPreminum.text =
            if (isPrem) "Дякуємо за підтримку!" else "Отримай доступ до\nвсіх курсів та тестів"
        btnShop.text = if (isPrem) "Керувати" else "Отримати"
    }
}
