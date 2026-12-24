package com.ribsky.common.ui.recycler

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.ribsky.common.alias.Inflate

/** A list with rows of one kind: a child only fills a row in. */
abstract class BindingAdapter<T : Any, VB : ViewBinding>(
    private val inflate: Inflate<VB>,
    callback: DiffUtil.ItemCallback<T>,
) : ListAdapter<T, BindingHolder<VB>>(callback) {

    protected abstract fun VB.bind(item: T)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BindingHolder<VB> =
        BindingHolder(parent.inflateItem(inflate))

    override fun onBindViewHolder(holder: BindingHolder<VB>, position: Int) =
        holder.binding.bind(getItem(position))
}

/** A row that has nothing but its views. */
class BindingHolder<VB : ViewBinding>(val binding: VB) : RecyclerView.ViewHolder(binding.root)

/** The views of a new row, for example `parent.inflateItem(ItemLessonBinding::inflate)`. */
fun <VB : ViewBinding> ViewGroup.inflateItem(inflate: Inflate<VB>): VB =
    inflate(LayoutInflater.from(context), this, false)
