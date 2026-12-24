package com.ribsky.feed.adapter.lm

import androidx.recyclerview.widget.GridLayoutManager

/** The cards above the topics take the whole row, two topics share one. */
class FeedSpanSizeLookup(
    private val getCardsCount: () -> Int,
) : GridLayoutManager.SpanSizeLookup() {

    override fun getSpanSize(position: Int): Int = if (position < getCardsCount()) 2 else 1
}
