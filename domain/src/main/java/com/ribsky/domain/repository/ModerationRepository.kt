package com.ribsky.domain.repository

import com.ribsky.domain.model.moderation.BlockedUserModel
import kotlinx.coroutines.flow.StateFlow

interface ModerationRepository {

    val blockedUsers: StateFlow<List<BlockedUserModel>>

    /** False for the user of the app and for a record of an old version without an id. */
    fun canModerate(uid: String): Boolean

    fun blockUser(uid: String, name: String)

    fun unblockUser(uid: String)

    fun unblockAll()

    suspend fun reportUser(uid: String, name: String): Result<Unit>

    suspend fun reportBotAnswer(text: String): Result<Unit>
}
