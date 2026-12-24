package com.ribsky.feed.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.domain.model.paragraph.BaseParagraphModel

object DiffCallbackParagraph : DiffUtil.ItemCallback<BaseParagraphModel>() {
    override fun areItemsTheSame(
        oldItem: BaseParagraphModel,
        newItem: BaseParagraphModel,
    ): Boolean =
        oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: BaseParagraphModel,
        newItem: BaseParagraphModel,
    ): Boolean =
        oldItem.id == newItem.id &&
                oldItem.name == newItem.name &&
                oldItem.description == newItem.description &&
                oldItem.image == newItem.image &&
                oldItem.percent == newItem.percent &&
                oldItem.isEmpty == newItem.isEmpty &&
                oldItem.stars == newItem.stars &&
                oldItem.starsHave == newItem.starsHave &&
                oldItem.isEnoughStars == newItem.isEnoughStars &&
                oldItem.ownStars == newItem.ownStars &&
                oldItem.ownStarsTotal == newItem.ownStarsTotal
}
