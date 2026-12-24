package com.ribsky.lessons.ui

import android.app.Activity.RESULT_OK
import android.graphics.Color
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.color.MaterialColors
import com.google.android.material.transition.MaterialContainerTransform
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.ui.recycler.limitContentWidth
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.dialogs.base.ButtonConfig
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory.Companion.showConnectionError
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.offerReminders
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.stars.StarsFactory
import com.ribsky.dialogs.factory.streak.StreakPassedFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.dialogs.factory.success.LessonSummarySheet
import com.ribsky.dialogs.factory.success.ReviewAction
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.offline.OfflineTopic
import com.ribsky.lessons.adapter.lessons.header.LessonsHeaderAdapter
import com.ribsky.lessons.adapter.lessons.item.LessonsAdapter
import com.ribsky.lessons.adapter.notes.NotesAdapter
import com.ribsky.lessons.adapter.offline.OfflineTopicAdapter
import com.ribsky.lessons.adapter.stars.StarAdapter
import com.ribsky.lessons.databinding.FragmentLessonsBinding
import com.ribsky.lessons.dialogs.free.FreeLessonSheet
import com.ribsky.lessons.dialogs.info.LessonInfoDialog
import com.ribsky.lessons.model.LessonResult
import com.ribsky.lessons.model.StarModel
import com.ribsky.lessons.ui.sheets.createSheetsAdapter
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.LessonNavigation
import com.ribsky.navigation.features.LessonsNavigation
import com.ribsky.navigation.features.NotesNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.navigation.features.createPayWallCallback
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class LessonsFragment :
    BaseFragment<LessonsViewModel, FragmentLessonsBinding>(
        FragmentLessonsBinding::inflate
    ) {
    override val viewModel: LessonsViewModel by viewModel()

    private val shopNavigation: ShopNavigation by inject()
    private val lessonNavigation: LessonNavigation by inject()
    private val lessonsNavigation: LessonsNavigation by inject()
    private val betaNavigation: BetaNavigation by inject()
    private val payWallNavigation: PayWallNavigation by inject()
    private val topDialogsNavigation: TopDialogsNavigation by inject()
    private val shareStreakNavigation: ShareStreakNavigation by inject()
    private val notesNavigation: NotesNavigation by inject()
    private val botNavigation: BotNavigation by inject()

    private var adapter: ConcatAdapter? = null
    private var adapterHeader: LessonsHeaderAdapter? = null
    private var adapterStar: StarAdapter? = null
    private var adapterNotes: NotesAdapter? = null
    private var adapterOffline: OfflineTopicAdapter? = null
    private var adapterItem: LessonsAdapter? = null

    // A finished lesson changes the cards in place
    private val isLoaded get() = (adapterItem?.itemCount ?: 0) > 0

    private val paragraphId by lazy { requireArguments().getString(LessonsNavigation.KEY_ID)!! }
    private val internetManager: InternetManager by inject()

    private val lessonListener =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                val id = it.data?.getStringExtra(LessonNavigation.KEY_LESSON_RESULT)!!
                val stars = it.data?.getFloatExtra(LessonNavigation.KEY_STARS_RESULT, 0f)!!
                val review = IntentCompat.getParcelableExtra(
                    it.data!!,
                    LessonNavigation.KEY_REVIEW_RESULT,
                    BotNavigation.Review::class.java
                )
                val isStreakPassed = !viewModel.isTodayStreak
                if (isStreakPassed) viewModel.updateTodayStreak()
                viewModel.updateLesson(paragraphId, id, stars) { result ->
                    if (isStreakPassed) Analytics.logEvent(Analytics.Event.STREAK_DONE)
                    showSummary(result, review)
                }
            }
        }

    // The next lesson or the review opens at the very end, after the offers
    private fun showSummary(result: LessonResult, review: BotNavigation.Review?) {
        var next: () -> Unit = {}
        val rows = LessonSummaryRows(result)
        showBottomSheetDialog(LessonSummarySheet(LessonSummarySheet.Config(
            stars = result.stars,
            newStars = result.newStars,
            rows = listOfNotNull(
                rows.createStars { showDetails { processStarClick(result.topicStars) } },
                rows.createStreak(viewModel.currentStreak) { showDetails(::showStreak) },
                rows.createTop { showDetails { showTop(result) } }
            ),
            nextLesson = result.nextLesson?.let {
                ButtonConfig(
                    text = "Наступний урок: ${it.lesson.name}",
                    callback = { next = { openNextLesson(it.lesson) } }
                )
            },
            review = review?.let { ReviewAction(it.mistakes.size, it.count) { next = { openReview(it) } } },
            onDismiss = { showOffer { next() } }
        )))
    }

    private fun showDetails(show: () -> Unit) {
        Analytics.logEvent(Analytics.Event.LESSON_SUMMARY_DETAILS)
        show()
    }

    private fun showStreak() =
        showBottomSheetDialog(StreakPassedFactory.createDetails(viewModel.currentStreak, ::openStreak))

    private fun showTop(result: LessonResult) {
        val isUp = result.overtaken.isNotEmpty()
        topDialogsNavigation.show(
            childFragmentManager,
            if (isUp) TopDialogsNavigation.Status.UP else TopDialogsNavigation.Status.MORE,
            TopDialogsNavigation.Type.STARS,
            if (isUp) result.overtaken else result.ahead
        )
    }

    // One offer at a time. Both have their own limits, so most lessons end without any
    private fun showOffer(onFinish: () -> Unit) {
        // The sheet also closes when the screen itself is closed
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        showPayWall(onLater = onFinish) { offerReminders(viewModel::takeReminderOffer) { onFinish() } }
    }

    private fun openReview(review: BotNavigation.Review) {
        if (!isAdded) return
        Analytics.logEvent(Analytics.Event.BOT_OPEN_FROM_LESSON_END)
        botNavigation.navigate(requireContext(), BotNavigation.Params(review = review))
    }

    private fun openNextLesson(lesson: BaseLessonModel) {
        if (!isAdded) return
        Analytics.logEvent(Analytics.Event.NEXT_LESSON_FROM_LESSON)
        if (lesson.paragraphId == paragraphId) {
            processLessonClick(lesson)
        } else {
            // This screen is closed for the next one, so it moves forward too
            returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
            lessonsNavigation.navigate(
                findNavController(),
                LessonsNavigation.Params(lesson.paragraphId, lesson.id)
            )
        }
    }

    private fun openStreak() = shareStreakNavigation.navigate(
        requireContext(),
        ShareStreakNavigation.Params(
            count = viewModel.currentStreak,
            isDone = viewModel.isTodayStreak
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
        enterTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        returnTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
        // Used instead of the two above when the screen was opened from the card of a topic
        sharedElementEnterTransition = MaterialContainerTransform().apply {
            drawingViewId = id
            duration = 350
            scrimColor = Color.TRANSPARENT
            setAllContainerColors(
                MaterialColors.getColor(requireContext(), android.R.attr.colorBackground, Color.WHITE)
            )
        }
    }

    override fun initView() {
        binding.root.transitionName = LessonsNavigation.TRANSITION_NAME
        initAdapter()
        initRecycler()
    }

    private fun initAdapter() {
        adapterHeader = LessonsHeaderAdapter {
            findNavController().navigateUp()
        }
        adapterItem = LessonsAdapter { model ->
            processLessonClick(model)
        }
        adapterNotes = NotesAdapter {
            notesNavigation.navigate(
                requireActivity(),
                NotesNavigation.Params(paragraphId)
            )
        }
        adapterStar = StarAdapter {
            processStarClick(it)
        }
        adapterOffline = OfflineTopicAdapter(::processOfflineClick)
        adapter = ConcatAdapter(adapterHeader, adapterStar, adapterNotes, adapterOffline, adapterItem)
    }

    private fun processStarClick(star: StarModel) {
        showBottomSheetDialog(StarsFactory(star.stars, star.allStars, negativeButtonCallback = {
            if (!viewModel.isSub) {
                showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(requireActivity(), ShopSource.STARS) })
            }
        }
        ).createDialog())
    }

    private fun initRecycler() = with(binding.recyclerView) {
        layoutManager = LinearLayoutManager(activity)
        limitContentWidth()
        // Above the notes: their row ends with the title of the lessons
        this@LessonsFragment.adapter?.addAdapter(2, createSheetsAdapter(paragraphId))
        adapter = this@LessonsFragment.adapter
    }

    override fun initObs() = with(viewModel) {
        viewModel.getLessons(paragraphId)
        lessonsStatus.observeResource(
            viewLifecycleOwner,
            onLoading = ::loadContent,
            onError = { showErrorAndGoBack(it) { getLessons(paragraphId) } }
        ) { data ->
            adapterItem?.submitList(data)
            adapterNotes?.submitList(listOf(Unit))
            updateStarView(data)
            openPickedLesson(data)
        }
        // The lessons have already shown the placeholder
        paragraphStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndGoBack(it) { getLessons(paragraphId) } }) {
            adapterHeader?.submitList(listOf(it)) {
                // The list is compared in the background, the screen may be closed by then
                if (view != null) showContent()
            }
        }
        observeOfflineTopic()
    }

    private fun observeOfflineTopic() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.getOfflineTopic(paragraphId).collect(::showOfflineTopic)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The internet or the subscription may be back
        if (internetManager.isOnline()) viewModel.updateOfflineTopic(paragraphId)
    }

    // Set by the card on the main screen. It opens once, not every time the list is updated
    private fun openPickedLesson(lessons: List<BaseLessonModel>) {
        val id = requireArguments().getString(LessonsNavigation.KEY_LESSON_ID) ?: return
        requireArguments().remove(LessonsNavigation.KEY_LESSON_ID)
        lessons.firstOrNull { it.id == id }?.let(::processLessonClick)
    }

    private fun updateStarView(data: List<BaseLessonModel>) {
        adapterStar?.submitList(
            listOf(
                StarModel(
                    stars = data.sumOf { it.stars },
                    allStars = data.size * 3
                )
            )
        )
    }

    private fun processLessonClick(model: BaseLessonModel) {
        if (internetManager.isOnline() || viewModel.isFileExists(model.content)) {
            val dialog = if (model.isInProgress()) {
                ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog()
            } else if (!model.isOpenFor(viewModel.isSub)) {
                createClosedLessonDialog(model)
            } else {
                LessonInfoDialog.newInstance(model.id, ::openLesson)
            }
            showBottomSheetDialog(dialog)
        } else {
            showConnectionError { processLessonClick(model) }
        }
    }

    // One lesson with Преміум is free for everybody, the next one needs the subscription
    private fun createClosedLessonDialog(model: BaseLessonModel) = if (viewModel.isFreeLessonAvailable) {
        FreeLessonSheet(model) {
            viewModel.openFreeLesson(model)
            openLesson(model.id)
        }
    } else {
        navigateSub(viewModel.discount) { shopNavigation.open(requireContext(), ShopSource.LESSON) }
    }

    private fun openLesson(id: String) {
        viewModel.saveLastLesson(id)
        lessonNavigation.navigate(requireContext(), LessonNavigation.Params(id), lessonListener)
    }

    private fun processOfflineClick(topic: OfflineTopic) {
        if (topic.isClosed) {
            showBottomSheetDialog(navigateSub(viewModel.discount) { shopNavigation.open(requireContext(), ShopSource.DOWNLOAD) })
            return
        }
        if (!topic.isOn && !internetManager.isOnline()) {
            showConnectionError { processOfflineClick(topic) }
            return
        }
        Analytics.logEvent(if (topic.isOn) Analytics.Event.TOPIC_DOWNLOAD_OFF else Analytics.Event.TOPIC_DOWNLOAD_ON)
        viewModel.setOffline(paragraphId, !topic.isOn)
    }

    private fun showOfflineTopic(topic: OfflineTopic) {
        // Nothing to download in a topic that has no lessons yet
        adapterOffline?.submitList(listOf(topic).filter { it.count > 0 })
        adapterItem?.downloaded = topic.lessons
    }

    private fun showPayWall(onLater: () -> Unit, onSkipped: () -> Unit) = viewModel.isNeedToShowPayWall {
        if (!isAdded) return@isNeedToShowPayWall
        val date = it.getOrNull() ?: return@isNeedToShowPayWall onSkipped()
        payWallNavigation.navigate(
            childFragmentManager,
            PayWallNavigation.Params(date, viewModel.discount is BillingState.WelcomeDiscount),
            shopNavigation.createPayWallCallback(requireContext(), onLater)
        )
    }

    private fun loadContent() {
        if (isLoaded) return
        binding.recyclerView.hide()
        binding.placeholder.root.startLoading()
    }

    private fun showContent() {
        binding.placeholder.root.stopLoading()
        binding.recyclerView.showInTurn()
    }

    override fun clear() {
        adapter = null
        adapterHeader = null
        adapterOffline = null
        adapterItem = null
    }
}
