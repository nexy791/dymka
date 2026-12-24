package com.ribsky.auth.dialogs

import android.text.method.LinkMovementMethod
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import com.ribsky.auth.databinding.DialogSignBinding
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.AlertsExt.Companion.showGuestStartAlert
import com.ribsky.common.utils.ext.AnimExt.Companion.shake
import com.ribsky.common.utils.ext.TapExt.Companion.onTap

class DialogSign(
    private val callback: Callback? = null,
) : BaseSheet<DialogSignBinding>(DialogSignBinding::inflate) {

    fun interface Callback {
        fun onAuth(type: Type)
    }

    enum class Type {
        GOOGLE,
        GUEST,
    }


    override fun initViews() = with(binding) {
        if (callback == null) dismiss()
        initTerms()
        loginButtonGoogle.onTap {
            signIn(Type.GOOGLE)
        }
        loginButtonGuest.onTap {
            signIn(Type.GUEST)
        }
    }

    private fun initTerms() = with(binding) {
        cbTerms.onTap { tvTermsHint.isVisible = false }
        tvTerms.movementMethod = LinkMovementMethod.getInstance()
        tvTerms.text = """
            Мені є 16 років або більше, якщо цього вимагає місцевий закон, і я приймаю <a href="${Const.RULES_LINK}">Правила</a> та <a href="${Const.PRIVACY_LINK}">Політику конфіденційності</a>
        """.trimIndent().parseAsHtml()
        cbTerms.contentDescription = tvTerms.text.toString()
        tvTerms.setOnClickListener {
            // A tap on a link selects it, the rest of the sentence belongs to the tick
            if (!tvTerms.hasSelection()) cbTerms.performClick()
        }
    }

    private fun signIn(type: Type) = with(binding) {
        if (!cbTerms.isChecked) {
            tvTermsHint.isVisible = true
            containerTerms.shake()
        } else if (type == Type.GUEST) {
            requireContext().showGuestStartAlert { dismissWithResult(type) }
        } else {
            dismissWithResult(type)
        }
    }

    private fun dismissWithResult(type: Type) {
        callback?.onAuth(type)
        dismiss()
    }

    override fun initObserves() {

    }

    override fun clear() {

    }

    companion object {
        fun newInstance(callback: Callback) = DialogSign(
            callback = callback
        )
    }

}