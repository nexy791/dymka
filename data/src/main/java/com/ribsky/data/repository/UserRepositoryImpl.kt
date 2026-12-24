package com.ribsky.data.repository

import com.ribsky.data.service.user.UserService
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// The user is put together from the encrypted settings and the database, too slow for the main thread
class UserRepositoryImpl(
    private val userService: UserService,
) : UserRepository {

    override suspend fun getUserOnline(token: String?): Result<BaseUserModel?> =
        withContext(Dispatchers.IO) { userService.getUserOnline(token) }

    override suspend fun getUserOffline(): BaseUserModel? =
        withContext(Dispatchers.IO) { userService.getUserFromCache() }

    override suspend fun syncUser(token: String?): Result<BaseUserModel> =
        withContext(Dispatchers.IO) { userService.sync(token) }
}
