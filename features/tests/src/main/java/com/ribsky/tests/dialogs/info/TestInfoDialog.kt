package com.ribsky.tests.dialogs.info

import android.os.Bundle
import androidx.core.text.parseAsHtml
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.showIcon
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndDismiss
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.tests.databinding.DialogTestInfoBinding
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.java.KoinJavaComponent.inject

class TestInfoDialog(
    private val callback: ((String) -> Unit)? = null,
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
        btnNext.onTap(commonRaw.sound_celebration) {
            callback?.invoke(testId)
            dismiss()
        }
    }

    private fun updateUi(test: BaseTestModel) = with(binding) {
        tvTitle.text = test.title
        tvDescription.text = test.description.parseAsHtml()

        test.showIcon(storage, tvIcon, image)
    }

    override fun initObserves() = with(viewModel) {
        getTest(testId)
        testStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndDismiss(it) }) { updateUi(it) }
    }

    companion object {

        private const val KEY_TEST_ID = "KEY_TEST_ID"

        fun newInstance(
            testId: String,
            callback: (String) -> Unit,
        ): TestInfoDialog = TestInfoDialog(callback).apply {
            arguments = Bundle().apply { putString(KEY_TEST_ID, testId) }
        }
    }
}
