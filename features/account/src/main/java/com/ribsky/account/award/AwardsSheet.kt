package com.ribsky.account.award

import com.ribsky.account.databinding.DialogAwardsBinding
import com.ribsky.account.databinding.ItemAwardGroupBinding
import com.ribsky.account.dialog.base.BaseProfileDialog
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseSheet
import com.ribsky.domain.model.award.AwardModel

/** All the awards of a profile by groups: the own one or that of another user. */
class AwardsSheet : BaseSheet<DialogAwardsBinding>(DialogAwardsBinding::inflate) {

    private val viewModel get() = (requireParentFragment() as BaseProfileDialog).viewModel

    override fun initViews() = Analytics.logEvent(Analytics.Event.AWARDS_OPEN)

    override fun initObserves() = viewModel.userStatus.observe(viewLifecycleOwner) { result ->
        result.data?.awards?.takeIf { it.isNotEmpty() }?.let(::showAwards)
    }

    private fun showAwards(awards: List<AwardModel>) = with(binding) {
        val earned = awards.count { it.isEarned }
        tvCount.text = "$earned з ${awards.size}"
        progress.max = awards.size
        progress.progress = earned
        groups.removeAllViews()
        AwardGroupLook.entries.forEach { look -> addGroup(look, awards.filter { it.award.group == look.group }) }
    }

    private fun addGroup(look: AwardGroupLook, awards: List<AwardModel>) {
        val group = ItemAwardGroupBinding.inflate(layoutInflater, binding.groups, true)
        group.tvTitle.text = look.title
        group.tvCount.text = "${awards.count { it.isEarned }} з ${awards.size}"
        group.rvAwards.adapter = AwardAdapter(isGrid = true) {
            AwardSheet.newInstance(it).show(parentFragmentManager, null)
        }.apply { submitList(awards) }
    }
}
