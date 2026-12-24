package com.ribsky.test.adapter.stress

import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.test.databinding.ItemStressWordBinding
import com.ribsky.test.model.StressWordItem
import com.ribsky.test.utils.withStress

class StressWordsAdapter : BindingAdapter<StressWordItem, ItemStressWordBinding>(
    ItemStressWordBinding::inflate,
    itemCallback({ it.word.word })
) {

    override fun ItemStressWordBinding.bind(item: StressWordItem) {
        val word = item.word
        tvWord.text = word.word.withStress(word.stress)
        ivLearned.setImageResource(
            if (item.isLearned) commonDrawable.ic_round_check_circle_24 else commonDrawable.ic_round_circle_outline_24
        )
        ivLearned.alpha = if (item.isLearned) 1f else 0.4f
        root.contentDescription =
            "${word.word.withSpokenStress(listOf(word.stress))}, ${if (item.isLearned) "вивчено" else "не вивчено"}"
    }
}
