package com.ribsky.share.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.SizeF
import android.widget.RemoteViews
import androidx.core.text.parseAsHtml
import com.ribsky.domain.model.best.BaseBestWordModel
import com.ribsky.domain.usecase.best.GetBestWordUseCase
import com.ribsky.navigation.features.ShareWordNavigation
import com.ribsky.share.R
import com.ribsky.share.ui.word.ShareWordActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** One word for the whole day. The words are in the phone, so it works without the internet. */
class WordWidget : AppWidgetProvider(), KoinComponent {

    private val getBestWordUseCase: GetBestWordUseCase by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH) {
            refresh(context, AppWidgetManager.getInstance(context))
        } else {
            super.onReceive(context, intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) = refresh(context, appWidgetManager)

    override fun onDisabled(context: Context) = context.cancelNextDay(getAlarmIntent(context))

    private fun refresh(context: Context, appWidgetManager: AppWidgetManager) {
        val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, WordWidget::class.java))
        if (ids.isEmpty()) return
        context.scheduleNextDay(getAlarmIntent(context))
        // The app lives until the word is read from the database
        val result: PendingResult? = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val word = runCatching { getBestWordUseCase.getDayWord() }.getOrNull()
                appWidgetManager.updateAppWidget(ids, createViews(context, word))
            } finally {
                result?.finish()
            }
        }
    }

    private fun getAlarmIntent(context: Context) = PendingIntent.getBroadcast(
        context, 0, getRefreshIntent(context), PendingIntent.FLAG_IMMUTABLE
    )

    companion object {

        private const val ACTION_REFRESH = "com.ribsky.share.widget.REFRESH_WORD"

        // Heights of the widget in dp and what its parts take, see widget_word.xml
        private val HEIGHTS = listOf(110f, 140f, 200f)
        private const val WORD_HEIGHT = 24 + 38
        private const val LABEL_HEIGHT = 16
        private const val LINE_HEIGHT = 15.2f
        private const val MAX_LINES = 4

        fun getRefreshIntent(context: Context): Intent =
            Intent(context, WordWidget::class.java).setAction(ACTION_REFRESH)

        fun createViews(context: Context, word: BaseBestWordModel?): RemoteViews {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                return createViews(context, R.layout.widget_word, HEIGHTS.first(), word)
            }
            // Without the cat there is room for the word
            val layouts = mapOf(110f to R.layout.widget_word_small, 250f to R.layout.widget_word)
            return RemoteViews(
                layouts.flatMap { (width, layout) ->
                    HEIGHTS.map { SizeF(width, it) to createViews(context, layout, it, word) }
                }.toMap()
            )
        }

        private fun createViews(context: Context, layout: Int, height: Float, word: BaseBestWordModel?) =
            RemoteViews(context.packageName, layout).apply {
                setInt(R.id.tv_meaning, "setMaxLines", getLines(context, height))
                // On the card the word and its meaning are one sentence with a dash
                val title = word?.title?.parseAsHtml()?.toString()?.trimEnd(' ', '—', '–', '-')
                val description = word?.description?.parseAsHtml()?.toString()?.trim()
                setTextViewText(R.id.tv_word, title ?: "Привіт!")
                setTextViewText(R.id.tv_meaning, description ?: "Відкрий dymka, і тут з’явиться слово")
                setOnClickPendingIntent(
                    android.R.id.background,
                    if (word == null) context.getOpenAppIntent() else getWordIntent(context, word.id)
                )
            }

        // The lines that fit below the word: the rest is cut with dots and not in the middle of a line
        private fun getLines(context: Context, height: Float): Int {
            val fontScale = context.resources.configuration.fontScale
            val free = height - WORD_HEIGHT - LABEL_HEIGHT * fontScale
            return (free / (LINE_HEIGHT * fontScale)).toInt().coerceIn(1, MAX_LINES)
        }

        private fun getWordIntent(context: Context, id: Int): PendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, ShareWordActivity::class.java)
                .putExtra(ShareWordNavigation.KEY_SHARE_WORD, id)
                .putExtra(ShareWordNavigation.KEY_IS_DAY_WORD, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }
}
