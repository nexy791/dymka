package com.ribsky.tests.adapter.header

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.tests.databinding.ItemTestHeaderBinding
import com.ribsky.tests.model.TestHeaderModel

class TestHeaderViewHolder(private val binding: ItemTestHeaderBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(
        item: TestHeaderModel,
        onClickListener: TestHeaderAdapter.OnClickListener,
    ) = with(binding) {
        cardGame.onTap { onClickListener.onGameClick() }
        cardBlitz.onTap { onClickListener.onBlitzClick() }
        cardStress.onTap { onClickListener.onStressClick() }
        cardFavorites.onTap { onClickListener.onFavoritesClick() }
        cardScore.onTap { onClickListener.onScoreInfoClick() }
        btnScore.onTap { onClickListener.onScoreInfoClick() }
        tvCoins.text = "${item.score}/∞"
        tvBlitz.text =
            if (item.blitzRecord > 0) "\uD83C\uDFC6 Рекорд: ${item.blitzRecord.formatAnswers()}" else "Скільки встигнеш за 60 секунд?"
        tvStress.text = "Вивчено ${item.learnedStressCount} з ${item.totalStressCount} слів"
        progressStress.max = item.totalStressCount
        progressStress.progress = item.learnedStressCount
        tvFavorites.text = when {
            item.savedWordsCount + item.savedStressCount == 0 ->
                "Познач слово сердечком у тесті, «Бліц» або «Наголосах», щоб повторити його тут"

            else -> "Слова з тестів: ${item.savedWordsCount} · Наголоси: ${item.savedStressCount}"
        }
        ivFavoritesNext.setImageResource(
            if (item.isSavedOpen) commonDrawable.ic_round_navigate_next_24 else commonDrawable.ic_outline_lock_24
        )
        cardFavorites.setSpokenState(if (item.isSavedOpen) null else "Заблоковано")
    }

    companion object {
        fun create(parent: ViewGroup): TestHeaderViewHolder {
            val binding = ItemTestHeaderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return TestHeaderViewHolder(binding)
        }
    }
}
