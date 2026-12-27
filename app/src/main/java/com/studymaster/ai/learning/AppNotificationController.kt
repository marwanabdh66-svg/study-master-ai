package com.studymaster.ai.learning

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.studymaster.ai.data.local.StudentPreferences
import kotlinx.coroutines.flow.first

/** Pure delivery rule shared by app notifications and unit tests. */
internal object NotificationDeliveryPolicy {
    fun canDeliver(
        globallyEnabled: Boolean,
        systemPermissionGranted: Boolean,
        activeStudentId: String,
        requestedStudentId: String
    ): Boolean = globallyEnabled &&
        systemPermissionGranted &&
        activeStudentId.isNotBlank() &&
        requestedStudentId.isNotBlank() &&
        activeStudentId == requestedStudentId
}

/**
 * One gate for every local notification emitted by the app.
 * All future download/content/reading/account senders must use post() rather than
 * NotificationManager.notify() directly.
 */
object AppNotificationController {
    const val CHANNEL_STUDY = "study_motivation"
    const val CHANNEL_DOWNLOADS = "study_downloads"
    const val CHANNEL_CONTENT = "study_new_content"
    const val CHANNEL_READING = "study_reading_translation"
    const val CHANNEL_ACCOUNT = "study_account_privacy"

    fun hasSystemPermission(context: Context): Boolean {
        val runtimeGranted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    suspend fun canPost(context: Context, studentId: String): Boolean {
        val preferences = StudentPreferences(context)
        val globallyEnabled = preferences.notificationsAllowedFor(studentId)
        val activeId = preferences.profile.first().studentId
        return NotificationDeliveryPolicy.canDeliver(
            globallyEnabled = globallyEnabled,
            systemPermissionGranted = hasSystemPermission(context),
            activeStudentId = activeId,
            requestedStudentId = studentId
        )
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(CHANNEL_STUDY, "تذكيرات المذاكرة", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "تذكيرات المذاكرة والمراجعة" },
                NotificationChannel(CHANNEL_DOWNLOADS, "التنزيلات والكتب", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "اكتمال تنزيل الكتب والحزم ونتائج التحقق" },
                NotificationChannel(CHANNEL_CONTENT, "المحتوى والاختبارات", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "توفر المحتوى والاختبارات المطابقة لملف الطالب" },
                NotificationChannel(CHANNEL_READING, "القراءة والترجمة", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "تذكيرات القراءة وجاهزية حزم الترجمة" },
                NotificationChannel(CHANNEL_ACCOUNT, "الحساب والخصوصية", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "تنبيهات الحساب والخصوصية" }
            )
        )
    }

    suspend fun setGlobalEnabled(
        context: Context,
        preferences: StudentPreferences,
        enabled: Boolean
    ): Boolean {
        preferences.setNotificationsEnabled(enabled)
        StudyReminderScheduler.onGlobalNotificationsChanged(context, enabled)
        return hasSystemPermission(context)
    }

    private fun isChannelAllowed(context: Context, channelId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = manager.getNotificationChannel(channelId) ?: return true
        return channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    suspend fun post(
        context: Context,
        studentId: String,
        notificationId: Int,
        channelId: String,
        notification: NotificationCompat.Builder
    ): Boolean {
        ensureChannels(context)
        if (!canPost(context, studentId)) return false
        if (!isChannelAllowed(context, channelId)) return false

        // Re-check the revocable runtime permission immediately before notify().
        // The user may revoke it after the earlier policy check.
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification.build())
            true
        } catch (_: SecurityException) {
            // Permission or app-level notification access may change between check and delivery.
            false
        }
    }
}
