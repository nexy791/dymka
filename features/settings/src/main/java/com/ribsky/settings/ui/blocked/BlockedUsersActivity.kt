package com.ribsky.settings.ui.blocked

import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.settings.adapter.blocked.BlockedUsersAdapter
import com.ribsky.settings.databinding.ActivityBlockedUsersBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class BlockedUsersActivity :
    BaseActivity<BlockedUsersViewModel, ActivityBlockedUsersBinding>(
        ActivityBlockedUsersBinding::inflate
    ) {

    override val viewModel: BlockedUsersViewModel by viewModel()

    private var mAdapter: BlockedUsersAdapter? = null

    override fun initView() = with(binding) {
        toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        mAdapter = BlockedUsersAdapter(viewModel::unblock)
        recyclerView.layoutManager = LinearLayoutManager(this@BlockedUsersActivity)
        recyclerView.adapter = mAdapter
        recyclerView.limitContentWidth()
    }

    override fun initObs() {
        viewModel.blockedUsers.observe(this) {
            mAdapter?.submitList(it)
            binding.layoutEmpty.isVisible = it.isEmpty()
        }
    }

    override fun clear() {
        mAdapter = null
    }
}
