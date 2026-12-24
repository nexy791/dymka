package com.ribsky.dymka.news

import android.content.Context
import android.content.Intent
import com.ribsky.common.utils.news.NewsManager

class NewsManagerImpl(
    private val context: Context,
) : NewsManager {

    override fun update() = context.sendBroadcast(Intent(context, NewsReceiver::class.java))
}
