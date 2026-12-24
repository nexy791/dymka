package com.ribsky.intro.ui.fragments.base

import android.os.Bundle
import androidx.annotation.DrawableRes
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.chip.ChipBuilder.Companion.createChip
import com.ribsky.common.utils.ext.AnimExt.Companion.cascadeIn
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.intro.databinding.FragmentIntroPickBinding
import com.ribsky.intro.utils.IntroCallback

/**
 * A question with one answer.
 *
 * @param event sent with the number of the answer as [key]
 */
abstract class IntroPickFragment<VM : Any>(
    private val title: String,
    private val question: String,
    @DrawableRes private val image: Int,
    private val event: Analytics.Event,
    private val key: String,
) : BaseFragment<VM, FragmentIntroPickBinding>(FragmentIntroPickBinding::inflate) {

    private var selectedId = -1
        set(value) {
            field = value
            binding.btnNext.isEnabled = value != -1
        }

    /** The texts of the answers by their numbers. */
    protected abstract fun getAnswers(): Map<Int, String>

    protected abstract fun save(id: Int)

    override fun initView() = with(binding) {
        imageView.setImageResource(image)
        tvTitle.text = title
        tvQuestion.text = question
        initChips()
        imageView.popIn()
        chipGroup.cascadeIn(150)
        btnNext.onTap {
            Analytics.logEvent(event, Bundle().apply { putInt(key, selectedId) })
            save(selectedId)
            (activity as IntroCallback).next()
        }
    }

    private fun initChips() = with(binding.chipGroup) {
        removeAllViews()
        getAnswers().forEach { (id, answer) ->
            addView(createChip(text = answer, id = id, isChecked = selectedId == id))
        }
        // The chips stay the same views, so their colors can change smoothly
        setOnCheckedStateChangeListener { _, ids -> selectedId = ids.firstOrNull() ?: -1 }
    }
}
