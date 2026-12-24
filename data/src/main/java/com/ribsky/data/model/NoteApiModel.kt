package com.ribsky.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class NoteApiModel(
    val note: String,
    val paragraphId: String,
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    /** The id of the account, empty for the notes of the versions up to 3.0.4. */
    @ColumnInfo(defaultValue = "") val owner: String = "",
)
