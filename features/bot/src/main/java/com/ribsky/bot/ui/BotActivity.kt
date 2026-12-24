package com.ribsky.bot.ui

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.TransitionManager
import com.google.android.material.transition.MaterialSharedAxis
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.ribsky.analytics.Analytics
import com.ribsky.bot.adapter.chat.ChatAdapter
import com.ribsky.bot.adapter.chat.decoration.AvatarDecoration
import com.ribsky.bot.adapter.limit.LimitAdapter
import com.ribsky.bot.adapter.notice.NoticeAdapter
import com.ribsky.bot.adapter.reply.ReplyAdapter
import com.ribsky.bot.databinding.ActivityBotBinding
import com.ribsky.bot.model.ChatModel
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.ui.recycler.ChatLayoutManager
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.speak
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAnswerReportAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showReportResult
import com.ribsky.common.utils.ext.AnimExt.Companion.pulse
import com.ribsky.common.utils.ext.KeyboardExt.Companion.followKeyboard
import com.ribsky.common.utils.ext.ResourceExt.Companion.drawable
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.copy
import com.ribsky.common.utils.ext.ViewExt.Companion.hideKeyboard
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.ViewExt.Companion.showKeyboard
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.theme.ChatTextSize.applyTextSize
import com.ribsky.core.Resource
import com.ribsky.dialogs.base.ListDialog
import com.ribsky.dialogs.factory.bot.BotInfoSheet
import com.ribsky.dialogs.factory.bot.BotLimitFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.dialogs.factory.message.MessageActionFactory
import com.ribsky.dialogs.factory.notes.NoteAddFactory
import com.ribsky.dialogs.factory.notes.NoteLimitFactory
import com.ribsky.domain.repository.TextSizeRepository
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.MainNavigation
import com.ribsky.navigation.features.ShareMessageNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.offer
import com.ribsky.navigation.features.open
import java.util.*
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

@SuppressLint("ClickableViewAccessibility")
class BotActivity : BaseActivity<BotViewModel, ActivityBotBinding>(ActivityBotBinding::inflate) {

    override val viewModel: BotViewModel by viewModel()
    private val shopNavigation: ShopNavigation by inject()
    private val shareMessageNavigation: ShareMessageNavigation by inject()
    private val textSizeRepository: TextSizeRepository by inject()
    private val mainNavigation: MainNavigation by inject()

    private var adapter: ChatAdapter? = null
    private var replyAdapter: ReplyAdapter? = null
    private val limitAdapter = LimitAdapter { showLimitDialog() }

    private var state: LoadingStateDelegate? = null

    private var messageQuestion: BotNavigation.Params? = null
    private var spokenId: Int? = null

    // The chat goes on from an explanation under a test
    private var isTalk = false

