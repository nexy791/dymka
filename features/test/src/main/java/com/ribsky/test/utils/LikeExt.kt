package com.ribsky.test.utils

import android.graphics.Color
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.ribsky.common.alias.commonColor
import com.ribsky.common.base.BaseViewModel
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.showSaved
import com.ribsky.dialogs.factory.favorite.SaveLimitFactory
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import com.ribsky.test.ui.favorites.FavoritesActivity

/** The round button is filled when the word is saved. */
fun FloatingActionButton.showSaved(isSaved: Boolean) {
    (this as ImageView).showSaved(isSaved)
    val surface = context.color(commonColor.md_theme_light_surface)
    val primary = context.color(commonColor.md_theme_light_primary)
    backgroundTintList = (if (isSaved) primary else surface).toStateList()
    imageTintList = (if (isSaved) Color.WHITE else primary).toStateList()
}

/** The free places are taken: the subscription or an old word that can go. */
fun AppCompatActivity.createSaveLimitDialog(
    shopNavigation: ShopNavigation,
    viewModel: BaseViewModel,
): BottomSheetDialogFragment =
    SaveLimitFactory(
        onPremium = { shopNavigation.offer(this, viewModel, ShopSource.LIKE) },
        onRemove = { startActivity(FavoritesActivity.createListIntent(this)) }
    ).createDialog()
