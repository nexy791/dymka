package com.ribsky.analytics

import android.os.Bundle
import android.os.Parcelable
import com.google.firebase.analytics.analytics
import com.google.firebase.Firebase
import com.ribsky.analytics.AnalyticsHelper.Companion.isDebug
import kotlinx.parcelize.Parcelize

object Analytics {

    // One class for all the events, a class for each of them only made the app bigger
    @Parcelize
    class Event(val param: String) : Parcelable {
        companion object {
            val SHARE_SMS = Event("share_sms")
            val SHARE_WORDS = Event("share_words")
            val SHARE_STREAK = Event("share_streak")
            val SHARE_ARTICLE = Event("share_article")
            val SHARE_AWARD = Event("share_award")

            val START_LESSON = Event("start_lesson")
            val START_GAME = Event("start_game")
            val START_WORDS = Event("start_words")

            // The free questions of a closed test
            val START_TRIAL = Event("start_trial")
            val END_TRIAL = Event("end_trial")

            val START_ARTICLE = Event("start_article")
            val END_ARTICLE = Event("end_article")
            val ARTICLE_SAVE = Event("article_save")
            val ARTICLE_CLOSED_SLIDE = Event("article_closed_slide")
            val ARTICLE_TO_TEST = Event("article_to_test")
            val ARTICLE_TO_NEXT = Event("article_to_next")
            val ARTICLE_FROM_TOPIC = Event("article_from_topic")

            val END_LESSON = Event("end_lesson")

            val END_TEST = Event("end_test")

            val END_LESSON_UNFINISHED = Event("end_lesson_unfinished")

            val END_GAME = Event("end_game")
            val END_WORDS = Event("end_words")

            val START_BLITZ = Event("start_blitz")
            val END_BLITZ = Event("end_blitz")
            val BLITZ_SETTINGS_SAVE = Event("blitz_settings_save")

            fun blitzTime(seconds: Int) = Event("blitz_time_$seconds")

            fun blitzGoal(answers: Int?) = Event("blitz_goal_${answers ?: "none"}")

            val START_STRESS = Event("start_stress")
            val END_STRESS = Event("end_stress")
            val STRESS_LIST_OPEN = Event("stress_list_open")

            fun stressSetSwitched(set: String, isOn: Boolean) = Event("stress_${set}_${if (isOn) "on" else "off"}")


            val PAYWALL_OPEN = Event("paywall_open")
            val PAYWALL_WELCOME_OPEN = Event("paywall_welcome_open")

            val BOT_OPEN = Event("bot_open")
            val BOT_OPEN_FROM_LESSON = Event("bot_open_from_lesson")
            val BOT_OPEN_FROM_LESSON_END = Event("bot_open_from_lesson_end")
            val BOT_OPEN_FROM_TEST = Event("bot_open_from_test")
            val BOT_OPEN_FROM_EXPLANATION = Event("bot_open_from_explanation")
            val BOT_EXPLAIN_FROM_TEST = Event("bot_explain_from_test")
            val BOT_LIMIT_PREM = Event("bot_limit_prem")
            val BOT_LIMIT_DEFAULT = Event("bot_limit_default")
            val BOT_HINT_CLICK = Event("bot_hint_click")
            val BOT_MISTAKES_SHOW = Event("bot_mistakes_show")
            val BOT_MISTAKES_CLICK = Event("bot_mistakes_click")
            val BOT_LIMIT_LESSON = Event("bot_limit_lesson")
            val BOT_ANSWER = Event("bot_answer")
            val BOT_QUESTION = Event("bot_question")
            val BOT_ANSWER_ERROR = Event("bot_answer_error")

            // The moderation did not let the question or the answer through
            val BOT_REFUSED = Event("bot_refused")
            val BOT_REPORT = Event("bot_report")

            val PREMIUM_OPEN_DIALOG = Event("premium_open_dialog")

            val PREMIUM_OPEN_DIALOG_WELCOME = Event("premium_open_dialog_welcome")

            /** The sheet with Premium, by the place that has opened it. */
            fun premiumOffered(source: String) = Event("premium_sheet_from_$source")

            val PREMIUM_OPEN = Event("premium_open")
            val PREMIUM_FROM_LESSON = Event("premium_from_lesson")
            val PREMIUM_FROM_WORDS = Event("premium_from_words")
            val PREMIUM_FROM_TRIAL = Event("premium_from_trial")
            val PREMIUM_FROM_LIKE = Event("premium_from_like")
            val PREMIUM_FROM_GAME = Event("premium_from_game")
            val PREMIUM_FROM_BOT = Event("premium_from_bot")
            val PREMIUM_FROM_USER = Event("premium_from_user")
            val PREMIUM_FROM_HINT = Event("premium_from_hint")
            val PREMIUM_FROM_DOWNLOAD = Event("premium_from_download")
            val PREMIUM_FROM_BLITZ = Event("premium_from_blitz")
            val PREMIUM_FROM_STRESS = Event("premium_from_stress")
            val PREMIUM_FROM_SAVED = Event("premium_from_saved")
            val PREMIUM_FROM_MENU = Event("premium_from_menu")
            val PREMIUM_FROM_SETTINGS = Event("premium_from_settings")
            val PREMIUM_FROM_PAYWALL = Event("premium_from_paywall")
            val PREMIUM_FROM_PAYWALL_WELCOME = Event("premium_from_paywall_welcome")
            val PREMIUM_FROM_STARS = Event("premium_from_stars")
            val PREMIUM_FROM_ARTICLE = Event("premium_from_article")
            val PREMIUM_FROM_SCORE = Event("premium_from_score")
            val PREMIUM_FROM_CALENDAR = Event("premium_from_calendar")
            val PREMIUM_FROM_FREEZE = Event("premium_from_freeze")

            val PREMIUM_FROM_NOTES = Event("premium_from_notes")

            val PREMIUM_BUY_FROM_LESSON = Event("premium_buy_from_lesson")
            val PREMIUM_BUY_FROM_WORDS = Event("premium_buy_from_words")
            val PREMIUM_BUY_FROM_LIKE = Event("premium_buy_from_like")
            val PREMIUM_BUY_FROM_TRIAL = Event("premium_buy_from_trial")
            val PREMIUM_BUY_FROM_GAME = Event("premium_buy_from_game")
            val PREMIUM_BUY_FROM_BOT = Event("premium_buy_from_bot")
            val PREMIUM_BUY_FROM_USER = Event("premium_buy_from_user")
            val PREMIUM_BUY_FROM_HINT = Event("premium_buy_from_hint")
            val PREMIUM_BUY_FROM_DOWNLOAD = Event("premium_buy_from_download")
            val PREMIUM_BUY_FROM_BLITZ = Event("premium_buy_from_blitz")
            val PREMIUM_BUY_FROM_STRESS = Event("premium_buy_from_stress")
            val PREMIUM_BUY_FROM_SAVED = Event("premium_buy_from_saved")
            val PREMIUM_BUY_FROM_MENU = Event("premium_buy_from_menu")
            val PREMIUM_BUY_FROM_SETTINGS = Event("premium_buy_from_settings")
            val PREMIUM_BUY_FROM_PAYWALL = Event("premium_buy_from_paywall")
            val PREMIUM_BUY_FROM_PAYWALL_WELCOME = Event("premium_buy_from_paywall_welcome")
            val PREMIUM_BUY_FROM_STARS = Event("premium_buy_from_stars")

            val PREMIUM_BUY_FROM_NOTES = Event("premium_buy_from_notes")

            val PREMIUM_BUY_FROM_ARTICLE = Event("premium_buy_from_article")
            val PREMIUM_BUY_FROM_SCORE = Event("premium_buy_from_score")
            val PREMIUM_BUY_FROM_CALENDAR = Event("premium_buy_from_calendar")
            val PREMIUM_BUY_FROM_FREEZE = Event("premium_buy_from_freeze")


            val PREMIUM_BUY_FROM_UNKNOWN = Event("premium_buy_from_unknown")

            val PREMIUM_BUY_CANCEL = Event("premium_buy_cancel")
            val PREMIUM_BUY_WITH = Event("premium_buy_with_")

            val LESSON_ANSWER_CORRECT = Event("lesson_answer_correct")
            val LESSON_ANSWER_INCORRECT = Event("lesson_answer_incorrect")

            val LESSON_HINT_CLICK = Event("lesson_hint_click")
            val LESSON_HINT_SHOW = Event("lesson_hint_show")

            // The only hint without Premium
            val LESSON_HINT_FREE = Event("lesson_hint_free")
            val LESSON_SUMMARY_DETAILS = Event("lesson_summary_details")
            val LESSON_CONTINUE = Event("lesson_continue")
            val LESSON_RESTART = Event("lesson_restart")

            val WORDS_ANSWER_CORRECT = Event("words_answer_correct")
            val WORDS_ANSWER_INCORRECT = Event("words_answer_incorrect")

            val INTRO_OPEN = Event("intro_open")
            val INTRO_DONE = Event("intro_close")
            val INTRO_SKIP = Event("intro_skip")

            val INTRO_GOAL_PICK = Event("intro_goal_pick")

            val INTRO_LEVEL_PICK = Event("intro_level_pick")

            val INTRO_FROM_PICK = Event("intro_from_pick")

            val INTRO_NOTIFICATIONS_PICK = Event("intro_notifications_pick")

            val ACCOUNT_OPEN = Event("account_open")
            val PROFILE_OPEN = Event("profile_open")
            val USER_REPORT = Event("user_report")
            val USER_BLOCK = Event("user_block")

            val AWARDS_OPEN = Event("awards_open")
            val AWARD_OPEN = Event("award_open")

            val STREAK_OPEN = Event("streak_open")

            val STREAK_DONE = Event("streak_done")

            val STREAK_LESSON_START = Event("streak_lesson_start")
            val WORD_WIDGET_ADD = Event("word_widget_add")
            val STREAK_WIDGET_ADD = Event("streak_widget_add")
            val STREAK_REMINDER_ON = Event("streak_reminder_on")
            val STREAK_CALENDAR_OPEN = Event("streak_calendar_open")
            val STREAK_FREEZE_SHOW = Event("streak_freeze_show")

            fun starsCollected(stars: Int) = Event("stars_collected_$stars")

            val TOP_DOWN_STARS = Event("top_down_stars")

            val TOP_DOWN_TESTS = Event("top_down_tests")

            val TOP_UP_STARS = Event("top_up_stars")

            val TOP_UP_TESTS = Event("top_up_tests")

            val TOP_MORE_STARS = Event("top_more_stars")

            val TOP_MORE_TESTS = Event("top_more_tests")

            val NOTES_OPEN = Event("notes_open")

            val MY_NOTES_OPEN = Event("my_notes_open")

            val MY_NOTES_SEARCH = Event("my_notes_search")

            val MY_NOTES_SHARE = Event("my_notes_share")

            val NOTES_ADD = Event("notes_add")

            val NOTES_LIMIT = Event("notes_limit")

            val OPEN_AUTH = Event("open_auth")
            val ERROR_AUTH_CREDS = Event("error_auth_creds")
            val ERROR_AUTH_SERVER = Event("error_auth_server")
            val PASS_AUTH = Event("pass_auth")
            val PASS_AUTH_GUEST = Event("pass_auth_guest")
            val GUEST_SAVE_CLICK = Event("guest_save_click")
            val GUEST_SAVE_DONE = Event("guest_save_done")
            val ACCOUNT_DELETE_OPEN = Event("account_delete_open")
            val ACCOUNT_DELETE_DONE = Event("account_delete_done")

            val ERROR = Event("dialog_error")
            val ERROR_RETRY = Event("dialog_error_retry")

            val REMINDER_SHOW = Event("reminder_show")
            val REMINDER_OPEN = Event("reminder_open")
            val REMINDER_LATER = Event("reminder_later")
            val REMINDER_ON = Event("reminder_on")
            val REMINDER_OFF = Event("reminder_off")
            val REMINDER_TIME = Event("reminder_time")
            val NOTIFICATIONS_OPEN = Event("notifications_open")

            // The name of the topic is a part of the event, the console shows no parameters
            fun newsSwitched(topic: String, isOn: Boolean) = Event("news_${topic}_${if (isOn) "on" else "off"}")

            fun newsOpened(topic: String?) = Event(listOfNotNull("news_open", topic).joinToString("_"))
            val COLLABORATION_OPEN = Event("collaboration_open")
            val COLLABORATION_WRITE = Event("collaboration_write")

            val NEXT_LESSON_FROM_FEED = Event("next_lesson_from_feed")
            val STARS_GOAL_CLICK = Event("stars_goal_click")
            val STARS_GOAL_LESSON = Event("stars_goal_lesson")
            val STARS_GOAL_TOPIC = Event("stars_goal_topic")
            val FREE_LESSON_SHOW = Event("free_lesson_show")
            val FREE_LESSON_OPEN = Event("free_lesson_open")
            val TOPIC_DOWNLOAD_ON = Event("topic_download_on")
            val TOPIC_DOWNLOAD_OFF = Event("topic_download_off")
            val TESTS_DOWNLOAD_ON = Event("tests_download_on")
            val TESTS_DOWNLOAD_OFF = Event("tests_download_off")
            val FAVORITES_OPEN = Event("favorites_open")
            val SAVE_LIMIT = Event("save_limit")
            val STORE_REVIEW_ASK = Event("store_review_ask")
            val NEXT_LESSON_FROM_LESSON = Event("next_lesson_from_lesson")

            val THEME_CHANGE = Event("theme_change")
            val TEXT_SIZE_CHANGE = Event("text_size_change")
            val SOUND_CHANGE = Event("sound_change")
            val VIBRATION_CHANGE = Event("vibration_change")

            val NOTIFICATION_DIALOG_OPEN = Event("notification_dialog_open")
            val NOTIFICATION_DIALOG_CLICK = Event("notification_dialog_click")

            val NOTIFICATION_PERMISSION_GRANTED = Event("notification_permission_granted")

            val NOTIFICATION_PERMISSION_DENIED = Event("notification_permission_denied")

            val PROMO_CLICK = Event("promo_click")

            val PROMO_OPEN = Event("promo_open")

            val PROMO_FEED_ERROR = Event("promo_feed_error")
        }
    }

    fun logEvent(event: Event, bundle: Bundle? = null) {
        when (isDebug()) {
            true -> logEventWithLogcat(event, bundle)
            false -> logEventWithFirebase(event, bundle)
        }
    }

    fun logEvent(event: String, bundle: Bundle? = null) {
        when (isDebug()) {
            true -> logEventWithLogcat(event, bundle)
            false -> logEventWithFirebase(event, bundle)
        }
    }

    private fun logEventWithFirebase(event: Event, bundle: Bundle? = null) {
        Firebase.analytics.logEvent(event.param, bundle)
    }

    private fun logEventWithLogcat(event: Event, bundle: Bundle? = null) {
        println("Analytics: name: ${event.param}, bundle: $bundle")
    }

    private fun logEventWithFirebase(event: String, bundle: Bundle? = null) {
        Firebase.analytics.logEvent(event, bundle)
    }

    private fun logEventWithLogcat(event: String, bundle: Bundle? = null) {
        println("Analytics: name: $event, bundle: $bundle")
    }

}
