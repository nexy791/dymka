package com.ribsky.common.utils.ext

import android.graphics.PorterDuff
import android.view.View
import android.widget.ImageView
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.R
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.test.BaseTestModel

/** The icon in the colours of the test, grey while the test is locked. */
fun BaseTestModel.showIcon(storage: FirebaseStorage, icon: ImageView, background: View, isActive: Boolean = true) {
    icon.loadImage(storage.getReferenceFromUrl(image)) {
        placeholder(null)
        error(null)
    }
    val iconColor = if (isActive) getPrimaryColor() else "#989898"
    icon.setColorFilter(iconColor.toColor(), PorterDuff.Mode.SRC_IN)
    background.setBackgroundColor(
        if (isActive) getBackgroundColor().toColor() else background.context.color(R.color.placeholder)
    )
}
