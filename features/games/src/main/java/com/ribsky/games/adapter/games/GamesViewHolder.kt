package com.ribsky.games.adapter.games

import android.annotation.SuppressLint
import android.graphics.PorterDuff
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.games.databinding.ItemGameBinding
import com.ribsky.games.model.GameModel
import org.koin.java.KoinJavaComponent.inject

class GamesViewHolder(private val binding: ItemGameBinding) :
    RecyclerView.ViewHolder(binding.root) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)

    @SuppressLint("NotifyDataSetChanged")
    fun bind(
        item: GameModel,
        onClickListener: GamesAdapter.OnClickListener,
    ) = with(binding) {
        root.onTap {
            onClickListener.onClick(item)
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

        tvIcon.loadImage(storage.getReferenceFromUrl(item.image)) {
            placeholder(null)
            error(null)
        }

        if (item.isPicked) {
            checkbox.setImageResource(commonDrawable.ic_round_check_circle_24)
        } else {
            checkbox.setImageResource(commonDrawable.ic_round_check_circle_outline_24)
        }

        if (item.isActive) {
            tvIcon.setColorFilter(item.getPrimaryColor().toColor(), PorterDuff.Mode.SRC_IN)
            image.setBackgroundColor(item.getBackgroundColor().toColor())
            checkbox.setColorFilter("#64B5F6".toColor(), PorterDuff.Mode.SRC_IN)
        } else {
            tvIcon.setColorFilter("#989898".toColor(), PorterDuff.Mode.SRC_IN)
            image.setBackgroundColor(root.context.color(commonColor.placeholder))
            checkbox.setImageResource(commonDrawable.ic_outline_lock_24)
            checkbox.setColorFilter(root.context.color(commonColor.placeholder), PorterDuff.Mode.SRC_IN)
        }

        if (item.isInProgress()) {
            checkbox.setImageResource(commonDrawable.ic_outline_draw_24)
            checkbox.setColorFilter(root.context.color(commonColor.placeholder), PorterDuff.Mode.SRC_IN)
        }
    }
}
