package com.ribsky.lessons.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.domain.usecase.active.AddActiveLessonUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.file.IsContentExistsUseCase
import com.ribsky.domain.usecase.lesson.FreeLessonInteractor
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.lesson.NextLessonInteractor
import com.ribsky.domain.usecase.offline.OfflineTopicInteractor
import com.ribsky.domain.usecase.paragraph.ParagraphInteractor
import com.ribsky.domain.usecase.stars.AddStarsToLessonUseCase
import com.ribsky.domain.usecase.streak.GetCurrentStreakUseCase
import com.ribsky.domain.usecase.streak.IsTodayStreakUseCase
import com.ribsky.domain.usecase.streak.SetTodayStreakUseCase
import com.ribsky.domain.usecase.streak.StreakReminderInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.lessons.model.LessonResult
import com.ribsky.lessons.model.StarModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LessonsViewModel(
    private val lessonInteractor: LessonInteractor,
    private val paragraphInteractor: ParagraphInteractor,
    private val subManager: SubManager,
    private val addActiveLessonUseCase: AddActiveLessonUseCase,
    private val isContentExistsUseCase: IsContentExistsUseCase,
    private val setTodayStreakUseCase: SetTodayStreakUseCase,
    private val isTodayStreakUseCase: IsTodayStreakUseCase,
    private val getCurrentStreakUseCase: GetCurrentStreakUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val addStarsToLessonUseCase: AddStarsToLessonUseCase,
    private val topInteractor: TopInteractor,
    private val nextLessonInteractor: NextLessonInteractor,
    private val streakReminderInteractor: StreakReminderInteractor,
    private val freeLessonInteractor: FreeLessonInteractor,
    private val offlineTopicInteractor: OfflineTopicInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _lessonsStatus: MutableLiveData<Resource<List<BaseLessonModel>>> =
        MutableLiveData()
    val lessonsStatus: LiveData<Resource<List<BaseLessonModel>>> get() = _lessonsStatus

    private val _paragraphStatus: MutableLiveData<Resource<BaseParagraphModel>> =
        MutableLiveData()
    val paragraphStatus: LiveData<Resource<BaseParagraphModel>> get() = _paragraphStatus

    val lessons get() = _lessonsStatus.value?.data

    /** The Преміум lesson that the user has already opened for free. */
    var freeLesson: BaseLessonModel? = null
        private set

    val isFreeLessonAvailable get() = freeLessonInteractor.isAvailable()

    fun openFreeLesson(lesson: BaseLessonModel) {
        freeLessonInteractor.open(lesson.id)
        getLessons(lesson.paragraphId)
    }

    fun getOfflineTopic(id: String): Flow<OfflineTopic> = offlineTopicInteractor.getTopic(id) { isSub }

    fun setOffline(id: String, isOn: Boolean) =
        if (isOn) offlineTopicInteractor.turnOn(id, isSub) else offlineTopicInteractor.turnOff(id)

    fun updateOfflineTopic(id: String) = offlineTopicInteractor.update(id, isSub)

    fun isFileExists(content: String) = isContentExistsUseCase.invoke(content)

    fun updateTodayStreak() {
        setTodayStreakUseCase.invoke()
    }

    fun getLessons(id: String) {
        viewModelScope.launch {
            _lessonsStatus.value = Resource.loading()
            val lessons = lessonInteractor.getLessons(id)
            freeLesson = freeLessonInteractor.getLesson()
            _lessonsStatus.value = Resource.success(lessons.sortedBy { it.sort })
            getParagraph(id)
        }
    }

    private fun getParagraph(id: String) {
        viewModelScope.launch {
            _paragraphStatus.value = Resource.loading()
            val paragraph = paragraphInteractor.getParagraph(id)
            _paragraphStatus.value = Resource.success(paragraph)
        }
    }


    fun saveLastLesson(id: String) {
        viewModelScope.launch { nextLessonInteractor.saveLastLesson(id) }
    }

    fun takeReminderOffer(): Boolean = streakReminderInteractor.takeOffer()

    fun updateLesson(
        paragraphId: String,
        id: String,
        stars: Float,
        onSaved: (LessonResult) -> Unit,
    ) {
        viewModelScope.launch {
            _lessonsStatus.value = Resource.loading()
            val oldStars = lessonInteractor.getLesson(id).stars
            addActiveLessonUseCase.invoke(id)
            addStarsToLessonUseCase.invoke(id, stars.toInt())
            getLessons(paragraphId)
            onSaved(createResult(paragraphId, stars.toInt(), oldStars))
        }
    }

    private suspend fun createResult(paragraphId: String, stars: Int, oldStars: Int): LessonResult {
        val newStars = (stars - oldStars).coerceAtLeast(0)
        val lessons = lessonInteractor.getLessons(paragraphId)
        // This one also saves the new stars in the ranking, so it goes first
        val overtaken = topInteractor.getUsersForUpByStars()
        return LessonResult(
            stars = stars,
            bestStars = maxOf(stars, oldStars),
            newStars = newStars,
            topicStars = StarModel(stars = lessons.sumOf { it.stars }, allStars = lessons.size * 3),
            nextTopic = if (isSub) null
            else LessonResult.NextTopic.create(paragraphInteractor.getParagraphs(), paragraphId, newStars),
            place = topInteractor.getPlaceByStars(newStars),
            overtaken = overtaken,
            ahead = topInteractor.getUsersForMoreUpByStars(),
            nextLesson = nextLessonInteractor.getNextLesson(isSub)
        )
    }

    val isTodayStreak get() = isTodayStreakUseCase.invoke()

    val currentStreak get() = getCurrentStreakUseCase.invoke()
}
