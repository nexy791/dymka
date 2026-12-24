package com.ribsky.games.adapter.games

import android.graphics.PorterDuff
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.games.databinding.ItemGameBinding
import com.ribsky.games.model.GameModel
import org.koin.java.KoinJavaComponent.inject

class GamesAdapter(private val onClick: (GameModel) -> Unit) :
    BindingAdapter<GameModel, ItemGameBinding>(
        ItemGameBinding::inflate,
        itemCallback({ it }, { it.isPicked })
    ) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    fun setPicked(game: GameModel) {
        currentList.forEachIndexed { index, item ->
            val isPicked = item.id == game.id
            if (item.isPicked == isPicked) return@forEachIndexed
            item.isPicked = isPicked
            // With a payload the card stays the same view and does not blink
            notifyItemChanged(index, Unit)
        }
    }

    fun getPicked(): GameModel? = currentList.find { it.isPicked }

    override fun ItemGameBinding.bind(item: GameModel) {
        root.onTap {
            onClick(item)
        }
        tvTitle.text = item.title
        root.setSpokenState(
            when {
                item.isInProgress() -> "У розробці"
                !item.isActive -> "Заблоковано"
                item.isPicked -> "Вибрано"
                else -> "Не вибрано"
            }
        )

        item.showIcon(storage, tvIcon, image, item.isActive)

        if (item.isPicked) {
            checkbox.setImageResource(commonDrawable.ic_round_check_circle_24)
        } else {
            checkbox.setImageResource(commonDrawable.ic_round_check_circle_outline_24)
        }

        if (item.isActive) {
            checkbox.setColorFilter("#64B5F6".toColor(), PorterDuff.Mode.SRC_IN)
        } else {
            checkbox.setImageResource(commonDrawable.ic_outline_lock_24)
            checkbox.setColorFilter(root.context.color(commonColor.placeholder), PorterDuff.Mode.SRC_IN)
        }

        if (item.isInProgress()) {
            checkbox.setImageResource(commonDrawable.ic_outline_draw_24)
            checkbox.setColorFilter(root.context.color(commonColor.placeholder), PorterDuff.Mode.SRC_IN)
        }
    }
}
