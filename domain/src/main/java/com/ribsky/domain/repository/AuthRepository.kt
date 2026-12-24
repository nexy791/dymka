package com.ribsky.domain.repository

interface AuthRepository {

    val token: String?

    val isGuest: Boolean

    suspend fun authUser(token: String): Result<Unit>

    suspend fun authGuest(): Result<Unit>

    // Turns the guest account into a Google one, the progress stays
    suspend fun saveGuest(token: String): Result<Unit>

    suspend fun isAuth(): Boolean

    suspend fun signOut()

    // A guest has no Google token
    suspend fun deleteAccount(token: String?): Result<Unit>
}
