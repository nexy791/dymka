package com.ribsky.top.dialogs.down

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.top.utils.AnimExt.Companion.swapAnimation
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.top.databinding.DialogDownBinding
import com.ribsky.top.dialogs.base.BaseTopDialog

class DownDialog(
    type: TopDialogsNavigation.Type? = null,
    users: List<TopDialogsNavigation.UserModel> = listOf(),
    onDismiss: () -> Unit = {},
) : BaseTopDialog<DialogDownBinding>(DialogDownBinding::inflate, type, users, onDismiss) {

    override fun initViews(type: TopDialogsNavigation.Type) = with(binding) {
        show(
            btnNext = btnNext,
            rows = listOf(layoutTopView, layoutTopView4, layoutTopView3),
            event = when (type) {
                TopDialogsNavigation.Type.STARS -> Analytics.Event.TOP_DOWN_STARS
                TopDialogsNavigation.Type.TESTS -> Analytics.Event.TOP_DOWN_TESTS
            },
            sound = commonRaw.sound_down
        ) { swapAnimation(layoutTopView, layoutTopView4) }
    }

    companion object {

        fun newInstance(
            type: TopDialogsNavigation.Type,
            users: List<TopDialogsNavigation.UserModel>,
            onDismiss: () -> Unit,
        ) = DownDialog(type, users, onDismiss)
    }
}
