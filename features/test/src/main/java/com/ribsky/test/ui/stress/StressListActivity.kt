package com.ribsky.test.ui.stress

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.analytics.Analytics
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.test.adapter.stress.StressWordsAdapter
import com.ribsky.test.databinding.ActivityStressListBinding
import com.ribsky.test.model.StressFilter
import org.koin.androidx.viewmodel.ext.android.viewModel

/** All the words of the trainer. Gives back the words to learn, the round itself is on the screen below. */
class StressListActivity :
    BaseActivity<StressListViewModel, ActivityStressListBinding>(ActivityStressListBinding::inflate) {

    override val viewModel: StressListViewModel by viewModel()

    private val mAdapter = StressWordsAdapter()

    override fun initView() = with(binding) {
        Analytics.logEvent(Analytics.Event.STRESS_LIST_OPEN)
        toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        content.limitContentWidth()
        recyclerView.layoutManager = LinearLayoutManager(this@StressListActivity)
        recyclerView.adapter = mAdapter

        chipGroup.setOnCheckedStateChangeListener { _, ids ->
            StressFilter.entries.find { it.chipId in ids }?.let(viewModel::setFilter)
        }
        btnStart.onTap {
            setResult(RESULT_OK, Intent().putExtra(KEY_FILTER, viewModel.filter))
            finish()
        }
    }

    override fun initObs() {
        viewModel.words.observe(this) { words ->
            binding.tvLearned.text = "Вивчено ${words.learnedCount} з ${words.totalCount}"
            binding.progressLearned.max = words.totalCount
            binding.progressLearned.progress = words.learnedCount
            binding.chipGroup.check(viewModel.filter.chipId)
            // Another filter starts from its first word
            mAdapter.submitList(words.items) { binding.recyclerView.scrollToPosition(0) }
            showButton(words.items.isEmpty())
        }
    }

    private fun showButton(isEmpty: Boolean) = with(binding) {
        tvEmpty.isVisible = isEmpty
        btnStart.isVisible = !isEmpty
        val isLearned = viewModel.filter == StressFilter.LEARNED
        btnStart.text = if (isLearned) "Повторити ці слова" else "Вчити ці слова"
        tvEmpty.text = if (isLearned) {
            "Тут з’являться слова, у яких наголос указано правильно"
        } else {
            "Усі слова вивчено! 🎉"
        }
    }

    private val StressFilter.chipId: Int
        get() = with(binding) {
            when (this@chipId) {
                StressFilter.ALL -> chipAll
                StressFilter.UNLEARNED -> chipUnlearned
                StressFilter.LEARNED -> chipLearned
            }.id
        }

    /** Null when the list is closed without a round. */
    class Contract : ActivityResultContract<Unit, StressFilter?>() {

        override fun createIntent(context: Context, input: Unit) = Intent(context, StressListActivity::class.java)

        override fun parseResult(resultCode: Int, intent: Intent?): StressFilter? = intent?.let {
            IntentCompat.getSerializableExtra(it, KEY_FILTER, StressFilter::class.java)
        }
    }

    private companion object {
        const val KEY_FILTER = "filter"
    }
}
