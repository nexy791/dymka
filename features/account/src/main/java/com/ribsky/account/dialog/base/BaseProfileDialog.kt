package com.ribsky.account.dialog.base

import android.graphics.drawable.AnimatedVectorDrawable
import android.widget.TextView
import androidx.core.view.isGone
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.account.award.AwardAdapter
import com.ribsky.account.award.AwardSheet
import com.ribsky.account.award.AwardsSheet
import com.ribsky.account.databinding.DialogProfileBinding
import com.ribsky.account.model.UserModel
import com.ribsky.common.base.BaseSheetFullScreen
import com.ribsky.common.utils.chip.ChipBuilder.Companion.createChip
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatUserName
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndDismiss
import com.ribsky.domain.model.award.AwardModel
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.SettingsNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import org.koin.android.ext.android.inject

abstract class BaseProfileDialog :
    BaseSheetFullScreen<DialogProfileBinding>(DialogProfileBinding::inflate) {

    abstract val viewModel: BaseProfileViewModel

    private val settingsNavigation: SettingsNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()
    private val betaNavigation: BetaNavigation by inject()

    private var state: LoadingStateDelegate? = null

    private val awardAdapter = AwardAdapter { AwardSheet.newInstance(it).show(childFragmentManager, null) }

    // The numbers grow only when the profile opens, not after every update
    private var isShown = false

    override fun initViews() {
        initState()
        initBtns()
    }

    override fun initObserves() = with(viewModel) {
        userStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndDismiss(it, ::load) }) { updateUi(it) }
    }

    protected abstract fun load()

    private fun initState() = with(binding.container) {
        state = LoadingStateDelegate(container).apply {
            showLoading()
        }
    }

    private fun openPremium() = shopNavigation.offer(this, viewModel, ShopSource.USER)

    private fun initBtns() = with(binding.container) {
        binding.fabBack.onTap { dismiss() }

        cardShop.onTap { openPremium() }
        btnShop.onTap { openPremium() }
        btnSettings.onTap { settingsNavigation.navigate(requireContext()) }
        binding.fabSettings.onTap { settingsNavigation.navigate(requireContext()) }
        rvAwards.adapter = awardAdapter
        btnAwards.onTap { AwardsSheet().show(childFragmentManager, null) }
        cardRate.onTap { betaNavigation.navigate(requireContext()) }

        (imageView3.drawable as AnimatedVectorDrawable).apply {
            start()
        }
    }

    private fun showContent() {
        TransitionManager.beginDelayedTransition(binding.root, AutoTransition())
        state?.showContent()
    }

    private fun updateUi(data: UserModel) = with(binding.container) {
        updateInfo(data)
        updatePremInfo(data.isPrem)
        updateChips(data.bio)
        updateTestInfo(data.books)
        updateLessonsInfo(data.lessons)
        updateStars(data.stars)
        updateBlitz(data.blitzRecord)
        updateStress(data.stress)
        updateAwards(data.awards)
        updateDaysInfo(data.streak.day, data.streak.isStreak)
        if (!isShown) ivAccount.popIn(MOTION_DELAY)
        isShown = true
        showContent()
    }

    protected fun TextView.showNumber(value: Int, format: (Int) -> String = Int::toString) {
        if (isShown) text = format(value) else countUp(value, delay = MOTION_DELAY, format = format)
    }

    private fun updateInfo(data: UserModel) = with(binding.container) {
        ivAccount.loadImage(data.image)
        tvName.text = data.name.formatUserName(data.isPrem)
        tvEmail.text = data.email
    }

    private fun updateChips(list: List<String>) {
        binding.container.chipGroup.removeAllViews()
        list.forEach {
            val chip = createChip(
                text = it,
                id = it.hashCode(),
                size = 14f,
                checkable = false,
                isChecked = false,
                callback = {}
            )
            binding.container.chipGroup.addView(chip)
        }
    }

    abstract fun updateDaysInfo(days: Int, isChecked: Boolean)

    abstract fun updatePremInfo(isPrem: Boolean)

    private fun updateTestInfo(books: Int) = with(binding.container) {
        tvTestCard.showNumber(books)
    }

    private fun updateLessonsInfo(lessonInfo: UserModel.LessonModel) = with(binding.container) {
        tvLessonCard.showNumber(lessonInfo.count) { "$it/${lessonInfo.lessons}" }
    }

    private fun updateStars(stars: UserModel.StarsModel) = with(binding.container) {
        tvStars.showNumber(stars.count) { "$it/${stars.stars}" }
    }

    private fun updateBlitz(record: Int?) = with(binding.container) {
        cardContainerRecord.isGone = record == null
        tvRecord.showNumber(record ?: 0)
    }

    private fun updateStress(stress: UserModel.StressModel?) = with(binding.container) {
        cardContainerStress.isGone = stress == null
        if (stress == null) return@with
        // The learned words stay when Premium is over and its list is closed again
        val words = maxOf(stress.words, stress.count)
        tvStress.showNumber(stress.count) { if (stress.words > 0) "$it/$words" else "$it" }
        progressStress.max = words.coerceAtLeast(1)
        progressStress.setProgressCompat(stress.count, isShown)
    }

    private fun updateAwards(awards: List<AwardModel>) = with(binding.container) {
        containerAwards.isGone = awards.isEmpty()
        tvAwards.text = "${awards.count { it.isEarned }} з ${awards.size}"
        // The earned ones first, then the closest closed ones. Nobody knows how close another user is
        awardAdapter.submitList(
            awards.filter { it.isEarned || it.count != null }.sortedByDescending { if (it.isEarned) 1f else it.share }
        )
    }

    override fun clear() {
        state = null
    }

    private companion object {
        // The sheet and its content come first
        const val MOTION_DELAY = 300L
    }
}
