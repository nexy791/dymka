package com.ribsky.domain.usecase.moderation

import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.domain.repository.ModerationRepository
import kotlinx.coroutines.flow.StateFlow

interface ModerationInteractor {

    val blockedUsers: StateFlow<List<BlockedUserModel>>

    fun canModerate(uid: String): Boolean

    fun blockUser(uid: String, name: String)

    fun unblockUser(uid: String)

    suspend fun reportUser(uid: String, name: String): Result<Unit>

    suspend fun reportBotAnswer(text: String): Result<Unit>
}

class ModerationInteractorImpl(
    private val repository: ModerationRepository,
) : ModerationInteractor {

    override val blockedUsers: StateFlow<List<BlockedUserModel>> get() = repository.blockedUsers

    override fun canModerate(uid: String): Boolean = repository.canModerate(uid)

    override fun blockUser(uid: String, name: String) = repository.blockUser(uid, name)

    override fun unblockUser(uid: String) = repository.unblockUser(uid)

    override suspend fun reportUser(uid: String, name: String): Result<Unit> =
        repository.reportUser(uid, name)

    override suspend fun reportBotAnswer(text: String): Result<Unit> =
        repository.reportBotAnswer(text)
}
