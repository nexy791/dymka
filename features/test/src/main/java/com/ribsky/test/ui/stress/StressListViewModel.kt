package com.ribsky.test.ui.stress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.test.model.StressFilter
import com.ribsky.test.model.StressWordItem

class StressListViewModel(
    private val stressInteractor: StressInteractor,
) : ViewModel() {

    val learnedCount: Int = stressInteractor.getLearnedCount()
    val totalCount: Int = stressInteractor.getTotalCount()

    // When everything is learned, there is something to look at anyway
    var filter = if (learnedCount < totalCount) StressFilter.UNLEARNED else StressFilter.ALL
        private set

    private val _words: MutableLiveData<List<StressWordItem>> = MutableLiveData(getItems())
    val words: LiveData<List<StressWordItem>> get() = _words

    fun setFilter(filter: StressFilter) {
        if (this.filter == filter) return
        this.filter = filter
        _words.value = getItems()
    }

    private fun getItems(): List<StressWordItem> {
        val learnedWords = stressInteractor.getLearnedWords()
        return stressInteractor.getWords()
            .map { StressWordItem(it, it.word in learnedWords) }
            .filter { filter.isLearned == null || it.isLearned == filter.isLearned }
    }
}
