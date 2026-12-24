package com.studymaster.ai.learning

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.studymaster.ai.MainActivity
import java.util.Calendar
import java.util.concurrent.TimeUnit
import androidx.compose.ui.unit.dp

object StudyReminderScheduler {
    private const val PREFS = "study_reminder_settings"
    private const val UNIQUE_WORK = "study_master_daily_reminder"
    private const val CHANNEL_ID = "study_motivation"
    private const val NOTIFICATION_ID = 7314

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("enabled", false)

    fun hour(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("hour", 18).coerceIn(0, 23)

    fun minute(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("minute", 0).coerceIn(0, 59)

    fun configure(context: Context, enabled: Boolean, hour: Int, minute: Int, studentName: String) {
        require(hour in 0..23 && minute in 0..59)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", enabled)
            .putInt("hour", hour)
            .putInt("minute", minute)
            .putString("student_name", studentName.take(80))
            .apply()
        if (enabled) scheduleNext(context) else WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
    }

    internal fun scheduleNext(context: Context, appendAfterCurrent: Boolean = false) {
        if (!isEnabled(context)) return
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour(context))
            set(Calendar.MINUTE, minute(context))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = (next.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        val policy = if (appendAfterCurrent) ExistingWorkPolicy.APPEND_OR_REPLACE else ExistingWorkPolicy.REPLACE
        WorkManager.getInstance(context).enqueueUniqueWork(UNIQUE_WORK, policy, request)
    }

    internal fun showReminder(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "تذكيرات المذاكرة", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "تذكير يومي لطيف بالمذاكرة والاستمرار"
                }
            )
        }
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("student_name", "").orEmpty().ifBlank { "بطل التعلم" }
        val openApp = PendingIntent.getActivity(
            context, 7314, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("حان وقت خطوتك الجميلة يا $name")
            .setContentText("ابدأ بعشر دقائق فقط؛ المثابرة تصنع فرقاً كبيراً مع الأيام. رفيقك ينتظرك!")
            .setStyle(NotificationCompat.BigTextStyle().bigText("لا تحتاج إلى إنجاز كل شيء دفعة واحدة. ابدأ بعشر دقائق من التركيز، وخذ استراحة قصيرة، ثم واصل. كل يوم تتقدم فيه هو خطوة نحو حلمك."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }
}

class StudyReminderWorker(context: Context, parameters: WorkerParameters) : Worker(context, parameters) {
    override fun doWork(): Result {
        if (!StudyReminderScheduler.isEnabled(applicationContext)) return Result.success()
        StudyReminderScheduler.showReminder(applicationContext)
        StudyReminderScheduler.scheduleNext(applicationContext, appendAfterCurrent = true)
        return Result.success()
    }
}

@androidx.compose.runtime.Composable
fun StudyReminderCard(studentName: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var enabled by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableStateOf(StudyReminderScheduler.isEnabled(context))
    }
    var hour by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableIntStateOf(StudyReminderScheduler.hour(context))
    }
    var minute by androidx.compose.runtime.remember(context) {
        androidx.compose.runtime.mutableIntStateOf(StudyReminderScheduler.minute(context))
    }
    var status by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    androidx.compose.runtime.LaunchedEffect(studentName) {
        if (StudyReminderScheduler.isEnabled(context)) {
            StudyReminderScheduler.configure(context, true, hour, minute, studentName)
        }
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enabled = true
            StudyReminderScheduler.configure(context, true, hour, minute, studentName)
            status = "تم تفعيل التذكير اليومي."
        } else {
            status = "لم يتم منح إذن الإشعارات؛ يمكنك تفعيله من إعدادات الهاتف."
        }
    }

    androidx.compose.material3.Card(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        shape = androidx.compose.material3.MaterialTheme.shapes.large
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier.padding(14.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
            ) {
                androidx.compose.foundation.layout.Column(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                    androidx.compose.material3.Text("رفيقك يذكّرك بالمذاكرة", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    androidx.compose.material3.Text(
                        "رسالة تشجيعية يومية في الوقت الذي تختاره.",
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                    )
                }
                androidx.compose.material3.Switch(
                    checked = enabled,
                    onCheckedChange = { checked ->
                        if (!checked) {
                            enabled = false
                            StudyReminderScheduler.configure(context, false, hour, minute, studentName)
                            status = "تم إيقاف التذكيرات."
                        } else if (Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            enabled = true
                            StudyReminderScheduler.configure(context, true, hour, minute, studentName)
                            status = "تم تفعيل التذكير اليومي."
                        }
                    }
                )
            }
            androidx.compose.material3.OutlinedButton(
                onClick = {
                    TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                        hour = selectedHour
                        minute = selectedMinute
                        StudyReminderScheduler.configure(context, enabled, hour, minute, studentName)
                        status = "وقت التذكير: %02d:%02d".format(hour, minute)
                    }, hour, minute, true).show()
                },
                enabled = true
            ) {
                androidx.compose.material3.Text("وقت التذكير: %02d:%02d".format(hour, minute))
            }
            if (status.isNotBlank()) {
                androidx.compose.material3.Text(
                    status,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
