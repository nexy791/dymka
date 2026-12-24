package com.ribsky.account.dialog.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.account.dialog.base.BaseProfileViewModel
import com.ribsky.account.model.UserModel
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.Event
import com.ribsky.core.Resource
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.model.award.AwardModel
import com.ribsky.domain.usecase.bio.GetGoalByIdUseCase
import com.ribsky.domain.usecase.bio.GetLevelByIdUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.moderation.ModerationInteractor
import com.ribsky.domain.usecase.stress.StressInteractor
import com.ribsky.domain.usecase.top.TopInteractor
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val topInteractor: TopInteractor,
    private val lessonInteractor: LessonInteractor,
    private val getLevelByIdUseCase: GetLevelByIdUseCase,
    private val getGoalByIdUseCase: GetGoalByIdUseCase,
    private val moderationInteractor: ModerationInteractor,
    private val stressInteractor: StressInteractor,
    subManager: SubManager,
    getDiscountUseCase: GetDiscountUseCase,
) : BaseProfileViewModel(subManager, getDiscountUseCase) {

    private val _isBlocked: MutableLiveData<Boolean> = MutableLiveData()
    val isBlocked: LiveData<Boolean> get() = _isBlocked

    private val _reportStatus: Event<Boolean> = Event()
    val reportStatus: LiveData<Boolean> get() = _reportStatus

    private var uid = ""

    /** Nobody can report or block themselves. */
    val canModerate: Boolean get() = moderationInteractor.canModerate(uid)

    init {
        viewModelScope.launch {
            moderationInteractor.blockedUsers.collect { updateBlocked() }
        }
    }

    private fun updateBlocked() {
        _isBlocked.value = moderationInteractor.blockedUsers.value.any { it.uid == uid }
    }

    /** The reported user is blocked at once, even when the report has to be sent again. */
    fun report() {
        block()
        sendReport()
    }

    fun sendReport() {
        viewModelScope.launch {
            _reportStatus.value =
                moderationInteractor.reportUser(uid, userModel?.name.orEmpty()).isSuccess
        }
    }

    fun block() = moderationInteractor.blockUser(uid, userModel?.name.orEmpty())

    fun unblock() = moderationInteractor.unblockUser(uid)

    private fun getAwards(earned: List<Award>): List<AwardModel> =
        if (earned.isEmpty()) emptyList() else Award.entries.map { AwardModel(it, isEarned = it in earned, count = null) }

    fun getProfile(id: Int) {
        viewModelScope.launch {
            _userStatus.value = Resource.loading()

            val user = topInteractor.getPlayer(id)

            if (user != null) {
                uid = user.uid
                val lessonsCount = lessonInteractor.getLessons().size
                val model = UserModel(
                    name = user.name,
                    email = "",
                    image = user.image,
                    isPrem = user.hasPrem,
                    streak = UserModel.StreakModel(
                        day = user.streak,
                        isStreak = false
                    ),
                    lessons = UserModel.LessonModel(
                        count = user.lessonsCount,
                        lessons = lessonsCount
                    ),
                    books = user.score,
                    stars = UserModel.StarsModel(
                        count = user.starsCount,
                        stars = lessonsCount * 3
                    ),
                    bio = mutableListOf<String>().apply {
                        getGoalByIdUseCase.invoke(user.bioGoal)?.name?.let { add(it) }
                        getLevelByIdUseCase.invoke(user.bioLevel)?.name?.let { add(it) }
                    },
                    blitzRecord = user.blitzRecord.takeIf { it > 0 },
                    stress = user.stressCount.takeIf { it > 0 }
                        ?.let { UserModel.StressModel(it, stressInteractor.getTotalCount(user.hasPrem)) },
                    awards = getAwards(user.awards)
                )
                _userStatus.value = Resource.success(model)
                updateBlocked()
            } else {
                _userStatus.value = Resource.error(Exceptions.UnknownException())
            }
        }
    }
}
