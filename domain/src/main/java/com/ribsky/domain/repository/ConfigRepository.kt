package com.ribsky.domain.repository

import com.ribsky.domain.model.promo.BasePromoModel

interface ConfigRepository {

    suspend fun getDiscount(): Result<String>

    suspend fun getPromo(): Result<BasePromoModel>

    // True if the code of the store reviewers is right and Premium is open now
    suspend fun openReviewAccess(code: String): Result<Boolean>
}
