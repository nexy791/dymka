package com.ribsky.test.adapter.test

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.ribsky.common.ui.recycler.inflateItem
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.test.databinding.ItemTestPickBinding

class TestAdapter(
    private val isLocked: () -> Boolean,
    private val onClickListener: OnClickListener,
) :
    ListAdapter<BaseWordModel.PickModel, TestViewHolder>(itemCallback({ it }, { it.isShown })) {

    fun interface OnClickListener {
        fun onClick(answer: BaseWordModel.PickModel, position: Int)
    }

    fun showAll(position: Int) {
        currentList.forEachIndexed { index, pickModel ->
            if (index != position) {
                pickModel.isShown = true
                notifyItemChanged(index)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestViewHolder =
        TestViewHolder(parent.inflateItem(ItemTestPickBinding::inflate))

    override fun onBindViewHolder(holder: TestViewHolder, position: Int) {
        holder.bind(getItem(position), isLocked, onClickListener)
    }
}
