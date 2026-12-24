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
import com.ribsky.domain.model.lesson.LessonProgress
import com.ribsky.domain.model.mistake.MistakesModel
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.repository.FreeHelpRepository
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.lesson.GetLessonContentUseCase
import com.ribsky.domain.usecase.lesson.LessonInteractor
import com.ribsky.domain.usecase.lesson.LessonProgressInteractor
import com.ribsky.domain.usecase.mistakes.MistakesInteractor
import com.ribsky.domain.usecase.notes.AddNoteUseCase
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.lesson.mapper.factory.ChatMapperFactory
import com.ribsky.lesson.model.BaseActiveItem
import com.ribsky.lesson.model.ChatModel
import com.ribsky.lesson.model.HelpAccess
import com.ribsky.lesson.model.Hint
import com.ribsky.lesson.utils.Mistakes
import com.ribsky.lesson.utils.checker.base.AnswerCheckerImpl
import com.ribsky.lesson.utils.checker.factory.CheckerFactory
import com.ribsky.lesson.utils.checker.strategy.base.Checker
import com.ribsky.lesson.utils.correctAnswer
import com.ribsky.lesson.utils.countMinutes
import com.ribsky.lesson.utils.countTasks
import com.ribsky.lesson.utils.getVersion
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.toMistakes
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

