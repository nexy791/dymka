package com.ribsky.data.service.offline.notes

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ribsky.data.model.NoteApiModel

@Database(entities = [NoteApiModel::class], version = 2, exportSchema = false)
abstract class NotesDataBase : RoomDatabase() {
    abstract val dao: NotesDao

    companion object {
        const val DATABASE_NAME = "notes.db"

        // The notes exist only on the phone, an update must not lose them
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE NoteApiModel ADD COLUMN owner TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}
