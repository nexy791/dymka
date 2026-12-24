package com.ribsky.articles.adapter.categories

import android.annotation.SuppressLint
import androidx.recyclerview.widget.RecyclerView
import com.ribsky.articles.databinding.ItemArticleCategoryBinding
import com.ribsky.articles.model.CategoryModel
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

class CategoriesViewHolder(private val binding: ItemArticleCategoryBinding) :
    RecyclerView.ViewHolder(binding.root) {

    @SuppressLint("NotifyDataSetChanged")
    fun bind(
        item: CategoryModel,
        onClickListener: CategoriesAdapter.OnClickListener
    ) = with(binding) {
        root.onTap(commonRaw.sound_pick) { onClickListener.onClick(item) }
        chipCategory.text = item.name
        chipCategory.setSpokenState(if (item.selected) "Вибрано" else null)

        if (item.selected) {
            chipCategory.apply {
                chipBackgroundColor = context.color(commonColor.blue).toStateList()
                setTextColor(context.color(commonColor.white))
                chipStrokeWidth = 0f
            }
        } else {
            chipCategory.apply {
                chipBackgroundColor = context.color(commonColor.md_theme_light_surface).toStateList()
                setTextColor(context.color(commonColor.md_theme_light_onSurface))
                chipStrokeWidth = 2f
            }
        }

    }
}
