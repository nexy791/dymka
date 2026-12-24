package com.ribsky.bot.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.bot.helper.bot.BotHelper
import com.ribsky.bot.helper.bot.BotHelperImpl
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.domain.usecase.bot.AddBotScoreUseCase
import com.ribsky.domain.usecase.bot.CanBotReplyUseCase
import com.ribsky.domain.usecase.bot.GetBotScoreForTodayUseCase
import com.ribsky.domain.usecase.config.GetBotTokenUseCase
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.user.GetUserUseCase
import com.ribsky.domain.usecase.user.SyncUserUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BotViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val subManager: SubManager,
    private val addBotScoreUseCase: AddBotScoreUseCase,
    private val canBotReplyUseCase: CanBotReplyUseCase,
    private val getBotScoreForTodayUseCase: GetBotScoreForTodayUseCase,
    private val syncUserUseCase: SyncUserUseCase,
    private val getBotTokenUseCase: GetBotTokenUseCase,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _chatStatus: MutableLiveData<Resource<List<ChatModel>>> = MutableLiveData()
    val chatStatus: LiveData<Resource<List<ChatModel>>> get() = _chatStatus

    private val _botStatus: MutableLiveData<Resource<Unit>> = MutableLiveData()
    val botStatus: LiveData<Resource<Unit>> get() = _botStatus

    private val _userStatus: MutableLiveData<Resource<BaseUserModel>> = MutableLiveData()
    val userStatus: LiveData<Resource<BaseUserModel>> get() = _userStatus

    private val _repliesStatus: MutableLiveData<Resource<List<String>>> = MutableLiveData()
    val repliesStatus: LiveData<Resource<List<String>>> get() = _repliesStatus

    private val _scoreStatus: MutableLiveData<Int> = MutableLiveData(0)
    val scoreStatus: LiveData<Int> get() = _scoreStatus

    private val _syncStatus: MutableLiveData<Resource<Unit>> = MutableLiveData()
    val syncStatus: LiveData<Resource<Unit>> get() = _syncStatus

    private val botHelper: BotHelper by lazy { BotHelperImpl() }

    fun getBot() {
        viewModelScope.launch {
            val result = getBotTokenUseCase.invoke()
            result.fold(
                onSuccess = {
                    botHelper.init(it)
                    _botStatus.value = Resource.success(Unit)
                },
                onFailure = {
                    _botStatus.value = Resource.error(it)
                }
            )
        }
    }

    fun getUser() {
        viewModelScope.launch {
            _userStatus.value = Resource.loading()
            _userStatus.value = getUserUseCase.invoke().asResource()
        }
    }

    fun getDefaultChat() {
        viewModelScope.launch {
            _chatStatus.value = Resource.success(
                listOf(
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
            )
        }
    }

    fun sendQuestion(question: String) {
        Analytics.logEvent(Analytics.Event.BOT_QUESTION)
        val list = _chatStatus.value?.data.orEmpty() + ChatModel.User(question)
        _chatStatus.value = Resource.success(list)

        if (!canBotReplyUseCase.invoke()) {
            _chatStatus.value =
                Resource.success(list + ChatModel.Bot("Сьогодні я вже відповідав на 10 питань, приходь завтра! \uD83D\uDE0A"))
            return
        }

        viewModelScope.launch {
            delay(300)
            _chatStatus.value = Resource.loading(list)
            botHelper.getAnswer(
                question,
                callback = {
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER)
                    addBotScore()
                    viewModelScope.launch {
                        delay(300)
                        _chatStatus.value = Resource.success(
                            list + ChatModel.Bot(
                                it,
                                "Згенеровано за допомогою AI"
                            )
                        )
                    }
                },
                errorCallback = { error, ignoreError ->
                    Analytics.logEvent(Analytics.Event.BOT_ANSWER_ERROR)
                    if (ignoreError) {
                        addBotScore()
                    }
                    viewModelScope.launch {
                        delay(300)
                        _chatStatus.value = Resource.success(list + ChatModel.Bot(error))
                    }
                }
            )
        }
    }

    private fun addBotScore() {
        viewModelScope.launch {
            addBotScoreUseCase.invoke()
            getScore()
        }
    }

    fun getScore() {
        _scoreStatus.value = getBotScoreForTodayUseCase.invoke()
    }

    fun sync() {
        viewModelScope.launch {
            syncUserUseCase.invoke()
            _syncStatus.value = Resource.success(Unit)
        }
    }

    fun deleteMessage(id: Int) {
        viewModelScope.launch {
            _chatStatus.value = _chatStatus.value?.data?.map {
                if (it.id == id && id !in 0..3) {
                    ChatModel.Bot(
                        "\uD83D\uDDD1 Це повідомлення було видалено",
                        null,
                    )
                } else {
                    it
                }
            }.let { Resource.success(it.orEmpty()) }
        }
    }

    val isBotCanReply get() = canBotReplyUseCase.invoke()

}
