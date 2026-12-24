package com.ribsky.common.utils.sound

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.feedback.Feedback

@SuppressLint("StaticFieldLeak")
object SoundHelper {

    // An answer still sounds when the next taps come
    private const val MAX_STREAMS = 5

    private var listMp = mutableListOf<MediaPlayer>()
    private var context: Context? = null

    // The answer to a tap must not be late, so the short sounds wait in memory.
    // A player is created on the main thread and holds the screen while it opens the file
    private val pool by lazy {
        SoundPool.Builder()
            .setMaxStreams(MAX_STREAMS)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    private var poolIds = emptyMap<Int, Int>()

    fun setContext(context: Context) {
        this.context = context
        poolIds = listOf(
            commonRaw.sound_tap,
            commonRaw.sound_pick,
            commonRaw.sound_message,
            commonRaw.sound_celebration,
            commonRaw.sound_success,
            commonRaw.sound_error
        ).associateWith { pool.load(context, it, 1) }
    }

    fun playSound(id: Int) {
        if (context?.let(Feedback.SOUND::isOn) == false) return
        val poolId = poolIds[id]
        // Zero: the sound is not loaded yet
        if (poolId != null && pool.play(poolId, 1f, 1f, 1, 0, 1f) != 0) return
        // The system may refuse to create a player, a missing sound is not a reason to crash
        val player = MediaPlayer.create(context, id) ?: return
        listMp.add(player.apply {
            setOnCompletionListener {
                release()
                listMp.remove(this)
            }
            setVolume(1f, 1f)
            start()
        })
    }

}
