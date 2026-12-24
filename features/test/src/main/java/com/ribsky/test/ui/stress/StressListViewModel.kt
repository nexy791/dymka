package com.ribsky.test.ui.stress

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.test.model.StressFilter
import com.ribsky.test.model.StressWordItem
import com.ribsky.test.model.StressWords
import kotlinx.coroutines.launch

/** Only the words of the chosen lists. */
class StressListViewModel(
    private val stressInteractor: StressInteractor,
    private val subManager: SubManager,
) : ViewModel() {

    private var allWords = emptyList<StressWordItem>()

    var filter = StressFilter.UNLEARNED
        private set

    private val _words: MutableLiveData<StressWords> = MutableLiveData()
    val words: LiveData<StressWords> get() = _words

    init {
        viewModelScope.launch {
            val learnedWords = stressInteractor.getLearnedWords()
            // The trainer has already loaded them
            allWords = stressInteractor.getChosenWords(subManager.isSub()).getOrNull().orEmpty()
                .map { StressWordItem(it, it.word in learnedWords) }
            // When everything is learned, there is something to look at anyway
            if (allWords.all { it.isLearned }) filter = StressFilter.ALL
            show()
        }
    }

    fun setFilter(filter: StressFilter) {
        if (this.filter == filter) return
        this.filter = filter
        show()
    }

    private fun show() {
        _words.value = StressWords(
            items = allWords.filter { filter.isLearned == null || it.isLearned == filter.isLearned },
            learnedCount = allWords.count { it.isLearned },
            totalCount = allWords.size
        )
    }
}
