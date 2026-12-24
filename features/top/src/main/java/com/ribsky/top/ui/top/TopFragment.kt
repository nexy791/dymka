package com.ribsky.top.ui.top

import android.os.Bundle
import com.google.android.material.tabs.TabLayoutMediator
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.top.adapter.pager.BaseTopViewPagerAdapter
import com.ribsky.top.adapter.pager.TopViewPagerAdapter
import com.ribsky.top.databinding.FragmentTopBinding
import com.ribsky.top.ui.base.BaseTopRecyclerFragment
import com.ribsky.top.ui.blitz.TopBlitzFragment
import com.ribsky.top.ui.stars.TopStarsFragment
import com.ribsky.top.ui.streak.TopStreakFragment
import com.ribsky.top.ui.tests.TopTestsFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class TopFragment : BaseFragment<TopViewModel, FragmentTopBinding>(FragmentTopBinding::inflate) {
    override val viewModel: TopViewModel by viewModel()

    private var adapter: BaseTopViewPagerAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
    }

    override fun initView() {
        initAdapter()
        initPager()
    }

    private fun initAdapter() {
        adapter = TopViewPagerAdapter(this).apply {
            setTitles(listOf("Дні \uD83D\uDD25", "Зірки ⭐", "Тести \uD83D\uDCDA", "Бліц ⚡"))
            setFragments(
                listOf(
                    TopStreakFragment.newInstance(),
                    TopStarsFragment.newInstance(),
                    TopTestsFragment.newInstance(),
                    TopBlitzFragment.newInstance(),
                )
            )
        }
    }

    private fun initPager() = with(binding) {
        pager.adapter = adapter
        TabLayoutMediator(tabLayout, pager) { tab, position ->
            tab.text = adapter?.createTitle(position)
            tab.view.onTap(commonRaw.sound_pick) {}
        }.attach()
    }

    override fun initObs() {
        viewModel.blockedUsersEvent.observe(viewLifecycleOwner) {
            childFragmentManager.fragments.forEach {
                (it as? BaseTopRecyclerFragment<*>)?.viewModel?.loadUsers()
            }
        }
    }

    override fun clear() {
        adapter = null
    }
}
