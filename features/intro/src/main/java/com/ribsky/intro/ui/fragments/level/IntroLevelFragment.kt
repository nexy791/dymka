package com.ribsky.intro.ui.fragments.level

import android.os.Bundle
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.chip.ChipBuilder.Companion.createChip
import com.ribsky.common.utils.ext.AnimExt.Companion.cascadeIn
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.intro.databinding.FragmentIntroLevelBinding
import com.ribsky.intro.utils.IntroCallback
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroLevelFragment :
    BaseFragment<IntroLevelViewModel, FragmentIntroLevelBinding>(FragmentIntroLevelBinding::inflate) {

    override val viewModel: IntroLevelViewModel by viewModel()
    private var introCallback: IntroCallback? = null

    private var selectedId = -1
        set(value) {
            field = value
            binding.btnNext.isEnabled = value != -1
        }

    override fun initView() = with(binding) {
        introCallback = activity as IntroCallback
        initChips()
        imageView6.popIn()
        chipGroup.cascadeIn(150)
        btnNext.onTap {
            Analytics.logEvent(
                Analytics.Event.INTRO_LEVEL_PICK,
                Bundle().apply { putInt("level", selectedId) }
            )
            viewModel.setLevel(selectedId)
            introCallback?.next()
        }
    }

    private fun initChips(): Unit = with(binding.chipGroup) {
        val list = viewModel.getLevels()
        removeAllViews()
        for (i in list.indices) {
            val chip = createChip(
                text = list.map { it.name }[i],
                id = i,
                isChecked = selectedId == i
            )
            addView(chip)
        }
        // The chips stay the same views, so their colors can change smoothly
        setOnCheckedStateChangeListener { _, ids -> selectedId = ids.firstOrNull() ?: -1 }
    }

    override fun initObs() {

    }

    override fun clear() {

    }

    companion object {
        fun newInstance() = IntroLevelFragment()
    }

}