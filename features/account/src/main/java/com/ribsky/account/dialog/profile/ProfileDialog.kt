package com.ribsky.account.dialog.profile

import androidx.core.view.isGone
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.account.dialog.base.BaseProfileDialog
import com.ribsky.account.utils.ext.AlertExt.Companion.showBlockAlert
import com.ribsky.account.utils.ext.AlertExt.Companion.showReportAlert
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AlertsExt.Companion.showReportResult
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatDays
import com.ribsky.navigation.features.ProfileNavigation
import org.koin.androidx.viewmodel.ext.android.viewModel

class ProfileDialog : BaseProfileDialog() {

    override val viewModel: ProfileViewModel by viewModel()

    private val profileId: Int by lazy { arguments?.getInt(ProfileNavigation.KEY_ID)!! }

    override fun initViews() = with(binding) {
        super.initViews()
        Analytics.logEvent(Analytics.Event.PROFILE_OPEN)
        initUiSettings()
    }

    override fun initObserves() = with(viewModel) {
        super.initObserves()
        load()
        isBlocked.observe(viewLifecycleOwner, ::showBlocked)
        reportStatus.observe(viewLifecycleOwner) { isSent ->
            requireActivity().showReportResult(
                isSent = isSent,
                emailSubject = "dymka скарга на користувача",
                emailText = "Користувач: ${userModel?.name}\n\n",
                retry = { sendReport() }
            )
        }
    }

    override fun load() = viewModel.getProfile(profileId)

    // A blocked user has no name, photo or progress here, only a lock
    private fun showBlocked(isBlocked: Boolean) = with(binding) {
        container.root.isInvisible = isBlocked
        layoutBlocked.isVisible = isBlocked
        fabFlag.isVisible = !isBlocked && viewModel.canModerate
        fabBlock.isVisible = !isBlocked && viewModel.canModerate
        if (isBlocked) ivLock.popIn()
    }

    private fun initUiSettings() = with(binding.container) {
        binding.fabFlag.onTap {
            requireActivity().showReportAlert(onReport = {
                Analytics.logEvent(Analytics.Event.USER_REPORT)
                viewModel.report()
            })
        }
        binding.fabBlock.onTap {
            requireActivity().showBlockAlert(viewModel.userModel?.name.orEmpty(), onBlock = {
                Analytics.logEvent(Analytics.Event.USER_BLOCK)
                viewModel.block()
            })
        }
        binding.btnUnblock.onTap { viewModel.unblock() }
        btnSettings.isGone = true
        cardRate.isGone = true
        tvEmail.isGone = true
    }

    override fun updateDaysInfo(days: Int, isChecked: Boolean) = with(binding.container) {
        tvDay.showNumber(days) { it.formatDays() }
        checkbox.setImageResource(if (isChecked) commonDrawable.ic_round_check_circle_24 else commonDrawable.ic_round_check_circle_outline_24)
        checkbox.isGone = true
        materialTextView.text = "Дні поспіль користувача"
        icNext.isGone = true
    }

    override fun updatePremInfo(isPrem: Boolean) = with(binding.container) {
        cardShop.isGone = !isPrem
        btnShop.text = "Підтримати"
        if (isPrem) tvDescriptionPreminum.text = "Цей користувач має підписку Преміум"
    }
}
