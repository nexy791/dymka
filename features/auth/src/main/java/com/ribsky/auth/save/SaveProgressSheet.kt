package com.ribsky.auth.save

import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.auth.databinding.DialogSaveProgressBinding
import com.ribsky.auth.utils.auth.helpers.AuthHelperCreditsImpl
import com.ribsky.auth.utils.auth.helpers.base.AuthHelper
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.navigation.features.LoaderNavigation
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Links the account of a guest to Google, so the progress stays after a reinstall or on a new phone. */
class SaveProgressSheet :
    BaseSheet<DialogSaveProgressBinding>(DialogSaveProgressBinding::inflate),
    AuthHelper.AuthCallback {

    private val viewModel: SaveProgressViewModel by viewModel()
    private val loaderNavigation: LoaderNavigation by inject()

    private var authHelper: AuthHelper? = null

    override fun initViews() {
        authHelper = AuthHelperCreditsImpl(requireActivity() as AppCompatActivity, this)
            .also { viewLifecycleOwner.lifecycle.addObserver(it) }
        binding.btnGoogle.onTap { authHelper?.auth() }
    }

    override fun initObserves() {
        viewModel.status.observe(viewLifecycleOwner) {
            if (it.status == Resource.Status.SUCCESS) {
                Analytics.logEvent(Analytics.Event.GUEST_SAVE_DONE)
                Toast.makeText(requireContext(), "Прогрес збережено", Toast.LENGTH_LONG).show()
                loaderNavigation.navigate(requireActivity())
            } else {
                onError(it.exception ?: Exceptions.AuthException())
            }
        }
    }

    override fun onLoading() = setLoading(true)

    override fun onSuccess(idToken: String) = viewModel.save(idToken)

    override fun onCancel() = setLoading(false)

    override fun onError(error: Throwable) {
        setLoading(false)
        showErrorDialog(
            if (error is Exceptions.AccountExistsException) {
                "Цей акаунт уже має свій прогрес у dymka. Вибери інший, щоб зберегти прогрес гостя"
            } else {
                "Не вдалося зберегти прогрес. Перевір підключення до інтернету та чи додано на пристрої акаунт"
            },
            error = error,
            onRetry = { authHelper?.auth() }
        )
    }

    // The sign-in window of the system can answer after the sheet is closed
    private fun setLoading(isLoading: Boolean) {
        if (view == null) return
        binding.btnGoogle.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
    }

    override fun clear() {
        authHelper = null
    }
}
