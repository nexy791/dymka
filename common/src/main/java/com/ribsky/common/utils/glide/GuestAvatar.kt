package com.ribsky.common.utils.glide

import com.ribsky.common.alias.commonDrawable

// Guests have no photo: their image is "guest:" with the number of the guest, which gives the color.
// The number keeps the images different, because the ranking tells users apart by the name and the image
object GuestAvatar {

    private const val PREFIX = "guest:"

    private val drawables = listOf(
        commonDrawable.cat_sub_0,
        commonDrawable.cat_guest_1,
        commonDrawable.cat_guest_2,
        commonDrawable.cat_guest_3,
        commonDrawable.cat_guest_4,
        commonDrawable.cat_guest_5,
        commonDrawable.cat_guest_6,
        commonDrawable.cat_guest_7,
        commonDrawable.cat_guest_8,
        commonDrawable.cat_guest_9,
        commonDrawable.cat_guest_10,
        commonDrawable.cat_guest_11,
        commonDrawable.cat_guest_12,
        commonDrawable.cat_guest_13,
        commonDrawable.cat_guest_14,
        commonDrawable.cat_guest_15,
        commonDrawable.cat_guest_16,
        commonDrawable.cat_guest_17,
        commonDrawable.cat_guest_18,
        commonDrawable.cat_guest_19,
        commonDrawable.cat_guest_20,
        commonDrawable.cat_guest_21,
        commonDrawable.cat_guest_22,
        commonDrawable.cat_guest_23,
    )

    fun getImage(number: Int): String = "$PREFIX$number"

    fun getDrawable(image: String): Int? {
        if (!image.startsWith(PREFIX)) return null
        val number = image.removePrefix(PREFIX).toIntOrNull() ?: return null
        return drawables[number.mod(drawables.size)]
    }
}
