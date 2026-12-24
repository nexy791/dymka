package com.ribsky.feed.view

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.card.MaterialCardView

/** As high as it is wide, and higher only when a large font needs the room. */
class SquareCardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : MaterialCardView(context, attrs) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY && measuredHeight < measuredWidth) {
            super.onMeasure(
                widthMeasureSpec,
                MeasureSpec.makeMeasureSpec(measuredWidth, MeasureSpec.EXACTLY)
            )
        }
    }
}
