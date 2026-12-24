package com.ribsky.account.award

import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.ribsky.account.databinding.DialogAwardBinding
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.share.ShareImage
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.award.AwardModel

/** An earned award can be shared, a closed one says what to do for it. */
class AwardSheet : BaseSheet<DialogAwardBinding>(DialogAwardBinding::inflate) {

    private val award by lazy { Award.valueOf(requireArguments().getString(KEY_AWARD)!!) }
    private val count by lazy { requireArguments().getInt(KEY_COUNT) }
    private val isEarned by lazy { requireArguments().getBoolean(KEY_EARNED) }

    private var shareImage: ShareImage? = null

    override fun initViews() = with(binding) {
        Analytics.logEvent(Analytics.Event.AWARD_OPEN)
        val look = AwardLook.of(award)
        tvIcon.showAward(look, isEarned)
        tvTitle.text = look.title
        tvDescription.text = if (isEarned) look.reason else look.hint
        tvMine.isVisible = isEarned
        tvApp.isVisible = isEarned
        ivCat.isVisible = isEarned
        if (isEarned) ivCat.popIn(MOTION_DELAY)

        // One step has nothing to count
        val isCounted = !isEarned && award.goal > 1
        progress.isVisible = isCounted
        tvProgress.isVisible = isCounted
        tvProgress.text = "Зараз $count з ${award.goal}"
        progress.max = award.goal
        progress.progress = count

        btnNext.text = if (isEarned) "Поділитись" else "Зрозуміло"
        if (!isEarned) btnNext.icon = null
        btnNext.onTap { if (isEarned) share() else dismiss() }
    }

    private fun share() {
        Analytics.logEvent(Analytics.Event.SHARE_AWARD)
        // The picture is made from this card, the cat has to stand still
        binding.ivCat.resetMotion()
        shareImage = ShareImage
            .addContext(requireActivity())
            .addView(binding.card)
            .addDescription(Const.TEXT_SHARE)
            .build()
            .also { it.share() }
    }

    override fun clear() {
        shareImage?.clear()
        shareImage = null
    }

    companion object {
        private const val KEY_AWARD = "award"
        private const val KEY_COUNT = "count"
        private const val KEY_EARNED = "earned"
        private const val MOTION_DELAY = 300L

        fun newInstance(model: AwardModel) = AwardSheet().apply {
            arguments = bundleOf(
                KEY_AWARD to model.award.name,
                KEY_COUNT to model.count,
                KEY_EARNED to model.isEarned
            )
        }
    }
}
