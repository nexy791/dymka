package com.ribsky.dialogs.consent

import android.text.method.LinkMovementMethod
import android.widget.CompoundButton
import androidx.core.text.parseAsHtml
import androidx.core.view.isVisible
import com.ribsky.analytics.Consent
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.dialogs.databinding.DialogConsentBinding

/** The same choice as in [ConsentSheet], opened from the settings: a switch works at once. */
class PrivacySheet : BaseSheet<DialogConsentBinding>(DialogConsentBinding::inflate) {

    override fun initViews(): Unit = with(binding) {
        tvTitle.text = "Конфіденційність"
        tvDescription.text = "Звіти й статистика добровільні. Вибір діє лише на цьому пристрої"
        rowStatistics.setOnClickListener { switchStatistics.performClick() }
        rowCrashes.setOnClickListener { switchCrashes.performClick() }
        switchStatistics.bind(Consent.STATISTICS)
        switchCrashes.bind(Consent.CRASHES)
        tvPolicy.movementMethod = LinkMovementMethod.getInstance()
        tvPolicy.text = """
            Докладніше у <a href="${Const.PRIVACY_LINK}">Політиці конфіденційності</a>
        """.trimIndent().parseAsHtml()
        containerChoice.isVisible = false
        btnSave.isVisible = true
        btnSave.text = "Готово"
        btnSave.onTap { dismiss() }
    }

    private fun CompoundButton.bind(consent: Consent) {
        isVisible = true
        isChecked = consent.isAllowed(context)
        onTap { consent.set(context, isChecked) }
    }

    override fun initObserves() {}

    override fun clear() {}
}
