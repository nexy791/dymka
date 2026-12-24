package com.ribsky.auth.utils.auth.helpers

import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ribsky.auth.utils.auth.helpers.base.AuthHelper
import com.ribsky.common.alias.commonString
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthHelperCreditsImpl(
    private val activity: AppCompatActivity,
    private val callback: AuthHelper.AuthCallback,
) : DefaultLifecycleObserver, AuthHelper {

    private val credentialManager = CredentialManager.create(activity)

    private var request: GetCredentialRequest? = null


    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        initAuth()
    }

    override fun auth() {
        callback.onLoading()
        activity.lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    request = request!!,
                    context = activity,
                )
                handleSignIn(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: GetCredentialCancellationException) {
                if (e.isReauthFailure()) callback.onError(e) else callback.onCancel()
            } catch (t: Throwable) {
                callback.onError(t)
            }
        }
    }

    // Play services reports "[16] Account reauth failed" (wrong SHA-1, no network)
    // as a cancellation, although the user has not cancelled anything.
    private fun GetCredentialCancellationException.isReauthFailure(): Boolean =
        message?.contains("reauth", ignoreCase = true) == true

    private fun handleSignIn(result: GetCredentialResponse) {
        when (val credential = result.credential) {
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        val googleIdTokenCredential =
                            GoogleIdTokenCredential.createFrom(credential.data)
                        val idToken = googleIdTokenCredential.idToken
                        callback.onSuccess(idToken)
                    } catch (t: Throwable) {
                        callback.onError(t)
                    }
                } else {
                    callback.onError(Throwable("Unexpected type of credential"))
                }
            }

            else -> callback.onError(Throwable("Unexpected type of credential"))
        }
    }

    private fun initAuth() {
        val googleIdOption: GetSignInWithGoogleOption = GetSignInWithGoogleOption
            .Builder(activity.getString(commonString.server_client_id))
            .build()

        request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }
}
