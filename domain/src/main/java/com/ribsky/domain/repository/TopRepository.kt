package com.ribsky.domain.repository

import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.domain.model.top.BlitzPlace
import com.ribsky.domain.model.top.TopPlace

interface TopRepository {

    suspend fun loadUsers(): Result<List<BaseTopModel>>

    suspend fun getUsersByScore(): List<BaseTopModel>

    suspend fun getUser(id: Int): BaseTopModel

    suspend fun isNotEmpty(): Boolean
    suspend fun getUsersByStreak(): List<BaseTopModel>
    suspend fun getUsersByPremium(): List<BaseTopModel>
    suspend fun getUsersByStars(): List<BaseTopModel>
    suspend fun getUsersByBlitz(): List<BaseTopModel>

    /** Only the ranking of the blitz, the other ones stay as they are. */
    suspend fun loadBlitz(): Result<Unit>

    /** Null before the first record. */
    suspend fun getBlitzPlace(): BlitzPlace?

    suspend fun getUsersForUpByTests(): List<BaseTopModel>
    suspend fun getUsersForUpByStars(): List<BaseTopModel>

    suspend fun getUsersForMoreUpByTests(): List<BaseTopModel>
    suspend fun getUsersForMoreUpByStars(): List<BaseTopModel>

    suspend fun getUsersForDownByTests(): List<BaseTopModel>

    suspend fun getUsersForDownByStars(): List<BaseTopModel>

    /**
     * Only the top of the ranking is loaded, so a lower place is null.
     *
     * @param newStars how many stars the user has just got
     */
    suspend fun getPlaceByStars(newStars: Int): TopPlace?


}
