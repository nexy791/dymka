package com.ribsky.bot.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.bot.helper.bot.BotHelper
import com.ribsky.bot.helper.text.intro
import com.ribsky.bot.helper.text.markdownToHtml
import com.ribsky.bot.helper.text.toAdviceHtml
import com.ribsky.bot.helper.text.toHtml
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Event
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.usecase.bot.AddBotScoreUseCase
import com.ribsky.domain.usecase.bot.CanBotReplyUseCase
import com.ribsky.domain.usecase.bot.GetBotScoreForTodayUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.moderation.ModerationInteractor
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.navigation.features.BotNavigation
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BotViewModel(
    private val savedState: SavedStateHandle,
    private val getUserUseCase: GetUserUseCase,
    private val subManager: SubManager,
    private val addBotScoreUseCase: AddBotScoreUseCase,
    private val canBotReplyUseCase: CanBotReplyUseCase,
    private val getBotScoreForTodayUseCase: GetBotScoreForTodayUseCase,
    private val botHelper: BotHelper,
    private val getDiscountUseCase: GetDiscountUseCase,
    private val moderationInteractor: ModerationInteractor,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _chatStatus: MutableLiveData<Resource<List<ChatModel>>> = MutableLiveData()
    val chatStatus: LiveData<Resource<List<ChatModel>>> get() = _chatStatus

    private val _userStatus: MutableLiveData<Resource<BaseUserModel>> = MutableLiveData()
    val userStatus: LiveData<Resource<BaseUserModel>> get() = _userStatus

    private val _repliesStatus: MutableLiveData<Resource<List<String>>> = MutableLiveData()
    val repliesStatus: LiveData<Resource<List<String>>> get() = _repliesStatus

    private val _scoreStatus: MutableLiveData<Int> = MutableLiveData(0)
    val scoreStatus: LiveData<Int> get() = _scoreStatus

    private val _reviewErrorEvent: Event<String> = Event()
    val reviewErrorEvent: LiveData<String> get() = _reviewErrorEvent

    private val _reportStatus: Event<Report> = Event()
    val reportStatus: LiveData<Report> get() = _reportStatus

    fun getUser() {
        viewModelScope.launch {
            _userStatus.value = Resource.loading()
            _userStatus.value = getUserUseCase.invoke().asResource()
        }
    }

    private var reviewJob: Job? = null
    private var review: BotNavigation.Review? = null

    private val chat: List<ChatModel> get() = _chatStatus.value?.data.orEmpty()

    /** The intent still has the question when the screen is recreated, but it is sent only once. */
    var isFirstQuestionTaken: Boolean
        get() = savedState[KEY_FIRST_QUESTION] ?: false
        set(value) {
            savedState[KEY_FIRST_QUESTION] = value
        }

    /** The same chat goes on when the screen is recreated or the system has closed the app. */
    fun loadChat() {
        _chatStatus.value = _chatStatus.value
            ?: Resource.success(savedState.get<ArrayList<ChatModel>>(KEY_CHAT) ?: getDefaultChat())
    }

    private fun getDefaultChat() = listOf(
        ChatModel.Bot("Привіт! \uD83D\uDC4B", null, 0),
        ChatModel.Bot(
            "Мене звати Думка, тут ти можеш поставити мені будь-яке питання з української мови або літератури \uD83C\uDDFA\uD83C\uDDE6",
            null, 1
        ),
        ChatModel.Bot("А я з радістю на нього відповім! \uD83D\uDE0A", null, 2),
        ChatModel.Bot(
            "Але іноді я можу помилятись і відповідати не зовсім правильно \uD83D\uDE39",
            null, 3
        ),
    )

    private fun showChat(chat: List<ChatModel>, isTyping: Boolean = false) {
        // The system keeps only a small state, a long chat would crash the app
        savedState[KEY_CHAT] = ArrayList(chat.takeLast(MAX_SAVED_MESSAGES))
        _chatStatus.value = if (isTyping) Resource.loading(chat) else Resource.success(chat)
    }

    fun sendQuestion(question: String, isLesson: Boolean = false) {
        Analytics.logEvent(Analytics.Event.BOT_QUESTION)
        showChat(chat + ChatModel.User(question))

        if (!canBotReplyUseCase.invoke()) {
            showChat(chat + ChatModel.Bot(limitMessage))
            return
        }

        viewModelScope.launch {
            delay(SENDING_TIME)
            showChat(chat, isTyping = true)
            botHelper.getAnswer(
                question,
                isLesson,
                callback = {
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER)
                    addBotScore()
                    showChat(chat + ChatModel.Bot(it.markdownToHtml(), AI_LABEL))
                },
                errorCallback = { error, ignoreError ->
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER_ERROR)
                    if (ignoreError) {
                        addBotScore()
                    }
                    showChat(chat + ChatModel.Bot(error))
                }
            )
        }
    }

    /** Takes one answer of the day. The review counts as sent only when it is ready, so it survives a closed app. */
    fun explainMistakes(review: BotNavigation.Review) {
        if (reviewJob?.isActive == true) return
        this.review = review
        if (chat.none { it.id == REVIEW_INTRO_ID }) {
            showChat(chat + ChatModel.Bot(review.intro, id = REVIEW_INTRO_ID))
        }
        reviewJob = viewModelScope.launch {
            delay(SENDING_TIME)
            showChat(chat, isTyping = true)
            botHelper.explainMistakes(review)
                .onSuccess {
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER)
                    isFirstQuestionTaken = true
                    addBotScore()
                    showChat(chat + it.toMessages(review))
                }
                .onFailure {
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER_ERROR)
                    if (it is BotHelper.LimitException) return@onFailure showReviewLimit()
                    showChat(chat)
                    _reviewErrorEvent.value = it.message.orEmpty()
                }
        }
    }

    private fun showReviewLimit() {
        isFirstQuestionTaken = true
        showChat(chat + ChatModel.Bot(limitMessage))
    }

    fun retryReview() {
        review?.let(::explainMistakes)
    }

    private fun BotHelper.Explanation.toMessages(review: BotNavigation.Review): List<ChatModel> =
        review.mistakes.mapIndexed { index, mistake ->
            val explanation = mistakes.getOrNull(index)
            ChatModel.Bot(mistake.toHtml(index + 1, explanation), AI_LABEL.takeIf { explanation != null })
        } + listOfNotNull(advice?.let { ChatModel.Bot(it.toAdviceHtml(), AI_LABEL) })

    private fun addBotScore() {
        viewModelScope.launch {
            addBotScoreUseCase.invoke()
            getScore()
        }
    }

    fun getScore() {
        _scoreStatus.value = getBotScoreForTodayUseCase.invoke()
    }

    fun reportAnswer(text: String) {
        viewModelScope.launch {
            val isSent = moderationInteractor.reportBotAnswer(text).isSuccess
            _reportStatus.value = Report(text, isSent)
        }
    }

    fun deleteMessage(id: Int) {
        val newChat = chat.map {
            if (it.id == id && id !in 0..3) {
                ChatModel.Bot(
                    "\uD83D\uDDD1 Це повідомлення було видалено",
                    null,
                )
            } else {
                it
            }
        }
        // The cat may still be writing the answer
        showChat(newChat, isTyping = _chatStatus.value?.isLoading == true)
    }

    private val limitMessage
        get() = if (isSub) {
            "Сьогодні я вже відповів на всі запитання, приходь завтра! \uD83D\uDE0A"
        } else {
            "Безкоштовні відповіді на сьогодні закінчилися, завтра будуть нові. З Преміумом я зможу відповідати до 500 разів на день! \uD83D\uDE0A"
        }

    val isBotCanReply get() = canBotReplyUseCase.invoke()

    class Report(val text: String, val isSent: Boolean)

    private companion object {
        const val KEY_CHAT = "chat"
        const val KEY_FIRST_QUESTION = "first_question"
        const val MAX_SAVED_MESSAGES = 30
        const val REVIEW_INTRO_ID = 4
        const val AI_LABEL = "Згенеровано за допомогою AI"

        // The cat starts to write when the question is already in its place
        const val SENDING_TIME = 150L
    }
}
