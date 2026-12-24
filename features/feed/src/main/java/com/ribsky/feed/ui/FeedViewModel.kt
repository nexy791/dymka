package com.ribsky.feed.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.domain.model.promo.BasePromoModel
import com.ribsky.domain.usecase.auth.IsGuestUseCase
import com.ribsky.domain.usecase.best.GetBestWordUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.config.GetPromoUseCase
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.lesson.NextLessonInteractor
import com.ribsky.domain.usecase.notes.GetAllNotesUseCase
import com.ribsky.domain.usecase.paragraph.ParagraphInteractor
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.streak.IsTodayStreakUseCase
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor
import com.ribsky.feed.model.StarGoalModel
import com.ribsky.feed.model.TopicLimitModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class FeedViewModel(
    private val paragraphInteractor: ParagraphInteractor,
    private val getBestWordUseCase: GetBestWordUseCase,
    private val subManager: SubManager,
    private val isTodayStreakUseCase: IsTodayStreakUseCase,
    private val getCurrentStreakUseCase: GetCurrentStreakUseCase,
    private val streakFreezeInteractor: StreakFreezeInteractor,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val getPromoUseCase: GetPromoUseCase,
    private val nextLessonInteractor: NextLessonInteractor,
    private val isGuestUseCase: IsGuestUseCase,
    private val lessonInteractor: LessonInteractor,
    private val getAllNotesUseCase: GetAllNotesUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _paragraphsStatus: MutableLiveData<Resource<List<BaseParagraphModel>>> =
        MutableLiveData()
    val paragraphsStatus: LiveData<Resource<List<BaseParagraphModel>>> get() = _paragraphsStatus

    private val _bestWordStatus: MutableLiveData<Resource<BaseBestWordModel>> =
        MutableLiveData()
    val bestWordStatus: LiveData<Resource<BaseBestWordModel>> get() = _bestWordStatus

    private val _nextLesson = MutableLiveData<NextLesson?>()
    val nextLesson: LiveData<NextLesson?> get() = _nextLesson

    private val _notesCount = MutableLiveData<Int>()
    val notesCount: LiveData<Int> get() = _notesCount

    private val _starGoal = MutableLiveData<StarGoalModel?>()
    val starGoal: LiveData<StarGoalModel?> get() = _starGoal

    private val _promoStatus = MutableLiveData<Resource<BasePromoModel>>()
    val promoStatus: LiveData<Resource<BasePromoModel>> get() = _promoStatus

    private var bestWordJob: Job? = null

    // Every answer loads the topics and the promo, so only the last call counts
    fun getBestWord() {
        bestWordJob?.cancel()
        bestWordJob = viewModelScope.launch {
            _bestWordStatus.value = Resource.loading()
            val word = getBestWordUseCase.getCurrentWord()
            _bestWordStatus.value = Resource.success(word)
        }
    }

    fun getParagraphs() {
        viewModelScope.launch {
            _paragraphsStatus.value = Resource.loading()
            val paragraphs = paragraphInteractor.getParagraphs()
            val list = paragraphs.sortedBy { it.sort }
            _nextLesson.value = nextLessonInteractor.getNextLesson(isSub)
            _notesCount.value = getAllNotesUseCase.invoke().size
            // The subscription opens all the topics
            _starGoal.value = if (isSub) null else StarGoalModel.create(list)
            _paragraphsStatus.value = Resource.success(list)
        }
    }

    /** Null when the topic is open. */
    suspend fun getLimit(topicId: String): TopicLimitModel? = TopicLimitModel.create(
        topicId,
        paragraphInteractor.getParagraphs().sortedBy { it.sort },
        lessonInteractor.getLessons()
    )

    fun getPromo() {
        viewModelScope.launch {
            _promoStatus.value = Resource.loading()
            _promoStatus.value = getPromoUseCase.invoke().asResource()
        }
    }

    val isGuest get() = isGuestUseCase.invoke()

    val isTodayStreak get() = isTodayStreakUseCase.invoke()

    val currentStreak get() = getCurrentStreakUseCase.invoke()

    val isStreakFrozen get() = streakFreezeInteractor.isFrozen()

    val streakHistory get() = streakFreezeInteractor.getHistory()

    val rightAnswers get() = streakFreezeInteractor.getRightAnswers()

}
