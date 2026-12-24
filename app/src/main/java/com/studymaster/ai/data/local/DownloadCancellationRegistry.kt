package com.studymaster.ai.data.local

import java.util.concurrent.ConcurrentHashMap

/**
 * Process-local cancellation state for synchronous HTTP transfers.
 * WorkManager migration is separate; this registry guarantees that a user or
 * profile-scope cancellation interrupts the active OkHttp call and stream.
 */
internal object DownloadCancellationRegistry {
    private val active = ConcurrentHashMap.newKeySet<Long>()
    private val cancelled = ConcurrentHashMap.newKeySet<Long>()

    fun begin(id: Long) {
        require(id > 0L)
        cancelled.remove(id)
        active.add(id)
    }

    fun cancel(id: Long): Boolean {
        if (id !in active) return false
        cancelled.add(id)
        return true
    }

    fun isActive(id: Long): Boolean = id in active

    fun isCancelled(id: Long): Boolean = id in cancelled

    fun throwIfCancelled(id: Long) {
        if (isCancelled(id)) throw java.io.IOException("تم إلغاء التنزيل.")
    }

    fun finish(id: Long) {
        active.remove(id)
        cancelled.remove(id)
    }
}
