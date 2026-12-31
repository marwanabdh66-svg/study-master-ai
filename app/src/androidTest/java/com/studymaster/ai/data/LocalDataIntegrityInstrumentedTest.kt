package com.studymaster.ai.data

import android.content.Context
import android.content.ContextWrapper
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.studymaster.ai.data.backup.LocalBackupManager
import com.studymaster.ai.data.files.StudentFileStorage
import com.studymaster.ai.data.local.BookNoteEntity
import com.studymaster.ai.data.local.StudyBookEntity
import com.studymaster.ai.data.local.StudyDatabase
import com.studymaster.ai.data.local.StudentProfileEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LocalDataIntegrityInstrumentedTest {
    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun everySupportedRoomStartingVersionMigratesToVersionNineWithoutLosingRows() {
        for (startingVersion in 1..7) {
            val databaseName = "migration-v$startingVersion-${System.nanoTime()}.db"
            val databaseFile = context.getDatabasePath(databaseName)
            databaseFile.parentFile?.mkdirs()
            createHistoricalDatabase(databaseFile, startingVersion)

            val migrated = Room.databaseBuilder(context, StudyDatabase::class.java, databaseName)
                .addMigrations(*StudyDatabase.migrationsForTesting())
                .allowMainThreadQueries()
                .build()

            try {
                val integrity = migrated.openHelper.readableDatabase.query("PRAGMA integrity_check")
                integrity.use {
                    assertTrue("v$startingVersion integrity_check returned no row", it.moveToFirst())
                    assertEquals("v$startingVersion database integrity", "ok", it.getString(0))
                }
                assertEquals(1, scalar(migrated, "SELECT COUNT(*) FROM study_books"))
                assertEquals(1, scalar(migrated, "SELECT COUNT(*) FROM download_tasks"))
                assertEquals(1, scalar(migrated, "SELECT COUNT(*) FROM reader_progress"))
                assertEquals(1, scalar(migrated, "SELECT COUNT(*) FROM book_notes"))
                assertEquals(if (startingVersion >= 3) 1 else 0, scalar(migrated, "SELECT COUNT(*) FROM reader_bookmarks"))
                assertEquals(if (startingVersion >= 5) 1 else 0, scalar(migrated, "SELECT COUNT(*) FROM reader_highlights"))
                assertEquals(if (startingVersion >= 6) 1 else 0, scalar(migrated, "SELECT COUNT(*) FROM pdf_highlights"))
                assertEquals(if (startingVersion >= 7) 1 else 0, scalar(migrated, "SELECT COUNT(*) FROM student_profiles"))
                assertEquals(if (startingVersion >= 7) 1 else 0, scalar(migrated, "SELECT COUNT(*) FROM student_preferences"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM educational_institutions"))
                assertTrue(hasColumn(migrated, "educational_institutions", "sourceId"))
                assertTrue(hasColumn(migrated, "educational_institutions", "sourcePublishedAt"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM education_curricula"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM education_subjects"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM curriculum_subjects"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM catalog_books"))
                assertEquals(0, scalar(migrated, "SELECT COUNT(*) FROM catalog_state"))
                assertEquals(9, migrated.openHelper.readableDatabase.version)
                assertEquals(1, scalar(migrated, "SELECT isCore FROM study_books WHERE bookId='book-1'"))
                assertEquals("note survives", stringValue(migrated, "SELECT noteText FROM book_notes WHERE noteId=1"))
                if (startingVersion >= 3) assertEquals("bookmark survives", stringValue(migrated, "SELECT label FROM reader_bookmarks WHERE bookmarkId=1"))
                if (startingVersion >= 5) assertEquals("highlight survives", stringValue(migrated, "SELECT selectedText FROM reader_highlights WHERE highlightId=1"))
                if (startingVersion >= 6) assertEquals("pdf survives", stringValue(migrated, "SELECT selectedText FROM pdf_highlights WHERE highlightId=1"))
                if (startingVersion >= 7) assertEquals("Student One", stringValue(migrated, "SELECT displayName FROM student_profiles WHERE studentId='student-1'"))
            } finally {
                migrated.close()
                context.deleteDatabase(databaseName)
            }
        }
    }

    @Test
    fun studentDatabaseAndManagedFilesAreIsolatedByProfile() = runBlocking {
        val databaseName = "isolation-${System.nanoTime()}.db"
        val database = Room.databaseBuilder(context, StudyDatabase::class.java, databaseName)
            .addMigrations(*StudyDatabase.migrationsForTesting())
            .allowMainThreadQueries()
            .build()
        val storage = StudentFileStorage(context)
        val firstId = "isolation-a-${System.nanoTime()}"
        val secondId = "isolation-b-${System.nanoTime()}"
        try {
            database.studentProfileDao().insertProfile(profile(firstId, "Student A"))
            database.studentProfileDao().insertProfile(profile(secondId, "Student B"))
            database.studyBookDao().upsert(book(firstId))
            database.studyBookDao().upsert(book(secondId))
            database.bookNoteDao().insert(BookNoteEntity(profileId = firstId, bookId = "shared-book-id", pageIndex = 1, noteText = "private A"))
            database.bookNoteDao().insert(BookNoteEntity(profileId = secondId, bookId = "shared-book-id", pageIndex = 1, noteText = "private B"))

            assertNotNull(database.studyBookDao().getBook(firstId, "shared-book-id"))
            assertNotNull(database.studyBookDao().getBook(secondId, "shared-book-id"))
            assertEquals("private A", database.bookNoteDao().getPageNote(firstId, "shared-book-id", 1)?.noteText)
            assertEquals("private B", database.bookNoteDao().getPageNote(secondId, "shared-book-id", 1)?.noteText)
            assertNull(database.studyBookDao().getBook(firstId, "book-only-for-b"))

            storage.createStudentDirectories(firstId)
            storage.createStudentDirectories(secondId)
            val (stagedA, pathA) = storage.createStagedFile(firstId, "attachment-a")
            stagedA.writeText("A private file")
            val fileA = storage.commitStagedFile(stagedA, pathA)
            val (stagedB, pathB) = storage.createStagedFile(secondId, "attachment-b")
            stagedB.writeText("B private file")
            val fileB = storage.commitStagedFile(stagedB, pathB)

            assertEquals("A private file", storage.resolve(pathA).readText())
            assertEquals("B private file", storage.resolve(pathB).readText())
            assertFalse(storage.resolve(pathA).canonicalPath == storage.resolve(pathB).canonicalPath)
            assertTrue(storage.deleteStudent(firstId))
            assertFalse(fileA.exists())
            assertTrue(fileB.exists())
            assertEquals("B private file", fileB.readText())
            assertEquals("private B", database.bookNoteDao().getPageNote(secondId, "shared-book-id", 1)?.noteText)
        } finally {
            storage.deleteStudent(firstId)
            storage.deleteStudent(secondId)
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun fullBackupRestoreReturnsDatabaseAndFilesToTheSavedState() = runBlocking {
        val testRoot = File(context.cacheDir, "isolated-backup-test-${System.nanoTime()}")
        check(testRoot.mkdirs())
        val isolatedContext = object : ContextWrapper(context) {
            override fun getDatabasePath(name: String): File =
                File(File(testRoot, "databases").apply { mkdirs() }, name)

            override fun getFilesDir(): File =
                File(testRoot, "files").apply { mkdirs() }

            override fun getCacheDir(): File =
                File(testRoot, "cache").apply { mkdirs() }

            override fun getApplicationContext(): Context = this
        }
        var activeDatabase: StudyDatabase? = null
        val closeIsolatedDatabase = {
            activeDatabase?.close()
            activeDatabase = null
        }
        fun openIsolatedDatabase(): StudyDatabase =
            Room.databaseBuilder(isolatedContext, StudyDatabase::class.java, "study_master_local.db")
                .addMigrations(*StudyDatabase.migrationsForTesting())
                .build()
                .also { activeDatabase = it }

        val storage = StudentFileStorage(isolatedContext)
        val backupFile = File(isolatedContext.cacheDir, "local-backup.zip")
        val manager = LocalBackupManager(isolatedContext, closeIsolatedDatabase)
        val studentId = "backup-student"
        try {
            val database = openIsolatedDatabase()
            database.studentProfileDao().insertProfile(profile(studentId, "Saved Student"))
            database.studyBookDao().upsert(book(studentId))
            database.bookNoteDao().insert(BookNoteEntity(profileId = studentId, bookId = "shared-book-id", pageIndex = 4, noteText = "saved note"))
            storage.createStudentDirectories(studentId)
            val savedFile = File(storage.studentDirectory(studentId), "books/saved-book.bin")
            savedFile.parentFile?.mkdirs()
            savedFile.writeBytes(byteArrayOf(1, 2, 3, 4, 5))

            manager.exportBackup(Uri.fromFile(backupFile))
            assertTrue(backupFile.isFile && backupFile.length() > 0)

            val changed = openIsolatedDatabase()
            changed.studentProfileDao().insertProfile(profile("later-student", "Later Student"))
            savedFile.writeText("changed after backup")

            manager.restoreBackup(Uri.fromFile(backupFile))
            val restored = openIsolatedDatabase()
            assertNotNull(restored.studentProfileDao().getProfile(studentId))
            assertNull(restored.studentProfileDao().getProfile("later-student"))
            assertEquals("saved note", restored.bookNoteDao().getPageNote(studentId, "shared-book-id", 4)?.noteText)
            assertEquals(listOf<Byte>(1, 2, 3, 4, 5), File(storage.studentDirectory(studentId), "books/saved-book.bin").readBytes().toList())
        } finally {
            closeIsolatedDatabase()
            testRoot.deleteRecursively()
        }
    }

    private fun profile(id: String, name: String) = StudentProfileEntity(
        studentId = id,
        displayName = name,
        age = 16,
        educationStage = "secondary",
        gradeLevel = "grade-10",
        educationType = "school",
        governorate = "Sanaa",
        schoolName = null,
        universityName = null,
        facultyName = null,
        specialization = null,
        academicLevel = null,
        curriculumId = "ye-grade-10"
    )

    private fun book(profileId: String) = StudyBookEntity(
        profileId = profileId,
        bookId = "shared-book-id",
        curriculumId = "ye-grade-10",
        subjectId = "math",
        title = "Mathematics",
        stage = "secondary",
        format = "pdf"
    )


    private fun hasColumn(database: StudyDatabase, table: String, column: String): Boolean =
        database.openHelper.readableDatabase.query("PRAGMA table_info($table)").use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("name")
            var found = false
            while (cursor.moveToNext()) if (cursor.getString(nameIndex) == column) found = true
            found
        }

    private fun scalar(database: StudyDatabase, sql: String): Int =
        database.openHelper.readableDatabase.query(sql).use {
            check(it.moveToFirst())
            it.getInt(0)
        }

    private fun stringValue(database: StudyDatabase, sql: String): String =
        database.openHelper.readableDatabase.query(sql).use {
            check(it.moveToFirst())
            it.getString(0)
        }

    private fun createHistoricalDatabase(file: File, version: Int) {
        file.delete()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            db.execSQL("""CREATE TABLE study_books (profileId TEXT NOT NULL, bookId TEXT NOT NULL, curriculumId TEXT NOT NULL, subjectId TEXT NOT NULL, title TEXT NOT NULL, stage TEXT NOT NULL, format TEXT NOT NULL, localFilePath TEXT, modelAssetPath TEXT, isAvailableOffline INTEGER NOT NULL, ${if (version >= 2) "isCore INTEGER NOT NULL DEFAULT 1, " else ""}updatedAt INTEGER NOT NULL, PRIMARY KEY(profileId, bookId))""")
            db.execSQL("CREATE INDEX index_study_books_profileId ON study_books(profileId)")
            db.execSQL("CREATE INDEX index_study_books_curriculumId ON study_books(curriculumId)")
            db.execSQL("CREATE INDEX index_study_books_subjectId ON study_books(subjectId)")
            db.execSQL("""CREATE TABLE download_tasks (taskId TEXT NOT NULL PRIMARY KEY, profileId TEXT NOT NULL, bookId TEXT NOT NULL, sourceUrl TEXT NOT NULL, destinationPath TEXT NOT NULL, downloadedBytes INTEGER NOT NULL, totalBytes INTEGER, etag TEXT, lastModified TEXT, status TEXT NOT NULL, retryCount INTEGER NOT NULL, updatedAt INTEGER NOT NULL)""")
            db.execSQL("CREATE INDEX index_download_tasks_profileId ON download_tasks(profileId)")
            db.execSQL("CREATE INDEX index_download_tasks_bookId ON download_tasks(bookId)")
            db.execSQL("CREATE INDEX index_download_tasks_status ON download_tasks(status)")
            db.execSQL("""CREATE TABLE reader_progress (progressId TEXT NOT NULL PRIMARY KEY, profileId TEXT NOT NULL, bookId TEXT NOT NULL, pageIndex INTEGER NOT NULL, locatorJson TEXT, progressPercent REAL NOT NULL, lastOpenedAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)""")
            db.execSQL("""CREATE TABLE book_notes (noteId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, pageIndex INTEGER NOT NULL, noteText TEXT NOT NULL, ${if (version >= 4) "locatorJson TEXT, " else ""}createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)""")
            db.execSQL("CREATE INDEX index_book_notes_profileId ON book_notes(profileId)")
            db.execSQL("CREATE INDEX index_book_notes_bookId ON book_notes(bookId)")
            db.execSQL("CREATE INDEX index_book_notes_pageIndex ON book_notes(pageIndex)")

            if (version >= 3) {
                db.execSQL("""CREATE TABLE reader_bookmarks (bookmarkId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, locatorJson TEXT NOT NULL, label TEXT NOT NULL, createdAt INTEGER NOT NULL)""")
                db.execSQL("CREATE INDEX index_reader_bookmarks_profileId ON reader_bookmarks(profileId)")
                db.execSQL("CREATE INDEX index_reader_bookmarks_bookId ON reader_bookmarks(bookId)")
            }
            if (version >= 5) {
                db.execSQL("""CREATE TABLE reader_highlights (highlightId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, locatorJson TEXT NOT NULL, selectedText TEXT NOT NULL, colorInt INTEGER NOT NULL, createdAt INTEGER NOT NULL)""")
                db.execSQL("CREATE INDEX index_reader_highlights_profileId ON reader_highlights(profileId)")
                db.execSQL("CREATE INDEX index_reader_highlights_bookId ON reader_highlights(bookId)")
            }
            if (version >= 6) {
                db.execSQL("""CREATE TABLE pdf_highlights (highlightId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, profileId TEXT NOT NULL, bookId TEXT NOT NULL, pageIndex INTEGER NOT NULL, selectedText TEXT NOT NULL, rectsJson TEXT NOT NULL, colorInt INTEGER NOT NULL, createdAt INTEGER NOT NULL)""")
                db.execSQL("CREATE INDEX index_pdf_highlights_profileId ON pdf_highlights(profileId)")
                db.execSQL("CREATE INDEX index_pdf_highlights_bookId ON pdf_highlights(bookId)")
                db.execSQL("CREATE INDEX index_pdf_highlights_pageIndex ON pdf_highlights(pageIndex)")
            }
            if (version >= 7) {
                db.execSQL("""CREATE TABLE student_profiles (studentId TEXT NOT NULL PRIMARY KEY, displayName TEXT NOT NULL, age INTEGER, educationStage TEXT NOT NULL, gradeLevel TEXT NOT NULL, educationType TEXT NOT NULL, countryCode TEXT NOT NULL DEFAULT 'YE', governorate TEXT, schoolName TEXT, universityName TEXT, facultyName TEXT, specialization TEXT, academicLevel TEXT, curriculumId TEXT NOT NULL, preferredLanguage TEXT NOT NULL DEFAULT 'ar', isLocked INTEGER NOT NULL DEFAULT 0, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)""")
                db.execSQL("CREATE INDEX index_student_profiles_educationStage ON student_profiles(educationStage)")
                db.execSQL("CREATE INDEX index_student_profiles_governorate ON student_profiles(governorate)")
                db.execSQL("CREATE INDEX index_student_profiles_curriculumId ON student_profiles(curriculumId)")
                db.execSQL("""CREATE TABLE student_preferences (studentId TEXT NOT NULL PRIMARY KEY, themeId TEXT NOT NULL DEFAULT 'default', companionGender TEXT NOT NULL DEFAULT 'male', textScale REAL NOT NULL DEFAULT 1.0, notificationsEnabled INTEGER NOT NULL DEFAULT 1, updatedAt INTEGER NOT NULL)""")
            }

            db.execSQL("INSERT INTO study_books (profileId,bookId,curriculumId,subjectId,title,stage,format,isAvailableOffline,updatedAt) VALUES ('student-1','book-1','curriculum-1','math','Math','secondary','pdf',0,100)")
            db.execSQL("INSERT INTO download_tasks (taskId,profileId,bookId,sourceUrl,destinationPath,downloadedBytes,status,retryCount,updatedAt) VALUES ('task-1','student-1','book-1','https://example.invalid/book','books/book-1.pdf',0,'queued',0,100)")
            db.execSQL("INSERT INTO reader_progress (progressId,profileId,bookId,pageIndex,progressPercent,lastOpenedAt,updatedAt) VALUES ('progress-1','student-1','book-1',2,20.0,100,100)")
            if (version >= 4) {
                db.execSQL("INSERT INTO book_notes (noteId,profileId,bookId,pageIndex,noteText,locatorJson,createdAt,updatedAt) VALUES (1,'student-1','book-1',2,'note survives','{}',100,100)")
            } else {
                db.execSQL("INSERT INTO book_notes (noteId,profileId,bookId,pageIndex,noteText,createdAt,updatedAt) VALUES (1,'student-1','book-1',2,'note survives',100,100)")
            }
            if (version >= 3) db.execSQL("INSERT INTO reader_bookmarks VALUES (1,'student-1','book-1','{}','bookmark survives',100)")
            if (version >= 5) db.execSQL("INSERT INTO reader_highlights VALUES (1,'student-1','book-1','{}','highlight survives',-1,100)")
            if (version >= 6) db.execSQL("INSERT INTO pdf_highlights VALUES (1,'student-1','book-1',2,'pdf survives','[]',-1,100)")
            if (version >= 7) {
                db.execSQL("INSERT INTO student_profiles VALUES ('student-1','Student One',16,'secondary','grade-10','school','YE','Sanaa',NULL,NULL,NULL,NULL,NULL,'curriculum-1','ar',0,100,100)")
                db.execSQL("INSERT INTO student_preferences VALUES ('student-1','default','male',1.0,1,100)")
            }
            db.version = version
        } finally {
            db.close()
        }
    }
}
