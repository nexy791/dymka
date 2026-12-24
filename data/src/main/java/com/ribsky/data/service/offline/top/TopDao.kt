package com.ribsky.data.service.offline.top

import androidx.room.*
import com.ribsky.data.model.TopApiModel

@Dao
interface TopDao {

    /** Replaces the rows of these types, the other ones stay. */
    @Transaction
    suspend fun insertOnly(types: List<TopApiModel.Type>, users: List<TopApiModel>) {
        delete(types)
        _insert(users)
    }

    @Query("DELETE FROM topapimodel WHERE type IN (:types)")
    suspend fun delete(types: List<TopApiModel.Type>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun _insert(active: List<TopApiModel>)

    @Query("SELECT * FROM topapimodel WHERE id = :id")
    suspend fun get(id: Int): TopApiModel?

    @Query("DELETE FROM topapimodel")
    suspend fun delete()

    @Query("SELECT * FROM topapimodel")
    suspend fun get(): List<TopApiModel>
}
