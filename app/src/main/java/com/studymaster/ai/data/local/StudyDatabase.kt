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
        StudentPreferenceEntity::class,
        EducationalInstitutionEntity::class,
        EducationCurriculumEntity::class,
        EducationSubjectEntity::class,
        CurriculumSubjectEntity::class,
        CatalogBookEntity::class,
        CatalogStateEntity::class,
        ContentSourceEntity::class,
        LessonModelAssetEntity::class
    ],
    version = 14,
    exportSchema = true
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
    abstract fun educationCatalogDao(): EducationCatalogDao
    abstract fun lessonModelAssetDao(): LessonModelAssetDao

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

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS educational_institutions (
                        institutionId TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        normalizedName TEXT NOT NULL,
                        institutionType TEXT NOT NULL,
                        countryCode TEXT NOT NULL DEFAULT 'YE',
                        governorate TEXT,
                        district TEXT,
                        address TEXT,
                        isActive INTEGER NOT NULL,
                        sourceReference TEXT,
                        catalogVersion INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_educational_institutions_countryCode ON educational_institutions(countryCode)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_educational_institutions_governorate ON educational_institutions(governorate)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_educational_institutions_institutionType ON educational_institutions(institutionType)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_educational_institutions_normalizedName ON educational_institutions(normalizedName)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS education_curricula (
                        curriculumId TEXT NOT NULL PRIMARY KEY,
                        institutionId TEXT,
                        name TEXT NOT NULL,
                        countryCode TEXT NOT NULL DEFAULT 'YE',
                        educationType TEXT NOT NULL,
                        educationStage TEXT NOT NULL,
                        gradeLevel TEXT NOT NULL,
                        academicYear TEXT,
                        languageCode TEXT NOT NULL DEFAULT 'ar',
                        isActive INTEGER NOT NULL,
                        sourceReference TEXT,
                        catalogVersion INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_curricula_institutionId ON education_curricula(institutionId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_curricula_countryCode ON education_curricula(countryCode)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_curricula_educationStage ON education_curricula(educationStage)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_curricula_gradeLevel ON education_curricula(gradeLevel)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_curricula_academicYear ON education_curricula(academicYear)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS education_subjects (
                        subjectId TEXT NOT NULL PRIMARY KEY,
                        nameAr TEXT NOT NULL,
                        nameEn TEXT,
                        normalizedName TEXT NOT NULL,
                        educationStage TEXT,
                        catalogVersion INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_subjects_normalizedName ON education_subjects(normalizedName)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_education_subjects_educationStage ON education_subjects(educationStage)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS curriculum_subjects (
                        curriculumId TEXT NOT NULL,
                        subjectId TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL,
                        isRequired INTEGER NOT NULL,
                        catalogVersion INTEGER NOT NULL,
                        PRIMARY KEY(curriculumId, subjectId)
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_curriculum_subjects_subjectId ON curriculum_subjects(subjectId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_curriculum_subjects_curriculumId_sortOrder ON curriculum_subjects(curriculumId, sortOrder)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS catalog_books (
                        bookId TEXT NOT NULL PRIMARY KEY,
                        curriculumId TEXT NOT NULL,
                        subjectId TEXT NOT NULL,
                        institutionId TEXT,
                        title TEXT NOT NULL,
                        educationStage TEXT NOT NULL,
                        gradeLevel TEXT NOT NULL,
                        languageCode TEXT NOT NULL DEFAULT 'ar',
                        edition TEXT,
                        publicationYear INTEGER,
                        format TEXT NOT NULL,
                        sourceReference TEXT,
                        usageRights TEXT,
                        expectedSha256 TEXT,
                        expectedSizeBytes INTEGER,
                        localRelativePath TEXT,
                        isDownloaded INTEGER NOT NULL,
                        catalogVersion INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_books_curriculumId ON catalog_books(curriculumId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_books_subjectId ON catalog_books(subjectId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_books_institutionId ON catalog_books(institutionId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_books_educationStage ON catalog_books(educationStage)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS catalog_state (
                        catalogId TEXT NOT NULL PRIMARY KEY,
                        datasetVersion INTEGER NOT NULL,
                        schemaVersion INTEGER NOT NULL,
                        installedAt INTEGER NOT NULL,
                        sourceLabel TEXT,
                        contentChecksum TEXT
                    )
                """.trimIndent())
            }
        }


        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE educational_institutions ADD COLUMN sourceId TEXT")
                database.execSQL("ALTER TABLE educational_institutions ADD COLUMN sourcePublishedAt TEXT")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS content_sources (
                        sourceId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        canonicalUrl TEXT NOT NULL,
                        sourceType TEXT NOT NULL,
                        countryCode TEXT NOT NULL DEFAULT 'YE',
                        accessedAt TEXT NOT NULL,
                        publishedAt TEXT,
                        rightsStatus TEXT NOT NULL DEFAULT 'link_only',
                        rightsEvidenceUrl TEXT,
                        notes TEXT,
                        isActive INTEGER NOT NULL DEFAULT 1,
                        catalogVersion INTEGER NOT NULL DEFAULT 1,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_content_sources_countryCode ON content_sources(countryCode)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_content_sources_sourceType ON content_sources(sourceType)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_content_sources_rightsStatus ON content_sources(rightsStatus)")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN sourceId TEXT")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_catalog_books_sourceId ON catalog_books(sourceId)")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN downloadUrl TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN downloadFileName TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN downloadMimeType TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN downloadVerifiedAt TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN rightsStatus TEXT NOT NULL DEFAULT 'unknown'")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN rightsEvidenceUrl TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN sourceReportedSize TEXT")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN authors TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN publisher TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN publicationPlace TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN courseCode TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN studyLevel TEXT")
                database.execSQL("ALTER TABLE catalog_books ADD COLUMN semester TEXT")
            }
        }


        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS lesson_model_assets (
                        assetId TEXT NOT NULL PRIMARY KEY, profileId TEXT NOT NULL, bookId TEXT NOT NULL,
                        lessonId TEXT NOT NULL, lessonTitle TEXT NOT NULL, pageIndex INTEGER, locatorHref TEXT,
                        sourceUrl TEXT NOT NULL, expectedSizeBytes INTEGER NOT NULL, expectedSha256 TEXT NOT NULL,
                        mimeType TEXT NOT NULL, rightsStatus TEXT NOT NULL, rightsEvidenceUrl TEXT NOT NULL,
                        localRelativePath TEXT, downloadState TEXT NOT NULL, verifiedAt INTEGER, updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_lesson_model_assets_profileId_bookId ON lesson_model_assets(profileId, bookId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_lesson_model_assets_bookId_pageIndex ON lesson_model_assets(bookId, pageIndex)")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE lesson_model_assets ADD COLUMN attributionText TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Exposes the production migration chain to Android instrumentation tests. */
        internal fun migrationsForTesting(): Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14
        )

        @Volatile
        private var instance: StudyDatabase? = null

        /**
         * Closes Room before a consistent database file export or replacement.
         * The next getInstance call creates a fresh connection.
         */
        fun closeForMaintenance(context: Context) {
            synchronized(this) {
                instance?.let { database ->
                    database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { cursor ->
                        if (cursor.moveToFirst() && cursor.getInt(0) != 0) {
                            throw IllegalStateException("Database checkpoint is busy")
                        }
                    }
                    database.close()
                    instance = null
                }
            }
        }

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
                    MIGRATION_6_7,
                    MIGRATION_7_8,
                    MIGRATION_8_9,
                    MIGRATION_9_10,
                    MIGRATION_10_11,
                    MIGRATION_11_12,
                    MIGRATION_12_13,
                    MIGRATION_13_14
                ).build().also { instance = it }
            }
    }
}
