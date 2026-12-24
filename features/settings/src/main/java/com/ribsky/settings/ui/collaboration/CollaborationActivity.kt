package com.ribsky.settings.ui.collaboration

import android.content.res.ColorStateList
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.ui.snackbar.ActionSnackbar
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.ActionExt.Companion.writeLetter
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.settings.databinding.ActivityCollaborationBinding
import com.ribsky.settings.databinding.ItemReasonBinding

/** Says that the app is open to working together. The rows only name the reasons, the one button opens a letter. */
class CollaborationActivity :
    BaseActivity<CollaborationViewModel, ActivityCollaborationBinding>(
        ActivityCollaborationBinding::inflate
    ) {

    override val viewModel: CollaborationViewModel by viewModels()

    override fun initView() = with(binding) {
        Analytics.logEvent(Analytics.Event.COLLABORATION_OPEN)
        toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        ivCat.popIn()
        scrollView.limitContentWidth()
        containerWrite.limitContentWidth()
        tvEmail.text = Const.EMAIL
        btnWrite.onTap { write() }
        addReason(commonDrawable.ic_round_videocam_24, commonColor.streak_progress, "Знімаєш відео про dymka?")
        addReason(commonDrawable.ic_round_handshake_24, commonColor.blue, "Маєш для нас пропозицію?")
        addReason(commonDrawable.ic_round_lightbulb_24, commonColor.streak, "Маєш ідею для застосунку?")
        addReason(
            commonDrawable.ic_round_bug_report_24,
            commonColor.right_answer_text,
            "Знайшлася помилка в\u00A0застосунку, уроці чи тесті?"
        )
    }

    private fun addReason(icon: Int, color: Int, text: String) {
        val tint = ContextCompat.getColor(this, color)
        ItemReasonBinding.inflate(layoutInflater, binding.containerReasons, true).run {
            ivIcon.setImageResource(icon)
            ivIcon.imageTintList = ColorStateList.valueOf(tint)
            ivIcon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(tint, TILE_ALPHA))
            tvText.text = text
        }
    }

    private fun write() {
        Analytics.logEvent(Analytics.Event.COLLABORATION_WRITE)
        val isOpened = writeLetter(
            subject = "Співпраця з dymka",
            text = "Розкажи, що маєш на думці, а якщо знімаєш відео, додай посилання на свій канал.\n\n"
        )
        if (!isOpened) showAddress()
    }

    private fun showAddress() = ActionSnackbar.create(
        view = binding.root,
        message = "Поштовий застосунок не знайдено. Напиши нам:\n${Const.EMAIL}",
        action = "Скопіювати"
    ) { copy(Const.EMAIL) }.setAnchorView(binding.containerWrite).show()

    private companion object {
        const val TILE_ALPHA = 0x29
    }
}
