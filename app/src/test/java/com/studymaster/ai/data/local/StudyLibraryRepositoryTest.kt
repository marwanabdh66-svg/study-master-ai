package com.studymaster.ai.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyLibraryRepositoryTest {
    private class FakeStudyRecordDao(private val records: List<StudyRecord>) : StudyRecordDao {
        override fun observeInstitutionRecords(institutionId: String): Flow<List<StudyRecord>> =
            flowOf(records.filter { it.institutionId == institutionId })

        override fun observeStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String
        ): Flow<List<StudyRecord>> = flowOf(records.filter {
            it.institutionId == institutionId && it.levelName == level &&
                it.semesterName == semester && (it.collegeName ?: "") == college &&
                (it.departmentName ?: "") == department && (it.programName ?: "") == program &&
                (academicYear.isBlank() || it.academicYear == academicYear)
        })

        override fun searchStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String, query: String
        ): Flow<List<StudyRecord>> = observeStudentScope(
            institutionId, level, semester, college, department, program, academicYear
        ).let { source -> kotlinx.coroutines.flow.map(source) { rows ->
            rows.filter { it.courseName.contains(query, true) || it.courseCode.contains(query, true) }
        } }

        override fun observeDownloadedStudentScope(
            institutionId: String, level: String, semester: String, college: String,
            department: String, program: String, academicYear: String
        ): Flow<List<StudyRecord>> = observeStudentScope(
            institutionId, level, semester, college, department, program, academicYear
        ).let { source -> kotlinx.coroutines.flow.map(source) { rows -> rows.filter { it.isDownloaded } } }

        override fun observeSemester(institutionId: String, level: String, semester: String): Flow<List<StudyRecord>> =
            flowOf(records.filter {
                it.institutionId == institutionId && it.levelName == level && it.semesterName == semester
            })

        override fun searchInstitution(institutionId: String, query: String): Flow<List<StudyRecord>> =
            flowOf(records.filter {
                it.institutionId == institutionId &&
                    (it.courseName.contains(query, true) || it.courseCode.contains(query, true))
            })

        override fun observeDownloaded(institutionId: String): Flow<List<StudyRecord>> =
            flowOf(records.filter { it.institutionId == institutionId && it.isDownloaded })

        override fun observeInstitutionCount(institutionId: String): Flow<Int> =
            flowOf(records.count { it.institutionId == institutionId })

        override suspend fun upsertAll(records: List<StudyRecord>) = Unit
        override suspend fun setDownloaded(recordId: Long, institutionId: String, downloaded: Boolean): Int = 0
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
    fun incompleteProfileCannotReadLibraryOrSearchResults() = runBlocking {
        val repository = StudyLibraryRepository(
            FakeStudyRecordDao(listOf(schoolRecord("الثامن الأساسي", "رياضيات")))
        )
        val incomplete = StudentStudyProfile(educationTrack = "مدرسي")
        assertEquals(0, repository.observeCoursesForStudent(incomplete).first().size)
        assertEquals(0, repository.searchForStudent(incomplete, "رياضيات").first().size)
    }
}
