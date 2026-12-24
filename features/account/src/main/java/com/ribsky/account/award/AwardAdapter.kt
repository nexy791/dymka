package com.ribsky.account.award

import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
import com.ribsky.account.databinding.ItemAwardBinding
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.domain.model.award.AwardModel
import kotlin.math.roundToInt

/** @param isGrid the width comes from the columns, in a row every award has its own */
class AwardAdapter(
    private val isGrid: Boolean = false,
    private val onClick: (AwardModel) -> Unit,
) : BindingAdapter<AwardModel, ItemAwardBinding>(ItemAwardBinding::inflate, itemCallback({ it.award })) {

    override fun ItemAwardBinding.bind(item: AwardModel) {
        val look = AwardLook.of(item.award)
        award.show(look, item.isEarned, item.share)
        tvTitle.text = look.title
        root.updateLayoutParams {
            // The width follows the size of the letters, otherwise a big font breaks a word in the middle
            width = if (isGrid) ViewGroup.LayoutParams.MATCH_PARENT else (tvTitle.textSize * WIDTH_IN_LETTERS).roundToInt()
        }
        root.contentDescription =
            "${look.title}, ${if (item.isEarned) "нагороду отримано" else "нагорода ще закрита"}"
        root.onTap { onClick(item) }
    }

    private companion object {
        // 92dp with the usual font
        const val WIDTH_IN_LETTERS = 8.4f
    }
}
