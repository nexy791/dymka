package com.ribsky.test.ui.blitz.settings

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.ext.observeNewPremium
import com.ribsky.domain.model.blitz.BlitzSettings
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import com.ribsky.test.adapter.check.CheckAdapter
import com.ribsky.test.databinding.ActivityBlitzSettingsBinding
import com.ribsky.test.model.BlitzTime
import com.ribsky.test.model.CheckItem
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/** The time, the number of answers and the tests of a round. The tests with Premium open the offer. */
class BlitzSettingsActivity :
    BaseActivity<BlitzSettingsViewModel, ActivityBlitzSettingsBinding>(ActivityBlitzSettingsBinding::inflate) {

    override val viewModel: BlitzSettingsViewModel by viewModel()
    private val shopNavigation: ShopNavigation by inject()

    private val mAdapter = CheckAdapter(::processTestClick)

    private val timeChips by lazy {
        with(binding) {
            mapOf(
                chipTime30.id to BlitzTime.HALF_MINUTE,
                chipTime60.id to BlitzTime.MINUTE,
                chipTime180.id to BlitzTime.THREE_MINUTES,
                chipTime300.id to BlitzTime.FIVE_MINUTES
            )
        }
    }

    private val goalChips by lazy {
        with(binding) {
            mapOf(chipGoalNone.id to null, chipGoal10.id to 10, chipGoal20.id to 20, chipGoal50.id to 50)
        }
    }

    override fun initView() = with(binding) {
        toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        content.limitContentWidth()
        recyclerView.layoutManager = LinearLayoutManager(this@BlitzSettingsActivity)
        recyclerView.adapter = mAdapter
        initChips()
        btnAll.onTap { viewModel.toggleAll() }
        btnSave.onTap {
            viewModel.save()
            setResult(RESULT_OK)
            finish()
        }
    }

    private fun initChips() = with(binding) {
        timeChips.entries.find { it.value == viewModel.time }?.let { groupTime.check(it.key) }
        goalChips.entries.find { it.value == viewModel.goal }?.let { groupGoal.check(it.key) }
        showRecordNote()
        groupTime.setOnCheckedStateChangeListener { _, ids ->
            viewModel.time = ids.firstNotNullOfOrNull(timeChips::get) ?: BlitzTime.MINUTE
            showRecordNote()
        }
        groupGoal.setOnCheckedStateChangeListener { _, ids ->
            viewModel.goal = ids.firstNotNullOfOrNull(goalChips::get)
        }
    }

    private fun showRecordNote() {
        binding.tvNoRecord.isVisible = viewModel.time.seconds > BlitzSettings.RECORD_TIME
    }

    private fun processTestClick(test: CheckItem) {
        if (!test.isClosed) return viewModel.toggle(test.id)
        shopNavigation.offer(this, viewModel, ShopSource.BLITZ)
    }

    override fun initObs() {
        viewModel.load()
        observeNewPremium(viewModel) { viewModel.load() }
        viewModel.tests.observe(this) { tests ->
            mAdapter.submitList(tests)
            binding.btnAll.text = if (viewModel.isAllChosen) "Зняти всі" else "Вибрати всі"
            binding.btnSave.isEnabled = viewModel.isAnyChosen
            binding.btnSave.text = if (viewModel.isAnyChosen) "Готово" else "Вибери хоча б один тест"
        }
    }

    /** True when the settings were saved. */
    class Contract : ActivityResultContract<Unit, Boolean>() {

        override fun createIntent(context: Context, input: Unit) = Intent(context, BlitzSettingsActivity::class.java)

        override fun parseResult(resultCode: Int, intent: Intent?): Boolean = resultCode == RESULT_OK
    }
}
