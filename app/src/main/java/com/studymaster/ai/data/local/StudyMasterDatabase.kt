package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [StudyRecord::class, StudyTaskEntity::class],
    version = 3,
    exportSchema = false
)
abstract class StudyMasterDatabase : RoomDatabase() {
    abstract fun studyRecordDao(): StudyRecordDao
    abstract fun studyTaskDao(): StudyTaskDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP INDEX IF EXISTS index_study_records_institutionId_courseCode")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_study_records_institutionId_courseCode_academicYear_levelName_semesterName " +
                        "ON study_records(institutionId, courseCode, academicYear, levelName, semesterName)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS study_tasks (" +
                        "taskId TEXT NOT NULL, title TEXT NOT NULL, subjectName TEXT NOT NULL, " +
                        "estimatedMinutes INTEGER NOT NULL, priority INTEGER NOT NULL, " +
                        "dueAtEpochMillis INTEGER, isCompleted INTEGER NOT NULL, " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(taskId))"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_dueAtEpochMillis ON study_tasks(dueAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_isCompleted ON study_tasks(isCompleted)")
            }
        }

        @Volatile private var instance: StudyMasterDatabase? = null

        fun getInstance(context: Context): StudyMasterDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyMasterDatabase::class.java,
                    "study_master_local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
