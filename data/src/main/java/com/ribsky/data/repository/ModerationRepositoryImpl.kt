package com.ribsky.data.repository

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.moderation.BlockedUserModel
import com.ribsky.domain.repository.ModerationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class ModerationRepositoryImpl(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth,
    // The names by the id. A file of its own: a sign-out clears the main one, but the blocked must stay blocked
    private val blockedStorage: Storage,
) : ModerationRepository {

    private val _blockedUsers = MutableStateFlow(readBlockedUsers())
    override val blockedUsers: StateFlow<List<BlockedUserModel>> get() = _blockedUsers

    private fun readBlockedUsers() = blockedStorage.all
        .map { (uid, name) -> BlockedUserModel(uid.name, name.toString()) }
        .sortedBy { it.name }

    override fun canModerate(uid: String): Boolean = uid.isNotEmpty() && uid != auth.currentUser?.uid

    override fun blockUser(uid: String, name: String) = editBlockedUsers { it[stringPreferencesKey(uid)] = name }

    override fun unblockUser(uid: String) = editBlockedUsers { it.remove(stringPreferencesKey(uid)) }

    override fun unblockAll() = editBlockedUsers { it.clear() }

    private fun editBlockedUsers(action: (MutablePreferences) -> Unit) {
        blockedStorage.edit(action)
        _blockedUsers.value = readBlockedUsers()
    }

    override suspend fun reportUser(uid: String, name: String): Result<Unit> =
        send("users", mapOf("reportedUid" to uid, "reportedName" to name))

    override suspend fun reportBotAnswer(text: String): Result<Unit> =
        send("bot", mapOf("text" to text))

    // Without a connection Firebase keeps a write pending forever, hence the timeout.
    private suspend fun send(type: String, data: Map<String, Any>): Result<Unit> = runCatching {
        withTimeout(TIMEOUT) {
            database.reference.root.child("reports").child(type).push().setValue(
                data + mapOf("uid" to auth.currentUser!!.uid, "time" to ServerValue.TIMESTAMP)
            ).await()
        }
    }

    private companion object {
        private const val TIMEOUT = 10_000L
    }
}
