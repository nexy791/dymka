package com.ribsky.tests.adapter.header

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatAnswers
import com.ribsky.tests.databinding.ItemTestHeaderBinding
import com.ribsky.tests.model.TestHeaderModel

class TestHeaderAdapter(private val callback: OnClickListener) :
    BindingAdapter<TestHeaderModel, ItemTestHeaderBinding>(
        ItemTestHeaderBinding::inflate,
        // The numbers change in place
        itemCallback({}, payload = { _, _ -> Unit })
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
            if (item.blitzRecord > 0) "\uD83C\uDFC6 Рекорд: ${item.blitzRecord.formatAnswers()}" else "Скільки відповідей встигнеш дати?"
        tvStress.text = item.stress?.let { "Вивчено ${it.learned} з ${it.total} слів" } ?: "Перевір, чи правильно наголошуєш"
        progressStress.max = item.stress?.total ?: 1
        progressStress.progress = item.stress?.learned ?: 0
        tvFavorites.text = when {
            item.savedWordsCount + item.savedStressCount == 0 ->
                "Познач слово сердечком у тесті, «Бліц» або «Наголосах», щоб повторити його тут"

            else -> "Слова з тестів: ${item.savedWordsCount} · Наголоси: ${item.savedStressCount}"
        }
    }
}
