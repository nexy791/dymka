package com.ribsky.common.utils.ext

import com.facebook.shimmer.ShimmerFrameLayout
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show

fun ShimmerFrameLayout.startLoading() {
    startShimmer()
    show()
}

fun ShimmerFrameLayout.stopLoading() {
    stopShimmer()
    hide()
}
