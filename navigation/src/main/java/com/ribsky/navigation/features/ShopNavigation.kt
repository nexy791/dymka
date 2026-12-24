package com.ribsky.navigation.features

import android.content.Context
import android.os.Parcelable
import com.ribsky.analytics.Analytics
import com.ribsky.navigation.base.Base
import com.ribsky.navigation.base.NavigationWithParams
import kotlinx.parcelize.Parcelize

interface ShopNavigation : NavigationWithParams<Context, ShopNavigation.Params> {

    @Parcelize
    data class Params(
        val param: Analytics.Event,
    ) : Base.Params, Parcelable

    companion object {
        const val PARAM = "param"
    }

}

/** The places that lead to the shop: [open] is sent on the way there, [buy] together with a purchase. */
enum class ShopSource(val open: Analytics.Event, val buy: Analytics.Event) {
    MENU(Analytics.Event.PREMIUM_FROM_MENU, Analytics.Event.PREMIUM_BUY_FROM_MENU),
    FREEZE(Analytics.Event.PREMIUM_FROM_FREEZE, Analytics.Event.PREMIUM_BUY_FROM_FREEZE),
    PAYWALL(Analytics.Event.PREMIUM_FROM_PAYWALL, Analytics.Event.PREMIUM_BUY_FROM_PAYWALL),
    PAYWALL_WELCOME(Analytics.Event.PREMIUM_FROM_PAYWALL_WELCOME, Analytics.Event.PREMIUM_BUY_FROM_PAYWALL_WELCOME),
    SETTINGS(Analytics.Event.PREMIUM_FROM_SETTINGS, Analytics.Event.PREMIUM_BUY_FROM_SETTINGS),
    LIKE(Analytics.Event.PREMIUM_FROM_LIKE, Analytics.Event.PREMIUM_BUY_FROM_LIKE),
    ARTICLE(Analytics.Event.PREMIUM_FROM_ARTICLE, Analytics.Event.PREMIUM_BUY_FROM_ARTICLE),
    WORDS(Analytics.Event.PREMIUM_FROM_WORDS, Analytics.Event.PREMIUM_BUY_FROM_WORDS),
    TRIAL(Analytics.Event.PREMIUM_FROM_TRIAL, Analytics.Event.PREMIUM_BUY_FROM_TRIAL),
    SCORE(Analytics.Event.PREMIUM_FROM_SCORE, Analytics.Event.PREMIUM_BUY_FROM_SCORE),
    NOTES(Analytics.Event.PREMIUM_FROM_NOTES, Analytics.Event.PREMIUM_BUY_FROM_NOTES),
    STARS(Analytics.Event.PREMIUM_FROM_STARS, Analytics.Event.PREMIUM_BUY_FROM_STARS),
    LESSON(Analytics.Event.PREMIUM_FROM_LESSON, Analytics.Event.PREMIUM_BUY_FROM_LESSON),
    BOT(Analytics.Event.PREMIUM_FROM_BOT, Analytics.Event.PREMIUM_BUY_FROM_BOT),
    HINT(Analytics.Event.PREMIUM_FROM_HINT, Analytics.Event.PREMIUM_BUY_FROM_HINT),
    DOWNLOAD(Analytics.Event.PREMIUM_FROM_DOWNLOAD, Analytics.Event.PREMIUM_BUY_FROM_DOWNLOAD),
    BLITZ(Analytics.Event.PREMIUM_FROM_BLITZ, Analytics.Event.PREMIUM_BUY_FROM_BLITZ),
    STRESS(Analytics.Event.PREMIUM_FROM_STRESS, Analytics.Event.PREMIUM_BUY_FROM_STRESS),
    SAVED(Analytics.Event.PREMIUM_FROM_SAVED, Analytics.Event.PREMIUM_BUY_FROM_SAVED),
    USER(Analytics.Event.PREMIUM_FROM_USER, Analytics.Event.PREMIUM_BUY_FROM_USER),
    GAME(Analytics.Event.PREMIUM_FROM_GAME, Analytics.Event.PREMIUM_BUY_FROM_GAME),
    CALENDAR(Analytics.Event.PREMIUM_FROM_CALENDAR, Analytics.Event.PREMIUM_BUY_FROM_CALENDAR),
}

fun ShopNavigation.open(context: Context, source: ShopSource) {
    Analytics.logEvent(source.open)
    navigate(context, ShopNavigation.Params(source.buy))
}

fun ShopNavigation.createPayWallCallback(
    context: Context,
    onLater: () -> Unit = {},
) = object : PayWallNavigation.Callback {
    override fun onDiscount() = open(context, ShopSource.PAYWALL)
    override fun onWelcome() = open(context, ShopSource.PAYWALL_WELCOME)
    override fun onLater() = onLater()
}
