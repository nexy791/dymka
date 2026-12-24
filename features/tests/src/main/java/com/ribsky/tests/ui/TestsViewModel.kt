package com.ribsky.tests.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.model.stress.StressWordModel
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.usecase.blitz.BlitzInteractor
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import com.ribsky.domain.usecase.save.SaveWordInteractor
import com.ribsky.domain.usecase.score.GetTestScoreUseCase
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.streak.IsTodayStreakUseCase
import com.ribsky.domain.usecase.streak.StreakReminderInteractor
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.navigation.features.TestNavigation
import com.ribsky.tests.model.TestHeaderModel
import com.ribsky.tests.model.TestModel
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
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _testStatus: MutableLiveData<Resource<List<TestModel>>> =
        MutableLiveData()
    val testStatus: LiveData<Resource<List<TestModel>>> get() = _testStatus

    private val _headerStatus: MutableLiveData<Resource<TestHeaderModel>> =
        MutableLiveData()
    val headerStatus: LiveData<Resource<TestHeaderModel>> get() = _headerStatus

    val isTodayStreak get() = isTodayStreakUseCase.invoke()

    val currentStreak get() = getCurrentStreakUseCase.invoke()

    init {
        getHeader()
    }

    fun takeReminderOffer(): Boolean = streakReminderInteractor.takeOffer()

    fun isFileExists(content: String): Boolean {
        return if (content == ".") true
        else isContentExistsUseCase.invoke(content)
    }

    fun getHeader() {
        viewModelScope.launch {
            _headerStatus.value = Resource.loading()
            val (stresses, words) = saveWordInteractor.getWordsIds().partition(StressWordModel::isSavedId)
            _headerStatus.value = Resource.success(
                TestHeaderModel(
                    score = getTestScoreUseCase.invoke(),
                    blitzRecord = blitzInteractor.getRecord(),
                    learnedStressCount = stressInteractor.getLearnedCount(),
                    totalStressCount = stressInteractor.getTotalCount(),
                    savedWordsCount = words.size,
                    savedStressCount = stresses.size,
                    isSavedOpen = isSub
                )
            )
        }
    }

    fun getTests() {
        viewModelScope.launch {
            _testStatus.value = Resource.loading()
            // The saved words have their own card
            val list = testInteractor.getTests().filter { it.id != TestNavigation.FAVORITES_ID }
            val generatedList = list.map { test ->
                TestModel(test, isTestActive(test.hasPrem))
            }
            _testStatus.value = Resource.success(generatedList.sortedBy { it.sort })
        }
    }

    private fun isTestActive(isTestActive: Boolean): Boolean {
        if (!isTestActive) return true
        return isSub
    }

    fun isNeedToShowWillUp(callback: (Result<List<BaseTopModel>>) -> Unit) {
        viewModelScope.launch {
            val result = topInteractor.getUsersForUpByTests()
            if (result.size >= 2) callback.invoke(Result.success(result))
            else callback.invoke(Result.failure(Throwable("Bad result")))
        }
    }

    fun isNeedToShowMore(callback: (Result<List<BaseTopModel>>) -> Unit) {
        viewModelScope.launch {
            val result = topInteractor.getUsersForMoreUpByTests()
            if (result.size >= 2) callback.invoke(Result.success(result))
            else callback.invoke(Result.failure(Throwable("Bad result")))
        }
    }

}
