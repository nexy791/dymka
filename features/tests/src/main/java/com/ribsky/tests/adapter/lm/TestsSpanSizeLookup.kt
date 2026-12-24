package com.ribsky.tests.adapter.lm

import androidx.recyclerview.widget.GridLayoutManager

/** Only the tiles stand next to each other, the cards and the titles take the whole row. */
class TestsSpanSizeLookup(
    private val columns: Int,
    private val isTile: (position: Int) -> Boolean,
) : GridLayoutManager.SpanSizeLookup() {

    override fun getSpanSize(position: Int): Int = if (isTile(position)) 1 else columns
}
