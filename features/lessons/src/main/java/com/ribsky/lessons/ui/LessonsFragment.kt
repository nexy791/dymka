package com.ribsky.lessons.ui

import android.app.Activity.RESULT_OK
import android.graphics.Color
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.color.MaterialColors
import com.google.android.material.transition.MaterialContainerTransform
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.ActionExt.Companion.openWifiSettings
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.show
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.internet.InternetManager
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.error.ConnectionErrorFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.offerReminders
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.dialogs.factory.stars.StarsFactory
import com.ribsky.dialogs.factory.stars.SuccessStarsFactory
import com.ribsky.dialogs.factory.streak.StreakPassedFactory
import com.ribsky.dialogs.factory.sub.SubPrompt.Companion.navigateSub
import com.ribsky.dialogs.factory.success.ReviewAction
import com.ribsky.dialogs.factory.success.SuccessFactory
import com.ribsky.domain.model.lesson.BaseLessonModel
import com.ribsky.domain.model.lesson.NextLesson
import com.ribsky.lessons.adapter.lessons.header.LessonsHeaderAdapter
import com.ribsky.lessons.adapter.lessons.item.LessonsAdapter
import com.ribsky.lessons.adapter.notes.NotesAdapter
import com.ribsky.lessons.adapter.stars.StarAdapter
import com.ribsky.lessons.databinding.FragmentLessonsBinding
import com.ribsky.lessons.dialogs.info.LessonInfoDialog
import com.ribsky.lessons.model.StarModel
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.BotNavigation
import com.ribsky.navigation.features.LessonNavigation
import com.ribsky.navigation.features.LessonsNavigation
import com.ribsky.navigation.features.NotesNavigation
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.TopDialogsNavigation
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
                val oldStars = viewModel.lessons?.firstOrNull { model -> model.id == id }?.stars ?: 0
                val isStreakPassed = !viewModel.isTodayStreak
                if (isStreakPassed) viewModel.updateTodayStreak()
                viewModel.updateLesson(paragraphId, id, stars) { nextLesson ->
                    showSuccess(stars, oldStars.toFloat(), isStreakPassed, nextLesson, review)
                }
            }
        }

    // The next lesson or the review opens at the very end, so the reward and the streak are never skipped
    private fun showSuccess(
        stars: Float,
        oldStars: Float,
        isStreakPassed: Boolean,
        nextLesson: NextLesson?,
        review: BotNavigation.Review?,
    ) {
        var next: () -> Unit = {}
        val onFinish = { next() }
        showBottomSheetDialog(SuccessFactory(
            onNextLesson = nextLesson?.let { { next = { openNextLesson(it.lesson) } } },
            review = review?.let { ReviewAction(it.mistakes.size, it.count) { next = { openReview(it) } } }
        ) {
            showStarsDialog(stars, oldStars) {
                if (isStreakPassed) {
                    showStreak(onFinish)
                } else {
                    showWillUp { showPayWall(onFinish) }
                }
            }
        }.createDialog())
    }

    private fun showStreak(onFinish: () -> Unit) = showBottomSheetDialog(
        StreakPassedFactory.create(viewModel.currentStreak, ::openStreak) {
            offerReminders(viewModel::takeReminderOffer) { isShown ->
                if (isShown) showPayWall(onFinish) else showWillUp { showPayWall(onFinish) }
            }
        }
    )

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
        adapter = ConcatAdapter(adapterHeader, adapterStar, adapterNotes, adapterItem)
    }

    private fun processStarClick(star: StarModel) {
        showBottomSheetDialog(StarsFactory(star.stars, star.allStars, negativeButtonCallback = {
            if (!viewModel.isSub) {
                showBottomSheetDialog(navigateSub(viewModel.discount) {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_STARS)
                    shopNavigation.navigate(
                        requireActivity(),
                        ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_STARS)
                    )
                })
            }
        }
        ).createDialog())
    }

    private fun initRecycler() = with(binding.recyclerView) {
        layoutManager = LinearLayoutManager(activity)
        adapter = this@LessonsFragment.adapter
    }

    override fun initObs() = with(viewModel) {
        viewModel.getLessons(paragraphId)
        lessonsStatus.observe(viewLifecycleOwner) { result ->
            when (result.status) {
                Resource.Status.LOADING -> loadContent()
                Resource.Status.SUCCESS -> {
                    adapterItem?.submitList(result.data)
                    adapterNotes?.submitList(listOf(Unit))
                    updateStarView(result.data!!)
                    openPickedLesson(result.data!!)
                }

                Resource.Status.ERROR -> showErrorDialog(result.exception?.localizedMessage) { findNavController().navigateUp() }
            }
        }
        paragraphStatus.observe(viewLifecycleOwner) { result ->
            when (result.status) {
                // The lessons have already shown the placeholder
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> {
                    adapterHeader?.submitList(listOf(result.data)) {
                        // The list is compared in the background, the screen may be closed by then
                        if (view != null) showContent()
                    }
                }

                Resource.Status.ERROR -> showErrorDialog(result.exception?.localizedMessage) { findNavController().navigateUp() }
            }
        }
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
            } else if (model.hasPrem && !viewModel.isSub) {
                navigateSub(viewModel.discount) {
                    Analytics.logEvent(Analytics.Event.PREMIUM_FROM_LESSON)
                    shopNavigation.navigate(
                        requireContext(),
                        ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_LESSON)
                    )
                }
            } else {
                LessonInfoDialog.newInstance(model.id) {
                    viewModel.saveLastLesson(it)
                    lessonNavigation.navigate(
                        requireContext(),
                        LessonNavigation.Params(it),
                        lessonListener
                    )
                }
            }
            showBottomSheetDialog(dialog)
        } else {
            showBottomSheetDialog(ConnectionErrorFactory({ openWifiSettings() }).createDialog())
        }
    }

    private fun showPayWall(onLater: () -> Unit) {
        viewModel.isNeedToShowPayWall {
            if (!isAdded) return@isNeedToShowPayWall
            if (it.isSuccess) {
                val param = PayWallNavigation.Params(
                    it.getOrNull()!!,
                    viewModel.discount is BillingState.WelcomeDiscount
                )
                payWallNavigation.navigate(
                    childFragmentManager,
                    param,
                    object : PayWallNavigation.Callback {
                        override fun onDiscount() {
                            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL)
                            shopNavigation.navigate(
                                requireContext(),
                                ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL)
                            )
                        }

                        override fun onWelcome() {
                            Analytics.logEvent(Analytics.Event.PREMIUM_FROM_PAYWALL_WELCOME)
                            shopNavigation.navigate(
                                requireContext(),
                                ShopNavigation.Params(Analytics.Event.PREMIUM_BUY_FROM_PAYWALL_WELCOME)
                            )
                        }

                        override fun onLater() = onLater()
                    })
            } else {
                onLater()
            }
        }
    }

    private fun showWillUp(callback: () -> Unit) {
        viewModel.isNeedToShowWillUp {
            // The screen was recreated while the dialog was open
            if (!isAdded) return@isNeedToShowWillUp
            if (it.isSuccess) {
                val users = it.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.starsCount,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }
                topDialogsNavigation.navigate(
                    childFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.UP,
                        TopDialogsNavigation.Type.STARS,
                        users,
                        callback
                    )
                )
            } else {
                showWillMore(callback)
            }
        }
    }

    private fun showWillMore(callback: () -> Unit) {
        viewModel.isNeedToShowMore {
            if (!isAdded) return@isNeedToShowMore
            if (it.isSuccess) {
                val users = it.getOrNull()!!.map {
                    TopDialogsNavigation.UserModel(
                        name = it.name,
                        score = it.starsCount,
                        avatar = it.image,
                        hasPrem = it.hasPrem
                    )
                }
                topDialogsNavigation.navigate(
                    childFragmentManager,
                    TopDialogsNavigation.Params(
                        TopDialogsNavigation.Status.MORE,
                        TopDialogsNavigation.Type.STARS,
                        users,
                        callback
                    )
                )
            } else {
                callback()
            }
        }
    }


    private fun showStarsDialog(stars: Float, starsLesson: Float, callback: () -> Unit) {
        if (starsLesson < stars) {
            showBottomSheetDialog(SuccessStarsFactory.create(stars) {
                callback()
            })
        } else {
            callback()
        }

    }

    private fun loadContent() {
        if (isLoaded) return
        binding.recyclerView.hide()
        binding.placeholder.root.apply {
            startShimmer()
            show()
        }
    }

    private fun showContent() {
        binding.placeholder.root.apply {
            stopShimmer()
            hide()
        }
        binding.recyclerView.showInTurn()
    }

    override fun clear() {
        adapter = null
        adapterHeader = null
        adapterItem = null
    }
}
