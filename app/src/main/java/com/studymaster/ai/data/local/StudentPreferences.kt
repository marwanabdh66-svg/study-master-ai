package com.studymaster.ai.data.local

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.security.MessageDigest
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private val Context.studentDataStore by preferencesDataStore(name = "student_preferences")

/** Applies one task reward atomically to a mutable DataStore snapshot. */
internal fun applyTaskCompanionReward(
    preferences: MutablePreferences,
    taskId: String,
    studentId: String,
    points: Int = 5
): Boolean {
    require(taskId.isNotBlank()) { "taskId is required" }
    require(studentId.isNotBlank()) { "studentId is required" }
    require(points > 0) { "points must be positive" }

    fun token(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    val experienceKey = stringPreferencesKey("companion_experience_" + token(studentId))
    val claimedKey = stringPreferencesKey("companion_task_reward_" + token(taskId) + "_" + token(studentId))
    if (preferences[claimedKey] == "claimed") return false

    val current = preferences[experienceKey]?.toIntOrNull() ?: 0
    preferences[experienceKey] = (current + points).coerceAtMost(1_000_000).toString()
    preferences[claimedKey] = "claimed"
    return true
}


/** Applies one daily companion reward per student and day to a mutable DataStore snapshot. */
internal fun applyDailyCompanionReward(
    preferences: MutablePreferences,
    dayKey: String,
    studentId: String,
    points: Int = 10
): Boolean {
    require(dayKey.isNotBlank() && parseDayKey(dayKey) != null) { "dayKey must use yyyy-MM-dd" }
    require(studentId.isNotBlank()) { "studentId is required" }
    require(points > 0) { "points must be positive" }

    fun token(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    val experienceKey = stringPreferencesKey("companion_experience_" + token(studentId))
    val rewardDayKey = stringPreferencesKey("last_companion_reward_day_" + token(studentId))
    val streakKey = stringPreferencesKey("companion_streak_" + token(studentId))
    val bestStreakKey = stringPreferencesKey("companion_best_streak_" + token(studentId))
    val previousDay = preferences[rewardDayKey]
    if (previousDay == dayKey) return false

    val currentStreak = preferences[streakKey]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val nextStreak = if (previousDay != null && isPreviousCalendarDay(previousDay, dayKey)) {
        (currentStreak + 1).coerceAtMost(100_000)
    } else {
        1
    }
    val current = preferences[experienceKey]?.toIntOrNull() ?: 0
    preferences[experienceKey] = (current + points).coerceAtMost(1_000_000).toString()
    preferences[rewardDayKey] = dayKey
    preferences[streakKey] = nextStreak.toString()
    val bestStreak = preferences[bestStreakKey]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
    preferences[bestStreakKey] = maxOf(bestStreak, nextStreak).toString()
    return true
}

private fun parseDayKey(value: String): Date? {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val position = ParsePosition(0)
    val parsed = formatter.parse(value, position) ?: return null
    return parsed.takeIf { position.index == value.length && formatter.format(it) == value }
}

private fun isPreviousCalendarDay(previousDay: String, currentDay: String): Boolean {
    val previous = parseDayKey(previousDay) ?: return false
    val current = parseDayKey(currentDay) ?: return false
    return current.time - previous.time == 86_400_000L
}

data class StudentStudyProfile(
    val studentName: String = "",
    val studentAge: String = "",
    val educationTrack: String = "",
    val region: String = "",
    val schoolSystem: String = "",
    val institutionId: String = "",
    val institutionName: String = "",
    val schoolName: String = "",
    val college: String = "",
    val department: String = "",
    val program: String = "",
    val grade: String = "",
    val level: String = "",
    val semester: String = "",
    val academicYear: String = "",
    val companionExperience: Int = 0,
    val studentId: String = "",
    val profileUpdatedAtEpochMillis: Long = 0L,
    val companionGender: String = "female"
)

class StudentPreferences(private val context: Context) {
    private object Keys {
        val studentName = stringPreferencesKey("student_name")
        val studentAge = stringPreferencesKey("student_age")
        val educationTrack = stringPreferencesKey("education_track")
        val region = stringPreferencesKey("region")
        val schoolSystem = stringPreferencesKey("school_system")
        val institutionId = stringPreferencesKey("institution_id")
        val institutionName = stringPreferencesKey("institution_name")
        val schoolName = stringPreferencesKey("school_name")
        val college = stringPreferencesKey("college")
        val department = stringPreferencesKey("department")
        val program = stringPreferencesKey("program")
        val grade = stringPreferencesKey("grade")
        val level = stringPreferencesKey("level")
        val semester = stringPreferencesKey("semester")
        val academicYear = stringPreferencesKey("academic_year")
        val studentId = stringPreferencesKey("student_id")
        val profileUpdatedAt = longPreferencesKey("profile_updated_at")
        val companionGender = stringPreferencesKey("companion_gender")
        val savedProfileIds = stringPreferencesKey("saved_profile_ids")
        val legacyCompanionExperience = stringPreferencesKey("companion_experience")
        val legacyLastRewardDay = stringPreferencesKey("last_companion_reward_day")
        val appFirstOpenedAt = longPreferencesKey("app_first_opened_at")
        val soundEffectsEnabled = booleanPreferencesKey("sound_effects_enabled")
        val notificationsEnabled = booleanPreferencesKey("notifications_enabled")
        val darkModeEnabled = booleanPreferencesKey("dark_mode_enabled")
        val totalUsageMillis = longPreferencesKey("total_usage_millis")
        val reviewNextPromptAt = longPreferencesKey("review_next_prompt_at")
        val reviewCompleted = stringPreferencesKey("app_review_completed")
        val appReviewRating = intPreferencesKey("app_review_rating")
        val appReviewFeedback = stringPreferencesKey("app_review_feedback")
    }

    val profile: Flow<StudentStudyProfile> = context.studentDataStore.data.map { p ->
        readActiveProfile(p)
    }

    /** Persistent account preference for non-speech interface sound effects. */
    val soundEffectsEnabled: Flow<Boolean> = context.studentDataStore.data.map { p ->
        p[Keys.soundEffectsEnabled] ?: true
    }

    /** Persistent preference for study reminder notifications. */
    val notificationsEnabled: Flow<Boolean> = context.studentDataStore.data.map { p ->
        p[Keys.notificationsEnabled] ?: true
    }

    /** Persistent preference for the application dark appearance. */
    val darkModeEnabled: Flow<Boolean> = context.studentDataStore.data.map { p ->
        p[Keys.darkModeEnabled] ?: false
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.studentDataStore.edit { p -> p[Keys.notificationsEnabled] = enabled }
    }

    /** Returns whether notifications are globally enabled for the currently active student. */
    suspend fun notificationsAllowedFor(studentId: String? = null): Boolean {
        if (!notificationsEnabled.first()) return false
        val activeStudentId = profile.first().studentId
        if (activeStudentId.isBlank()) return false
        return studentId == null || studentId == activeStudentId
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.studentDataStore.edit { p -> p[Keys.darkModeEnabled] = enabled }
    }

    /** Total foreground time accumulated while the app process was active. */
    val totalUsageMillis: Flow<Long> = context.studentDataStore.data.map { p ->
        (p[Keys.totalUsageMillis] ?: 0L).coerceAtLeast(0L)
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.studentDataStore.edit { p -> p[Keys.soundEffectsEnabled] = enabled }
    }

    /** Adds measured foreground time; callers must supply monotonic elapsed time deltas. */
    suspend fun recordForegroundUsage(durationMillis: Long) {
        if (durationMillis <= 0L) return
        context.studentDataStore.edit { p ->
            val current = (p[Keys.totalUsageMillis] ?: 0L).coerceAtLeast(0L)
            p[Keys.totalUsageMillis] = (current + durationMillis).coerceAtMost(315_576_000_000L)
        }
    }

    /** Shows the review prompt seven days after first app use, then at most every seven days. */
    suspend fun shouldShowAppReviewPrompt(nowMillis: Long = System.currentTimeMillis()): Boolean {
        var show = false
        context.studentDataStore.edit { p ->
            if (p[Keys.reviewCompleted] == "yes") return@edit
            val firstUse = p[Keys.appFirstOpenedAt] ?: nowMillis.also { p[Keys.appFirstOpenedAt] = it }
            val nextPrompt = p[Keys.reviewNextPromptAt] ?: AppReviewPromptPolicy.firstPromptAt(firstUse).also {
                p[Keys.reviewNextPromptAt] = it
            }
            show = AppReviewPromptPolicy.shouldShow(
                nowMillis = nowMillis,
                nextPromptAtMillis = nextPrompt,
                completed = false
            )
        }
        return show
    }

    suspend fun postponeAppReviewPrompt(nowMillis: Long = System.currentTimeMillis()) {
        context.studentDataStore.edit { p ->
            p[Keys.reviewNextPromptAt] = AppReviewPromptPolicy.postponeUntil(nowMillis)
        }
    }

    suspend fun completeAppReviewPrompt() {
        context.studentDataStore.edit { p -> p[Keys.reviewCompleted] = "yes" }
    }

    /** Saves the student's rating locally before offering the optional Android share sheet. */
    suspend fun saveAppReviewFeedback(rating: Int, feedback: String) {
        require(rating in 1..5) { "rating must be between 1 and 5" }
        val safeFeedback = feedback.trim().take(1000)
        context.studentDataStore.edit { p ->
            p[Keys.appReviewRating] = rating
            if (safeFeedback.isBlank()) p.remove(Keys.appReviewFeedback)
            else p[Keys.appReviewFeedback] = safeFeedback
            p[Keys.reviewCompleted] = "yes"
        }
    }

    /** Locally saved student profiles on this device; never mixes their learning progress. */
    /** Current consecutive daily-reward streak for one locally stored student profile. */
    fun companionStreak(studentId: String): Flow<Int> {
        require(studentId.isNotBlank()) { "studentId is required" }
        return context.studentDataStore.data.map { p ->
            p[scopedKey("companion_streak", studentId)]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        }
    }

    /** Best consecutive daily-reward streak for one locally stored student profile. */
    fun bestCompanionStreak(studentId: String): Flow<Int> {
        require(studentId.isNotBlank()) { "studentId is required" }
        return context.studentDataStore.data.map { p ->
            p[scopedKey("companion_best_streak", studentId)]?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        }
    }

    /** Custom subjects are persisted separately for each student profile on this device. */
    fun customSubjects(studentId: String): Flow<List<String>> {
        if (studentId.isBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
        val key = scopedKey("custom_subjects", studentId)
        return context.studentDataStore.data.map { p ->
            p[key].orEmpty().split('\n').map(String::trim).filter(String::isNotBlank).distinct()
        }
    }

    suspend fun addCustomSubject(studentId: String, subjectName: String) {
        require(studentId.isNotBlank()) { "studentId is required" }
        val safeName = subjectName.trim().replace(Regex("[\\r\\n]+"), " ").take(70)
        require(safeName.isNotBlank()) { "subject name is required" }
        val key = scopedKey("custom_subjects", studentId)
        context.studentDataStore.edit { p ->
            val existing = p[key].orEmpty().split('\n').map(String::trim).filter(String::isNotBlank)
            require(existing.none { it.equals(safeName, ignoreCase = true) }) {
                "subject already exists"
            }
            p[key] = (existing + safeName).distinct().joinToString("\n")
        }
    }

    suspend fun removeCustomSubject(studentId: String, subjectName: String) {
        require(studentId.isNotBlank()) { "studentId is required" }
        val key = scopedKey("custom_subjects", studentId)
        context.studentDataStore.edit { p ->
            val remaining = p[key].orEmpty().split('\n')
                .map(String::trim).filter { it.isNotBlank() && !it.equals(subjectName.trim(), ignoreCase = true) }
            if (remaining.isEmpty()) p.remove(key) else p[key] = remaining.joinToString("\n")
        }
    }

    val savedProfiles: Flow<List<StudentStudyProfile>> = context.studentDataStore.data.map { p ->
        val ids = p[Keys.savedProfileIds].orEmpty().split('|').filter(String::isNotBlank).distinct()
        if (ids.isEmpty()) {
            val current = readActiveProfile(p)
            if (current.studentId.isBlank()) emptyList() else listOf(current)
        } else {
            ids.mapNotNull { readSavedProfile(p, it) }
        }
    }

    suspend fun saveProfile(profile: StudentStudyProfile) {
        context.studentDataStore.edit { p ->
            val previousId = p[Keys.studentId].orEmpty()
            val previousProfile = if (previousId.isNotBlank()) readActiveProfile(p) else null
            val persistedStudentId = profile.studentId.ifBlank { UUID.randomUUID().toString() }
            val experienceKey = scopedKey("companion_experience", persistedStudentId)
            val rewardDayKey = scopedKey("last_companion_reward_day", persistedStudentId)
            if (p[experienceKey] == null) {
                val canMigrateLegacy = previousId.isBlank() || previousId == persistedStudentId
                val initialExperience = if (canMigrateLegacy) {
                    p[Keys.legacyCompanionExperience]?.toIntOrNull()
                } else null
                p[experienceKey] = (initialExperience ?: profile.companionExperience.coerceIn(0, 1_000_000)).toString()
            }
            if (p[rewardDayKey] == null && (previousId.isBlank() || previousId == persistedStudentId)) {
                p[Keys.legacyLastRewardDay]?.let { p[rewardDayKey] = it }
            }
            val updated = profile.copy(
                studentId = persistedStudentId,
                companionExperience = p[experienceKey]?.toIntOrNull() ?: 0,
                profileUpdatedAtEpochMillis = System.currentTimeMillis()
            )
            if (previousId.isNotBlank() && previousId != persistedStudentId) {
                val idsBefore = p[Keys.savedProfileIds].orEmpty().split('|').filter(String::isNotBlank)
                if (previousId !in idsBefore && previousProfile != null) {
                    saveSnapshot(p, previousProfile)
                    p[Keys.savedProfileIds] = (idsBefore + previousId).distinct().joinToString("|")
                }
            }
            writeActiveProfile(p, updated)
            saveSnapshot(p, updated)
            val ids = p[Keys.savedProfileIds].orEmpty().split('|').filter(String::isNotBlank).toMutableList()
            if (persistedStudentId !in ids) ids.add(persistedStudentId)
            p[Keys.savedProfileIds] = ids.distinct().joinToString("|")
            p.remove(Keys.legacyCompanionExperience)
            p.remove(Keys.legacyLastRewardDay)
        }
    }

    /** Resolve a persisted student profile by its exact academic scope for background work. */
    suspend fun profileForScope(studentScopeId: String): StudentStudyProfile? {
        if (studentScopeId.isBlank()) return null
        return savedProfiles.first().firstOrNull { profile ->
            val policy = StudentExperiencePolicy.resolve(profile)
            policy.isConfigured && policy.studentScopeId == studentScopeId
        }
    }

    suspend fun switchProfile(studentId: String): Boolean {
        if (studentId.isBlank()) return false
        var switched = false
        context.studentDataStore.edit { p ->
            val ids = p[Keys.savedProfileIds].orEmpty().split('|')
            if (studentId in ids) {
                val target = readSavedProfile(p, studentId)
                if (target != null) {
                    writeActiveProfile(p, target)
                    switched = true
                }
            }
        }
        return switched
    }

    suspend fun claimDailyCompanionExperience(
        dayKey: String,
        studentId: String,
        points: Int = 10
    ): Boolean {
        require(dayKey.isNotBlank()) { "dayKey is required" }
        require(studentId.isNotBlank()) { "studentId is required" }
        require(points > 0) { "points must be positive" }
        var awarded = false
        context.studentDataStore.edit { p ->
            awarded = applyDailyCompanionReward(p, dayKey, studentId, points)
        }
        return awarded
    }

    /** Awards task-completion experience once per task and student, even after repeated taps. */
    suspend fun claimTaskCompanionExperience(
        taskId: String,
        studentId: String,
        points: Int = 5
    ): Boolean {
        require(taskId.isNotBlank()) { "taskId is required" }
        require(studentId.isNotBlank()) { "studentId is required" }
        require(points > 0) { "points must be positive" }
        var awarded = false
        context.studentDataStore.edit { p ->
            awarded = applyTaskCompanionReward(p, taskId, studentId, points)
        }
        return awarded
    }

    /** Checks whether the first-use companion introduction has been acknowledged. */
    suspend fun shouldShowCompanionIntroduction(studentId: String): Boolean {
        require(studentId.isNotBlank()) { "studentId is required" }
        val key = scopedKey("companion_introduction_shown", studentId)
        return context.studentDataStore.data.first()[key] != "shown"
    }

    /** Persists the introduction only after the student closes it. */
    suspend fun markCompanionIntroductionShown(studentId: String) {
        require(studentId.isNotBlank()) { "studentId is required" }
        context.studentDataStore.edit { p ->
            p[scopedKey("companion_introduction_shown", studentId)] = "shown"
        }
    }

    private fun readActiveProfile(p: Preferences): StudentStudyProfile {
        val base = StudentStudyProfile(
            studentName = p[Keys.studentName].orEmpty(),
            studentAge = p[Keys.studentAge].orEmpty(),
            educationTrack = p[Keys.educationTrack].orEmpty(),
            region = p[Keys.region].orEmpty(),
            schoolSystem = p[Keys.schoolSystem].orEmpty(),
            institutionId = p[Keys.institutionId].orEmpty(),
            institutionName = p[Keys.institutionName].orEmpty(),
            schoolName = p[Keys.schoolName].orEmpty(),
            college = p[Keys.college].orEmpty(),
            department = p[Keys.department].orEmpty(),
            program = p[Keys.program].orEmpty(),
            grade = p[Keys.grade].orEmpty(),
            level = p[Keys.level].orEmpty(),
            semester = p[Keys.semester].orEmpty(),
            academicYear = p[Keys.academicYear].orEmpty(),
            studentId = p[Keys.studentId].orEmpty(),
            profileUpdatedAtEpochMillis = p[Keys.profileUpdatedAt] ?: 0L,
            companionGender = p[Keys.companionGender]?.takeIf { it in setOf("female", "male") } ?: "female"
        )
        return base.copy(
            companionExperience = if (base.studentId.isBlank()) 0
            else p[scopedKey("companion_experience", base.studentId)]?.toIntOrNull() ?: 0
        )
    }

    private fun writeActiveProfile(p: MutablePreferences, profile: StudentStudyProfile) {
        p[Keys.studentName] = profile.studentName
        p[Keys.studentAge] = profile.studentAge
        p[Keys.educationTrack] = profile.educationTrack
        p[Keys.region] = profile.region
        p[Keys.schoolSystem] = profile.schoolSystem
        p[Keys.institutionId] = profile.institutionId
        p[Keys.institutionName] = profile.institutionName
        p[Keys.schoolName] = profile.schoolName
        p[Keys.college] = profile.college
        p[Keys.department] = profile.department
        p[Keys.program] = profile.program
        p[Keys.grade] = profile.grade
        p[Keys.level] = profile.level
        p[Keys.semester] = profile.semester
        p[Keys.academicYear] = profile.academicYear
        p[Keys.profileUpdatedAt] = profile.profileUpdatedAtEpochMillis
        p[Keys.companionGender] = profile.companionGender.takeIf { it in setOf("female", "male") } ?: "female"
        p[Keys.studentId] = profile.studentId
    }

    private fun saveSnapshot(p: MutablePreferences, profile: StudentStudyProfile) {
        val id = profile.studentId
        fun put(field: String, value: String) { p[savedKey(field, id)] = value }
        put("student_name", profile.studentName)
        put("student_age", profile.studentAge)
        put("education_track", profile.educationTrack)
        put("region", profile.region)
        put("school_system", profile.schoolSystem)
        put("institution_id", profile.institutionId)
        put("institution_name", profile.institutionName)
        put("school_name", profile.schoolName)
        put("college", profile.college)
        put("department", profile.department)
        put("program", profile.program)
        put("grade", profile.grade)
        put("level", profile.level)
        put("semester", profile.semester)
        put("academic_year", profile.academicYear)
        put("profile_updated_at", profile.profileUpdatedAtEpochMillis.toString())
        put("companion_gender", profile.companionGender)
        put("student_id", id)
    }

    private fun readSavedProfile(p: Preferences, id: String): StudentStudyProfile? {
        fun get(field: String) = p[savedKey(field, id)].orEmpty()
        if (get("student_id") != id) return null
        return StudentStudyProfile(
            studentName = get("student_name"), studentAge = get("student_age"),
            educationTrack = get("education_track"), region = get("region"),
            schoolSystem = get("school_system"), institutionId = get("institution_id"),
            institutionName = get("institution_name"), schoolName = get("school_name"),
            college = get("college"), department = get("department"), program = get("program"),
            grade = get("grade"), level = get("level"), semester = get("semester"),
            academicYear = get("academic_year"),
            companionExperience = p[scopedKey("companion_experience", id)]?.toIntOrNull() ?: 0,
            studentId = id,
            profileUpdatedAtEpochMillis = get("profile_updated_at").toLongOrNull() ?: 0L,
            companionGender = get("companion_gender").takeIf { it == "female" || it == "male" } ?: "female"
        )
    }

    private fun savedKey(field: String, studentId: String) =
        stringPreferencesKey("saved_${field}_${scopeToken(studentId)}")

    private fun scopedKey(prefix: String, studentKey: String) =
        stringPreferencesKey(prefix + "_" + scopeToken(studentKey))

    private fun scopeToken(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }
}
