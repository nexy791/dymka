package com.ribsky.article.ui.fragments.base

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.transition.TransitionManager
import androidx.viewbinding.ViewBinding
import com.google.android.material.transition.MaterialSharedAxis
import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.Inflate
import com.ribsky.common.base.BaseFragment
import com.ribsky.common.utils.ext.ResourceExt.Companion.toColor
import dev.chrisbanes.insetter.applyInsetter
import org.koin.java.KoinJavaComponent

abstract class BaseArticleFragment<VB : ViewBinding>(inflate: Inflate<VB>) :
    BaseFragment<BaseArticleViewModel, VB>(inflate) {

    protected val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    protected val text by lazy { arguments?.getString(TEXT, null) }
    protected val image by lazy { arguments?.getString(IMAGE, null) }
    protected val background by lazy {
        val bg = arguments?.getString(BACKGROUND, null)
        runCatching { bg?.toColor()!! }.getOrDefault("#64B5F6".toColor())
    }

    override fun onResume() {
        super.onResume()
        showContent(true)
    }

    override fun onPause() {
        super.onPause()
        showContent(false)
    }

    /** They come and go together with the page. */
    protected abstract val content: List<View>

    protected fun initPage(textView: TextView, top: View, bottom: View) {
        binding.root.setBackgroundColor(background)
        textView.text = text?.parseAsHtml()
        textView.movementMethod = ScrollingMovementMethod()
        top.applyInsetter { type(statusBars = true) { padding() } }
        bottom.applyInsetter { type(navigationBars = true) { padding() } }
    }

    private fun showContent(isShown: Boolean) {
        if (isDetached || !isAdded) return
        TransitionManager.beginDelayedTransition(
            binding.root as ViewGroup,
            MaterialSharedAxis(MaterialSharedAxis.Y, isShown)
        )
        content.forEach { it.isGone = !isShown }
    }

    companion object {
        private const val TEXT = "text"
        private const val IMAGE = "image"
        private const val BACKGROUND = "bg"

        fun <T : BaseArticleFragment<*>> T.withPage(
            text: String?,
            background: String?,
            image: String? = null,
        ): T = apply {
            arguments = Bundle().apply {
                putString(TEXT, text)
                putString(BACKGROUND, background)
                putString(IMAGE, image)
            }
        }
    }

}
