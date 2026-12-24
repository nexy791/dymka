package com.ribsky.domain.usecase.offline

import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.domain.repository.OfflineRepository
import com.ribsky.domain.usecase.lesson.LessonInteractor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Only the lessons that the user may open are downloaded. */
interface OfflineTopicInteractor {

    /** Follows the download. */
    fun getTopic(topicId: String, isSub: () -> Boolean): Flow<OfflineTopic>

    fun turnOn(topicId: String, isSub: Boolean)

    fun turnOff(topicId: String)

    /** Loads what a chosen topic still needs: new lessons, new versions and everything a lost connection has stopped. */
    fun update(topicId: String, isSub: Boolean)
}

class OfflineTopicInteractorImpl(
    private val offlineRepository: OfflineRepository,
    private val lessonInteractor: LessonInteractor,
    // The download goes on when the topic is closed
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : OfflineTopicInteractor {

    // Two topics may share a file
    private val mutex = Mutex()
    private val loading = MutableStateFlow(emptySet<String>())
    private val changes = MutableStateFlow(0)

    override fun getTopic(topicId: String, isSub: () -> Boolean): Flow<OfflineTopic> =
        combine(loading, changes) { loading, _ ->
            val all = getLessons(topicId)
            val lessons = all.filter { it.isOpenFor(isSub()) }
            val kept = lessons.filter { offlineRepository.isKept(it.content) }.map { it.id }.toSet()
            OfflineTopic(
                isOn = isOn(topicId),
                // An update of the ready lessons goes unseen
                isLoading = topicId in loading && isOn(topicId) && kept.size < lessons.size,
                lessons = if (isOn(topicId)) kept else emptySet(),
                count = lessons.size,
                hasClosed = lessons.size < all.size
            )
        }.distinctUntilChanged().flowOn(Dispatchers.IO)

    override fun turnOn(topicId: String, isSub: Boolean) {
        offlineRepository.setTopic(topicId, true)
        changes.update { it + 1 }
        update(topicId, isSub)
    }

    override fun turnOff(topicId: String) {
        offlineRepository.setTopic(topicId, false)
        changes.update { it + 1 }
        scope.launch {
            mutex.withLock { if (!isOn(topicId)) release(topicId) }
        }
    }

    override fun update(topicId: String, isSub: Boolean) {
        if (!isOn(topicId) || topicId in loading.value) return
        loading.update { it + topicId }
        scope.launch {
            try {
                mutex.withLock { download(getLessons(topicId).filter { it.isOpenFor(isSub) }, topicId) }
            } finally {
                loading.update { it - topicId }
            }
        }
    }

    private suspend fun download(lessons: List<BaseLessonModel>, topicId: String) {
        for (lesson in lessons) {
            if (!isOn(topicId)) return
            val result = offlineRepository.keep(lesson.content)
            changes.update { it + 1 }
            // The next lessons would only wait for the internet too
            if (result.exceptionOrNull() is Exceptions.NoInternetException) return
        }
    }

    private suspend fun release(topicId: String) {
        val topics = offlineRepository.getTopics()
        val lessons = lessonInteractor.getLessons().filter { !it.isInProgress() }
        val used = lessons.filter { it.paragraphId in topics }.map { it.content }
        (lessons.filter { it.paragraphId == topicId }.map { it.content } - used.toSet())
            .forEach(offlineRepository::release)
        changes.update { it + 1 }
    }

    private suspend fun getLessons(topicId: String): List<BaseLessonModel> =
        lessonInteractor.getLessons(topicId).filter { !it.isInProgress() }.sortedBy { it.sort }

    private fun isOn(topicId: String): Boolean = topicId in offlineRepository.getTopics()
}
