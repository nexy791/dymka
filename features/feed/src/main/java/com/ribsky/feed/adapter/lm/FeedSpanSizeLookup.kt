package com.ribsky.feed.adapter.lm

import androidx.recyclerview.widget.GridLayoutManager

/** The cards above the topics take the whole row, the topics share one. */
class FeedSpanSizeLookup(
    private val getTopicsInRow: () -> Int,
    private val getCardsCount: () -> Int,
) : GridLayoutManager.SpanSizeLookup() {

    override fun getSpanSize(position: Int): Int = if (position < getCardsCount()) getTopicsInRow() else 1
}
