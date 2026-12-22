package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [StudyRecord::class],
    version = 1,
    exportSchema = false
)
abstract class StudyMasterDatabase : RoomDatabase() {
    abstract fun studyRecordDao(): StudyRecordDao

    companion object {
        @Volatile private var instance: StudyMasterDatabase? = null

        fun getInstance(context: Context): StudyMasterDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyMasterDatabase::class.java,
                    "study_master_local.db"
                ).build().also { instance = it }
            }
    }
}
