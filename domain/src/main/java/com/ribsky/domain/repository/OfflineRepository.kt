package com.ribsky.domain.repository

import com.ribsky.domain.model.offline.OfflineFile

/** The topics that work without the internet. */
interface OfflineRepository {

    /** The ids of the topics that the user has chosen, downloaded or not yet. */
    fun getTopics(): Set<String>

    fun setTopic(id: String, isOffline: Boolean)

    /** Downloads a file for good and updates it once a day. */
    suspend fun keep(file: OfflineFile): Result<Unit>

    fun isKept(content: String): Boolean

    fun release(content: String)
}
