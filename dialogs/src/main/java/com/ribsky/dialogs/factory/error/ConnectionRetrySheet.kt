package com.ribsky.dialogs.factory.error

import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.databinding.DialogConnectionBinding

/** No internet for something that the user has just asked for. */
class ConnectionRetrySheet(
    private val onSettings: () -> Unit = {},
    private val onRetry: (() -> Unit)? = null,
) : BaseSheet<DialogConnectionBinding>(DialogConnectionBinding::inflate) {

    override fun initViews() {
        // The system creates the sheet again without its action
        if (onRetry == null) return dismiss()
        binding.btnNext.onTap {
            dismiss()
            onRetry.invoke()
        }
        binding.btnCancel.onTap {
            dismiss()
            onSettings()
        }
    }
}
