package com.ribsky.tests.dialogs.info

import android.os.Bundle
import androidx.core.text.parseAsHtml
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatQuestions
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndDismiss
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.tests.databinding.DialogTestInfoBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent.inject

class TestInfoDialog(
    private val callback: ((String) -> Unit)? = null,
    private val onPremium: () -> Unit = {},
) : BaseSheet<DialogTestInfoBinding>(DialogTestInfoBinding::inflate) {

    private val storage: FirebaseStorage by inject(FirebaseStorage::class.java)
    private val viewModel: TestInfoViewModel by viewModel()

    private val testId by lazy { arguments?.getString(KEY_TEST_ID)!! }

    override fun initViews() {
        if (callback == null) dismiss()
        initBtns()
    }

    private fun initBtns() = with(binding) {
        btnCancel.onTap {
            dismiss()
        }
        btnNext.onTap(commonRaw.sound_celebration) { start() }
        btnTrial.onTap(commonRaw.sound_celebration) { start() }
        btnOther.onTap { dismiss() }
        premium.root.onTap {
            onPremium()
            dismiss()
        }
    }

    private fun start() {
        callback?.invoke(testId)
        dismiss()
    }

    private fun updateTrial(trial: TestInfoViewModel.Trial) = with(binding) {
        containerTrial.isVisible = true
        btnNext.isVisible = false
        btnCancel.isVisible = false
        tvTrial.text = getTrialText(trial)
        btnTrial.text = if (trial.isStarted) "Продовжити" else "Спробувати ${trial.left.formatQuestions()}"
        // The choice is made with the first answer
        tvTrialNote.isVisible = !trial.isStarted
        btnOther.isVisible = !trial.isStarted
        // How small the free part is, the number of all the questions comes with the test itself
        progressTrial.isInvisible = trial.total == null
        progressTrial.max = trial.total ?: 1
        progressTrial.progress = trial.left
    }

    private fun getTrialText(trial: TestInfoViewModel.Trial): String {
        val left = if (trial.total == null) trial.left.formatQuestions() else "${trial.left}"
        val offer = if (trial.isStarted) "Безкоштовно залишилося $left" else "Спробуй $left безкоштовно, без підписки"
        return listOfNotNull(trial.total?.formatQuestions(), offer).joinToString(". ")
    }

    private fun updateUi(test: BaseTestModel) = with(binding) {
        tvTitle.text = test.title
        tvDescription.text = test.description.parseAsHtml()

        test.showIcon(storage, tvIcon, image)
    }

    override fun initObserves() = with(viewModel) {
        getTest(testId)
        testStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndDismiss(it) { getTest(testId) } }) { updateUi(it) }
        trialStatus.observe(viewLifecycleOwner) { updateTrial(it) }
    }

    companion object {

        private const val KEY_TEST_ID = "KEY_TEST_ID"

        fun newInstance(
            testId: String,
            onPremium: () -> Unit = {},
            callback: (String) -> Unit,
        ): TestInfoDialog = TestInfoDialog(callback, onPremium).apply {
            arguments = Bundle().apply { putString(KEY_TEST_ID, testId) }
        }
    }
}
