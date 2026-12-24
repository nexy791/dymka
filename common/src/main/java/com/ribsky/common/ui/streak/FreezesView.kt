package com.ribsky.common.ui.streak

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.LinearLayoutCompat
import com.ribsky.common.R
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.core.utils.SizeUtils.Companion.px

/** The freezes of the week: a blue snowflake can be used, a pale one is spent, a star is a freeze of Premium. */
class FreezesView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayoutCompat(context, attrs) {

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    /** @param premium how many there are with Premium */
    fun show(left: Int, limit: Int, premium: Int) {
        removeAllViews()
        repeat(maxOf(limit, premium)) { index ->
            when {
                index < left -> addSlot(R.drawable.ic_round_ac_unit_24, R.color.white, R.color.frozen)
                index < limit -> addSlot(R.drawable.ic_round_ac_unit_24, R.color.frozen, R.color.frozen_used)
                else -> addSlot(R.drawable.ic_round_star_24, R.color.streak, R.color.indigo)
            }
        }
        contentDescription = "Заморозок залишилось: $left з $limit" + if (premium > limit) ", з Преміумом $premium" else ""
    }

    private fun addSlot(@DrawableRes icon: Int, @ColorRes iconColor: Int, @ColorRes background: Int) {
        val view = ImageView(context).apply {
            setImageResource(icon)
            imageTintList = context.color(iconColor).toStateList()
            setBackgroundResource(R.drawable.circle)
            backgroundTintList = context.color(background).toStateList()
            setPadding(PADDING.px, PADDING.px, PADDING.px, PADDING.px)
        }
        addView(view, LayoutParams(SIZE.px, SIZE.px).apply { if (childCount > 0) marginStart = GAP.px })
    }

    private companion object {
        const val SIZE = 32
        const val PADDING = 6
        const val GAP = 6
    }
}
