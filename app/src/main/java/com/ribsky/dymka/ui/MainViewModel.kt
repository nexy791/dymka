package com.ribsky.dymka.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.streak.StreakFreeze
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.usecase.award.AwardInteractor
import com.ribsky.domain.usecase.bio.IsNeedToFillBioUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.lesson.NextLessonInteractor
import com.ribsky.domain.usecase.notification.NotificationInteractor
import com.ribsky.domain.usecase.paragraph.ParagraphInteractor
import com.ribsky.domain.usecase.sp.GetRateDialogStatusUseCase
import com.ribsky.domain.usecase.streak.StreakFreezeInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val subManager: SubManager,
    private val getRateDialogStatusUseCase: GetRateDialogStatusUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val isNeedToFillBioUseCase: IsNeedToFillBioUseCase,
    private val topInteractor: TopInteractor,
    private val streakFreezeInteractor: StreakFreezeInteractor,
    private val awardInteractor: AwardInteractor,
    private val notificationInteractor: NotificationInteractor,
    private val lessonInteractor: LessonInteractor,
    private val nextLessonInteractor: NextLessonInteractor,
    private val paragraphInteractor: ParagraphInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _userStatus: MutableLiveData<Resource<BaseUserModel>> =
        MutableLiveData()
    val userStatus: LiveData<Resource<BaseUserModel>> get() = _userStatus

    val isShouldShowRateDialog: Boolean get() = getRateDialogStatusUseCase.isShouldShowRateDialog()

    val isNeedToFillBio get() = isNeedToFillBioUseCase.invoke()

    // Decided once at the start, the full price seen later waits for the next launch
    val isReturnPayWall = subManager.isFullPriceSeen() && !subManager.isSub() && !isNeedToFillBio

    private var isStarted = false

    /** False when the screen is recreated: the dialogs of the start come only once. */
    fun takeStart(): Boolean = !isStarted.also { isStarted = true }

    private var isFreezeShown = false

    fun takeFreeze(): StreakFreeze? =
        streakFreezeInteractor.takeFreeze()?.also { isFreezeShown = true }

    // The explanation of the freeze is more important, the paywall waits for the next launch
    fun getReturnPayWallDate(): String? =
        if (isReturnPayWall && !isFreezeShown) takeReturnPayWallDate() else null

    fun getProfile() {
        viewModelScope.launch {
            _userStatus.value = Resource.loading()
            _userStatus.value = getUserUseCase.invoke().asResource()
        }
    }

    /** The progress can go down later, an award that is reached now has to stay. */
    fun saveAwards() {
        viewModelScope.launch(Dispatchers.IO) { runCatching { awardInteractor.getAwards() } }
    }

    fun onAppOpen() = notificationInteractor.onAppOpen()

    fun getNextLesson(callback: (BaseLessonModel?) -> Unit) {
        viewModelScope.launch { callback(nextLessonInteractor.getNextLesson(isSub)?.lesson) }
    }

    /** Null when there is no such lesson or its topic is still closed. */
    fun getLesson(id: String, callback: (BaseLessonModel?) -> Unit) {
        viewModelScope.launch {
            val lesson = lessonInteractor.getLessons().firstOrNull { it.id == id }
            val topic = paragraphInteractor.getParagraphs().firstOrNull { it.id == lesson?.paragraphId }
            callback(lesson.takeIf { isSub || topic?.isEnoughStars == true })
        }
    }

    fun getUsersForDownByStars(callback: (List<BaseTopModel>) -> Unit) {
        viewModelScope.launch { callback(topInteractor.getUsersForDownByStars()) }
    }

    fun getUsersForDownByTests(callback: (List<BaseTopModel>) -> Unit) {
        viewModelScope.launch { callback(topInteractor.getUsersForDownByTests()) }
    }
}
