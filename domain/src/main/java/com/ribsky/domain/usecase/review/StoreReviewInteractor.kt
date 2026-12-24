package com.ribsky.domain.usecase.review

import com.ribsky.domain.repository.StoreReviewRepository

interface StoreReviewInteractor {

    /** True after a clearly good result, until the window has been shown. */
    fun isNeeded(correct: Int, total: Int): Boolean

    fun setAsked()
}

class StoreReviewInteractorImpl(
    private val storeReviewRepository: StoreReviewRepository,
) : StoreReviewInteractor {

    override fun isNeeded(correct: Int, total: Int): Boolean =
        total >= MIN_ANSWERS && correct * 100 >= total * MIN_SHARE && !storeReviewRepository.isAsked()

    override fun setAsked() = storeReviewRepository.setAsked()

    private companion object {
        const val MIN_ANSWERS = 10

        // Per cent
        const val MIN_SHARE = 80
    }
}
