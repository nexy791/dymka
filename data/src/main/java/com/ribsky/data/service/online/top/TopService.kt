package com.ribsky.data.service.online.top

import com.ribsky.data.model.TopApiModel

interface TopService {

    /** The best people of all rankings, everybody once and without a type. */
    suspend fun loadTop(): Result<List<TopApiModel>>

    /** The people just above and below these numbers, one for each number. */
    suspend fun loadNeighbours(stars: Int, score: Int): Result<List<TopApiModel>>
}
