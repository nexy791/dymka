package com.ribsky.common.ui.textview

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.BackgroundColorSpan
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.widget.RadioButton
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.google.android.material.textview.MaterialTextView
import com.ribsky.common.R
import com.ribsky.common.ui.textview.SelectableTextViewHelper.Companion.getEnglishWordIndices
import com.ribsky.common.utils.ext.AccessibilityExt.Companion.withSpokenStress
import com.ribsky.common.utils.ext.ResourceExt.Companion.color

class SelectableTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : MaterialTextView(context, attrs, defStyleAttr) {

    data class Word(
        val start: Int,
        val end: Int,
    )

    private var mText: CharSequence? = null
    private var mBufferType: BufferType? = null
    private var mOnWordClickListener: OnWordClickListener? = null
    private var mSpannableString: SpannableString? = null
    private var mSelectedBackSpan: BackgroundColorSpan? = null
    private var mSelectedForeSpan: ForegroundColorSpan? = null
    private var highlightText: String = ""
    private val selectedColor: Int by lazy {
        context.color(R.color.md_theme_light_primary)
    }

    private var isDisableHighlight: Boolean = false

    private var selectedWord: Word? = null
    private val wordsAccess = WordsAccess()

    init {
        highlightColor = Color.TRANSPARENT
        movementMethod = LinkMovementMethod.getInstance()
        ViewCompat.setAccessibilityDelegate(this, wordsAccess)
    }

    fun setDisableHighlight(isDisableHighlight: Boolean) {
        this.isDisableHighlight = isDisableHighlight
    }

    override fun setText(text: CharSequence?, type: BufferType?) {
        mText = text
        mBufferType = type
        selectedWord = null
        setText()
    }

    private fun setText() {
        mSpannableString = SpannableString(mText)
        setHighLightSpan(mSpannableString!!)
        dealEnglish()
        super.setText(mSpannableString, mBufferType)
    }

    private fun dealEnglish() {
        val wordInfoList: List<Word> = getEnglishWordIndices(mText.toString())
        for (wordInfo in wordInfoList) {
            mSpannableString!!.setSpan(
                WordSpan(wordInfo),
                wordInfo.start,
                wordInfo.end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }

    private fun setHighLightSpan(spannableString: SpannableString) {
        if (TextUtils.isEmpty(highlightText)) {
            return
        }
        var hIndex = mText.toString().indexOf(highlightText)
        while (hIndex != -1) {
            spannableString.setSpan(
                ForegroundColorSpan(highlightColor),
                hIndex,
                hIndex + highlightText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            hIndex += highlightText.length
            hIndex = mText.toString().indexOf(highlightText, hIndex)
        }
    }

    private fun pick(word: Word) {
        if (isDisableHighlight || mText.isNullOrEmpty()) return
        selectedWord = word
        setSelectedSpan(word)
        mOnWordClickListener?.onClick(mText!!.substring(word.start, word.end))
    }

    private fun setSelectedSpan(word: Word) {
        if (mSelectedBackSpan == null || mSelectedForeSpan == null) {
            mSelectedBackSpan = BackgroundColorSpan(selectedColor)
            mSelectedForeSpan = ForegroundColorSpan(Color.WHITE)
        } else {
            mSpannableString!!.removeSpan(mSelectedBackSpan)
            mSpannableString!!.removeSpan(mSelectedForeSpan)
        }
        mSpannableString!!.setSpan(
            mSelectedBackSpan,
            word.start,
            word.end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        mSpannableString!!.setSpan(
            mSelectedForeSpan,
            word.start,
            word.end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        super@SelectableTextView.setText(mSpannableString, mBufferType)
    }

    private inner class WordSpan(private val word: Word) : ClickableSpan() {

        override fun onClick(widget: View) = pick(word)

        override fun updateDrawState(ds: TextPaint) {}
    }

    fun setOnWordClickListener(listener: OnWordClickListener?) {
        mOnWordClickListener = listener
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        wordsAccess.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    /** TalkBack cannot touch a part of a text, so every word is a separate element for it. */
    private inner class WordsAccess : ExploreByTouchHelper(this) {

        private val words get() = getEnglishWordIndices(mText?.toString().orEmpty())

        override fun getVirtualViewAt(x: Float, y: Float): Int {
            val offset = getOffsetForPosition(x, y)
            val index = words.indexOfFirst { offset in it.start until it.end }
            return if (index == -1) INVALID_ID else index
        }

        override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
            virtualViewIds += words.indices
        }

        override fun onPopulateNodeForVirtualView(id: Int, node: AccessibilityNodeInfoCompat) {
            val word = words.getOrNull(id)
            node.text = word?.let { mText!!.substring(it.start, it.end).withSpokenStress() }.orEmpty()
            node.className = RadioButton::class.java.name
            node.isCheckable = true
            node.setChecked(getCheckedState(word == selectedWord))
            node.isEnabled = !isDisableHighlight
            if (!isDisableHighlight) node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
            @Suppress("DEPRECATION")
            node.setBoundsInParent(word?.let(::getBounds) ?: Rect(0, 0, 1, 1))
        }

        private fun getCheckedState(isChecked: Boolean): Int =
            if (isChecked) AccessibilityNodeInfoCompat.CHECKED_STATE_TRUE
            else AccessibilityNodeInfoCompat.CHECKED_STATE_FALSE

        private fun getBounds(word: Word): Rect {
            val layout = layout ?: return Rect(0, 0, 1, 1)
            val line = layout.getLineForOffset(word.start)
            val isOneLine = layout.getLineForOffset(word.end) == line
            return Rect(
                layout.getPrimaryHorizontal(word.start).toInt(),
                layout.getLineTop(line),
                (if (isOneLine) layout.getPrimaryHorizontal(word.end) else layout.getLineRight(line)).toInt(),
                layout.getLineBottom(line)
            ).apply { offset(totalPaddingLeft, totalPaddingTop) }
        }

        override fun onPerformActionForVirtualView(id: Int, action: Int, arguments: Bundle?): Boolean {
            val word = words.getOrNull(id)
            if (action != AccessibilityNodeInfoCompat.ACTION_CLICK || word == null || isDisableHighlight) return false
            pick(word)
            invalidateRoot()
            sendEventForVirtualView(id, AccessibilityEvent.TYPE_VIEW_CLICKED)
            return true
        }
    }

    fun interface OnWordClickListener {
        fun onClick(word: String?)
    }
}
