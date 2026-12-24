package com.ribsky.intro.ui.fragments.goal

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.intro.ui.fragments.base.IntroPickFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroGoalFragment : IntroPickFragment<IntroGoalViewModel>(
    title = "Давай знайомитись!",
    question = "Яка мета твого навчання?",
    image = commonDrawable.cat_book,
    event = Analytics.Event.INTRO_GOAL_PICK,
    key = "goal",
) {

    override val viewModel: IntroGoalViewModel by viewModel()

    override fun getAnswers() = viewModel.getGoals().associate { it.id to it.name }

    override fun save(id: Int) = viewModel.setGoal(id)

    companion object {
        fun newInstance() = IntroGoalFragment()
    }
}
