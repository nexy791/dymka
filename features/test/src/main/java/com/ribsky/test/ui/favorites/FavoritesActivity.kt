package com.ribsky.test.ui.favorites

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.test.adapter.favorite.FavoriteAdapter
import com.ribsky.test.databinding.ActivityFavoritesBinding
import com.ribsky.test.model.FavoriteModel
import com.ribsky.test.ui.TestDetailsActivity
import com.ribsky.test.ui.stress.StressActivity
import com.ribsky.test.utils.finishWithResult
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoritesActivity :
    BaseActivity<FavoritesViewModel, ActivityFavoritesBinding>(ActivityFavoritesBinding::inflate) {

    override val viewModel: FavoritesViewModel by viewModel()

    private var mAdapter: FavoriteAdapter? = null

    // The screen with the tests shows the reward, it has the same one for all the exercises
    private val repeatListener =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            val result = it.data?.let { data ->
                IntentCompat.getParcelableExtra(
                    data,
                    TestNavigation.KEY_TEST_RESULT,
                    TestNavigation.Result::class.java
                )
            }
            if (result == null || result.score == 0 && result.review == null) viewModel.load()
            else finishWithResult(result)
        }

    override fun initView() {
        Analytics.logEvent(Analytics.Event.FAVORITES_OPEN)
        binding.toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        initRecycler()
    }

    private fun initRecycler() = with(binding.recyclerView) {
        mAdapter = FavoriteAdapter(!intent.getBooleanExtra(KEY_LIST, false), object : FavoriteAdapter.OnClickListener {
            override fun onLikeClick(id: String) = viewModel.toggleWord(id)
            override fun onRepeatClick(group: FavoriteModel.Group) = repeat(group)
        })
        limitContentWidth()
        layoutManager = LinearLayoutManager(this@FavoritesActivity)
        adapter = mAdapter
    }

    // Without a limit there is nothing to count
    private fun showCount() = with(binding.tvCount) {
        val limit = viewModel.limit
        isVisible = limit != null
        text = "${viewModel.savedCount}/$limit"
        contentDescription = "Збережено слів: ${viewModel.savedCount}. Безкоштовно можна $limit"
    }

    private fun repeat(group: FavoriteModel.Group) = repeatListener.launch(
        when (group) {
            FavoriteModel.Group.WORDS -> Intent(this, TestDetailsActivity::class.java)
                .putExtra(TestNavigation.KEY_TEST_ID, TestNavigation.FAVORITES_ID)

            FavoriteModel.Group.STRESSES -> StressActivity.createFavoritesIntent(this)
        }
    )

    override fun initObs() {
        viewModel.itemsStatus.observe(this) { result ->
            val items = result.data.orEmpty()
            mAdapter?.submitList(items)
            showCount()
            binding.progressLoading.isVisible =
                result.status == Resource.Status.LOADING && items.isEmpty()
            binding.containerEmpty.isVisible =
                result.status == Resource.Status.SUCCESS && items.isEmpty()
            if (result.status == Resource.Status.ERROR) {
                showErrorDialog(result.exception?.localizedMessage) { finish() }
            }
        }
    }

    override fun clear() {
        mAdapter = null
    }

    companion object {
        private const val KEY_LIST = "list"

        /** The screen is above a test, so there is nothing to start from here. */
        fun createListIntent(context: Context) =
            Intent(context, FavoritesActivity::class.java).putExtra(KEY_LIST, true)
    }
}
