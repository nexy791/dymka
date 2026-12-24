package com.ribsky.feed.ui

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.doOnPreDraw
import androidx.core.view.isGone
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.transition.Hold
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.analytics.Analytics
import com.ribsky.auth.save.SaveProgressAdapter
import com.ribsky.auth.save.SaveProgressSheet
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.ui.recycler.limitContentWidth
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AnimExt.Companion.setTabMotion
import com.ribsky.common.utils.ext.AnimExt.Companion.showInTurn
import com.ribsky.common.utils.ext.ViewExt.Companion.hide
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.ext.startLoading
import com.ribsky.common.utils.ext.stopLoading
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndGoBack
import com.ribsky.dialogs.factory.progress.ProgressFactory
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.domain.model.paragraph.BaseParagraphModel
import com.ribsky.domain.model.promo.BasePromoModel
import com.ribsky.feed.R
import com.ribsky.feed.adapter.goal.StarGoalAdapter
import com.ribsky.feed.adapter.lm.FeedSpanSizeLookup
import com.ribsky.feed.adapter.next.NextLessonAdapter
import com.ribsky.feed.adapter.notes.MyNotesAdapter
import com.ribsky.feed.adapter.paragraph.ParagraphAdapter
import com.ribsky.feed.adapter.promo.PromoAdapter
import com.ribsky.feed.adapter.streak.StreakAdapter
import com.ribsky.feed.adapter.title.TasksTitleAdapter
import com.ribsky.feed.adapter.word.BestWordAdapter
import com.ribsky.feed.databinding.FragmentFeedBinding
import com.ribsky.feed.dialogs.limit.TopicLimitSheet
import com.ribsky.navigation.features.BetaNavigation
import com.ribsky.navigation.features.LessonsNavigation
import com.ribsky.navigation.features.MyNotesNavigation
import com.ribsky.navigation.features.ShareStreakNavigation
import com.ribsky.navigation.features.ShareWordNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.StreakCalendarNavigation
import com.ribsky.navigation.features.offer
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class FeedFragment :
    BaseFragment<FeedViewModel, FragmentFeedBinding>(FragmentFeedBinding::inflate) {
    override val viewModel: FeedViewModel by viewModel()

    private val shopNavigation: ShopNavigation by inject()
    private val lessonsNavigation: LessonsNavigation by inject()
    private val myNotesNavigation: MyNotesNavigation by inject()
    private val betaNavigation: BetaNavigation by inject()
    private val shareNavigation: ShareWordNavigation by inject()
    private val shareStreakNavigation: ShareStreakNavigation by inject()
    private val streakCalendarNavigation: StreakCalendarNavigation by inject()

    private var adapter: ConcatAdapter? = null
    private var adapterSaveProgress: SaveProgressAdapter? = null
    private var adapterNextLesson: NextLessonAdapter? = null
    private var adapterMyNotes: MyNotesAdapter? = null
    private var adapterBestWord: BestWordAdapter? = null
    private var adapterPromo: PromoAdapter? = null
    private var adapterTasksTitle: TasksTitleAdapter? = null
    private var adapterStarGoal: StarGoalAdapter? = null
    private var adapterParagraph: ParagraphAdapter? = null
    private var adapterStreak: StreakAdapter? = null

    private var limitJob: Job? = null

    // The adapters outlive the view, so the screen is full at once when the user comes back to it
    private val isLoaded get() = (adapterParagraph?.itemCount ?: 0) > 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTabMotion()
    }

    override fun initView() {
        if (adapter == null) initAdapter()
        initRecycler()
        if (isLoaded) {
            postponeEnterTransition(300, TimeUnit.MILLISECONDS)
            binding.placeholder.root.isGone = true
            binding.recyclerView.isGone = false
            binding.recyclerView.doOnPreDraw { startPostponedEnterTransition() }
        }
    }

    private fun initAdapter() {
        adapterSaveProgress = SaveProgressAdapter {
            Analytics.logEvent(Analytics.Event.GUEST_SAVE_CLICK)
            showBottomSheetDialog(SaveProgressSheet())
        }.apply { isShown = viewModel.isGuest }

        adapterNextLesson = NextLessonAdapter {
            Analytics.logEvent(Analytics.Event.NEXT_LESSON_FROM_FEED)
            openTopic(LessonsNavigation.Params(it.lesson.paragraphId, it.lesson.id))
        }

        adapterMyNotes = MyNotesAdapter { myNotesNavigation.navigate(requireContext()) }

        adapterBestWord = BestWordAdapter { id ->
            shareNavigation.navigate(requireContext(), ShareWordNavigation.Params(id))
        }

        adapterPromo = PromoAdapter {
            Analytics.logEvent(Analytics.Event.PROMO_CLICK)
            if (it.contains("https")) {
                requireActivity().showAlert(
                    title = "Оголошення",
                    message = "Відкрити сайт: $it?",
                    positiveButton = "Добре",
                    positiveAction = {
                        Analytics.logEvent(Analytics.Event.PROMO_OPEN)
                        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it))) }
                    },
                    negativeButton = "Закрити",
                    negativeAction = { }
                )
            } else if (it.isNotBlank()) {
                requireActivity().showAlert(
                    title = "Оголошення",
                    message = it,
                    positiveButton = "Добре",
                    positiveAction = {
                        Analytics.logEvent(Analytics.Event.PROMO_OPEN)
                    },
                    negativeButton = "Закрити",
                    negativeAction = { }
                )
            }
        }

        adapterParagraph = ParagraphAdapter { model, card ->
            processParagraphClick(model, card)
        }

        adapterStreak = StreakAdapter(object : StreakAdapter.OnClickListener {
            override fun onClickInfo() = shareStreakNavigation.navigate(
                requireContext(), ShareStreakNavigation.Params(
                    count = viewModel.currentStreak,
                    isDone = viewModel.isTodayStreak
                )
            )

            override fun onClickCalendar() =
                streakCalendarNavigation.navigate(requireActivity().supportFragmentManager)
        })

        adapterTasksTitle = TasksTitleAdapter()

        adapterStarGoal = StarGoalAdapter {
            Analytics.logEvent(Analytics.Event.STARS_GOAL_CLICK)
            showLimit(it.nextTopicId)
        }

        this@FeedFragment.adapter =
            ConcatAdapter(
                adapterSaveProgress,
                adapterNextLesson,
                adapterBestWord,
                adapterPromo,
                adapterStreak,
                adapterMyNotes,
                adapterTasksTitle,
                adapterStarGoal,
                adapterParagraph
            )
    }

    private fun openTopic(params: LessonsNavigation.Params) {
        exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
        reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
        lessonsNavigation.navigate(findNavController(), params)
    }

    private fun processParagraphClick(model: BaseParagraphModel, card: View) {
        if (model.isEmpty) {
            showBottomSheetDialog(ProgressFactory({ betaNavigation.navigate(requireContext()) }).createDialog())
        } else if (model.isEnoughStars || viewModel.isSub) {
            // The feed stays in place while the card grows
            exitTransition = Hold().apply { duration = 350 }
            reenterTransition = Hold().apply { duration = 350 }
            lessonsNavigation.navigate(
                findNavController(),
                LessonsNavigation.Params(model.id, card = card)
            )
        } else {
            showLimit(model.id)
        }
    }

    private fun showLimit(topicId: String) {
        // The lessons are read first, a second tap would open a second sheet
        if (limitJob?.isActive == true) return
        limitJob = viewLifecycleOwner.lifecycleScope.launch {
            val limit = viewModel.getLimit(topicId) ?: return@launch
            showBottomSheetDialog(TopicLimitSheet(
                limit = limit,
                onLesson = {
                    Analytics.logEvent(Analytics.Event.STARS_GOAL_LESSON)
                    openTopic(LessonsNavigation.Params(limit.topicId, it.id))
                },
                onTopic = {
                    Analytics.logEvent(Analytics.Event.STARS_GOAL_TOPIC)
                    openTopic(LessonsNavigation.Params(limit.topicId))
                },
                onPrem = {
                    shopNavigation.offer(this@FeedFragment, viewModel, ShopSource.STARS)
                }
            ))
        }
    }

    private fun initRecycler() = with(binding.recyclerView) {
        layoutManager = GridLayoutManager(requireContext(), topicsInRow).apply {
            spanSizeLookup = FeedSpanSizeLookup({ spanCount }, ::getCardsCount)
        }
        limitContentWidth { it < getCardsCount() }
        adapter = this@FeedFragment.adapter
    }

    private val topicsInRow get() = resources.getInteger(R.integer.topics_in_row)

    private fun getCardsCount(): Int = listOf(
        adapterSaveProgress,
        adapterNextLesson,
        adapterMyNotes,
        adapterBestWord,
        adapterPromo,
        adapterStreak,
        adapterTasksTitle,
        adapterStarGoal
    ).sumOf { it?.itemCount ?: 0 }

    // A tablet turns or a screen unfolds without a new view
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (view == null) return
        (binding.recyclerView.layoutManager as? GridLayoutManager)?.spanCount = topicsInRow
    }

    // The words are asked for in onResume
    override fun initObs() = with(viewModel) {
        bestWordStatus.observeResource(
            viewLifecycleOwner,
            onLoading = ::loadContent,
            onError = { showErrorAndGoBack(it, ::getBestWord) }
        ) {
            updateBestWordContent(listOf(it))
            getParagraphs()
        }
        paragraphsStatus.observeResource(viewLifecycleOwner, onError = { showErrorAndGoBack(it, ::getBestWord) }) {
            updateLessonsContent(it)
            // The promo comes from the internet, the lessons do not wait for it
            showContent()
            getPromo()
        }
        nextLesson.observe(viewLifecycleOwner) {
            adapterNextLesson?.submitList(listOfNotNull(it))
        }
        notesCount.observe(viewLifecycleOwner) {
            adapterMyNotes?.submitList(listOf(it))
        }
        starGoal.observe(viewLifecycleOwner) {
            adapterStarGoal?.submitList(listOfNotNull(it))
        }
        promoStatus.observeResource(
            viewLifecycleOwner,
            onError = { Analytics.logEvent(Analytics.Event.PROMO_FEED_ERROR) }
        ) {
            updatePromoContent(listOf(it))
        }
    }

    private fun updateBestWordContent(list: List<BaseBestWordModel>) {
        adapterBestWord?.submitList(list) {}
    }

    private fun updateLessonsContent(list: List<BaseParagraphModel>) {
        adapterParagraph?.submitList(list) {}
    }

    private fun updatePromoContent(list: List<BasePromoModel>) {
        adapterPromo?.submitList(list)
    }

    override fun onResume() {
        super.onResume()
        // A topic changes it for itself
        setTabMotion()
        viewModel.getBestWord()
        updateStreakContent()
    }

    private fun updateStreakContent() {
        adapterStreak?.submitList(
            listOf(
                StreakAdapter.StreakModel(
                    streak = viewModel.currentStreak,
                    isToday = viewModel.isTodayStreak,
                    isFrozen = viewModel.isStreakFrozen,
                    history = viewModel.streakHistory,
                    answers = viewModel.rightAnswers
                )
            )
        )
    }

    private fun loadContent(): Unit = with(binding) {
        if (isLoaded) return
        recyclerView.hide()
        placeholder.root.startLoading()
    }

    private fun showContent() = with(binding) {
        placeholder.root.stopLoading()
        recyclerView.showInTurn()
    }

    override fun onDestroyView() {
        // The adapter would keep the old list alive
        binding.recyclerView.adapter = null
        super.onDestroyView()
    }
}
