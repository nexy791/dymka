package com.ribsky.account.award

import androidx.core.view.updateLayoutParams
import com.ribsky.account.databinding.ItemAwardBinding
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.award.AwardModel
import kotlin.math.roundToInt

class AwardAdapter(
    private val onClick: (AwardModel) -> Unit,
) : BindingAdapter<AwardModel, ItemAwardBinding>(ItemAwardBinding::inflate, itemCallback({ it.award })) {

    override fun ItemAwardBinding.bind(item: AwardModel) {
        val look = AwardLook.of(item.award)
        tvIcon.showAward(look, item.isEarned)
        tvTitle.text = look.title
        // The width follows the size of the letters, otherwise a big font breaks a word in the middle
        root.updateLayoutParams { width = (tvTitle.textSize * WIDTH_IN_LETTERS).roundToInt() }
        root.contentDescription =
            "${look.title}, ${if (item.isEarned) "нагорода твоя" else "нагорода ще закрита"}"
        root.onTap { onClick(item) }
    }

    private companion object {
        // 92dp with the usual font
        const val WIDTH_IN_LETTERS = 8.4f
    }
}
