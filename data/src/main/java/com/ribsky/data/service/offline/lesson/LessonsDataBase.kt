package com.ribsky.data.service.offline.lesson

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ribsky.data.converters.Converters
import com.ribsky.data.model.LessonApiModel

@TypeConverters(Converters::class)
@Database(entities = [LessonApiModel::class], version = 5, exportSchema = false)
abstract class LessonsDataBase : RoomDatabase() {
    abstract val dao: LessonsDao

    companion object {
        const val DATABASE_NAME = "lessons_database"

        // The lessons stay on the phone, so they open without the internet right after an update
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE LessonApiModel ADD COLUMN tasks INTEGER")
                db.execSQL("ALTER TABLE LessonApiModel ADD COLUMN minutes INTEGER")
            }
        }
    }
}
