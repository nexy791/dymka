package com.ribsky.common.ui.cats

import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.common.databinding.ItemCatsBinding
import com.ribsky.common.databinding.ItemCatsMoreBinding
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.domain.model.top.BaseTopModel

/** The photos of the users with Premium in one row and a chip about the others after them. */
class CatsRow(recyclerView: RecyclerView, private val onClick: () -> Unit) {

    private val cats = object : BindingAdapter<BaseTopModel, ItemCatsBinding>(
        ItemCatsBinding::inflate,
        itemCallback({ it }, { it.image })
    ) {
        override fun ItemCatsBinding.bind(item: BaseTopModel) {
            root.onTap { onClick() }
            imageView.loadImage(item.image)
        }
    }

    private val more = object : BindingAdapter<Unit, ItemCatsMoreBinding>(
        ItemCatsMoreBinding::inflate,
        itemCallback({})
    ) {
        override fun ItemCatsMoreBinding.bind(item: Unit) {
            root.onTap { onClick() }
        }
    }

    init {
        recyclerView.layoutManager =
            LinearLayoutManager(recyclerView.context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = ConcatAdapter(cats, more)
    }

    fun show(users: List<BaseTopModel>) {
        cats.submitList(users)
        more.submitList(listOf(Unit))
    }
}
