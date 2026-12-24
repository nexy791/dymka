package com.ribsky.test.utils

import android.content.Context
import android.graphics.Color
import android.widget.ImageView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.navigation.features.ShopNavigation

fun ImageView.showSaved(isSaved: Boolean) {
    setImageResource(if (isSaved) commonDrawable.ic_round_favorite_24 else commonDrawable.ic_round_favorite_border_24)
    contentDescription = if (isSaved) "Прибрати з обраних" else "Додати до обраних"
}

/** The round button is filled when the word is saved. */
fun FloatingActionButton.showSaved(isSaved: Boolean) {
    (this as ImageView).showSaved(isSaved)
    val surface = context.color(commonColor.md_theme_light_surface)
    val primary = context.color(commonColor.md_theme_light_primary)
    backgroundTintList = (if (isSaved) primary else surface).toStateList()
    imageTintList = (if (isSaved) Color.WHITE else primary).toStateList()
}

/** For TalkBack: the word stays on the screen, only the heart changes. */
fun getSavedText(isSaved: Boolean) = if (isSaved) "Додано до обраних" else "Прибрано з обраних"

/** The words are saved only with the subscription. */
fun ShopNavigation.createLikeOffer(
    context: Context,
    discount: BillingState?,
): BottomSheetDialogFragment = navigateSub(discount) {
    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_LIKE)
    navigate(context, ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_LIKE))
}
