package com.ribsky.auth.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.auth.databinding.ActivityAuthBinding
import com.ribsky.auth.dialogs.DialogSign
import com.ribsky.auth.utils.auth.helpers.AuthHelperCreditsImpl
import com.ribsky.auth.utils.auth.helpers.base.AuthHelper
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.core.Resource
import com.ribsky.dialogs.consent.ConsentSheet.Companion.askConsent
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.navigation.features.LoaderNavigation
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class AuthActivity :
    BaseActivity<AuthViewModel, ActivityAuthBinding>(ActivityAuthBinding::inflate),
    AuthHelper.AuthCallback {

    override val viewModel: AuthViewModel by viewModel()
    private val loaderNavigation: LoaderNavigation by inject()

    private var authHelper: AuthHelper? = null

    private var state: LoadingStateDelegate? = null

    override fun initView() {
        Analytics.logEvent(Analytics.Event.OPEN_AUTH)
        clear()
        initState()
        initAuth()
        initBtns()
    }

    private fun initState() = with(binding) {
        state = LoadingStateDelegate(btnAuth, progressBar).apply {
            TransitionManager.beginDelayedTransition(root, AutoTransition())
            showContent()
        }
    }

    private fun initBtns() = with(binding) {
        btnAuth.onTap {
            askConsent { showSignDialog() }
        }
    }

    private fun showSignDialog() = showBottomSheetDialog(DialogSign.newInstance {
        when (it) {
            DialogSign.Type.GOOGLE -> authHelper!!.auth()
            DialogSign.Type.GUEST -> viewModel.authGuest()
        }
    })

    private fun initAuth() {
        authHelper = AuthHelperCreditsImpl(
            activity = this,
            callback = this,
        ).apply {
            lifecycle.addObserver(this)
        }
    }

    override fun initObs() = with(viewModel) {
        authStatus.observe(this@AuthActivity) { result ->
            when (result.status) {
                Resource.Status.LOADING -> {
                    TransitionManager.beginDelayedTransition(binding.root, AutoTransition())
                    state!!.showLoading()
                }

                Resource.Status.SUCCESS -> {
                    Analytics.logEvent(Analytics.Event.PASS_AUTH)
                    loaderNavigation.navigate(this@AuthActivity)
                }

                Resource.Status.ERROR -> {
                    hideLoading()
                    Analytics.logEvent(Analytics.Event.ERROR_AUTH_SERVER)
                    showErrorDialog(result.exception?.localizedMessage)
                }
            }
        }
    }

    override fun onSuccess(idToken: String) {
        viewModel.authUser(idToken)
    }

    override fun onLoading() {
        TransitionManager.beginDelayedTransition(binding.root, AutoTransition())
        state!!.showLoading()
    }

    override fun onCancel() {
        hideLoading()
    }

    override fun onError(error: Throwable) {
        hideLoading()
        Analytics.logEvent(Analytics.Event.ERROR_AUTH_CREDS)

        when (error) {
            is NoCredentialException -> showNoAccountAlert()

            is GetCredentialProviderConfigurationException,
            is GetCredentialUnsupportedException ->
                showErrorDialog("Цей пристрій не може відкрити вхід в акаунт. Може допомогти оновлення системних застосунків")

            else -> showAlertError(
                success = { authHelper!!.auth() },
                error = { showErrorDialog(error.localizedMessage) }
            )
        }
    }

    private fun hideLoading() {
        TransitionManager.beginDelayedTransition(binding.root, AutoTransition())
        state!!.showContent()
    }

    private fun showNoAccountAlert() {
        showAlert(
            title = "Немає акаунта",
            message = "На цьому пристрої немає акаунта, з яким можна увійти. Додай його і спробуй ще раз",
            positiveButton = "Додати акаунт",
            positiveAction = { openAddAccount() },
            negativeButton = "Закрити",
            negativeAction = {}
        )
    }

    private fun openAddAccount() {
        try {
            startActivity(
                Intent(Settings.ACTION_ADD_ACCOUNT)
                    .putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
            )
        } catch (e: ActivityNotFoundException) {
            showErrorDialog("Додай акаунт у налаштуваннях пристрою")
        }
    }

    private fun showAlertError(
        success: () -> Unit,
        error: () -> Unit
    ) {
        showAlert(
            title = "Помилка",
            message = "Помилка авторизації, давай спробуємо ще раз? \uD83D\uDC31",
            cancelable = false,
            positiveButton = "Повторити",
            positiveAction = success,
            negativeButton = "Вийти",
            negativeAction = error
        )
    }

    override fun clear() {
        viewModel.clear()
        authHelper = null
        state = null
    }

}
