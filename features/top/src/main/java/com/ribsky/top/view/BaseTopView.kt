package com.ribsky.top.view

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import com.google.android.material.button.MaterialButton
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadAvatar
import com.ribsky.top.utils.getSpokenScore

/** The photo, the name and the score of one user. */
abstract class BaseTopView(
    context: Context,
    attrs: AttributeSet?,
    defStyleAttr: Int,
) : FrameLayout(context, attrs, defStyleAttr) {

    protected abstract val tvName: TextView
    protected abstract val ivAccount: ImageView
    protected abstract val btnPlace: MaterialButton

    fun showUser(name: String, photo: String, score: Int, @DrawableRes icon: Int) {
        tvName.text = name
        ivAccount.loadAvatar(photo)
        btnPlace.text = score.toString()
        btnPlace.setIconResource(icon)
        btnPlace.contentDescription = getSpokenScore(score, icon)
    }
}