    private val activityResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data: Intent? = result.data
        val results: ArrayList<String> =
            data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) ?: arrayListOf()
        val command = results.getOrNull(0)
        command?.let {
            binding.etName.setText(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyTextSize(textSizeRepository.textSize)
        super.onCreate(savedInstanceState)
    }

    override fun initView(): Unit = with(binding) {
        followKeyboard(root)
        if (!viewModel.isFirstQuestionTaken) {
            messageQuestion =
                intent?.let {
                    IntentCompat.getParcelableExtra(
                        it,
                        BotNavigation.PARAM,
                        BotNavigation.Params::class.java
                    )
                }
        }
        Analytics.logEvent(Analytics.Event.BOT_OPEN)
        state = LoadingStateDelegate(btnMain, btnMainLoading)
        initEditText()
        btnPremium.apply {
            onTap { shopNavigation.open(this@BotActivity, ShopSource.MENU) }
            setPremium(viewModel.isSub)
        }
        ivBack.onTap { onBackPressedDispatcher.onBackPressed() }
        ivInfo.onTap { showBottomSheetDialog(BotInfoSheet()) }
    }

    private val isAudio get() = binding.etName.text.isNullOrBlank()

    private fun initEditText() = with(binding) {
        etName.doAfterTextChanged {
            // The suggestions leave the place to the question
            if (recyclerViewReplies.isVisible == isAudio) return@doAfterTextChanged
            updateField()
            // Smaller, not bigger: the field cuts everything outside of the button
            btnMain.pulse(0.85f)
        }

        binding.btnMain.onTap {
            if (isAudio) {
                startAudio()
            } else {
                tryToSendQuestion()
            }
        }
    }

    private fun updateField() = with(binding) {
        recyclerViewReplies.isVisible = isAudio
        btnMain.setImageDrawable(
            if (isAudio) drawable(com.ribsky.bot.R.drawable.ic_round_mic_none_24)
            else drawable(commonDrawable.ic_round_send_24)
        )
        btnMain.contentDescription = if (isAudio) "Голосове введення" else "Надіслати"
    }

    private fun tryToSendQuestion() {
        if (viewModel.isBotCanReply) {
            val text = binding.etName.text.toString()
            viewModel.sendQuestion(text)
            clearEditText()
        } else {
            showLimit()
        }
    }

    private fun tryToSendQuestionEarly() {
        val question = messageQuestion ?: return
        messageQuestion = null
        // The review was going on when the screen was recreated
        if (viewModel.isFirstQuestionTaken) return
        val review = question.review
        val text = question.text
        val task = question.task
        if (review != null && viewModel.isBotCanReply) {
            viewModel.explainMistakes(review)
            return
        }
        viewModel.isFirstQuestionTaken = true
        when {
            question.talk != null -> {
                isTalk = true
                viewModel.continueTalk(question.talk!!)
            }
            review == null && text == null -> return
            !viewModel.isBotCanReply -> showLimit()
            task != null -> viewModel.explainTask(task, text.orEmpty())
            else -> viewModel.sendQuestion(text.orEmpty(), question.isLesson)
        }
    }

    private fun showReviewError(error: String) = showAlert(
        title = "Не вдалося розібрати помилки",
        message = "Перевір підключення до інтернету та спробуй ще раз.\n\nПомилка: $error",
        positiveButton = "Спробувати ще раз",
        positiveAction = viewModel::retryReview,
        negativeButton = "Закрити",
        negativeAction = { finish() },
        cancelable = false,
    )

    private fun showLimit() {
        if (viewModel.isSub) {
            Analytics.logEvent(Analytics.Event.BOT_LIMIT_PREM)
        } else {
            Analytics.logEvent(Analytics.Event.BOT_LIMIT_DEFAULT)
        }
        showLimitDialog()
    }

    private fun startAudio() {
        val speechRecognizerIntent =
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Можна говорити")
            }
        try {
            activityResult.launch(speechRecognizerIntent)
        } catch (e: ActivityNotFoundException) {
            showErrorDialog("На цьому пристрої немає розпізнавання мовлення. Увімкни голосове введення в налаштуваннях пристрою чи напиши запитання")
        }
    }

    private fun showLimitDialog() {
        val limit = viewModel.limit
        showBottomSheetDialog(
            BotLimitFactory(
                daily = limit.daily,
                left = limit.left,
                isPremium = viewModel.isSub,
                onLesson = {
                    Analytics.logEvent(Analytics.Event.BOT_LIMIT_LESSON)
                    mainNavigation.navigate(this)
                },
                onPremium = { openShop(ShopSource.BOT) }
            ).createDialog()
        )
    }

    private fun openShop(source: ShopSource) =
        shopNavigation.offer(this, viewModel, source)

    private fun clearEditText() {
        binding.etName.setText("")
        hideKeyboard(binding.root)
    }

    override fun initObs() = with(viewModel) {
        getUser()
        userStatus.observeResource(this@BotActivity, onError = { showErrorAndFinish(it, ::getUser) }) {
            initAdapterAndRecycler(it.image)
            loadChat(hasQuestion = messageQuestion != null)
            getScore()
            binding.emptyView.isGone = true
        }
        chatStatus.observe(this@BotActivity) {
            when (it.status) {
                Resource.Status.LOADING -> {
                    animateChanges(MaterialSharedAxis.Y, false)
                    state?.showLoading()
                    showTyping(it.data.orEmpty())
                }

                Resource.Status.SUCCESS -> {
                    animateChanges(MaterialSharedAxis.Y, true)
                    state?.showContent()
                    updateChat(it.data!!)
                    tryToSendQuestionEarly()
                }

                Resource.Status.ERROR -> showErrorAndFinish(it.exception)
            }
        }
        repliesStatus.observeResource(this@BotActivity, onError = { updateReplies(listOf()) }) { updateReplies(it) }
        scoreStatus.observe(this@BotActivity) {
            limitAdapter.answersLeft = it.coerceAtLeast(0)
        }
        reportStatus.observe(this@BotActivity) { report ->
            showReportResult(
                isSent = report.isSent,
                emailSubject = "dymka повідомити про проблему",
                emailText = "«${report.text}»",
                retry = { viewModel.reportAnswer(report.text) }
            )
        }
        reviewErrorEvent.observe(this@BotActivity) { showReviewError(it) }
    }

    // The messages have their own movement
    private fun animateChanges(axis: Int, isForward: Boolean) = TransitionManager.beginDelayedTransition(
        binding.root,
        MaterialSharedAxis(axis, isForward).apply {
            excludeChildren(RecyclerView::class.java, true)
            // A half hidden row of suggestions would hold its place under the keyboard animation
            excludeTarget(RecyclerView::class.java, true)
        }
    )

    private fun updateReplies(list: List<String>) {
        animateChanges(MaterialSharedAxis.X, false)
        replyAdapter?.submitList(
            list.ifEmpty {
                listOf("Як у тебе справи?", "Що таке …", "Знайди помилку в …", "Правила …")
            }
        )
    }

    private fun showTyping(chat: List<ChatModel>) {
        adapter?.submitList(chat + ChatModel.Loading) {
            // The notice is above the messages
            binding.recyclerView.smoothScrollToPosition(chat.size + 1)
        }
    }

    private fun updateChat(item: List<ChatModel>) {
        val shownCount = adapter?.currentList.orEmpty().count { it !is ChatModel.Loading }
        val newCount = item.size - shownCount
        adapter?.submitList(item) {
            // A message has been deleted, the one before it is not new
            if (newCount < 0) {
                spokenId = item.lastOrNull()?.id
                return@submitList
            }
            playSound(commonRaw.sound_message)
            // The notice is above the messages
            if (shownCount > 0 && newCount > 1 && !isTalk) {
                // A review of mistakes is read from its beginning, an explanation has been read already
                binding.recyclerView.smoothScrollToTopOf(shownCount + 1)
                spokenId = item.last().id
                speak("Готово, нових повідомлень: $newCount")
            } else {
                binding.recyclerView.smoothScrollToPosition(item.size)
                speakNewMessage(item.lastOrNull())
            }
        }
    }

    private fun RecyclerView.smoothScrollToTopOf(position: Int) {
        val scroller = object : LinearSmoothScroller(context) {
            override fun getVerticalSnapPreference() = SNAP_TO_START
        }
        scroller.targetPosition = position
        layoutManager?.startSmoothScroll(scroller)
    }

    private fun speakNewMessage(message: ChatModel?) {
        if (message == null || message.id == spokenId) return
        val text = when (message) {
            is ChatModel.Bot -> message.message.parseAsHtml().withSpokenStress()
            is ChatModel.Offer -> message.message
            else -> return
        }
        spokenId = message.id
        speak(text)
    }

    private fun initAdapterAndRecycler(photo: String) {
        initAdapter(photo)
        initRecycler()
    }

    private fun initAdapter(photo: String) {
        adapter = ChatAdapter(
            photo,
            onQuestionClick = {
                if (viewModel.isBotCanReply) viewModel.sendQuestion(it) else showLimit()
            }
        ) { text, id ->
            showSmsDialog(text, id)
        }
        replyAdapter = ReplyAdapter { text ->
            Analytics.logEvent(Analytics.Event.BOT_HINT_CLICK)
            fillField(text)
        }
    }

    // The dots are selected, so the user types the rest of the question instead of them
    private fun fillField(text: String) = with(binding.etName) {
        setText(text)
        requestFocus()
        val dots = text.indexOf('…')
        if (dots == -1) {
            setSelection(length())
        } else {
            setSelection(dots, dots + 1)
            showKeyboard(this)
        }
    }

    private fun showSmsDialog(html: String, id: Int) {
        val text = html.parseAsHtml().toString()
        val actions = listOfNotNull(
            ListDialog.Item("\uD83D\uDCE3 Поділитися") {
                shareMessageNavigation.navigate(this, ShareMessageNavigation.Params(text))
            },
            ListDialog.Item("\uD83D\uDCDD В конспект") { addNote(html) }.takeIf { viewModel.isAnswer(id) },
            ListDialog.Item("✏️ Скопіювати") {
                copy(text)
            },
            ListDialog.Item("\uD83D\uDC08 Поскаржитись") {
                showAnswerReportAlert {
                    Analytics.logEvent(Analytics.Event.BOT_REPORT)
                    viewModel.reportAnswer(text, id)
                }
            }.takeIf { viewModel.isAnswer(id) }
        )
        showBottomSheetDialog(MessageActionFactory(actions).createDialog())
    }

    private fun addNote(note: String) = viewModel.addNote(note) { isAdded ->
        Analytics.logEvent(if (isAdded) Analytics.Event.NOTES_ADD else Analytics.Event.NOTES_LIMIT)
        showBottomSheetDialog(
            if (isAdded) {
                NoteAddFactory().createDialog()
            } else {
                NoteLimitFactory(onConfirm = {}, onDismiss = { openShop(ShopSource.NOTES) }).createDialog()
            }
        )
    }

    private fun initRecycler() = with(binding) {
        recyclerView.apply {
            layoutManager = ChatLayoutManager(this@BotActivity)
            adapter = ConcatAdapter(NoticeAdapter(), this@BotActivity.adapter)
            addItemDecoration(AvatarDecoration(context))
        }
        recyclerViewReplies.apply {
            layoutManager =
                LinearLayoutManager(this@BotActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = ConcatAdapter(limitAdapter, this@BotActivity.replyAdapter)
        }
        updateReplies(listOf())
    }

    override fun clear() {
        adapter = null
        replyAdapter = null
    }
}
