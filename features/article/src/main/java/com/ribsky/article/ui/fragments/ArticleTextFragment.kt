package com.ribsky.article.ui.fragments

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.transition.TransitionManager
import com.google.android.material.transition.MaterialSharedAxis
import com.ribsky.article.databinding.FragmentArticleTextBinding
import com.ribsky.article.ui.fragments.base.BaseArticleFragment
import com.ribsky.article.ui.fragments.base.BaseArticleViewModel
import dev.chrisbanes.insetter.applyInsetter
import org.koin.androidx.viewmodel.ext.android.viewModel

class ArticleTextFragment :
    BaseArticleFragment<FragmentArticleTextBinding>(FragmentArticleTextBinding::inflate) {

    override val viewModel: BaseArticleViewModel by viewModel()

    override fun initView() {
        binding.root.setBackgroundColor(background)
        binding.text.text = text?.parseAsHtml()
        binding.text.movementMethod = ScrollingMovementMethod()
        binding.guideline.applyInsetter { type(statusBars = true) { padding() } }
        binding.guideline2.applyInsetter { type(navigationBars = true) { padding() } }
    }

    override fun loadWithAnim() {
        if (isDetached) return
        if (!isAdded) return
        TransitionManager.beginDelayedTransition(
            binding.root,
            MaterialSharedAxis(MaterialSharedAxis.Y, true)
        )
        binding.text.isGone = false
    }

    override fun clearWithAnim() {
        if (isDetached) return
        if (!isAdded) return
        TransitionManager.beginDelayedTransition(
            binding.root,
            MaterialSharedAxis(MaterialSharedAxis.Y, false)
        )
        binding.text.isGone = true
    }

    override fun initObs() {}

    override fun clear() {}

    companion object {

        fun newInstance(
            text: String?,
            bg: String?
        ) = ArticleTextFragment().apply {
            arguments = Bundle().apply {
                putString(TEXT, text)
                putString(BACKGROUND, bg)
            }
        }
    }

}