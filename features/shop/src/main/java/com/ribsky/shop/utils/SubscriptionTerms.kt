package com.ribsky.shop.utils

import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.core.text.parseAsHtml
import com.ribsky.common.utils.Const

/** How the subscription is renewed and cancelled, with the links to the rules. */
fun TextView.showSubscriptionTerms() {
    movementMethod = LinkMovementMethod.getInstance()
    text = """
Підписка поновлюється автоматично, поки її не скасувати у налаштуваннях або в магазині.<br>
Скасування в будь-який момент<br>
«Назавжди» оплачується один раз і не поновлюється<br><br>
<a href="${Const.PRIVACY_LINK}">Політика конфіденційності</a><br><a href="${Const.RULES_LINK}">Правила користування</a>
    """.trimIndent().parseAsHtml()
}
