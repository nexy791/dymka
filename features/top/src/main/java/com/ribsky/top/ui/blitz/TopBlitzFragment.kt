package com.ribsky.top.ui.blitz

import com.ribsky.top.ui.base.BaseTopRecyclerFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class TopBlitzFragment : BaseTopRecyclerFragment<TopBlitzViewModel>() {

    companion object {
        fun newInstance() = TopBlitzFragment()
    }
    override val viewModel: TopBlitzViewModel by viewModel()
}
