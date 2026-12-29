package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.data.download.BookDownloadManager
import com.studymaster.ai.data.local.DownloadTaskEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.flow.Flow

/** Profile-scoped facade for the persisted student download queue. */
class DownloadQueueRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = StudyDatabase.getInstance(appContext).downloadTaskDao()
    private val manager = BookDownloadManager(appContext)

    fun observe(profileId: String): Flow<List<DownloadTaskEntity>> =
        dao.observeTasks(profileId)

    suspend fun pause(taskId: String) = manager.pause(taskId)

    fun resume(taskId: String) = manager.resume(taskId)

    suspend fun cancel(taskId: String, deletePartialFile: Boolean = false) =
        manager.cancel(taskId, deletePartialFile)
}
