package com.ribsky.data.service.offline.top

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ribsky.data.converters.Converters
import com.ribsky.data.model.TopApiModel

@Database(entities = [TopApiModel::class], version = 10, exportSchema = false)
@TypeConverters(Converters::class)
abstract class TopDatabase : RoomDatabase() {
    abstract val dao: TopDao

    companion object {
        const val DATABASE_NAME = "top_database"
    }
}
