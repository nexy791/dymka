package com.ribsky.test.adapter.test

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.core.view.isInvisible
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonColor
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.AnimExt.Companion.resetMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.shake
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.test.databinding.ItemTestPickBinding

class TestViewHolder(private val binding: ItemTestPickBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(
        item: BaseWordModel.PickModel,
        isLocked: () -> Boolean,
        onClickListener: TestAdapter.OnClickListener,
    ) = with(binding) {
        root.resetMotion()
        root.setCardBackgroundColor(root.context.color(commonColor.md_theme_light_surface))
        // Another answer was picked, this one shows where the right answer is
        if (item.isShown && item.correct) showCorrect()
        root.setSpokenState(
            when {
                !item.isShown -> null
                item.correct -> "Правильна відповідь"
                else -> "Неправильна відповідь"
            }
        )
        root.setOnClickListener {
            // TalkBack clicks without a touch, so a locked list does not stop it
            if (isLocked()) return@setOnClickListener
            if (item.correct) showCorrect() else showWrong()
            root.setSpokenState(if (item.correct) "Правильно" else "Неправильно")
            onClickListener.onClick(item, bindingAdapterPosition)
            tvIcon.isInvisible = false
        }
        tvTitle.text = item.name.parseAsHtml()
        tvTitle.updateSpokenStress()
        tvIcon.isInvisible = !item.isShown
        tvIcon.text = if (item.correct) "✅" else "❌"
    }

    private fun showCorrect() = with(binding.root) {
        setCardBackgroundColor(context.color(commonColor.answer_correct))
        pulse()
    }

    private fun showWrong() = with(binding.root) {
        setCardBackgroundColor(context.color(commonColor.answer_wrong))
        shake()
    }

    companion object {
        fun create(parent: ViewGroup): TestViewHolder {
            val binding = ItemTestPickBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return TestViewHolder(binding)
        }
    }
}
