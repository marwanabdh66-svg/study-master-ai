package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudyBookEntity::class,
        DownloadTaskEntity::class,
        ReaderProgressEntity::class,
        BookNoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun studyBookDao(): StudyBookDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun readerProgressDao(): ReaderProgressDao
    abstract fun bookNoteDao(): BookNoteDao

    companion object {
        @Volatile
        private var instance: StudyDatabase? = null

        fun getInstance(context: Context): StudyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_master_local.db"
                ).build().also { instance = it }
            }
    }
}
