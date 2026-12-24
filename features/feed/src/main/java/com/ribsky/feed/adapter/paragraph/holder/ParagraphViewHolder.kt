package com.ribsky.feed.adapter.paragraph.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.drawable
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.GrayscaleTransformation
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.core.utils.SizeUtils.Companion.px
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.feed.adapter.paragraph.ParagraphAdapter
import com.ribsky.feed.databinding.ItemParagraphBinding
import org.koin.java.KoinJavaComponent

class ParagraphViewHolder(private val binding: ItemParagraphBinding) :
    RecyclerView.ViewHolder(binding.root) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    fun bind(item: BaseParagraphModel, onClickListener: ParagraphAdapter.OnClickListener) =
        with(binding) {
            root.onTap {
                onClickListener.onClick(item, root)
            }
            // The list of lessons finds its card by this name when the user comes back
            root.transitionName = "paragraph_${item.id}"
            tvTitle.text = item.name
            showStars(item)
            // The screen shows the progress with the color of the picture
            root.setSpokenState("Пройдено ${item.percent.toInt()}%, зірок: ${item.ownStars} з ${item.ownStarsTotal}")
            background.loadImage(storage.getReferenceFromUrl(item.image), transformation = GrayscaleTransformation(100 - item.percent)) {
                placeholder(commonDrawable.placeholder_content)
            }
        }

    private fun showStars(item: BaseParagraphModel) = with(binding.tvStars) {
        isGone = item.ownStarsTotal == 0
        text = "${item.ownStars}/${item.ownStarsTotal}"
        val isFull = item.ownStars >= item.ownStarsTotal
        backgroundTintList =
            context.color(if (isFull) commonColor.streak else commonColor.stars_pill).toStateList()
        val star = when {
            item.ownStars == 0 -> commonDrawable.ic_round_star_border_24
            else -> commonDrawable.ic_round_star_24
        }
        val icon = context.drawable(star)?.mutate()?.apply {
            setTint(context.color(if (isFull) commonColor.white else commonColor.streak))
            val size = 18.px
            setBounds(0, 0, size, size)
        }
        setCompoundDrawablesRelative(icon, null, null, null)
    }

    companion object {
        fun create(parent: ViewGroup): ParagraphViewHolder {
            val binding = ItemParagraphBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ParagraphViewHolder(binding)
        }
    }
}
