package com.ribsky.data.service.config

import com.ribsky.data.model.PromoApiModel

interface ConfigService {

    suspend fun getDiscount(): Result<String>

    suspend fun getPromo(): Result<PromoApiModel>

    // SHA-256 of the code for the reviewers of the store, empty if there is none
    suspend fun getReviewCodeHash(): Result<String>

}