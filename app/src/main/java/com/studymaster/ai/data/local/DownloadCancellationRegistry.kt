package com.studymaster.ai.data.local

import java.util.concurrent.ConcurrentHashMap

/**
 * Process-local cancellation state for synchronous HTTP transfers.
 * A terminal commit transition prevents a late cancel request from racing
 * with the final rename/metadata commit of a completed download.
 */
internal object DownloadCancellationRegistry {
    private val active = ConcurrentHashMap.newKeySet<Long>()
    private val cancelled = ConcurrentHashMap.newKeySet<Long>()
    private val completed = ConcurrentHashMap.newKeySet<Long>()

    @Synchronized
    fun begin(id: Long) {
        require(id > 0L)
        cancelled.remove(id)
        completed.remove(id)
        active.add(id)
    }

    @Synchronized
    fun cancel(id: Long): Boolean {
        if (id !in active || id in completed) return false
        cancelled.add(id)
        return true
    }

    fun isActive(id: Long): Boolean = id in active

    fun isCancelled(id: Long): Boolean = id in cancelled

    /**
     * Atomically claims the terminal success state. Once successful, a later
     * cancel is rejected and the caller owns the completed record cleanup path.
     */
    @Synchronized
    fun complete(id: Long): Boolean {
        if (id !in active || id in cancelled || id in completed) return false
        completed.add(id)
        return true
    }

    fun throwIfCancelled(id: Long) {
        if (isCancelled(id)) throw java.io.IOException("تم إلغاء التنزيل.")
    }

    @Synchronized
    fun finish(id: Long) {
        active.remove(id)
        cancelled.remove(id)
        completed.remove(id)
    }
}
