package com.ribsky.feed.adapter.goal

import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsV2
import com.ribsky.feed.databinding.ItemStarGoalBinding
import com.ribsky.feed.model.StarGoalModel

class StarGoalAdapter(private val onClick: (StarGoalModel) -> Unit) :
    BindingAdapter<StarGoalModel, ItemStarGoalBinding>(
        ItemStarGoalBinding::inflate,
        itemCallback({ it.nextTopicName })
    ) {

    override fun ItemStarGoalBinding.bind(item: StarGoalModel) {
        root.onTap { onClick(item) }
        tvTitle.text = "Набери ще ${(item.needStars - item.stars).formatStarsV2()}"
        tvCount.text = "${item.stars}/${item.needStars}"
        tvCount.contentDescription = "Набрано ${item.stars} з ${item.needStars}"
        tvDescription.text =
            "у темі «${item.topicName}», щоб відкрити тему «${item.nextTopicName}»"
        progressBar.max = item.needStars
        progressBar.setProgressCompat(item.stars, true)
    }
}
