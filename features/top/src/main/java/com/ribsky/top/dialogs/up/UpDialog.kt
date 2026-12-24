package com.ribsky.top.dialogs.up

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.top.databinding.DialogUpBinding
import com.ribsky.top.dialogs.base.BaseTopDialog
import com.ribsky.top.utils.AnimExt.Companion.swapAnimation

class UpDialog(
    type: TopDialogsNavigation.Type? = null,
    users: List<TopDialogsNavigation.UserModel> = listOf(),
    onDismiss: () -> Unit = {},
) : BaseTopDialog<DialogUpBinding>(DialogUpBinding::inflate, type, users, onDismiss) {

    override fun initViews(type: TopDialogsNavigation.Type) = with(binding) {
        konfettiView.celebrate(Party.rain)
        getMissing(2)?.let { tvDescription.text = "Вітаємо з новим місцем у рейтингу! Ще $it — і піднімешся вище" }
        show(
            btnNext = btnNext,
            rows = listOf(layoutTopView4, layoutTopView, layoutTopView3),
            event = when (type) {
                TopDialogsNavigation.Type.STARS -> Analytics.Event.TOP_UP_STARS
                TopDialogsNavigation.Type.TESTS -> Analytics.Event.TOP_UP_TESTS
            },
            sound = commonRaw.sound_up
        ) { swapAnimation(layoutTopView, layoutTopView4) }
    }

    companion object {

        fun newInstance(
            type: TopDialogsNavigation.Type,
            users: List<TopDialogsNavigation.UserModel>,
            onDismiss: () -> Unit,
        ) = UpDialog(type, users, onDismiss)
    }
}
