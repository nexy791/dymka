package com.ribsky.data.service.offline.tests

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ribsky.data.converters.Converters
import com.ribsky.data.model.TestApiModel

@TypeConverters(Converters::class)
@Database(entities = [TestApiModel::class], version = 4, exportSchema = false)
abstract class TestsDataBase : RoomDatabase() {
    abstract val dao: TestsDao

    companion object {
        const val DATABASE_NAME = "books_database"

        // The cards stay on the phone, so the tests open without the internet right after an update
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) =
                db.execSQL("ALTER TABLE TestApiModel ADD COLUMN shelf TEXT")
        }
    }
}
