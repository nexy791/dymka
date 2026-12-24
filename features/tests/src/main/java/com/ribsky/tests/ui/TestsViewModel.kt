package com.ribsky.tests.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.usecase.blitz.BlitzInteractor
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import com.ribsky.domain.usecase.offline.OfflineTopicInteractor
import com.ribsky.domain.usecase.review.StoreReviewInteractor
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.GetTestScoreUseCase
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.streak.IsTodayStreakUseCase
import com.ribsky.domain.usecase.streak.StreakReminderInteractor
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.test.TestProgressInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.tests.model.StressProgress
import com.ribsky.tests.model.TestHeaderModel
import com.ribsky.tests.model.TestModel
import com.ribsky.tests.model.TestShelf
import com.ribsky.tests.model.TestsItem
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TestsViewModel(
    private val testInteractor: TestInteractor,
    private val subManager: SubManager,
    private val isContentExistsUseCase: IsContentExistsUseCase,
    private val isTodayStreakUseCase: IsTodayStreakUseCase,
    private val getCurrentStreakUseCase: GetCurrentStreakUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val topInteractor: TopInteractor,
    private val getTestScoreUseCase: GetTestScoreUseCase,
    private val blitzInteractor: BlitzInteractor,
    private val stressInteractor: StressInteractor,
    private val streakReminderInteractor: StreakReminderInteractor,
    private val saveWordInteractor: SaveWordInteractor,
    private val testProgressInteractor: TestProgressInteractor,
    private val storeReviewInteractor: StoreReviewInteractor,
    private val offlineTopicInteractor: OfflineTopicInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _testStatus: MutableLiveData<Resource<List<TestsItem>>> =
        MutableLiveData()
    val testStatus: LiveData<Resource<List<TestsItem>>> get() = _testStatus

    private val _headerStatus: MutableLiveData<Resource<TestHeaderModel>> =
        MutableLiveData()
    val headerStatus: LiveData<Resource<TestHeaderModel>> get() = _headerStatus

    val isTodayStreak get() = isTodayStreakUseCase.invoke()

    val currentStreak get() = getCurrentStreakUseCase.invoke()

    private var stress: StressProgress? = null

    private var usersForUp: Deferred<List<BaseTopModel>>? = null

    init {
        getHeader()
    }

    fun takeReminderOffer(): Boolean = streakReminderInteractor.takeOffer()

    fun isFileExists(content: String): Boolean = isContentExistsUseCase.invoke(content)

    /** All the tests are one topic for the download. */
    fun getOfflineTests(): Flow<OfflineTopic> = offlineTopicInteractor.getTopic(OfflineTopic.TESTS_ID) { isSub }

    fun setOffline(isOffline: Boolean) =
        if (isOffline) offlineTopicInteractor.turnOn(OfflineTopic.TESTS_ID)
        else offlineTopicInteractor.turnOff(OfflineTopic.TESTS_ID)

    fun updateOfflineTests() {
        if (isSub) offlineTopicInteractor.update(OfflineTopic.TESTS_ID)
    }

    fun getHeader() {
        viewModelScope.launch {
            _headerStatus.value = Resource.loading()
            _headerStatus.value = Resource.success(createHeader())
            // These words may wait for the server, the tests do not
            val newStress = getStress()
            if (newStress == null || newStress == stress) return@launch
            stress = newStress
            _headerStatus.value = Resource.success(createHeader())
        }
    }

    private suspend fun getStress(): StressProgress? {
        val words = stressInteractor.getChosenWords(isSub).getOrNull() ?: return null
        val learned = stressInteractor.getLearnedWords()
        return StressProgress(words.count { it.word in learned }, words.size)
    }

    private suspend fun createHeader(): TestHeaderModel {
        val (stresses, words) = saveWordInteractor.getWordsIds().partition(StressWordModel::isSavedId)
        return TestHeaderModel(
            score = getTestScoreUseCase.invoke(),
            blitzRecord = blitzInteractor.getRecord(),
            stress = stress,
            savedWordsCount = words.size,
            savedStressCount = stresses.size
        )
    }

    fun getTests() {
        viewModelScope.launch {
            _testStatus.value = Resource.loading()
            // The saved words have their own card, and a blitz takes the questions of all the tests
            val list = testInteractor.getTests().filter { !it.isCollection }
            val generatedList = list.map { test ->
                TestModel(test, isTestActive(test.hasPrem))
            }
            _testStatus.value = Resource.success(getItems(generatedList.sortedBy { it.sort }))
        }
    }

    private fun getItems(tests: List<TestModel>): List<TestsItem> =
        tests.groupBy(TestShelf::of).toSortedMap().flatMap { (shelf, shelfTests) ->
            listOf(TestsItem.Shelf(shelf, shelfTests.size)) +
                shelfTests.map { TestsItem.Test(it, testProgressInteractor.getAnswers(it.id).share) }
        }

    /** One closed test of the person's choice has free questions. */
    fun hasTrial(test: TestModel): Boolean =
        !test.isActive && testProgressInteractor.getTrialLeft(test.id) > 0

    /** The wrong answers with a heart for each word. */
    fun isWordSaved(id: String): Boolean = saveWordInteractor.isWordAdded(id)

    fun canToggleWord(id: String): Boolean = saveWordInteractor.canToggleWord(id)

    fun toggleWord(id: String) {
        saveWordInteractor.toggleWord(id)
    }

    fun isStoreReviewNeeded(result: TestNavigation.Result): Boolean =
        storeReviewInteractor.isNeeded(result.score, result.total)

    fun onStoreReviewAsked() = storeReviewInteractor.setAsked()

    private fun isTestActive(isTestActive: Boolean): Boolean {
        if (!isTestActive) return true
        return isSub
    }

    /** They are looked for while the result is read: the next rival may have to be loaded. */
    fun prepareUsersForUp() {
        usersForUp = viewModelScope.async { topInteractor.getUsersForUpByTests() }
    }

    fun getUsersForUp(callback: (List<BaseTopModel>) -> Unit) {
        viewModelScope.launch { callback(usersForUp?.await().orEmpty()) }
    }

    fun getUsersForMoreUp(callback: (List<BaseTopModel>) -> Unit) {
        viewModelScope.launch { callback(topInteractor.getUsersForMoreUpByTests()) }
    }

}
