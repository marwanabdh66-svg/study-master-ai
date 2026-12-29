package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        StudyBookEntity::class,
        DownloadTaskEntity::class,
        ReaderProgressEntity::class,
        BookNoteEntity::class,
        ReaderBookmarkEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyBookDao(): StudyBookDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun readerProgressDao(): ReaderProgressDao
    abstract fun bookNoteDao(): BookNoteDao
    abstract fun readerBookmarkDao(): ReaderBookmarkDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE study_books ADD COLUMN isCore INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS reader_bookmarks (bookmarkId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, locatorJson TEXT NOT NULL, label TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_reader_bookmarks_profileId ON reader_bookmarks(profileId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_reader_bookmarks_bookId ON reader_bookmarks(bookId)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE book_notes ADD COLUMN locatorJson TEXT")
            }
        }

        @Volatile
        private var instance: StudyDatabase? = null

        fun getInstance(context: Context): StudyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_master_local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
            }
    }
}
