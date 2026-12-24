package com.ribsky.common.utils.party

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.*

class ProfileWelcomeBalloonFactory : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?): Balloon =
        createDiscountBalloon(context, lifecycle, "Знижка для тебе! \uD83C\uDF81")
}
