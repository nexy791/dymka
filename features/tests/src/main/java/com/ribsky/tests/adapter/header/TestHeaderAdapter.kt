package com.ribsky.tests.adapter.header

import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.tests.databinding.ItemTestHeaderBinding
import com.ribsky.tests.model.TestHeaderModel

class TestHeaderAdapter(private val callback: OnClickListener) :
    BindingAdapter<TestHeaderModel, ItemTestHeaderBinding>(
        ItemTestHeaderBinding::inflate,
        itemCallback({})
    ) {

    interface OnClickListener {
        fun onGameClick()
        fun onBlitzClick()
        fun onStressClick()
        fun onFavoritesClick()
        fun onScoreInfoClick()
    }

    override fun ItemTestHeaderBinding.bind(item: TestHeaderModel) {
        cardGame.onTap { callback.onGameClick() }
        cardBlitz.onTap { callback.onBlitzClick() }
        cardStress.onTap { callback.onStressClick() }
        cardFavorites.onTap { callback.onFavoritesClick() }
        cardScore.onTap { callback.onScoreInfoClick() }
        btnScore.onTap { callback.onScoreInfoClick() }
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
}
