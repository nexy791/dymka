package com.ribsky.account.dialog.account

import androidx.core.view.isGone
import androidx.core.view.isVisible
import com.ribsky.account.award.AwardAdapter
import com.ribsky.account.award.AwardSheet
import com.ribsky.account.dialog.base.BaseProfileDialog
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
        fabSettings.isGone = false
        initAwards()
        fabFlag.isGone = true
        fabBlock.isGone = true
    }

    private fun initAwards() = with(binding.container) {
        val adapter = AwardAdapter { AwardSheet.newInstance(it).show(childFragmentManager, null) }
        rvAwards.adapter = adapter
        viewModel.userStatus.observe(viewLifecycleOwner) { result ->
            val awards = result.data?.awards.orEmpty()
            if (awards.isEmpty()) return@observe
            containerAwards.isVisible = true
            tvAwards.text = "${awards.count { it.isEarned }} з ${awards.size}"
            // The own ones first, then the closest closed ones
            adapter.submitList(awards.sortedByDescending { it.isEarned })
        }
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
        btnShop.text = "Керувати"
    }
}
