package com.ribsky.data.utils.moshi

import com.ribsky.data.model.BestWordApiModel
import com.ribsky.data.model.LessonProgressApiModel
import com.ribsky.data.model.MistakesApiModel
import com.ribsky.data.model.PromoApiModel
import com.ribsky.data.model.StressWordsApiModel
import com.ribsky.data.model.UserApiModel
import com.ribsky.data.model.WordApiModel
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

object Adapters {

    private val _moshi: Moshi = Moshi.Builder()
        .build()

    val moshi get() = _moshi

    val user = adapter<UserApiModel>()

    val words = adapterList<WordApiModel>()

    val stressWords = adapter<StressWordsApiModel>()

    val saved = adapterList<String>()

    val mistakes = adapter<MistakesApiModel>()

    val bestWords = adapterList<BestWordApiModel>()

    val promo = adapter<PromoApiModel>()

    val lessonProgress = adapter<LessonProgressApiModel>()

    private inline fun <reified T> adapter(): JsonAdapter<T> = moshi.adapter(T::class.java)!!

    private inline fun <reified T> adapterList(): JsonAdapter<List<T>> =
        moshi.adapter(Types.newParameterizedType(List::class.java, T::class.java))!!
}
