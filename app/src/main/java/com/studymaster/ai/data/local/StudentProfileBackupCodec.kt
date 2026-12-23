package com.studymaster.ai.data.local

/**
 * Human-copyable, versioned backup for one local student profile.
 * This is an export format, not an encrypted or cloud-synced account.
 */
object StudentProfileBackupCodec {
    private const val HEADER = "STUDY_MASTER_AI_PROFILE_V1"
    private const val FIELD_COUNT = 18
    private const val MAX_BACKUP_LENGTH = 16_384

    fun encode(profile: StudentStudyProfile): String {
        val fields = listOf(
            profile.studentName, profile.studentAge, profile.educationTrack,
            profile.region, profile.schoolSystem, profile.institutionId,
            profile.institutionName, profile.schoolName, profile.college,
            profile.department, profile.program, profile.grade, profile.level,
            profile.semester, profile.academicYear, profile.companionExperience.toString(),
            profile.studentId, profile.profileUpdatedAtEpochMillis.toString()
        )
        return HEADER + "\n" + fields.joinToString("\t") { escape(it) }
    }

    fun decode(value: String): StudentStudyProfile? {
        if (value.length !in 1..MAX_BACKUP_LENGTH) return null
        val lines = value.trimEnd('\n', '\r').split('\n')
        if (lines.size != 2 || lines[0] != HEADER) return null
        val fields = lines[1].split('\t').map { unescape(it) ?: return null }
        if (fields.size != FIELD_COUNT) return null
        val experience = fields[15].toIntOrNull()?.takeIf { it in 0..1_000_000 } ?: return null
        val updatedAt = fields[17].toLongOrNull()?.takeIf { it >= 0L } ?: return null
        if (fields[16].isBlank()) return null
        if (fields.any { it.length > 2_000 }) return null
        return StudentStudyProfile(
            studentName = fields[0], studentAge = fields[1], educationTrack = fields[2],
            region = fields[3], schoolSystem = fields[4], institutionId = fields[5],
            institutionName = fields[6], schoolName = fields[7], college = fields[8],
            department = fields[9], program = fields[10], grade = fields[11],
            level = fields[12], semester = fields[13], academicYear = fields[14],
            companionExperience = experience, studentId = fields[16],
            profileUpdatedAtEpochMillis = updatedAt
        )
    }

    private fun escape(value: String): String = value
        .replace("%", "%25")
        .replace("\t", "%09")
        .replace("\n", "%0A")
        .replace("\r", "%0D")

    private fun unescape(value: String): String? {
        val output = StringBuilder()
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char != '%') {
                output.append(char)
                index++
                continue
            }
            if (index + 2 >= value.length) return null
            when (value.substring(index + 1, index + 3)) {
                "25" -> output.append('%')
                "09" -> output.append('\t')
                "0A" -> output.append('\n')
                "0D" -> output.append('\r')
                else -> return null
            }
            index += 3
        }
        return output.toString()
    }
}
