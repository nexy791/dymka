package com.ribsky.dialogs.factory.bot

import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.ActionExt.Companion.openLink
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.databinding.DialogBotInfoBinding

/** What to know before a talk with the cat. The whole legal text is in the rules. */
class BotInfoSheet : BaseSheet<DialogBotInfoBinding>(DialogBotInfoBinding::inflate) {

    override fun initViews() = with(binding) {
        btnRules.onTap { activity?.openLink(Const.RULES_LINK) }
        btnClose.onTap { dismiss() }
    }
}
