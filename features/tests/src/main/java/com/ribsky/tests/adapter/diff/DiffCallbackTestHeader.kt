package com.ribsky.tests.adapter.diff

import androidx.recyclerview.widget.DiffUtil
import com.ribsky.tests.model.TestHeaderModel

object DiffCallbackTestHeader : DiffUtil.ItemCallback<TestHeaderModel>() {
    override fun areItemsTheSame(oldItem: TestHeaderModel, newItem: TestHeaderModel): Boolean = true

    override fun areContentsTheSame(oldItem: TestHeaderModel, newItem: TestHeaderModel): Boolean =
        oldItem == newItem
}
