package com.ribsky.lesson.ui

import android.os.Bundle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Event
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.content.BaseContentModel
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.lesson.GetLessonContentUseCase
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.notes.AddNoteUseCase
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.lesson.mapper.factory.ChatMapperFactory
import com.ribsky.lesson.model.ChatModel
import com.ribsky.lesson.utils.Mistakes
import com.ribsky.lesson.utils.checker.base.AnswerCheckerImpl
import com.ribsky.lesson.utils.checker.factory.CheckerFactory
import com.ribsky.lesson.utils.checker.strategy.base.Checker
import com.ribsky.navigation.features.BotNavigation
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

class LessonViewModel(
    private val getLessonContentUseCase: GetLessonContentUseCase,
    private val lessonInteractor: LessonInteractor,
    private val getUserUseCase: GetUserUseCase,
    private val chatMapperFactory: ChatMapperFactory,
    private val checkerFactory: CheckerFactory,
    private val subManager: SubManager,
    private val addNoteUseCase: AddNoteUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    var errorCount: Int = 0
    private val mistakes = Mistakes()
    private var currentContentIndex = -1
    private var lessonId: String = ""

    private var typingJob: Job? = null

    /** The lesson takes no answers until the cat has finished the message. */
    val isTyping: Boolean get() = typingJob?.isActive == true

    private val _contentStatus: MutableLiveData<Resource<BaseContentModel>> = MutableLiveData()
    val contentStatus: LiveData<Resource<BaseContentModel>> get() = _contentStatus

    private val _userStatus: MutableLiveData<Resource<BaseUserModel>> = MutableLiveData()
    val userStatus: LiveData<Resource<BaseUserModel>> get() = _userStatus

    private val _lessonStatus: MutableLiveData<Resource<BaseLessonModel>> = MutableLiveData()
    val lessonStatus: LiveData<Resource<BaseLessonModel>> get() = _lessonStatus

    private val _chatStatus: MutableLiveData<List<ChatModel>> = MutableLiveData()
    val chatStatus: LiveData<List<ChatModel>> get() = _chatStatus

    private val _successEvent: Event<Boolean> = Event()
    val successEvent: LiveData<Boolean> get() = _successEvent

    private val _errorEvent: Event<Boolean> = Event()
    val errorEvent: LiveData<Boolean> get() = _errorEvent

    private val _endEvent: Event<Boolean> = Event()
    val endEvent: LiveData<Boolean> get() = _endEvent

    private val _actionStatus: MutableLiveData<String> = MutableLiveData()
    val actionStatus: LiveData<String> get() = _actionStatus

    private val _starsStatus: MutableLiveData<Float> = MutableLiveData(3f)
    val starsStatus: LiveData<Float> get() = _starsStatus

    private val _progressStatus: MutableLiveData<Int> = MutableLiveData(0)
    val progressStatus: LiveData<Int> get() = _progressStatus

    private val content get() = _contentStatus.value?.data!!.content
    private val answers get() = content.getOrNull(currentContentIndex)?.answers

    private val paragraphId get() = _lessonStatus.value?.data?.paragraphId!!

    fun getLesson(lessonId: String) {
        this.lessonId = lessonId
        viewModelScope.launch {
            _lessonStatus.value = Resource.loading()
            val lesson = lessonInteractor.getLesson(lessonId)
            _lessonStatus.value = Resource.success(lesson)
        }
    }

    fun getContent(content: String) {
        // Already loaded: the screen was recreated, the lesson goes on from the same place
        if (_contentStatus.value?.isSuccess == true) return
        viewModelScope.launch {
            _contentStatus.value = Resource.loading()
            try {
                val result = getLessonContentUseCase.invoke(content).asResource()
                _contentStatus.value = result
                if (result.isSuccess) goNext()
            } catch (ex: Exception) {
                _contentStatus.value = Resource.error(ex)
            }
        }
    }

    fun getUser() {
        viewModelScope.launch {
            _userStatus.value = Resource.loading()
            _userStatus.value = getUserUseCase.invoke().asResource()
        }
    }

    fun addNote(note: String, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            callback.invoke(addNoteUseCase.invoke(note, paragraphId))
        }
    }

    /** False when the answer was not taken. */
    fun checkAnswer(answer: Any): Boolean {
        if (isTyping || answerToText(answer).isBlank()) return false
        val type = content.getOrNull(currentContentIndex)
        val checker = checkerFactory.create(type!!, answer, answers)
        sendAnswer(answer)
        processAnswerMsg(checker, answerToText(answer))
        return true
    }

    /** Null when all the answers were right at once. */
    fun getReview(): BotNavigation.Review? = mistakes.getReview(content)

    fun skipText() {
        if (!isTyping) goNext()
    }

    private fun sendAnswer(answer: Any) {
        val answerText = answerToText(answer)
        if (answerText.isBlank()) return
        val message = chatMapperFactory.createTextFromUser(answerText)
        addMessageToChat(message)
    }

    private fun answerToText(answer: Any): String {
        return when (answer) {
            is List<*> -> answer.joinToString()
            is ChatModel.Test.TestModel -> answer.text
            else -> answer.toString()
        }.trim()
    }

    private fun processAnswerMsg(checker: Checker, answer: String) {
        if (AnswerCheckerImpl(checker).checkAnswer()) {
            _successEvent.value = true
            goNext(reaction = getCorrectReaction())
        } else {
            _errorEvent.value = true
            mistakes.add(currentContentIndex, answer)
            val reaction = getWrongReaction()
            typingJob = viewModelScope.launch {
                showTyping(reaction)
                addMessageToChat(reaction)
            }
        }
    }

    private fun goNext(reaction: ChatModel? = null) {
        sendAction()
        typingJob = viewModelScope.launch {
            if (reaction != null) {
                showTyping(reaction)
                addMessageToChat(reaction)
            }
            val nextContent = content.getOrNull(currentContentIndex + 1)
            if (nextContent == null) {
                // The lesson closes at once, the last answer has to be seen
                if (reaction != null) delay(READING_TIME)
                moveNext()
                finishLesson()
            } else {
                val message = chatMapperFactory.create(nextContent)
                showTyping(message)
                moveNext()
                addMessageToChat(message)
            }
        }
    }

    private fun moveNext() {
        currentContentIndex++
        showNextAction()
        updateProgress()
    }

    /** The cat needs time to write, the longer the message, the longer it takes. */
    private suspend fun showTyping(message: ChatModel) {
        _chatStatus.value = _chatStatus.value.orEmpty() + ChatModel.Typing
        delay((MIN_TYPING_TIME + message.text.length * LETTER_TIME).coerceAtMost(MAX_TYPING_TIME))
    }

    private fun showNextAction() {
        val nextContent = content.getOrNull(currentContentIndex)
        val nextContentAction =
            (nextContent as? BaseContentModel.BaseContentType.Text?)?.action
        if (nextContentAction.isNullOrBlank()) {
            _actionStatus.value = "Продовжити"
        } else {
            _actionStatus.value = nextContentAction
        }
    }

    private fun sendAction() {
        val currentContent = content.getOrNull(currentContentIndex)
        val currentContentAction =
            (currentContent as? BaseContentModel.BaseContentType.Text?)?.action
        if (currentContentAction.isNullOrBlank()) return
        addMessageToChat(chatMapperFactory.createTextFromUser(currentContentAction))
    }

    private fun updateProgress() {
        val progress = currentContentIndex * 100 / content.size
        _progressStatus.value = progress
    }

    private fun finishLesson() {
        _endEvent.value = true
    }

    private fun getCorrectReaction(): ChatModel {
        Analytics.logEvent(
            Analytics.Event.LESSON_ANSWER_CORRECT,
            bundle = Bundle().apply { putString("lesson_id", lessonId) }
        )
        return chatMapperFactory.createAnswer("\uD83C\uDF89 Все правильно!", true)
    }

    private fun getWrongReaction(): ChatModel {
        Analytics.logEvent(
            Analytics.Event.LESSON_ANSWER_INCORRECT,
            bundle = Bundle().apply { putString("lesson_id", lessonId) }
        )
        errorCount++
        _starsStatus.value = if (_starsStatus.value!! > 0) _starsStatus.value!! - 1 else 0f
        return chatMapperFactory.createAnswer(
            "\uD83D\uDE35\u200D\uD83D\uDCAB Спробуй інший варіант",
            false
        )
    }

    private fun addMessageToChat(message: ChatModel) {
        _chatStatus.value = _chatStatus.value.orEmpty() - ChatModel.Typing + message
    }

    fun hint(): String = when (val item = content.getOrNull(currentContentIndex)) {
        is BaseContentModel.BaseContentType.TestPick -> item.text.firstOrNull()?.translatedText?.filter { it.value }
            ?.map { it.text }

        else -> answers
    }?.joinToString(" • ").orEmpty()


    private companion object {
        const val MIN_TYPING_TIME = 200L
        const val MAX_TYPING_TIME = 500L
        const val LETTER_TIME = 2L
        const val READING_TIME = 600L
    }
}
