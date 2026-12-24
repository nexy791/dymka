package com.ribsky.test.adapter.favorite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.updateSpokenStress
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.test.databinding.ItemFavoriteWordBinding
import com.ribsky.test.model.FavoriteModel
import com.ribsky.test.utils.showSaved
import com.ribsky.test.utils.withStress

class FavoriteWordViewHolder(private val binding: ItemFavoriteWordBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: FavoriteModel.Word, onClickListener: FavoriteAdapter.OnClickListener) = with(binding) {
        tvQuestion.text = item.question.parseAsHtml()
        tvQuestion.isGone = item.question.isBlank()
        if (item.stress != null) {
            tvTitle.text = item.title.withStress(item.stress)
            tvTitle.contentDescription = item.title.withSpokenStress(listOf(item.stress))
        } else {
            tvTitle.text = item.title.parseAsHtml()
            tvTitle.updateSpokenStress()
        }
        tvAnswer.text = item.answer.parseAsHtml()
        tvAnswer.updateSpokenStress()
        tvAnswer.isGone = item.answer.isBlank()
        ivLike.showSaved(item.isSaved)
        ivLike.onTap(commonRaw.sound_pick) {
            ivLike.pulse(1.25f)
            onClickListener.onLikeClick(item.id)
        }
    }

    companion object {
        fun create(parent: ViewGroup): FavoriteWordViewHolder = FavoriteWordViewHolder(
            ItemFavoriteWordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
}
