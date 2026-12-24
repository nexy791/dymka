package com.ribsky.data.repository.auth

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.functions.FirebaseFunctions
import com.ribsky.common.utils.glide.GuestAvatar
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.service.user.UserService
import com.ribsky.data.utils.ext.accountEmail
import com.ribsky.data.utils.ext.accountImage
import com.ribsky.data.utils.ext.accountName
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.repository.AuthRepository
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val userService: UserService,
    private val functions: FirebaseFunctions,
) : AuthRepository {

    override val token: String? get() = auth.currentUser?.uid

    override val isGuest: Boolean get() = auth.currentUser?.isAnonymous == true

    override suspend fun authUser(token: String): Result<Unit> =
        signIn { auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)) }

    override suspend fun authGuest(): Result<Unit> = signIn { auth.signInAnonymously() }

    private suspend fun signIn(request: () -> Task<AuthResult>): Result<Unit> {
        val firebaseUser = runCatching { request().await().user!! }
        firebaseUser.fold(
            onSuccess = {
                val userApi = it.toUserApi()
                val getUser = userService.getUserOnline(it.uid)
                getUser.fold(
                    onSuccess = { user ->
                        if (user == null) {
                            return userService.setUserOnline(this.token, userApi)
                        } else {
                            val result = userService.setUserToCache(user)
                            return Result.success(result)
                        }
                    },
                    onFailure = { ex ->
                        auth.signOut()
                        return Result.failure(ex)
                    }
                )
            },
            onFailure = { ex ->
                auth.signOut()
                return Result.failure(ex)
            }
        )
    }

    override suspend fun saveGuest(token: String): Result<Unit> = runCatching {
        val guest = auth.currentUser?.takeIf { it.isAnonymous } ?: throw Exceptions.AuthException()
        val user = try {
            guest.linkWithCredential(GoogleAuthProvider.getCredential(token, null)).await().user!!
        } catch (e: FirebaseAuthUserCollisionException) {
            throw Exceptions.AccountExistsException()
        }
        val profile = userService.getUserFromCache()?.copy(
            name = user.accountName.toString(),
            email = user.accountEmail.toString(),
            image = user.accountImage.toString()
        ) ?: return@runCatching
        // The account is already linked here: if the profile is not sent now, the next sync sends it
        if (userService.setUserOnline(user.uid, profile).isFailure) userService.setUserToCache(profile)
    }

    override suspend fun isAuth(): Boolean = userService.getUserFromCache() != null

    override suspend fun signOut() {
        // Nobody can sign in to a guest account again, so its data must not stay in the ranking
        if (isGuest) withTimeoutOrNull(GUEST_DELETE_TIMEOUT) { deleteAccount(null) }
        auth.signOut()
    }

    override suspend fun deleteAccount(token: String?): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw Exceptions.AuthException()
        // The server deletes an account only after a recent sign-in, a guest has nothing to confirm it with
        if (!user.isAnonymous) {
            try {
                user.reauthenticate(GoogleAuthProvider.getCredential(token!!, null)).await()
            } catch (e: FirebaseAuthInvalidUserException) {
                // The last time the account was deleted, but the answer of the server was lost
                if (e.errorCode == ERROR_USER_NOT_FOUND) return@runCatching
                throw e
            }
        }
        // The progress, the reports and the account itself: functions/account.js
        functions.getHttpsCallable("deleteAccount").call().await()
    }

    private fun FirebaseUser.toUserApi() = if (isAnonymous) {
        // The ranking tells users apart by the name and the photo, so guests need different names
        val number = 1000 + abs(uid.hashCode() % 9000)
        UserApiModel(name = "Гість $number", image = GuestAvatar.getImage(number))
    } else {
        UserApiModel(
            name = accountName.toString(),
            email = accountEmail.toString(),
            image = accountImage.toString()
        )
    }

    private companion object {
        private const val GUEST_DELETE_TIMEOUT = 5_000L
        private const val ERROR_USER_NOT_FOUND = "ERROR_USER_NOT_FOUND"
    }
}
