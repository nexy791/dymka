package com.ribsky.navigation.features

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseViewModel
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub

/**
 * For something closed: the sheet with Premium comes first, the shop opens from its button.
 * The buttons that are called "Преміум" themselves [open] the shop at once.
 * With Premium there is nothing to offer, so the shop opens at once.
 */
fun ShopNavigation.offer(activity: AppCompatActivity, viewModel: BaseViewModel, source: ShopSource) {
    if (viewModel.isSub) return open(activity, source)
    Analytics.logEvent(Analytics.Event.premiumOffered(source.name.lowercase()))
    activity.showBottomSheetDialog(navigateSub(viewModel.discount) { open(activity, source) })
}

fun ShopNavigation.offer(fragment: Fragment, viewModel: BaseViewModel, source: ShopSource) {
    (fragment.activity as? AppCompatActivity)?.let { offer(it, viewModel, source) }
}
