package com.ribsky.dialogs.base

import android.content.DialogInterface
import com.ribsky.common.base.BaseSheetFullScreen
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.databinding.DialogFullScreenBinding

class FullScreenDialog(
    private val config: Config? = null,
) : BaseSheetFullScreen<DialogFullScreenBinding>(DialogFullScreenBinding::inflate) {

    data class Config(
        var title: String = "",
        var description: String = "",
        var details: String = "",
        var onRetry: (() -> Unit)? = null,
        var onDismiss: () -> Unit = {},
    )

    // The action starts when this window is gone: it may show the next one
    private var isRetry = false

    override fun initViews() = with(binding) {
        if (config == null) {
            dismiss()
            return@with
        }
        tvTitle.text = config.title
        tvDescription.text = config.description

        ivClose.onTap { dismiss() }
        if (config.onRetry == null) {
            btnNext.text = "Зрозуміло"
            btnNext.icon = null
        }
        btnNext.onTap {
            isRetry = config.onRetry != null
            dismiss()
        }
        btnSupport.onTap {
            sendEmail(
                subject = "dymka повідомити про проблему",
                text = "«${config.details}»"
            )
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (isRetry) config?.onRetry?.invoke() else config?.onDismiss?.invoke()
    }

    companion object {
        inline fun create(
            block: Config.() -> Unit,
        ): FullScreenDialog {
            val config = Config().apply(block)
            return FullScreenDialog(config)
        }
    }
}
