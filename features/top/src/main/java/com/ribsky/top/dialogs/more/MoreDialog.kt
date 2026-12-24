package com.ribsky.top.dialogs.more

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.top.utils.AnimExt.Companion.tryToSwapAnimation
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.top.databinding.DialogDownBinding
import com.ribsky.top.dialogs.base.BaseTopDialog

class MoreDialog(
    type: TopDialogsNavigation.Type? = null,
    users: List<TopDialogsNavigation.UserModel> = listOf(),
    onDismiss: () -> Unit = {},
) : BaseTopDialog<DialogDownBinding>(DialogDownBinding::inflate, type, users, onDismiss) {

    override fun initViews(type: TopDialogsNavigation.Type) = with(binding) {
        tvTitle.text = "Ще трішечки! 😻"
        tvDescription.text = "Ще ${getMissing(1)} — і ти піднімешся в рейтингу"
        show(
            btnNext = btnNext,
            rows = listOf(layoutTopView, layoutTopView3, layoutTopView4),
            event = when (type) {
                TopDialogsNavigation.Type.STARS -> Analytics.Event.TOP_MORE_STARS
                TopDialogsNavigation.Type.TESTS -> Analytics.Event.TOP_MORE_TESTS
            },
            sound = commonRaw.sound_up
        ) { tryToSwapAnimation(layoutTopView) }
    }

    companion object {

        fun newInstance(
            type: TopDialogsNavigation.Type,
            users: List<TopDialogsNavigation.UserModel>,
            onDismiss: () -> Unit,
        ) = MoreDialog(type, users, onDismiss)
    }
}
