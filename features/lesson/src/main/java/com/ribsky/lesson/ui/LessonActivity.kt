package com.ribsky.lesson.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.widget.doAfterTextChanged
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.ui.recycler.ChatLayoutManager
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.KeyboardExt.Companion.followKeyboard
import com.ribsky.common.utils.ext.ResourceExt.Companion.drawable
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.TapExt.Companion.resultFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.common.utils.ext.ViewExt.Companion.formatTasks
import com.ribsky.common.utils.ext.ViewExt.Companion.hideKeyboard
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.ViewExt.Companion.showKeyboard
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.theme.ChatTextSize.applyTextSize
import com.ribsky.dialogs.base.ListDialog
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.message.MessageActionFactory
import com.ribsky.dialogs.factory.notes.NoteAddFactory
import com.ribsky.dialogs.factory.notes.NoteLimitFactory
import com.ribsky.dialogs.factory.stars.StarsFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.domain.repository.TextSizeRepository
import com.ribsky.lesson.adapter.chat.ChatAdapter
import com.ribsky.lesson.databinding.ActivityLessonBinding
import com.ribsky.lesson.dialogs.FreeHelpFactory
import com.ribsky.lesson.model.ChatModel
import com.ribsky.lesson.model.HelpAccess
import com.ribsky.lesson.utils.createHintBar
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.LessonNavigation
import com.ribsky.navigation.features.ShareMessageNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class LessonActivity :
    BaseActivity<LessonViewModel, ActivityLessonBinding>(ActivityLessonBinding::inflate) {

    override val viewModel: LessonViewModel by viewModel()
    private val shareMessageNavigation: ShareMessageNavigation by inject()
    private val shopNavigation: ShopNavigation by inject()
    private val botNavigation: BotNavigation by inject()
    private val textSizeRepository: TextSizeRepository by inject()

    private var state: LoadingStateDelegate? = null

    private var adapter: ChatAdapter? = null
    private var spokenCount = 0

    private val args by lazy { intent.extras!! }

    private val lessonId by lazy { args.getString(LessonNavigation.KEY_LESSON_ID)!! }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyTextSize(textSizeRepository.textSize)
        super.onCreate(savedInstanceState)
    }

    override fun initView() {
        Analytics.logEvent(Analytics.Event.START_LESSON)
        followKeyboard(binding.root)
        initState()
        initBtns()
        initBackPressed()
        initEditText()
    }

    private fun initState() = with(binding) {
        state = LoadingStateDelegate(recyclerView, circularProgressIndicator).apply {
            showLoading()
        }
    }

    private fun initBtns() = with(binding) {
        icHelp.onTap {
            sendEmail(
                subject = "dymka повідомити про проблему",
                text = "Урок #${lessonId}\n\n"
            )
        }
        btnNext.onTap {
            disableButton()
            viewModel.skipText()
        }
        ratingBar.onTap {
            showBottomSheetDialog(
                StarsFactory(
                    viewModel.starsStatus.value?.toInt() ?: 0,
                    3,
                    positiveButtonCallback = {},
                    negativeButtonCallback = {
                        if (!viewModel.isSub) {
                            showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(this@LessonActivity, ShopSource.STARS) })
                        }
                    },
                ).createDialog()
            )
        }
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }
    }

    private fun initEditText() = with(binding.tilDescription) {
        setEndIconOnClickListener { sendText() }
        editText!!.setOnEditorActionListener { _, _, _ -> sendText() }
        editText!!.doAfterTextChanged {
            endIconDrawable = if (editText!!.text.isBlank()) null
            else drawable(commonDrawable.ic_round_send_24)
        }
    }

    private fun sendText(): Boolean {
        val text = binding.etName.text.toString()
        // The text stays in the field until the cat has finished its message
        if (viewModel.isTyping) return true
        viewModel.checkAnswer(text)
        clearEditText()
        return text.isNotBlank()
    }

    private fun initAdapter(photo: String) {
        adapter = ChatAdapter(
            photo,
            object : ChatAdapter.OnChatClickListener {
                override fun onTextClick(text: String) {
                    showSmsDialog(text)
                }

                override fun onMistakeClick(text: String) {
                    viewModel.checkAnswer(text)
                }

                override fun onTestClick(test: ChatModel.Test.TestModel) {
                    viewModel.checkAnswer(test)
                }

                override fun onChipsClick(chips: List<String>): Boolean = viewModel.checkAnswer(chips)

                override fun onHintClick() {
                    Analytics.logEvent(Analytics.Event.LESSON_HINT_CLICK)
                    openHelp(viewModel.hintAccess, ShopSource.HINT, FreeHelpFactory.Companion::createHint, ::showHint)
                }

                override fun onSolutionClick() {
                    Analytics.logEvent(Analytics.Event.LESSON_SOLUTION_CLICK)
                    openHelp(
                        viewModel.solutionAccess, ShopSource.SOLUTION,
                        FreeHelpFactory.Companion::createSolution, viewModel::showSolution
                    )
                }

                override fun onRestartClick() {
                    clearEditText()
                    // In a new list the messages rise into their places again
                    initAdapterAndRecycler(photo)
                    viewModel.restart()
                }

                override fun onGetCatHelpClick(text: String) {
                    Analytics.logEvent(Analytics.Event.BOT_OPEN_FROM_LESSON)
                    botNavigation.navigate(this@LessonActivity, BotNavigation.Params(text, isLesson = true))
                }
            }
        )
    }

    private fun initRecycler() = with(binding) {
        recyclerView.apply {
            layoutManager = ChatLayoutManager(this@LessonActivity)
            adapter = this@LessonActivity.adapter
        }
    }

    private fun showSmsDialog(text: String) {
        showBottomSheetDialog(
            MessageActionFactory(
                listOf(
                    ListDialog.Item("\uD83D\uDCE3 Поділитися") {
                        shareMessageNavigation.navigate(this, ShareMessageNavigation.Params(text))
                    },
                    ListDialog.Item("\uD83D\uDCDD В конспект") {
                        viewModel.addNote(text) {
                            if (it) {
                                Analytics.logEvent(Analytics.Event.NOTES_ADD)
                                showBottomSheetDialog(NoteAddFactory().createDialog())
                            } else {
                                Analytics.logEvent(Analytics.Event.NOTES_LIMIT)
                                showBottomSheetDialog(
                                    NoteLimitFactory(
                                        onConfirm = {},
                                        onDismiss = {
                                            showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(this@LessonActivity, ShopSource.NOTES) })
                                        }
                                    ).createDialog()
                                )
                            }
                        }

                    },
                    ListDialog.Item("✏️ Скопіювати") {
                        copy(text.parseAsHtml().toString())
                    },
                    ListDialog.Item("\uD83D\uDC08 Підтримка") {
                        sendEmail(
                            subject = "dymka повідомити про проблему",
                            text = "Урок #${lessonId}\n\n«${text.parseAsHtml()}»"
                        )
                    },
                )
            ).createDialog()
        )
    }

    private fun initAdapterAndRecycler(photo: String) {
        initAdapter(photo)
        initRecycler()
    }

    override fun initObs() = with(viewModel) {
        getUser()
        userStatus.observeResource(this@LessonActivity, onError = { showErrorAndFinish(it, ::getUser) }) {
            initAdapterAndRecycler(it.image)
            chatStatus.value?.let(::updateChat)
            getLesson(lessonId)
        }
        lessonStatus.observeResource(
            this@LessonActivity,
            onError = { showErrorAndFinish(it) { getLesson(lessonId) } }
        ) { getContent(it.content) }
        contentStatus.observeResource(
            this@LessonActivity,
            onLoading = {
                disableButton()
                state?.showLoading()
            },
            onError = { showErrorAndFinish(it) { getLesson(lessonId) } }
        ) {
            state?.showContent()
        }
        chatStatus.observe(this@LessonActivity) { list ->
            updateChat(list)
        }

        endEvent.observe(this@LessonActivity) {
            if (it) endLesson()
        }

        successEvent.observe(this@LessonActivity) {
            if (it) {
                binding.root.resultFeedback(isCorrect = true)
                adapter?.disableActiveLastElement()
            }
        }

        solutionEvent.observe(this@LessonActivity) {
            if (it) {
                clearEditText()
                adapter?.disableActiveLastElement()
            }
        }

        errorEvent.observe(this@LessonActivity) {
            if (it) binding.root.resultFeedback(isCorrect = false)
        }

        starsStatus.observe(this@LessonActivity) {
            binding.ratingBar.stars = it.toInt()
        }

        actionStatus.observe(this@LessonActivity) { result ->
            binding.btnNext.text = result
        }

        progressStatus.observe(this@LessonActivity) { result ->
            binding.progressBar.setProgressCompat(result, true)
        }
    }

    private fun updateChat(chat: List<ChatModel>) {
        val adapter = adapter ?: return
        val element = chat.lastOrNull() ?: return
        // The lesson goes on after a break, or the screen was recreated
        val isRestored = adapter.itemCount == 0 && chat.size > 1
        if (isRestored) restoreKeyBoardAndBtn(chat)
        adapter.submitList(chat) {
            if (element !is ChatModel.Typing) playSound(commonRaw.sound_message)
            updateKeyBoardAndBtnVisibility(element)
            if (isRestored) binding.recyclerView.scrollToPosition(chat.lastIndex) else scroll(chat.lastIndex)
        }
        speakNewMessages(chat)
    }

    // The last message may be an answer or typing,
    // they leave the button and the text field as the task before them has set
    private fun restoreKeyBoardAndBtn(chat: List<ChatModel>) {
        chat.lastOrNull { it !is ChatModel.Answer && it !is ChatModel.TextFromUser && it !is ChatModel.Typing }
            ?.let(::updateKeyBoardAndBtnVisibility)
    }

    private fun speakNewMessages(chat: List<ChatModel>) {
        val messages = chat.filter { it !is ChatModel.Typing }
        // The chat is already long when the screen was recreated
        val newMessages = if (spokenCount == 0) messages.takeLast(1) else messages.drop(spokenCount)
        spokenCount = messages.size
        speak(
            newMessages.filter { it !is ChatModel.TextFromUser }.joinToString(". ") {
                if (it is ChatModel.Image) "Зображення" else it.text.parseAsHtml().withSpokenStress()
            }
        )
    }

    private fun clearEditText() = with(binding.tilDescription) {
        editText?.setText("")
    }

    private fun updateKeyBoardAndBtnVisibility(element: ChatModel) {
        when (element) {
            is ChatModel.TranslateText -> {
                showKeyBoard()
                disableButton()
            }

            is ChatModel.Text, is ChatModel.Image -> {
                showButton()
                enableButton()
            }

            is ChatModel.Chips -> {
                showButton()
                disableButton()
            }

            is ChatModel.Mistake -> {
                showButton()
                disableButton()
            }

            is ChatModel.Test -> {
                showButton()
                disableButton()
            }

            is ChatModel.Typing -> disableButton()
            is ChatModel.Answer, is ChatModel.Resume -> {}
            is ChatModel.TextFromUser -> {}
        }
    }

    private fun showKeyBoard() = with(binding) {
        btnNext.isGone = true
        tilDescription.isGone = false
        etName.requestFocus()
        showKeyboard(etName)
    }

    private fun showButton() = with(binding) {
        btnNext.isGone = false
        tilDescription.isGone = true
        root.requestFocus()
        hideKeyboard(binding.root)
    }

    private fun openHelp(
        access: HelpAccess,
        source: ShopSource,
        createWarning: (onConfirm: () -> Unit) -> FreeHelpFactory,
        onOpen: () -> Unit,
    ) = when (access) {
        HelpAccess.OPEN -> onOpen()
        HelpAccess.ONLY_FREE -> showBottomSheetDialog(createWarning(onOpen).createDialog())
        HelpAccess.CLOSED -> showSubPrompt(source)
    }

    private fun showHint() {
        val hint = viewModel.takeHint() ?: return
        binding.createHintBar(hint).apply {
            anchorView = if (binding.btnNext.isGone) binding.tilDescription else binding.btnNext
        }.show()
    }

    private fun showSubPrompt(source: ShopSource) {
        showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(this, source) })
    }

    private fun enableButton() = with(binding) {
        btnNext.isEnabled = true
    }

    private fun disableButton() = with(binding) {
        btnNext.isEnabled = false
    }

    private fun endLesson() {
        setResult(
            RESULT_OK,
            Intent().apply {
                putExtra(LessonNavigation.KEY_LESSON_RESULT, lessonId)
                putExtra(LessonNavigation.KEY_STARS_RESULT, viewModel.starsStatus.value ?: 0f)
                putExtra(LessonNavigation.KEY_REVIEW_RESULT, viewModel.getReview())
            }
        )
        finish()
    }

    private fun scroll(position: Int) {
        binding.recyclerView.smoothScrollToPosition(position)
    }

    private fun initBackPressed() {
        onBackPressedDispatcher.addCallback(this) {
            // Without the messages there is nothing to lose
            if (viewModel.isLoaded) showExitAlert() else finish()
        }
    }

    private fun showExitAlert() {
        val tasksLeft = viewModel.tasksLeft
        showAlert(
            title = if (tasksLeft > 0) "Залишилось ${tasksLeft.formatTasks()}" else "Вийти з уроку?",
            message = "${if (tasksLeft > 0) "Це" else "До кінця"} близько ${formatMinutes(viewModel.minutesLeft)}. " +
                "Якщо вийдеш, місце в уроці збережеться \uD83D\uDE3A",
            positiveButton = "Продовжити",
            positiveAction = {},
            negativeButton = "Вийти",
            negativeAction = {
                Analytics.logEvent(
                    Analytics.Event.END_LESSON_UNFINISHED,
                    bundle = Bundle().apply {
                        putString("lesson_id", lessonId)
                        putInt("errors", viewModel.errorCount)
                    }
                )
                finish()
            },
        )
    }

    // After «близько» the number changes its form
    private fun formatMinutes(minutes: Int): String = when {
        minutes == 1 -> "хвилини"
        minutes == 2 -> "двох хвилин"
        minutes == 3 -> "трьох хвилин"
        minutes == 4 -> "чотирьох хвилин"
        minutes == 5 -> "п’яти хвилин"
        minutes % 10 == 1 && minutes % 100 != 11 -> "$minutes хвилини"
        else -> "$minutes хвилин"
    }

    override fun clear() {
        adapter = null
        state = null
    }
}
