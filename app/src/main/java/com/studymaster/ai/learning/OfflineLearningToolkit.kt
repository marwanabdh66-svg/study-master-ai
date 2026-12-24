package com.studymaster.ai.learning

import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Offline deterministic support for learning phases 26–35.
 * It deliberately does not claim OCR, semantic AI, cloud sync, payment verification,
 * or curriculum coverage where those services/data are not connected.
 */
object HomeworkImageBytesPolicy {
    fun hasValidSignature(mimeType: String, bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return false
        return when (mimeType.trim().lowercase(Locale.ROOT)) {
            "image/jpeg" -> bytes.size >= 3 &&
                bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
            "image/png" -> bytes.size >= 8 &&
                bytes.sliceArray(0..7).contentEquals(byteArrayOf(
                    0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
                ))
            "image/webp" -> bytes.size >= 12 &&
                String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" &&
                String(bytes, 8, 4, Charsets.US_ASCII) == "WEBP"
            else -> false
        }
    }
}

data class ScienceWorkedAnswer(val result: Double, val unit: String, val explanation: String)

object OfflineScienceAssistant {
    fun calculate(quantity: String, valueA: Double, valueB: Double): ScienceWorkedAnswer {
        require(valueA.isFinite() && valueB.isFinite()) { "القيم المدخلة غير صالحة." }
        val key = quantity.trim().lowercase(Locale.ROOT)
        val (result, unit, explanation) = when (key) {
            "speed", "السرعة" -> {
                require(valueB > 0.0) { "الزمن يجب أن يكون أكبر من صفر." }
                Triple(valueA / valueB, "متر/ثانية", "السرعة = المسافة ÷ الزمن.")
            }
            "density", "الكثافة" -> {
                require(valueB > 0.0) { "الحجم يجب أن يكون أكبر من صفر." }
                Triple(valueA / valueB, "كجم/متر³", "الكثافة = الكتلة ÷ الحجم.")
            }
            "force", "القوة" -> Triple(valueA * valueB, "نيوتن", "القوة = الكتلة × التسارع.")
            "work", "الشغل" -> Triple(valueA * valueB, "جول", "الشغل = القوة × الإزاحة في الاتجاه نفسه.")
            else -> throw IllegalArgumentException("هذه المسألة غير مدعومة في المساعد المحلي.")
        }
        require(result.isFinite()) { "الناتج خارج النطاق." }
        return ScienceWorkedAnswer(result, unit, explanation)
    }
}

data class LanguageExercise(
    val id: String,
    val prompt: String,
    val acceptedAnswers: List<String>,
    val explanation: String
) {
    fun isValid() = id.isNotBlank() && prompt.isNotBlank() &&
        acceptedAnswers.isNotEmpty() && acceptedAnswers.all { it.isNotBlank() }
}

object OfflineLanguagePractice {
    fun grade(exercise: LanguageExercise, answer: String): Boolean {
        require(exercise.isValid()) { "تمرين اللغة غير صالح." }
        return LanguageAnswerNormalizer.matches(answer, exercise.acceptedAnswers)
    }
}

data class ListeningPhrase(val text: String, val localeTag: String = "ar")
object OfflineListeningLesson {
    fun phrase(text: String, localeTag: String): ListeningPhrase {
        require(text.isNotBlank() && text.length <= 500) { "النص الصوتي غير صالح." }
        require(localeTag.matches(Regex("[a-zA-Z]{2,3}(-[a-zA-Z]{2,8})?"))) {
            "رمز اللغة غير صالح."
        }
        return ListeningPhrase(text.trim(), localeTag)
    }
}

data class ExamQuestionResult(val questionId: String, val correct: Boolean, val earnedPoints: Double, val maxPoints: Double)
data class ExamSummary(val answered: Int, val correct: Int, val score: Double, val percentage: Int)

object OfflineExamScoring {
    fun summarize(results: List<ExamQuestionResult>): ExamSummary {
        require(results.map { it.questionId }.distinct().size == results.size) { "تكرار معرف السؤال." }
        require(results.all {
            it.questionId.isNotBlank() && it.earnedPoints.isFinite() &&
                it.maxPoints.isFinite() && it.maxPoints > 0 &&
                it.earnedPoints >= 0 && it.earnedPoints <= it.maxPoints
        }) { "بيانات التصحيح غير صالحة." }
        val earned = results.sumOf { it.earnedPoints }
        val maximum = results.sumOf { it.maxPoints }
        val percentage = if (maximum == 0.0) 0 else (earned / maximum * 100.0).roundToInt().coerceIn(0, 100)
        return ExamSummary(results.size, results.count { it.correct }, earned, percentage)
    }
}

data class OfflineReviewSchedule(val intervalDays: Int, val dueAtEpochMillis: Long)
object OfflineReviewScheduler {
    private val intervals = listOf(1, 3, 7, 14, 30, 60)
    fun next(repetition: Int, nowEpochMillis: Long): OfflineReviewSchedule {
        require(repetition >= 0 && nowEpochMillis >= 0) { "بيانات المراجعة غير صالحة." }
        val days = intervals[repetition.coerceIn(0, intervals.lastIndex)]
        val delta = days.toLong() * 86_400_000L
        val due = if (Long.MAX_VALUE - nowEpochMillis < delta) Long.MAX_VALUE else nowEpochMillis + delta
        return OfflineReviewSchedule(days, due)
    }
}

data class WeeklyStudySlot(val dayOfWeek: Int, val startMinute: Int, val durationMinutes: Int, val taskId: String)
object WeeklyStudySchedulePolicy {
    fun validate(slots: List<WeeklyStudySlot>): Boolean {
        if (slots.any { it.dayOfWeek !in 1..7 || it.startMinute !in 0 until 1440 ||
                it.durationMinutes !in 1..1440 || it.startMinute + it.durationMinutes > 1440 || it.taskId.isBlank() }) return false
        return slots.groupBy { it.dayOfWeek }.values.all { day ->
            val ordered = day.sortedBy { it.startMinute }
            ordered.zipWithNext().all { (a, b) -> a.startMinute + a.durationMinutes <= b.startMinute }
        }
    }
}

data class OfflineResourceRecord(
    val id: String,
    val studentScopeId: String,
    val expectedSha256: String,
    val bytes: ByteArray,
    val rightsGranted: Boolean
)
object OfflineResourceIntegrity {
    fun verify(resource: OfflineResourceRecord, activeStudentScopeId: String): Boolean {
        if (resource.id.isBlank() || activeStudentScopeId.isBlank() ||
            resource.studentScopeId != activeStudentScopeId || !resource.rightsGranted ||
            !resource.expectedSha256.matches(Regex("[a-fA-F0-9]{64}"))) return false
        val actual = MessageDigest.getInstance("SHA-256").digest(resource.bytes)
            .joinToString("") { "%02x".format(it) }
        return actual.equals(resource.expectedSha256, ignoreCase = true)
    }
}

/** Paid access remains locked until a trusted server receipt can be verified. */
object LocalSubscriptionGate {
    fun canUnlockPaidFeatures(hasVerifiedEntitlement: Boolean): Boolean = hasVerifiedEntitlement
}
