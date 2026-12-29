package com.studymaster.ai

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

data class StudyNotice(
    val id: Long,
    val title: String,
    val message: String,
    val createdAt: Long,
    val read: Boolean
)

object StudyNotificationCenter {
    private const val PREFS = "study_master_notifications"
    private const val KEY_ITEMS = "items"
    private const val CHANNEL_ID = "study_master_updates"

    fun all(context: Context): List<StudyNotice> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_ITEMS, null)
            ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                StudyNotice(
                    id = item.optLong("id"),
                    title = item.optString("title"),
                    message = item.optString("message"),
                    createdAt = item.optLong("createdAt"),
                    read = item.optBoolean("read")
                )
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun publish(context: Context, title: String, message: String, showSystemNotification: Boolean = true) {
        if (title.isBlank() || message.isBlank()) return
        val now = System.currentTimeMillis()
        val items = all(context).toMutableList()
        items.add(0, StudyNotice(now, title.trim(), message.trim(), now, false))
        save(context, items.take(100))
        if (showSystemNotification) postSystemNotification(context, now.toInt(), title.trim(), message.trim())
    }

    fun markRead(context: Context, id: Long) {
        save(context, all(context).map { if (it.id == id) it.copy(read = true) else it })
    }

    fun markAllRead(context: Context) {
        save(context, all(context).map { it.copy(read = true) })
    }

    private fun save(context: Context, items: List<StudyNotice>) {
        val array = JSONArray()
        items.forEach { notice ->
            array.put(JSONObject().apply {
                put("id", notice.id)
                put("title", notice.title)
                put("message", notice.message)
                put("createdAt", notice.createdAt)
                put("read", notice.read)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    private fun postSystemNotification(context: Context, id: Int, title: String, message: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "تنبيهات الكتب والرسائل", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        try {
            NotificationManagerCompat.from(context).notify(
                id,
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()
            )
        } catch (_: SecurityException) {
            // The in-app notification remains saved when system permission is unavailable.
        }
    }
}
