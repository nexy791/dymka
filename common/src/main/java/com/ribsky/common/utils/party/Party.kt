package com.ribsky.common.utils.party

import android.provider.Settings
import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.Spread
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import nl.dionsegijn.konfetti.xml.KonfettiView
import java.util.concurrent.TimeUnit

object Party {

    val rain by lazy {
        nl.dionsegijn.konfetti.core.Party(
            speed = 0f,
            maxSpeed = 5f,
            damping = 0.9f,
            angle = Angle.BOTTOM,
            spread = Spread.ROUND,
            emitter = Emitter(duration = Long.MAX_VALUE, TimeUnit.SECONDS).perSecond(25),
            position = Position.Relative(0.0, 0.0).between(Position.Relative(1.0, 0.0))
        )
    }

    // One short burst for a reward
    val burst by lazy {
        nl.dionsegijn.konfetti.core.Party(
            speed = 8f,
            maxSpeed = 28f,
            damping = 0.9f,
            spread = Spread.ROUND,
            colors = listOf(0x64B5F6, 0xFFD54F, 0xFFA000, 0xFF7043),
            timeToLive = 1500,
            emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(60),
            position = Position.Relative(0.5, 0.25)
        )
    }

    // The same burst made of ice
    val snow by lazy {
        burst.copy(colors = listOf(0x4A9BD9, 0x90CAF9, 0xBBDEFB, 0xE3F2FD), shapes = listOf(Shape.Circle))
    }
}

// The library does not know about the phone setting that removes animations
fun KonfettiView.celebrate(party: nl.dionsegijn.konfetti.core.Party) {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    if (scale > 0) start(party)
}
