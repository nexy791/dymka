package com.ribsky.settings.ui.delete

import androidx.activity.OnBackPressedCallback
import androidx.activity.addCallback
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.ribsky.analytics.Analytics
import com.ribsky.auth.utils.auth.helpers.AuthHelperCreditsImpl
import com.ribsky.auth.utils.auth.helpers.base.AuthHelper
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.ActionExt.Companion.openSubscriptions
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AnimExt.Companion.popIn
import com.ribsky.common.utils.ext.AnimExt.Companion.shake
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.settings.databinding.ActivityDeleteAccountBinding
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Says what goes away for good. The account is deleted only after the user confirms that they read it. */
class DeleteAccountActivity :
    BaseActivity<DeleteAccountViewModel, ActivityDeleteAccountBinding>(
        ActivityDeleteAccountBinding::inflate
    ),
    AuthHelper.AuthCallback {

    override val viewModel: DeleteAccountViewModel by viewModel()

    private val loaderNavigation: LoaderNavigation by inject()

    private var authHelper: AuthHelper? = null
    private var backBlocker: OnBackPressedCallback? = null

    override fun initView() {
        Analytics.logEvent(Analytics.Event.ACCOUNT_DELETE_OPEN)
        authHelper = AuthHelperCreditsImpl(this, this).also { lifecycle.addObserver(it) }
        backBlocker = onBackPressedDispatcher.addCallback(this, enabled = false) {}
        binding.toolBar.onBackTap { onBackPressedDispatcher.onBackPressed() }
        binding.imageView.popIn()
        binding.scrollView.limitContentWidth()
        initTexts()
        initBtns()
    }

    private fun initTexts() = with(binding) {
        if (viewModel.isGuest) tvItemProfile.text = "Гостьовий профіль"
        tvGoogle.isVisible = !viewModel.isGuest
        btnSubscription.isVisible = viewModel.isSub
    }

    private fun initBtns() = with(binding) {
        cbUnderstand.onTap { tvHint.isVisible = false }
        btnDelete.onTap { if (cbUnderstand.isChecked) delete() else askToRead() }
        btnStay.onTap { finish() }
        btnSubscription.onTap { openSubscriptions(sku = "") }
        btnEmail.onTap {
            sendEmail(
                subject = "Видалення акаунта",
                text = "Видаліть, будь ласка, мій акаунт dymka. Моє ім'я в застосунку: "
            )
        }
    }

    private fun askToRead() = with(binding) {
        tvHint.isVisible = true
        cbUnderstand.shake()
    }

    // Firebase deletes a Google account only after a fresh sign-in
    private fun delete() {
        if (viewModel.isGuest) viewModel.deleteAccount(null) else authHelper?.auth()
    }

    override fun onSuccess(idToken: String) = viewModel.deleteAccount(idToken)

    override fun onLoading() {}

    override fun onCancel() {}

    override fun onError(error: Throwable) = showError()

    override fun initObs() = with(viewModel) {
        status.observe(this@DeleteAccountActivity) {
            setLoading(it.status != Resource.Status.ERROR)
            when (it.status) {
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> {
                    Analytics.logEvent(Analytics.Event.ACCOUNT_DELETE_DONE)
                    loaderNavigation.navigate(this@DeleteAccountActivity)
                }
                Resource.Status.ERROR -> showError()
            }
        }
    }

    // Nothing can be pressed while the account is being deleted
    private fun setLoading(isLoading: Boolean) = with(binding) {
        backBlocker?.isEnabled = isLoading
        scrollView.isInvisible = isLoading
        groupLoading.isVisible = isLoading
    }

    private fun showError() = showErrorDialog(
        if (viewModel.isGuest) {
            "Не вдалося видалити акаунт. Перевір підключення до інтернету та спробуй ще раз"
        } else {
            "Не вдалося видалити акаунт. Перевір підключення до інтернету та вибери той самий акаунт, з яким ти користуєшся dymka"
        },
        onRetry = ::delete
    )

    override fun clear() {
        authHelper = null
        backBlocker = null
    }
}
