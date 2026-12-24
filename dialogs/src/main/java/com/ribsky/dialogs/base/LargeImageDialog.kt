package com.ribsky.dialogs.base

import android.content.DialogInterface
import androidx.core.view.isVisible
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.AnimExt.Companion.countUp
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.dialogs.databinding.DialogLargeBinding
import com.ribsky.dialogs.databinding.ItemDialogActionBinding

class LargeImageDialog(
    private val config: Config? = null,
) : BaseSheet<DialogLargeBinding>(DialogLargeBinding::inflate) {

    data class Config(
        var title: String = "",
        /** The number in the title grows from zero. */
        var counter: Counter? = null,
        var isCelebration: Boolean = false,
        var description: String = "",
        var image: Int? = null,

        override var positiveButton: ButtonConfig? = null,
        override var negativeButton: ButtonConfig? = null,
        /** More ways to go on, one under another above the main buttons. */
        var actions: List<ButtonConfig> = emptyList(),

        var isCancelable: Boolean = true,
        var onDismiss: (() -> Unit)? = null,
    ) : ButtonsConfig

    class Counter(val count: Int, val format: (Int) -> String)

    override fun initViews(): Unit = with(binding) {
        if (config == null) {
            dismiss()
            return
        }
        imageView.setImageResource(config.image ?: 0)
        imageView.popIn(MOTION_DELAY)
        tvTitle.text = config.title
        config.counter?.let { tvTitle.countUp(it.count, delay = MOTION_DELAY, format = it.format) }
        if (config.isCelebration) konfettiView.celebrate(Party.burst)
        tvDescription.text = config.description

        btnNext.bind(config.positiveButton, ::dismiss)
        btnCancel.bind(config.negativeButton, ::dismiss)

        containerActions.isVisible = config.actions.isNotEmpty()
        config.actions.forEach { action ->
            ItemDialogActionBinding.inflate(layoutInflater, containerActions, true).root.bind(action, ::dismiss)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        config?.onDismiss?.invoke()
    }

    companion object {
        // The sheet itself comes first
        private const val MOTION_DELAY = 150L

        inline fun create(
            block: Config.() -> Unit,
        ): LargeImageDialog {
            val config = Config().apply(block)
            return LargeImageDialog(config)
        }
    }
}
