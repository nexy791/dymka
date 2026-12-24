package com.ribsky.lessons.adapter.lessons.item

import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.BindingHolder
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.utils.SizeUtils.Companion.px
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.lessons.databinding.ItemLessonBinding

class LessonsAdapter(private val onClick: (BaseLessonModel) -> Unit) :
    BindingAdapter<BaseLessonModel, ItemLessonBinding>(
        ItemLessonBinding::inflate,
        itemCallback({ it.id })
    ) {

    /** The ids of the lessons that work without the internet. */
    var downloaded: Set<String> = emptySet()
        set(value) {
            val changed = (value - field) + (field - value)
            field = value
            currentList.forEachIndexed { index, lesson ->
                if (lesson.id in changed) notifyItemChanged(index, Unit)
            }
        }

    override fun onBindViewHolder(holder: BindingHolder<ItemLessonBinding>, position: Int) {
        super.onBindViewHolder(holder, position)
        holder.binding.tvNumber.text = "${position + 1}"
    }

    override fun onBindViewHolder(
        holder: BindingHolder<ItemLessonBinding>,
        position: Int,
        payloads: List<Any>,
    ) {
        // The card does not blink while the topic is downloaded
        if (payloads.isEmpty()) onBindViewHolder(holder, position)
        else holder.binding.bindInfo(getItem(position))
    }

    override fun ItemLessonBinding.bind(item: BaseLessonModel) {
        root.onTap { onClick(item) }
        ivDone.isVisible = item.isDone
        tvNumber.isInvisible = item.isDone
        tvTitle.text = item.name
        tvDescription.text = item.description
        bindInfo(item)
        ivPrem.isVisible = item.hasPrem && !item.isGift && item.stars == 0 && !item.isInProgress()
        ratingBar.apply {
            stars = item.stars
            isVisible = !ivPrem.isVisible && !item.isInProgress()
        }
    }

    private fun ItemLessonBinding.bindInfo(item: BaseLessonModel) {
        val isDownloaded = item.id in downloaded
        val length = item.formatLength()
        tvInfo.text = when {
            item.isInProgress() -> "У розробці"
            item.isGift -> listOf("🎁 Твій безкоштовний урок", length).filter { it.isNotEmpty() }.joinToString(" · ")
            isDownloaded && length.isEmpty() -> "Завантажено"
            else -> length
        }
        tvInfo.contentDescription =
            if (isDownloaded && tvInfo.text != "Завантажено") "${tvInfo.text}. Завантажено" else null
        val icon = if (isDownloaded) root.context.getDrawable(commonDrawable.ic_round_download_done_24) else null
        icon?.setBounds(0, 0, 16.px, 16.px)
        tvInfo.setCompoundDrawablesRelative(icon, null, null, null)
    }
}
