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
        ReaderBookmarkEntity::class,
        ReaderHighlightEntity::class,
        PdfHighlightEntity::class,
        StudentProfileEntity::class,
        StudentPreferenceEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyBookDao(): StudyBookDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun readerProgressDao(): ReaderProgressDao
    abstract fun bookNoteDao(): BookNoteDao
    abstract fun readerBookmarkDao(): ReaderBookmarkDao
    abstract fun readerHighlightDao(): ReaderHighlightDao
    abstract fun pdfHighlightDao(): PdfHighlightDao
    abstract fun studentProfileDao(): StudentProfileDao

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

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS reader_highlights (highlightId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, locatorJson TEXT NOT NULL, selectedText TEXT NOT NULL, colorInt INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_reader_highlights_profileId ON reader_highlights(profileId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_reader_highlights_bookId ON reader_highlights(bookId)")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS pdf_highlights (highlightId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, pageIndex INTEGER NOT NULL, selectedText TEXT NOT NULL, rectsJson TEXT NOT NULL, colorInt INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_pdf_highlights_profileId ON pdf_highlights(profileId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_pdf_highlights_bookId ON pdf_highlights(bookId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_pdf_highlights_pageIndex ON pdf_highlights(pageIndex)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS student_profiles (
                        studentId TEXT NOT NULL PRIMARY KEY,
                        displayName TEXT NOT NULL,
                        age INTEGER,
                        educationStage TEXT NOT NULL,
                        gradeLevel TEXT NOT NULL,
                        educationType TEXT NOT NULL,
                        countryCode TEXT NOT NULL DEFAULT 'YE',
                        governorate TEXT,
                        schoolName TEXT,
                        universityName TEXT,
                        facultyName TEXT,
                        specialization TEXT,
                        academicLevel TEXT,
                        curriculumId TEXT NOT NULL,
                        preferredLanguage TEXT NOT NULL DEFAULT 'ar',
                        isLocked INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_student_profiles_educationStage ON student_profiles(educationStage)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_student_profiles_governorate ON student_profiles(governorate)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_student_profiles_curriculumId ON student_profiles(curriculumId)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS student_preferences (
                        studentId TEXT NOT NULL PRIMARY KEY,
                        themeId TEXT NOT NULL DEFAULT 'default',
                        companionGender TEXT NOT NULL DEFAULT 'male',
                        textScale REAL NOT NULL DEFAULT 1.0,
                        notificationsEnabled INTEGER NOT NULL DEFAULT 1,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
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
                ).addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                    MIGRATION_6_7
                ).build().also { instance = it }
            }
    }
}
