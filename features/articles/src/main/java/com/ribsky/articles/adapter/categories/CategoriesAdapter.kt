package com.ribsky.articles.adapter.categories

import com.ribsky.articles.databinding.ItemArticleCategoryBinding
import com.ribsky.articles.model.CategoryModel
import com.ribsky.common.alias.commonColor
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.setSpokenState
import com.ribsky.common.utils.ext.ResourceExt.Companion.color
import com.ribsky.common.utils.ext.ResourceExt.Companion.toStateList
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

class CategoriesAdapter(private val onClick: (CategoryModel) -> Unit) :
    BindingAdapter<CategoryModel, ItemArticleCategoryBinding>(
        ItemArticleCategoryBinding::inflate,
        itemCallback({ it }, { it.selected })
    ) {

    override fun ItemArticleCategoryBinding.bind(item: CategoryModel) {
        root.onTap(commonRaw.sound_pick) { onClick(item) }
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
