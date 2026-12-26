package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class StudyLibraryRepositoryTest {
    private class FakeStudyRecordDao(private val records: List<StudyRecord>) : StudyRecordDao {
        var savedRecords: List<StudyRecord> = emptyList()
        override fun observeStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String
        ): Flow<List<StudyRecord>> {
            val currentRecords = if (savedRecords.isNotEmpty()) savedRecords else records
            return flowOf(currentRecords.filter {
                it.institutionId == institutionId && it.levelName == level &&
                    it.semesterName == semester && (it.collegeName ?: "") == college &&
                    (it.departmentName ?: "") == department && (it.programName ?: "") == program &&
                    (academicYear.isBlank() || it.academicYear == academicYear)
            })
        }

        override fun searchStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String, query: String
        ): Flow<List<StudyRecord>> = observeStudentScope(
            institutionId, level, semester, college, department, program, academicYear
        ).let { source -> source.map { rows ->
            rows.filter { it.courseName.contains(query, true) || it.courseCode.contains(query, true) }
        } }

        override fun observeDownloadedStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String, studentScopeId: String
        ): Flow<List<StudyRecord>> = observeStudentScope(
            institutionId, level, semester, college, department, program, academicYear
        ).let { source -> source.map { rows -> rows.filter { it.isDownloaded && it.downloadStudentScopeId == studentScopeId } } }

        override suspend fun findById(recordId: Long): StudyRecord? =
            (if (savedRecords.isNotEmpty()) savedRecords else records).firstOrNull { it.id == recordId }

        override suspend fun clearDownload(recordId: Long, studentScopeId: String): Int {
            val index = savedRecords.indexOfFirst {
                it.id == recordId && it.downloadStudentScopeId == studentScopeId
            }
            if (index < 0) return 0
            savedRecords = savedRecords.toMutableList().also {
                it[index] = it[index].copy(
                    downloadId = null,
                    downloadStudentScopeId = null,
                    isDownloaded = false
                )
            }
            return 1
        }

        override suspend fun upsertAll(records: List<StudyRecord>) { savedRecords = records }
        override suspend fun setDownloadId(recordId: Long, institutionId: String, studentScopeId: String, downloadId: Long): Int {
            val index = savedRecords.indexOfFirst { it.id == recordId && it.institutionId == institutionId }
            if (index < 0) return 0
            savedRecords = savedRecords.toMutableList().also { it[index] = it[index].copy(downloadId = downloadId, downloadStudentScopeId = studentScopeId, isDownloaded = false) }
            return 1
        }

        override suspend fun setDownloaded(recordId: Long, institutionId: String, studentScopeId: String, downloaded: Boolean): Int {
            val index = savedRecords.indexOfFirst { it.id == recordId && it.institutionId == institutionId && it.downloadStudentScopeId == studentScopeId }
            if (index < 0) return 0
            savedRecords = savedRecords.toMutableList().also { it[index] = it[index].copy(isDownloaded = downloaded) }
            return 1
        }
        override suspend fun deleteInstitutionRecords(institutionId: String) = Unit
    }

    private fun schoolRecord(grade: String, title: String, downloaded: Boolean = false) = StudyRecord(
        institutionId = "ye-school-صنعاء-صنعاء",
        institutionName = "مدارس صنعاء",
        educationTrack = "مدرسي",
        levelName = grade,
        semesterName = "",
        academicYear = "2026",
        courseCode = title,
        courseName = title,
        programName = "صنعاء",
        isDownloaded = downloaded,
        updatedAtEpochMillis = 1L
    )

    @Test
    fun studentLibraryShowsOnlyMatchingGradeAndSystem() = runBlocking {
        val records = listOf(
            schoolRecord("الثامن الأساسي", "رياضيات"),
            schoolRecord("التاسع الأساسي", "علوم"),
            schoolRecord("الثامن الأساسي", "لغة عربية").copy(programName = "عدن")
        )
        val profile = StudentStudyProfile(
            studentId = "student-library",
            studentName = "طالب",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي"
        )
        val repository = StudyLibraryRepository(FakeStudyRecordDao(records))

        val visible = repository.observeCoursesForStudent(profile).first()
        assertEquals(listOf("رياضيات"), visible.map { it.courseName })
        assertEquals(1, repository.observeCount(StudentExperiencePolicy.resolve(profile)).first())
    }

    @Test
    fun studentLibrarySearchNormalizesArabicDiacriticsAndTatweel() = runBlocking {
        val record = schoolRecord("الثامن الأساسي", "اللُّغَة العَرَبِيَّة")
        val profile = StudentStudyProfile(
            studentId = "student-arabic-search",
            studentName = "طالب",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي"
        )
        val repository = StudyLibraryRepository(FakeStudyRecordDao(listOf(record)))
        assertEquals(
            listOf(record.courseName),
            repository.searchForStudent(profile, "اللغة العربية").first().map { it.courseName }
        )
    }

    @Test
    fun incompleteProfileCannotReadLibraryOrSearchResults() = runBlocking {
        val repository = StudyLibraryRepository(
            FakeStudyRecordDao(listOf(schoolRecord("الثامن الأساسي", "رياضيات")))
        )
        val incomplete = StudentStudyProfile(educationTrack = "مدرسي")
        assertEquals(0, repository.observeCoursesForStudent(incomplete).first().size)
        assertEquals(0, repository.searchForStudent(incomplete, "رياضيات").first().size)
    }
    @Test
    fun downloadIdAndCompletionArePersistedOnlyWithinStudentScope() = runBlocking {
        val dao = FakeStudyRecordDao(emptyList())
        val repository = StudyLibraryRepository(dao)
        val scope = StudentContentScope(
            educationKind = StudentEducationKind.UNIVERSITY,
            studentId = "student-download",
            region = "صنعاء",
            schoolSystem = "",
            schoolName = "",
            institutionId = "ye-univ-sanaa",
            grade = "",
            college = "كلية العلوم",
            department = "قسم الكيمياء",
            program = "الكيمياء",
            level = "المستوى الأول",
            semester = "الفصل الأول",
            academicYear = "2026-2027"
        )
        val policy = StudentExperiencePolicy(
            kind = StudentEducationKind.UNIVERSITY,
            isConfigured = true,
            showSchoolFields = false,
            showUniversityFields = true,
            showInstituteFields = false,
            allowSchoolResources = false,
            allowUniversityResources = true,
            allowInstituteResources = false,
            contentScope = scope
        )
        val record = StudyRecord(
            id = 7L,
            institutionId = "ye-univ-sanaa",
            institutionName = "جامعة صنعاء",
            educationTrack = "جامعي",
            collegeName = "كلية العلوم",
            departmentName = "قسم الكيمياء",
            programName = "الكيمياء",
            levelName = "المستوى الأول",
            semesterName = "الفصل الأول",
            academicYear = "2026-2027",
            courseCode = "CHEM101",
            courseName = "الكيمياء العامة",
            sourceUrl = "https://university.example.edu/course.pdf",
            sourcePublisher = "الجامعة",
            edition = "2026",
            verificationStatus = "SOURCE_CHECKED",
            usageRights = "OPEN_LICENSE",
            updatedAtEpochMillis = 1L
        )
        repository.saveInstitutionRecords(record.institutionId, listOf(record))
        repository.attachDownload(record, policy, 1234L)
        assertEquals(1234L, dao.savedRecords.single().downloadId)
        assertEquals(policy.studentScopeId, dao.savedRecords.single().downloadStudentScopeId)
        repository.markDownloaded(record, policy, true)
        assertTrue(dao.savedRecords.single().isDownloaded)

        val otherScope = policy.copy(contentScope = scope.copy(studentId = "other-student"))
        assertEquals(
            listOf(record.courseName),
            repository.observeDownloaded(policy).first().map { it.courseName }
        )
        assertTrue(repository.observeDownloaded(otherScope).first().isEmpty())
        assertFalse(runCatching { repository.markDownloaded(record, otherScope, true) }.isSuccess)
        repository.markDownloaded(record, policy, false)
        assertTrue(repository.observeDownloaded(policy).first().isEmpty())
        repository.attachDownload(record, otherScope, 5678L)
        assertEquals(otherScope.studentScopeId, dao.savedRecords.single().downloadStudentScopeId)
    }

    @Test
    fun resourceIndexingRequiresTraceableSourceEditionAndRightsMetadata() = runBlocking {
        val dao = FakeStudyRecordDao(emptyList())
        val repository = StudyLibraryRepository(dao)
        val valid = StudyRecord(
            institutionId = "ye-univ-sanaa",
            institutionName = "جامعة صنعاء",
            educationTrack = "جامعي",
            collegeName = "كلية العلوم",
            departmentName = "قسم الكيمياء",
            programName = "الكيمياء",
            levelName = "المستوى الأول",
            semesterName = "الفصل الأول",
            academicYear = "2026-2027",
            courseCode = "CHEM101",
            courseName = "الكيمياء العامة",
            sourceUrl = "https://university.example.edu/course",
            sourcePublisher = "الجامعة",
            edition = "2026",
            verificationStatus = "SOURCE_CHECKED",
            usageRights = "OPEN_LICENSE",
            updatedAtEpochMillis = 1L
        )

        repository.saveInstitutionRecords("ye-univ-sanaa", listOf(valid))
        assertEquals(listOf(valid), dao.savedRecords)

        val invalidRecords = listOf(
            valid.copy(sourceUrl = "http://university.example.edu/course"),
            valid.copy(sourceUrl = "https://user:pass@university.example.edu/course"),
            valid.copy(sourceUrl = "https:///missing-host"),
            valid.copy(sourceUrl = "https://university.example.edu/course#fragment"),
            valid.copy(sourceUrl = "https://university.example.edu:8443/course"),
            valid.copy(sourceUrl = "https://localhost/course"),
            valid.copy(sourceUrl = "https://192.168.1.1/private"),
            valid.copy(sourceUrl = "https://router.local/course"),
            valid.copy(sourcePublisher = ""),
            valid.copy(edition = ""),
            valid.copy(usageRights = "UNLICENSED"),
            valid.copy(verificationStatus = "UNCONFIRMED")
        )
        invalidRecords.forEach { invalid ->
            try {
                repository.saveInstitutionRecords("ye-univ-sanaa", listOf(invalid))
                throw AssertionError("Invalid resource metadata was accepted")
            } catch (_: IllegalArgumentException) {
                // Expected: incomplete provenance or unsafe rights must not enter the index.
            }
        }

        repository.saveInstitutionRecords(
            "ye-univ-sanaa",
            listOf(valid.copy(verificationStatus = "NEEDS_VERIFICATION", courseCode = "CHEM102"))
        )
        try {
            repository.saveInstitutionRecords(
                "ye-univ-sanaa",
                listOf(valid, valid.copy(courseName = "نسخة مكررة"))
            )
            throw AssertionError("Duplicate course edition was accepted")
        } catch (_: IllegalArgumentException) {
            // Expected: duplicate course/edition/semester keys are rejected.
        }

        val sameCodeInAnotherProgram = valid.copy(
            collegeName = "كلية الحاسبات",
            departmentName = "قسم تقنية المعلومات",
            programName = "تقنية المعلومات"
        )
        repository.saveInstitutionRecords(
            "ye-univ-sanaa",
            listOf(valid, sameCodeInAnotherProgram)
        )
        assertEquals(2, dao.savedRecords.size)

        repository.saveInstitutionRecords(
            "ye-univ-sanaa",
            listOf(valid.copy(collegeName = null, departmentName = null))
        )
        assertEquals("", dao.savedRecords.single().collegeName)
        assertEquals("", dao.savedRecords.single().departmentName)
    }

}