class LessonViewModel(
    private val getLessonContentUseCase: GetLessonContentUseCase,
    private val lessonInteractor: LessonInteractor,
    private val getUserUseCase: GetUserUseCase,
    private val lessonProgressInteractor: LessonProgressInteractor,
    private val freeHelpRepository: FreeHelpRepository,
    private val chatMapperFactory: ChatMapperFactory,
    private val checkerFactory: CheckerFactory,
    private val mistakesInteractor: MistakesInteractor,
    private val subManager: SubManager,
    private val addNoteUseCase: AddNoteUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    var errorCount: Int = 0
    private val mistakes = Mistakes()
    private var currentContentIndex = -1
    private var lessonId: String = ""

    // The message the lesson goes on with after a break. A task with a right answer is already behind
    private var resumeIndex = 0
    private var version = ""

    private var taskErrors = 0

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

    private val _solutionEvent: Event<Boolean> = Event()
    val solutionEvent: LiveData<Boolean> get() = _solutionEvent

    private val _errorEvent: Event<Boolean> = Event()
    val errorEvent: LiveData<Boolean> get() = _errorEvent

    private val _endEvent: Event<Boolean> = Event()
    val endEvent: LiveData<Boolean> get() = _endEvent

    private val _actionStatus: MutableLiveData<String> = MutableLiveData()
    val actionStatus: LiveData<String> get() = _actionStatus

    private val _starsStatus: MutableLiveData<Float> = MutableLiveData(MAX_STARS)
    val starsStatus: LiveData<Float> get() = _starsStatus

    private val _progressStatus: MutableLiveData<Int> = MutableLiveData(0)
    val progressStatus: LiveData<Int> get() = _progressStatus

    private val content get() = _contentStatus.value?.data!!.content
    private val answers get() = content.getOrNull(currentContentIndex)?.answers

    val isLoaded: Boolean get() = _contentStatus.value?.isSuccess == true
    val tasksLeft: Int get() = content.countTasks(resumeIndex)
    val minutesLeft: Int get() = content.countMinutes(resumeIndex)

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
        if (isLoaded) return
        viewModelScope.launch {
            _contentStatus.value = Resource.loading()
            try {
                val result = getLessonContentUseCase.invoke(content).asResource()
                _contentStatus.value = result
                if (result.isSuccess) startLesson()
            } catch (ex: Exception) {
                _contentStatus.value = Resource.error(ex)
            }
        }
    }

    private fun startLesson() {
        version = content.getVersion()
        val progress = lessonProgressInteractor.getProgress(lessonId, version)
        if (progress == null || progress.index == 0) goNext() else continueLesson(progress)
    }

    private fun continueLesson(progress: LessonProgress) {
        logEvent(Analytics.Event.LESSON_CONTINUE)
        errorCount = progress.errorCount
        _starsStatus.value = progress.stars.toFloat()
        mistakes.setAnswers(progress.mistakes)
        resumeIndex = progress.index
        taskErrors = progress.taskErrors
        val history = content.take(resumeIndex).filterNotNull().flatMap(::createPassed)
        _chatStatus.value = history + listOfNotNull(
            ChatModel.Resume(),
            chatMapperFactory.create(content[resumeIndex]!!),
            if (taskErrors > 0) createWrongReaction() else null
        )
        currentContentIndex = resumeIndex - 1
        moveNext()
    }

    /** A message from before the break together with the reply to it. */
    private fun createPassed(item: BaseContentModel.BaseContentType): List<ChatModel> {
        val message = chatMapperFactory.create(item)
        (message as? BaseActiveItem)?.isActive = false
        val reply = (item as? BaseContentModel.BaseContentType.Text)?.action ?: item.correctAnswer
        return listOfNotNull(
            message,
            reply.takeIf { it.isNotBlank() }?.let(chatMapperFactory::createTextFromUser)
        )
    }

    fun restart() {
        logEvent(Analytics.Event.LESSON_RESTART)
        typingJob?.cancel()
        taskErrors = 0
        lessonProgressInteractor.clearProgress(lessonId)
        errorCount = 0
        _starsStatus.value = MAX_STARS
        mistakes.setAnswers(emptyMap())
        currentContentIndex = -1
        _progressStatus.value = 0
        _chatStatus.value = emptyList()
        goNext()
    }

    // The beginning is no place to come back to
    private fun saveProgress() {
        if (resumeIndex == 0 || content.getOrNull(resumeIndex) == null) return
        lessonProgressInteractor.saveProgress(
            LessonProgress(
                lessonId = lessonId,
                index = resumeIndex,
                version = version,
                tasksLeft = tasksLeft,
                stars = _starsStatus.value!!.toInt(),
                errorCount = errorCount,
                mistakes = mistakes.getAnswers(),
                taskErrors = taskErrors,
            )
        )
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
        hideActions()
        sendAnswer(answer)
        processAnswerMsg(checker, answerToText(answer))
        return true
    }

    /** Null when all the answers were right at once. */
    fun getReview(): BotNavigation.Review? = mistakes.getReview(content)?.also {
        mistakesInteractor.save(it.toMistakes(MistakesModel.Source.LESSON, _lessonStatus.value?.data?.name.orEmpty()))
    }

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
            saveProgress()
            typingJob = viewModelScope.launch {
                showTyping(reaction)
                addMessageToChat(reaction)
            }
        }
    }

    private fun goNext(reaction: ChatModel? = null) {
        hideActions()
        lockRestart()
        sendAction()
        resumeIndex = currentContentIndex + 1
        taskErrors = 0
        saveProgress()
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

    // A tap on an old message must not take away what was done after it
    private fun lockRestart() {
        val chat = _chatStatus.value.orEmpty()
        if (chat.none { it is ChatModel.Resume && it.canRestart }) return
        _chatStatus.value = chat.map { if (it is ChatModel.Resume) ChatModel.Resume(false, it.id) else it }
    }

    private fun hideActions() {
        val chat = _chatStatus.value.orEmpty()
        if (chat.none { it is ChatModel.Answer && (it.hasHint || it.hasSolution) }) return
        _chatStatus.value = chat.map { if (it is ChatModel.Answer) ChatModel.Answer(it.text, it.id) else it }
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
        lessonProgressInteractor.clearProgress(lessonId)
        _endEvent.value = true
    }

    private fun getCorrectReaction(): ChatModel {
        logEvent(Analytics.Event.LESSON_ANSWER_CORRECT)
        return chatMapperFactory.createAnswer("\uD83C\uDF89 Все правильно!")
    }

    private fun getWrongReaction(): ChatModel {
        logEvent(Analytics.Event.LESSON_ANSWER_INCORRECT)
        errorCount++
        taskErrors++
        _starsStatus.value = if (_starsStatus.value!! > 0) _starsStatus.value!! - 1 else 0f
        return createWrongReaction()
    }

    private fun createWrongReaction() = chatMapperFactory.createAnswer(
        "\uD83D\uDE35\u200D\uD83D\uDCAB Спробуй інший варіант",
        hasHint = true,
        hasSolution = taskErrors >= SOLUTION_ERRORS
    )

    private fun logEvent(event: Analytics.Event) =
        Analytics.logEvent(event, bundle = Bundle().apply { putString("lesson_id", lessonId) })

    private fun addMessageToChat(message: ChatModel) {
        _chatStatus.value = _chatStatus.value.orEmpty() - ChatModel.Typing + message
    }

    private val currentTask get() = "$lessonId/$currentContentIndex"

    val hintAccess: HelpAccess
        get() = when {
            isSub -> HelpAccess.OPEN
            freeHelpRepository.hintTask == null -> HelpAccess.ONLY_FREE
            // The same hint can be read once more
            freeHelpRepository.hintTask == currentTask -> HelpAccess.OPEN
            else -> HelpAccess.CLOSED
        }

    val solutionAccess: HelpAccess
        get() = when {
            isSub -> HelpAccess.OPEN
            freeHelpRepository.isSolutionUsed -> HelpAccess.CLOSED
            else -> HelpAccess.ONLY_FREE
        }

    /** Null when the hint is closed. */
    fun takeHint(): Hint? {
        if (hintAccess == HelpAccess.CLOSED) return null
        if (!isSub) freeHelpRepository.hintTask = currentTask
        return Hint(getHint(), isFree = !isSub)
    }

    /** The cat writes the right answer and goes on. */
    fun showSolution() {
        if (isTyping || solutionAccess == HelpAccess.CLOSED) return
        if (!isSub) freeHelpRepository.isSolutionUsed = true
        val answer = content[currentContentIndex]?.correctAnswer
        _solutionEvent.value = true
        goNext(reaction = chatMapperFactory.createAnswer("Правильна відповідь: <b>$answer</b>"))
    }

    private fun getHint(): String = when (val item = content.getOrNull(currentContentIndex)) {
        is BaseContentModel.BaseContentType.TestPick -> item.text.firstOrNull()?.translatedText?.filter { it.value }
            ?.map { it.text }

        else -> answers
    }?.joinToString(" • ").orEmpty()


    private companion object {
        const val MAX_STARS = 3f
        const val SOLUTION_ERRORS = 3
        const val MIN_TYPING_TIME = 200L
        const val MAX_TYPING_TIME = 500L
        const val LETTER_TIME = 2L
        const val READING_TIME = 600L
    }
}
