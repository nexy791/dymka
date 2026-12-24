package com.ribsky.intro.ui.fragments.from

import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.commonDrawable
import com.ribsky.intro.ui.fragments.base.IntroPickFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class IntroFromFragment : IntroPickFragment<IntroFromViewModel>(
    title = "І наостанок!",
    question = "Як ти дізнався про мене?",
    image = commonDrawable.cat_like,
    event = Analytics.Event.INTRO_FROM_PICK,
    key = "from",
) {

    override val viewModel: IntroFromViewModel by viewModel()

    override fun getAnswers() = viewModel.getFroms().associate { it.id to it.name }

    override fun save(id: Int) = viewModel.setFrom(id)

    companion object {
        fun newInstance() = IntroFromFragment()
    }
}
