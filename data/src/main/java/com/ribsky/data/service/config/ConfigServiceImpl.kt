package com.ribsky.data.service.config

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.utils.DateUtils.Companion.formatDateDDMMMMYYYY
import com.ribsky.data.model.PromoApiModel
import com.ribsky.data.utils.moshi.Adapters
import kotlinx.coroutines.tasks.await
import java.util.Date

class ConfigServiceImpl(
    private val remoteConfig: FirebaseRemoteConfig,
    private val subManager: SubManager,
) : ConfigService {

    private var isActivated = false

    private var discount: Long? = null
    private var promo: PromoApiModel? = null

    override suspend fun getDiscount(): Result<String> {
        val result = activate()
        return discount?.takeIf { it >= Date().time }
            ?.let { formatDateDDMMMMYYYY(it) }
            ?.let { Result.success(it) }
            ?: result.toFailure("Помилка отримання знижки")
    }

    override suspend fun getPromo(): Result<PromoApiModel> {
        val result = activate()
        return promo?.let { Result.success(it) } ?: result.toFailure("Помилка отримання promo")
    }

    // The code may be a minute old, so the values saved on the phone are not enough
    override suspend fun getReviewCodeHash(): Result<String> {
        val fetch = runCatching {
            remoteConfig.fetch(0).await()
            remoteConfig.activate().await()
        }
        val hash = readReviewCodeHash()
        return if (hash.isEmpty()) fetch.map { hash } else Result.success(hash)
    }

    private fun readReviewCodeHash() = remoteConfig.getString(KEY_REVIEW_CODE).trim().lowercase()

    private fun <T> Result<Unit>.toFailure(message: String): Result<T> = Result.failure(
        exceptionOrNull()
            ?: Throwable("$message\nЯкщо помилка повторюється, спробуй перевстановити застосунок")
    )

    private suspend fun activate(): Result<Unit> = runCatching {
        if (isActivated) return@runCatching
        val fetch = runCatching { remoteConfig.fetchAndActivate().await() }
        // Without a connection the last values received are used
        discount = remoteConfig.getLong(KEY_DISCOUNT)
        promo = runCatching { Adapters.promo.fromJson(remoteConfig.getString(KEY_PROMO)) }.getOrNull()
        isActivated = fetch.isSuccess
        if (fetch.isSuccess) subManager.checkReviewCode(readReviewCodeHash())
        fetch.getOrThrow()
    }

    companion object {
        const val KEY_DISCOUNT = "discount"
        const val KEY_PROMO = "promo"
        const val KEY_REVIEW_CODE = "review_code_sha256"
    }
}