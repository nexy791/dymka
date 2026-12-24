package com.ribsky.feed.adapter.goal.holder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsV2
import com.ribsky.feed.adapter.goal.StarGoalAdapter
import com.ribsky.feed.databinding.ItemStarGoalBinding
import com.ribsky.feed.model.StarGoalModel

class StarGoalViewHolder(private val binding: ItemStarGoalBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(item: StarGoalModel, onClickListener: StarGoalAdapter.OnClickListener) = with(binding) {
        root.onTap { onClickListener.onClick(item) }
        tvTitle.text = "Набери ще ${(item.needStars - item.stars).formatStarsV2()}"
        tvCount.text = "${item.stars}/${item.needStars}"
        tvCount.contentDescription = "Набрано ${item.stars} з ${item.needStars}"
        tvDescription.text =
            "у темі «${item.topicName}», щоб відкрити тему «${item.nextTopicName}»"
        progressBar.max = item.needStars
        progressBar.setProgressCompat(item.stars, true)
    }

    companion object {
        fun create(parent: ViewGroup): StarGoalViewHolder {
            val binding = ItemStarGoalBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return StarGoalViewHolder(binding)
        }
    }
}
