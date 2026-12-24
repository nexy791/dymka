package com.ribsky.common.utils.party

import android.content.Context
import android.graphics.Color
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.LifecycleOwner
import com.ribsky.common.R
import com.skydoves.balloon.*

internal fun createDiscountBalloon(context: Context, lifecycle: LifecycleOwner?, text: String): Balloon =
    createBalloon(context) {
        setWidth(BalloonSizeSpec.WRAP)
        setHeight(BalloonSizeSpec.WRAP)
        setText(text)
        setTextColor(Color.parseColor("#FFFFFF"))
        setTextSize(12f)
        setBalloonHighlightAnimation(BalloonHighlightAnimation.SHAKE)
        setTextTypeface(ResourcesCompat.getFont(context, R.font.e_ukraine_bold)!!)
        setArrowPositionRules(ArrowPositionRules.ALIGN_ANCHOR)
        setArrowSize(10)
        setArrowPosition(0.5f)
        setPadding(12)
        setCornerRadius(16f)
        setBackgroundColorResource(R.color.blue)
        setBalloonAnimation(BalloonAnimation.OVERSHOOT)
        setLifecycleOwner(lifecycle)
        setDismissWhenTouchOutside(false)
        setDismissWhenShowAgain(true)
        setAutoDismissDuration(5000L)
        setDismissWhenLifecycleOnPause(true)
        setDismissWhenClicked(true)
    }
