package com.ribsky.tests.dialogs.info

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.Resource
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.usecase.test.GetTestContentUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.domain.usecase.test.TestProgressInteractor
import kotlinx.coroutines.launch

class TestInfoViewModel(
    private val testInteractor: TestInteractor,
    private val testProgressInteractor: TestProgressInteractor,
    private val getTestContentUseCase: GetTestContentUseCase,
    private val subManager: SubManager,
) : ViewModel() {

    /** The free questions of a closed test. [total] is known when the test is loaded. */
    class Trial(val left: Int, val isStarted: Boolean, val total: Int? = null)

    private val _testStatus: MutableLiveData<Resource<BaseTestModel>> = MutableLiveData()
    val testStatus: MutableLiveData<Resource<BaseTestModel>> get() = _testStatus

    // Stays empty for an open test
    private val _trialStatus: MutableLiveData<Trial> = MutableLiveData()
    val trialStatus: LiveData<Trial> get() = _trialStatus

    fun getTest(id: String) {
        _testStatus.value = Resource.loading()
        viewModelScope.launch {
            val test = testInteractor.getTest(id)
            _testStatus.value = Resource.success(test)
            if (test.hasPrem && !subManager.isSub()) loadTrial(test)
        }
    }

    // The questions are on the phone after it, so the test opens at once
    private suspend fun loadTrial(test: BaseTestModel) {
        val left = testProgressInteractor.getTrialLeft(test.id)
        val isStarted = left < TestProgressInteractor.TRIAL_SIZE
        _trialStatus.value = Trial(left, isStarted)
        getTestContentUseCase.getContent(test.content)
            .onSuccess { _trialStatus.value = Trial(left, isStarted, it.size) }
    }
}
