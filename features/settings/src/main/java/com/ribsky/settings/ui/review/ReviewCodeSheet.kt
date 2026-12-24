package com.ribsky.settings.ui.review

import android.widget.Toast
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.settings.databinding.DialogReviewCodeBinding
import com.ribsky.settings.ui.settings.SettingsViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.activityViewModel

/** A code from Remote Config that opens Premium for the reviewers of the store. */
class ReviewCodeSheet : BaseSheet<DialogReviewCodeBinding>(DialogReviewCodeBinding::inflate) {

    private val viewModel: SettingsViewModel by activityViewModel()

    private val loaderNavigation: LoaderNavigation by inject()

    override fun initViews() = with(binding) {
        etCode.doAfterTextChanged { tilCode.error = null }
        etCode.setOnEditorActionListener { _, _, _ ->
            btnCheck.performClick()
            true
        }
        btnCheck.onTap {
            val code = etCode.text.toString()
            if (code.isBlank()) {
                tilCode.error = "Введи код"
            } else {
                setLoading(true)
                viewModel.openReviewAccess(code)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) = with(binding) {
        etCode.isEnabled = !isLoading
        btnCheck.isInvisible = isLoading
        progress.isVisible = isLoading
    }

    override fun initObserves() {
        viewModel.reviewAccess.observe(viewLifecycleOwner) { result ->
            setLoading(false)
            when (result.getOrNull()) {
                true -> {
                    Toast.makeText(requireContext(), "Преміум відкрито", Toast.LENGTH_SHORT).show()
                    dismiss()
                    // The other screens have been drawn without Premium, so the app starts again
                    loaderNavigation.navigate(requireActivity())
                }

                false -> binding.tilCode.error = "Код не підходить"
                null -> binding.tilCode.error = "Не вдалося перевірити код. Перевір підключення до інтернету"
            }
        }
    }

    override fun clear() {}
}
