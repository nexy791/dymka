package com.ribsky.domain.usecase.offline

import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.offline.OfflineFile
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.domain.repository.OfflineRepository
import com.ribsky.domain.repository.StressRepository
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.test.TestInteractor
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

/** Downloads the topics and the tests for the users with the subscription. The tests are one topic, [OfflineTopic.TESTS_ID]. */
interface OfflineTopicInteractor {

    /** Follows the download. Without the subscription a chosen topic is off, with a new one it is on again. */
    fun getTopic(topicId: String, isSub: () -> Boolean): Flow<OfflineTopic>

    fun turnOn(topicId: String)

    fun turnOff(topicId: String)

    /** Loads what a chosen topic still needs: new lessons, new versions and everything a lost connection has stopped. */
    fun update(topicId: String)
}

class OfflineTopicInteractorImpl(
    private val offlineRepository: OfflineRepository,
    private val lessonInteractor: LessonInteractor,
    private val testInteractor: TestInteractor,
    private val stressRepository: StressRepository,
    // The download goes on when the topic is closed
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : OfflineTopicInteractor {

    // Two topics may share a file
    private val mutex = Mutex()
    private val loading = MutableStateFlow(emptySet<String>())
    private val changes = MutableStateFlow(0)

    override fun getTopic(topicId: String, isSub: () -> Boolean): Flow<OfflineTopic> =
        combine(loading, changes) { loading, _ ->
            val files = getFiles(topicId)
            val isClosed = !isSub()
            val isOn = !isClosed && isOn(topicId)
            val kept = files.filter { isOn && offlineRepository.isKept(it.content) }.map { it.id }.toSet()
            OfflineTopic(
                isOn = isOn,
                // An update of the ready files goes unseen
                isLoading = topicId in loading && isOn && kept.size < files.size,
                lessons = kept,
                count = files.size,
                isClosed = isClosed
            )
        }.distinctUntilChanged().flowOn(Dispatchers.IO)

    override fun turnOn(topicId: String) {
        offlineRepository.setTopic(topicId, true)
        changes.update { it + 1 }
        update(topicId)
    }

    override fun turnOff(topicId: String) {
        offlineRepository.setTopic(topicId, false)
        changes.update { it + 1 }
        scope.launch {
            mutex.withLock { if (!isOn(topicId)) release(topicId) }
        }
    }

    override fun update(topicId: String) {
        if (!isOn(topicId) || topicId in loading.value) return
        loading.update { it + topicId }
        scope.launch {
            try {
                mutex.withLock { download(getFiles(topicId), topicId) }
            } finally {
                loading.update { it - topicId }
            }
        }
    }

    private suspend fun download(files: List<OfflineFile>, topicId: String) {
        for (file in files) {
            if (!isOn(topicId)) return
            val result = offlineRepository.keep(file)
            changes.update { it + 1 }
            // The next files would only wait for the internet too
            if (result.exceptionOrNull() is Exceptions.NoInternetException) return
        }
    }

    private suspend fun release(topicId: String) {
        val used = offlineRepository.getTopics().flatMap { getFiles(it) }.map { it.content }.toSet()
        getFiles(topicId).map { it.content }.filter { it !in used }.forEach(offlineRepository::release)
        changes.update { it + 1 }
    }

    private suspend fun getFiles(topicId: String): List<OfflineFile> =
        if (topicId == OfflineTopic.TESTS_ID) getTests() else getLessons(topicId)

    private suspend fun getLessons(topicId: String): List<OfflineFile> =
        lessonInteractor.getLessons(topicId).filter { !it.isInProgress() }.sortedBy { it.sort }
            .map { OfflineFile(it.id, it.content, OfflineFile.Type.LESSON) }

    private suspend fun getTests(): List<OfflineFile> =
        testInteractor.getTests().filter { !it.isInProgress() && !it.isCollection }.sortedBy { it.sort }
            .map { OfflineFile(it.id, it.content, OfflineFile.Type.TEST) } +
            OfflineFile(STRESS_ID, stressRepository.content, OfflineFile.Type.STRESS)

    private fun isOn(topicId: String): Boolean = topicId in offlineRepository.getTopics()

    private companion object {
        const val STRESS_ID = "stress"
    }
}
