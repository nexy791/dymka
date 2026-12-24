package com.ribsky.feed.adapter.paragraph

import android.view.View
import android.widget.TextView
import androidx.core.view.isGone
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.drawable
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.GrayscaleTransformation
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.core.utils.SizeUtils.Companion.px
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.feed.databinding.ItemParagraphBinding
import org.koin.java.KoinJavaComponent

class ParagraphAdapter(private val onClick: (model: BaseParagraphModel, card: View) -> Unit) :
    BindingAdapter<BaseParagraphModel, ItemParagraphBinding>(
        ItemParagraphBinding::inflate,
        itemCallback({ it.id }, { it.shownFields })
    ) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    override fun ItemParagraphBinding.bind(item: BaseParagraphModel) {
        root.onTap { onClick(item, root) }
        // The list of lessons finds its card by this name when the user comes back
        root.transitionName = "paragraph_${item.id}"
        tvTitle.text = item.name
        tvStars.showStars(item)
        // The screen shows the progress with the color of the picture
        root.setSpokenState("Пройдено ${item.percent.toInt()}%, зірок: ${item.ownStars} з ${item.ownStarsTotal}")
        background.loadImage(storage.getReferenceFromUrl(item.image), transformation = GrayscaleTransformation(100 - item.percent)) {
            placeholder(commonDrawable.placeholder_content)
        }
    }

    private fun TextView.showStars(item: BaseParagraphModel) {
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

    private companion object {

        val BaseParagraphModel.shownFields: List<Any?>
            get() = listOf(
                name, description, image, percent, isEmpty, stars, starsHave, isEnoughStars, ownStars, ownStarsTotal
            )
    }
}
