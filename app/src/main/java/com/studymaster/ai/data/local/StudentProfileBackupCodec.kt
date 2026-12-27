package com.studymaster.ai.data.local

import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom

/** Password-encrypted, versioned profile export. No profile fields are stored in clear text. */
object StudentProfileBackupCodec {
    private const val HEADER = "STUDY_MASTER_AI_ENCRYPTED_PROFILE_V3"
    private const val LEGACY_HEADER = "STUDY_MASTER_AI_ENCRYPTED_PROFILE_V2"
    private const val PLAIN_HEADER = "STUDY_MASTER_AI_PROFILE_V2"
    private const val LEGACY_PLAIN_HEADER = "STUDY_MASTER_AI_PROFILE_V1"
    private const val FIELD_COUNT = 17
    private const val MAX_BACKUP_LENGTH = 32_768
    private const val ITERATIONS = 120_000
    private const val KEY_BYTES = 32
    private const val SALT_BYTES = 16
    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    fun encode(profile: StudentStudyProfile, passphrase: CharArray): String {
        if (passphrase.size < 10) {
            passphrase.fill('\\u0000')
            throw IllegalArgumentException("Passphrase must contain at least 10 characters")
        }
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val nonce = ByteArray(NONCE_BYTES).also { SecureRandom().nextBytes(it) }
        val key = deriveKey(passphrase, salt)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(HEADER.toByteArray(Charsets.UTF_8))
            val encrypted = cipher.doFinal(serialize(profile).toByteArray(Charsets.UTF_8))
            listOf(HEADER, base64(salt), base64(nonce), base64(encrypted)).joinToString("\\n")
        } finally {
            key.fill(0)
            passphrase.fill('\\u0000')
        }
    }

    fun decode(value: String, passphrase: CharArray): StudentStudyProfile? {
        if (value.length !in 1..MAX_BACKUP_LENGTH) {
            passphrase.fill('\\u0000')
            return null
        }
        val lines = value.trimEnd('\\n', '\\r').split('\\n')
        val header = lines.firstOrNull()
        if (lines.size != 4 || (header != HEADER && header != LEGACY_HEADER)) {
            passphrase.fill('\\u0000')
            return null
        }
        val salt = unbase64(lines[1])?.takeIf { it.size == SALT_BYTES } ?: run { passphrase.fill('\\u0000'); return null }
        val nonce = unbase64(lines[2])?.takeIf { it.size == NONCE_BYTES } ?: run { passphrase.fill('\\u0000'); return null }
        val encrypted = unbase64(lines[3])?.takeIf { it.size in 17..MAX_BACKUP_LENGTH } ?: run { passphrase.fill('\\u0000'); return null }
        val key = deriveKey(passphrase, salt)
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
            cipher.updateAAD(header!!.toByteArray(Charsets.UTF_8))
            parse(cipher.doFinal(encrypted).toString(Charsets.UTF_8), header == LEGACY_HEADER)
        } catch (_: Exception) {
            null
        } finally {
            key.fill(0)
            passphrase.fill('\\u0000')
        }
    }

    private fun serialize(profile: StudentStudyProfile): String {
        val fields = listOf(
            profile.studentName, profile.studentAge, profile.educationTrack,
            profile.region, profile.schoolSystem, profile.institutionId,
            profile.institutionName, profile.schoolName, profile.college,
            profile.department, profile.program, profile.grade, profile.level,
            profile.semester, profile.academicYear, profile.studentId,
            profile.profileUpdatedAtEpochMillis.toString()
        )
        return PLAIN_HEADER + "\\n" + fields.joinToString("\\t") { escape(it) }
    }

    private fun parse(value: String, legacy: Boolean): StudentStudyProfile? {
        val lines = value.trimEnd('\\n', '\\r').split('\\n')
        val expectedHeader = if (legacy) LEGACY_PLAIN_HEADER else PLAIN_HEADER
        if (lines.size != 2 || lines[0] != expectedHeader) return null
        val fields = lines[1].split('\\t').map { unescape(it) ?: return null }
        if (fields.any { it.length > 2_000 }) return null
        val studentIdIndex = if (legacy) 16 else 15
        val updatedAtIndex = if (legacy) 17 else 16
        val maxFields = if (legacy) 19 else FIELD_COUNT
        if (fields.size !in (updatedAtIndex + 1)..maxFields) return null
        val updatedAt = fields[updatedAtIndex].toLongOrNull()?.takeIf { it >= 0L } ?: return null
        if (fields[studentIdIndex].isBlank()) return null
        if (legacy && fields[15].toIntOrNull()?.let { it in 0..1_000_000 } != true) return null
        return StudentStudyProfile(
            studentName = fields[0], studentAge = fields[1], educationTrack = fields[2],
            region = fields[3], schoolSystem = fields[4], institutionId = fields[5],
            institutionName = fields[6], schoolName = fields[7], college = fields[8],
            department = fields[9], program = fields[10], grade = fields[11],
            level = fields[12], semester = fields[13], academicYear = fields[14],
            studentId = fields[studentIdIndex],
            profileUpdatedAtEpochMillis = updatedAt
        )
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        var passwordBytes: ByteArray? = null
        var currentBlock: ByteArray? = null
        var accumulator: ByteArray? = null
        try {
            // Encode the mutable char array directly; avoid creating an immutable String
            // containing the passphrase that cannot be explicitly cleared.
            val encoded = Charsets.UTF_8.encode(java.nio.CharBuffer.wrap(password))
            val encodedPassword = ByteArray(encoded.remaining())
            encoded.get(encodedPassword)
            passwordBytes = encodedPassword
            if (encoded.hasArray()) encoded.array().fill(0)
            mac.init(SecretKeySpec(encodedPassword, "HmacSHA256"))

            currentBlock = mac.doFinal(salt + byteArrayOf(0, 0, 0, 1))
            accumulator = currentBlock.copyOf()
            repeat(ITERATIONS - 1) {
                val nextBlock = mac.doFinal(currentBlock!!)
                currentBlock!!.fill(0)
                currentBlock = nextBlock
                for (i in accumulator!!.indices) {
                    accumulator!![i] = (accumulator!![i].toInt() xor nextBlock[i].toInt()).toByte()
                }
            }
            return accumulator!!.copyOf(KEY_BYTES)
        } finally {
            passwordBytes?.fill(0)
            currentBlock?.fill(0)
            accumulator?.fill(0)
            password.fill('\u0000')
        }
    }

    private fun base64(input: ByteArray): String {
        val out = StringBuilder((input.size + 2) / 3 * 4)
        var i = 0
        while (i < input.size) {
            val a = input[i].toInt() and 255
            val hasB = i + 1 < input.size
            val hasC = i + 2 < input.size
            val b = if (hasB) input[i + 1].toInt() and 255 else 0
            val c = if (hasC) input[i + 2].toInt() and 255 else 0
            out.append(ALPHABET[a ushr 2])
            out.append(ALPHABET[((a and 3) shl 4) or (b ushr 4)])
            out.append(if (hasB) ALPHABET[((b and 15) shl 2) or (c ushr 6)] else '=')
            out.append(if (hasC) ALPHABET[c and 63] else '=')
            i += 3
        }
        return out.toString()
    }

    private fun unbase64(value: String): ByteArray? {
        if (value.isEmpty() || value.length % 4 != 0) return null
        val out = ArrayList<Byte>(value.length * 3 / 4)
        var i = 0
        while (i < value.length) {
            val chars = value.substring(i, i + 4)
            val a = ALPHABET.indexOf(chars[0])
            val b = ALPHABET.indexOf(chars[1])
            val c = if (chars[2] == '=') 0 else ALPHABET.indexOf(chars[2])
            val d = if (chars[3] == '=') 0 else ALPHABET.indexOf(chars[3])
            if (a < 0 || b < 0 || c < 0 || d < 0 || (chars[2] == '=' && chars[3] != '=')) return null
            out.add(((a shl 2) or (b ushr 4)).toByte())
            if (chars[2] != '=') out.add((((b and 15) shl 4) or (c ushr 2)).toByte())
            if (chars[3] != '=') out.add((((c and 3) shl 6) or d).toByte())
            i += 4
        }
        return out.toByteArray()
    }

    private fun escape(value: String): String = value.replace("%", "%25").replace("\t", "%09").replace("\n", "%0A").replace("\r", "%0D")
    private fun unescape(value: String): String? {
        val output = StringBuilder()
        var index = 0
        while (index < value.length) {
            if (value[index] != '%') { output.append(value[index++]); continue }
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
