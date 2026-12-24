package com.ribsky.data.service.offline.notes

import androidx.room.*
import com.ribsky.data.model.NoteApiModel

@Dao
interface NotesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteApiModel)

    @Query("DELETE FROM noteapimodel WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("DELETE FROM noteapimodel WHERE owner = :owner")
    suspend fun deleteAll(owner: String)

    @Query("SELECT * FROM noteapimodel WHERE owner = :owner AND paragraphId = :paragraphId")
    suspend fun get(owner: String, paragraphId: String): List<NoteApiModel>

    @Query("SELECT * FROM noteapimodel WHERE owner = :owner ORDER BY id")
    suspend fun getAll(owner: String): List<NoteApiModel>

    /** Gives the notes without an owner to this one. */
    @Query("UPDATE noteapimodel SET owner = :owner WHERE owner = ''")
    suspend fun claim(owner: String)

}
