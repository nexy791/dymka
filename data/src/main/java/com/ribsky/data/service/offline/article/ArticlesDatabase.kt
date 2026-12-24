package com.ribsky.data.service.offline.article

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ribsky.data.converters.Converters
import com.ribsky.data.model.ArticleApiModel

@TypeConverters(Converters::class)
@Database(entities = [ArticleApiModel::class], version = 2, exportSchema = false)
abstract class ArticlesDatabase : RoomDatabase() {
    abstract val dao: ArticlesDao

    companion object {
        const val DATABASE_NAME = "articles_database"

        /** The articles stay on the phone: without the internet there is nowhere to load them from. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE ArticleApiModel ADD COLUMN testId TEXT")
                db.execSQL("ALTER TABLE ArticleApiModel ADD COLUMN paragraphId TEXT")
            }
        }
    }
}
