package com.ribsky.account.award

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import com.ribsky.account.databinding.DialogAwardBinding
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonColor
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.share.ShareImage
import com.ribsky.core.utils.SizeUtils.Companion.px
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.award.AwardModel

/** An earned award can be shared, a closed one says what to do for it. Those of other users are only shown. */
class AwardSheet : BaseSheet<DialogAwardBinding>(DialogAwardBinding::inflate) {

    private val model by lazy { Award.valueOf(requireArguments().getString(KEY_AWARD)!!) }
    private val count by lazy { requireArguments().getInt(KEY_COUNT) }
    private val isEarned by lazy { requireArguments().getBoolean(KEY_EARNED) }
    private val isOwn by lazy { requireArguments().getBoolean(KEY_OWN) }
    private val isShareable get() = isEarned && isOwn

    private var shareImage: ShareImage? = null

    override fun initViews() = with(binding) {
        Analytics.logEvent(Analytics.Event.AWARD_OPEN)
        val look = AwardLook.of(model)
        award.show(look, isEarned, count.toFloat() / model.goal)
        tvTitle.text = look.title
        tvDescription.text = if (isEarned) look.reason else look.hint
        tvMine.isVisible = isShareable
        tvApp.isVisible = isShareable
        ivCat.isVisible = isShareable
        rays.isVisible = isEarned
        award.popIn()
        if (isEarned) showEarned(AwardGroupLook.of(model.group))

        // One step has nothing to count
        val isCounted = isOwn && !isEarned && model.goal > 1
        progress.isVisible = isCounted
        tvProgress.isVisible = isCounted
        tvProgress.text = "Зараз $count з ${model.goal}"
        progress.max = model.goal
        progress.progress = count

        btnNext.text = if (isShareable) "Поділитись" else "Зрозуміло"
        if (!isShareable) btnNext.icon = null
        btnNext.onTap { if (isShareable) share() else dismiss() }
    }

    /** The card is a picture to share, so it looks the same in both themes. */
    private fun showEarned(look: AwardGroupLook) = with(binding) {
        card.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(look.light, ColorUtils.blendARGB(look.light, Color.WHITE, LIGHT_SHARE))
        ).apply { cornerRadius = 16.px.toFloat() }
        listOf(tvMine, tvTitle, tvDescription, tvApp).forEach {
            it.setTextColor(ContextCompat.getColor(requireContext(), commonColor.indigo))
        }
        if (!isOwn) return@with
        ivCat.popIn(MOTION_DELAY)
        konfettiView.celebrate(Party.burst)
    }

    private fun share() {
        Analytics.logEvent(Analytics.Event.SHARE_AWARD)
        // The picture is made from this card, everything has to stand still
        binding.ivCat.resetMotion()
        binding.award.resetMotion()
        binding.konfettiView.reset()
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
        private const val KEY_OWN = "own"
        private const val MOTION_DELAY = 300L
        private const val LIGHT_SHARE = 0.6f

        fun newInstance(model: AwardModel) = AwardSheet().apply {
            arguments = bundleOf(
                KEY_AWARD to model.award.name,
                KEY_COUNT to (model.count ?: 0),
                KEY_EARNED to model.isEarned,
                KEY_OWN to (model.count != null)
            )
        }
    }
}
