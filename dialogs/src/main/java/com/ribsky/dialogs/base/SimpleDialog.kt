package com.ribsky.dialogs.base

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.PorterDuff
import com.ribsky.common.base.BaseSheet
import com.ribsky.dialogs.databinding.DialogSimpleBinding

class SimpleDialog(
    private val config: Config? = null,
) : BaseSheet<DialogSimpleBinding>(DialogSimpleBinding::inflate) {

    data class Config(
        var title: String = "",
        var description: String = "",
        var descriptionSize: Float = 16f,
        var imageColor: Int? = Color.parseColor("#90CAF9"),

        var icon: Icon? = null,
        override var positiveButton: ButtonConfig? = null,
        override var negativeButton: ButtonConfig? = null,

        var isCancelable: Boolean = true,
        var onDismiss: (() -> Unit)? = null,
    ) : ButtonsConfig

    data class Icon(
        var icon: Int? = null,
        var color: Int = Color.parseColor("#ffffff"),
        var isAnimated: Boolean = true,
    )

    override fun initViews(): Unit = with(binding) {
        if (config == null) {
            dismiss()
            return
        }
        imageView.apply {
            config.icon?.icon?.let { setImageResource(it) }
            config.icon?.color?.let { setColorFilter(it, PorterDuff.Mode.SRC_IN) }
            config.icon?.isAnimated?.let {
                if (it) {
                    alpha = 0f
                    animate()
                        .scaleX(1.15f)
                        .scaleY(1.15f)
                        .alpha(1f)
                        .translationY(-10f)
                        .setStartDelay(300)
                        .setDuration(300)
                        .withEndAction {
                            animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .translationY(0f)
                                .setDuration(300)
                                .start()
                        }.start()
                }
            }
        }
        image.setBackgroundColor(config.imageColor ?: Color.parseColor("#90CAF9"))

        tvTitle.text = config.title
        tvDescription.apply {
            text = config.description
            textSize = config.descriptionSize
        }

        btnNext.bind(config.positiveButton, ::dismiss)
        btnCancel.bind(config.negativeButton, ::dismiss)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        config?.onDismiss?.invoke()
    }

    companion object {
        inline fun create(
            block: Config.() -> Unit,
        ): SimpleDialog {
            val config = Config().apply(block)
            return SimpleDialog(config)
        }

        fun Config.icon(block: Icon.() -> Unit) {
            val iconConfig = Icon().apply(block)
            icon = iconConfig
        }
    }
}
