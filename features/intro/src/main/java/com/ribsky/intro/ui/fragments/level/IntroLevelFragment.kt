package com.ribsky.intro.ui.fragments.level

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.intro.ui.fragments.base.IntroPickFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroLevelFragment : IntroPickFragment<IntroLevelViewModel>(
    title = "І ще одне…",
    question = "Який твій рівень знань?",
    image = commonDrawable.cat_share,
    event = Analytics.Event.INTRO_LEVEL_PICK,
    key = "level",
) {

    override val viewModel: IntroLevelViewModel by viewModel()

    override fun getAnswers() = viewModel.getLevels().associate { it.id to it.name }

    override fun save(id: Int) = viewModel.setLevel(id)

    companion object {
        fun newInstance() = IntroLevelFragment()
    }
}
