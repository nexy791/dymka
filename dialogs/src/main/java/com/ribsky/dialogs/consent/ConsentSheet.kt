package com.ribsky.dialogs.consent

import android.app.Dialog
import android.os.Bundle
import android.text.method.LinkMovementMethod
import androidx.activity.ComponentDialog
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.ribsky.analytics.Consent
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.dialogs.databinding.DialogConsentBinding

/**
 * Asked once, before anything is sent. The first step only says what is sent, the switches come after
 * "Налаштувати". The choice can be changed in the settings.
 */
class ConsentSheet(
    private val onChoice: (() -> Unit)? = null,
) : BaseSheet<DialogConsentBinding>(DialogConsentBinding::inflate) {

    private val onBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = setCustomizing(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        super.onCreateDialog(savedInstanceState).apply {
            (this as ComponentDialog).onBackPressedDispatcher.addCallback(onBack)
        }

    override fun initViews(): Unit = with(binding) {
        if (onChoice == null) {
            dismiss()
            return
        }
        listOf(rowStatistics to switchStatistics, rowCrashes to switchCrashes).forEach { (row, switch) ->
            switch.onTap {}
            row.setOnClickListener { switch.performClick() }
        }
        tvPolicy.movementMethod = LinkMovementMethod.getInstance()
        tvPolicy.text = """
            Вибір діє лише на цьому пристрої, змінити його можна в налаштуваннях. Докладніше у <a href="${Const.PRIVACY_LINK}">Політиці конфіденційності</a>
        """.trimIndent().parseAsHtml()
        ivBack.onTap { setCustomizing(false) }
        btnCustomize.onTap { setCustomizing(true) }
        btnAllow.onTap { save(isStatistics = true, isCrashes = true) }
        btnSave.onTap { save(switchStatistics.isChecked, switchCrashes.isChecked) }
        showStep(false)
    }

    private fun setCustomizing(isCustomizing: Boolean) {
        // The switches come at once, without waiting for the other parts to fade out
        TransitionManager.beginDelayedTransition(
            binding.container,
            AutoTransition().setOrdering(TransitionSet.ORDERING_TOGETHER).setDuration(200),
        )
        showStep(isCustomizing)
    }

    private fun showStep(isCustomizing: Boolean) = with(binding) {
        onBack.isEnabled = isCustomizing
        tvDescription.text = if (isCustomizing) {
            "Увімкни те, що нам можна отримувати"
        } else {
            "Ось що може надсилати застосунок. Він працюватиме з будь-яким твоїм вибором 😺"
        }
        ivBack.isVisible = isCustomizing
        rowStatistics.isClickable = isCustomizing
        rowCrashes.isClickable = isCustomizing
        switchStatistics.isVisible = isCustomizing
        switchCrashes.isVisible = isCustomizing
        containerChoice.isVisible = !isCustomizing
        btnSave.isVisible = isCustomizing
    }

    private fun save(isStatistics: Boolean, isCrashes: Boolean) {
        Consent.STATISTICS.set(requireContext(), isStatistics)
        Consent.CRASHES.set(requireContext(), isCrashes)
        dismiss()
        onChoice?.invoke()
    }

    override fun initObserves() {}

    override fun clear() {}

    companion object {

        fun AppCompatActivity.askConsent(next: () -> Unit) {
            if (Consent.isAsked(this)) next() else showBottomSheetDialog(ConsentSheet(next))
        }
    }
}
