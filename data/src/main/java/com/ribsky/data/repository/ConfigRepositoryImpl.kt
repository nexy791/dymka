package com.ribsky.data.repository

import com.ribsky.billing.manager.SubManager
import com.ribsky.data.mapper.promo.PromoMapper
import com.ribsky.data.service.config.ConfigService
import com.ribsky.domain.model.promo.BasePromoModel
import com.ribsky.domain.repository.ConfigRepository
import java.security.MessageDigest

class ConfigRepositoryImpl(
    private val configService: ConfigService,
    private val promoMapper: PromoMapper,
    private val subManager: SubManager,
) : ConfigRepository {

    override suspend fun getDiscount(): Result<String> =
        configService.getDiscount()

    override suspend fun getPromo(): Result<BasePromoModel> =
        configService.getPromo().map(promoMapper::map)

    override suspend fun openReviewAccess(code: String): Result<Boolean> =
        configService.getReviewCodeHash().map { hash ->
            val isCorrect = code.trim().uppercase().toSha256() == hash
            if (isCorrect) subManager.reviewCodeHash = hash
            isCorrect
        }

    private fun String.toSha256(): String = MessageDigest.getInstance("SHA-256")
        .digest(toByteArray())
        .joinToString("") { "%02x".format(it) }
}
