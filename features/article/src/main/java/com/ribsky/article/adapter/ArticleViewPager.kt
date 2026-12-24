package com.ribsky.article.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.ribsky.article.ui.fragments.ArticleClosedFragment
import com.ribsky.article.ui.fragments.base.BaseArticleFragment

class ArticleViewPager(fa: FragmentActivity) : FragmentStateAdapter(fa) {

    private var list: List<BaseArticleFragment<*>> = emptyList()

    fun setFragments(list: List<BaseArticleFragment<*>>) {
        this.list = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = list.size

    override fun createFragment(position: Int): Fragment = list[position]

    // After a purchase the open slide takes the place of the closed one
    override fun getItemId(position: Int): Long =
        if (list[position] is ArticleClosedFragment) CLOSED_ID else position.toLong()

    override fun containsItem(itemId: Long): Boolean = list.indices.any { getItemId(it) == itemId }

    private companion object {
        const val CLOSED_ID = -2L
    }
}
