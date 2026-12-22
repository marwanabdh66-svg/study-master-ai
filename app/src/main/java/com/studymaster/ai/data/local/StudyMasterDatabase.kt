package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [StudyRecord::class],
    version = 2,
    exportSchema = false
)
abstract class StudyMasterDatabase : RoomDatabase() {
    abstract fun studyRecordDao(): StudyRecordDao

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

        @Volatile private var instance: StudyMasterDatabase? = null

        fun getInstance(context: Context): StudyMasterDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyMasterDatabase::class.java,
                    "study_master_local.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
