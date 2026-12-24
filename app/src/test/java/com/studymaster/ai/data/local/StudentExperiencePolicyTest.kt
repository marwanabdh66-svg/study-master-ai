package com.studymaster.ai.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentExperiencePolicyTest {
    @Test
    fun middleSchoolProfileOnlyAllowsSchoolResources() {
        val profile = StudentStudyProfile(
            studentId = "student-school-1",
            studentName = "طالب تجريبي",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي"
        )

        val policy = StudentExperiencePolicy.resolve(profile)

        assertTrue(policy.isConfigured)
        assertTrue(policy.allows(StudentEducationKind.SCHOOL))
        assertFalse(policy.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(policy.allows(StudentEducationKind.INSTITUTE))
        assertFalse(policy.showUniversityFields)
    }

    @Test
    fun universityProfileOnlyAllowsUniversityResources() {
        val profile = StudentStudyProfile(
            studentId = "student-university-1",
            studentName = "طالب جامعي",
            studentAge = "20",
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "الطب",
            department = "الطب البشري",
            program = "طب عام",
            level = "الأول",
            semester = "الأول"
        )

        val policy = StudentExperiencePolicy.resolve(profile)

        assertTrue(policy.isConfigured)
        assertTrue(policy.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(policy.allows(StudentEducationKind.SCHOOL))
        assertFalse(policy.allows(StudentEducationKind.INSTITUTE))
        assertTrue(policy.showUniversityFields)
    }

    @Test
    fun policyOwnsOnlyItsExactStudentAndInstitutionScope() {
        val profile = StudentStudyProfile(
            studentId = "scope-owner",
            studentName = "طالب",
            studentAge = "20",
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "كلية العلوم",
            department = "قسم الكيمياء",
            program = "الكيمياء",
            level = "الأول",
            semester = "الفصل الأول"
        )
        val policy = StudentExperiencePolicy.resolve(profile)
        assertTrue(policy.ownsStudentScope(policy.studentScopeId))
        assertTrue(policy.ownsInstitutionScope(policy.studentScopeId, "ye-univ-sanaa"))
        assertFalse(policy.ownsStudentScope("another-student-scope"))
        assertFalse(policy.ownsInstitutionScope(policy.studentScopeId, "ye-univ-aden"))
        assertFalse(StudentExperiencePolicy.resolve(StudentStudyProfile()).ownsStudentScope(policy.studentScopeId))
    }

    @Test
    fun universityScopeChangesAcrossInstitutionCollegeDepartmentAndSemester() {
        val base = StudentStudyProfile(
            studentId = "scope-dimensions",
            studentName = "طالب",
            studentAge = "20",
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "كلية العلوم",
            department = "قسم الكيمياء",
            program = "الكيمياء",
            level = "الأول",
            semester = "الفصل الأول"
        )
        val baseScope = StudentExperiencePolicy.resolve(base).studentScopeId
        val changed = listOf(
            base.copy(institutionId = "ye-univ-aden"),
            base.copy(college = "كلية الطب"),
            base.copy(department = "قسم آخر"),
            base.copy(program = "برنامج آخر"),
            base.copy(level = "الثاني"),
            base.copy(semester = "الفصل الثاني"),
            base.copy(academicYear = "2027")
        )
        changed.forEach { candidate ->
            assertFalse(baseScope == StudentExperiencePolicy.resolve(candidate).studentScopeId)
        }
    }

    @Test
    fun invalidStudentAgeDoesNotEnableAnyAcademicTrack() {
        val invalidAge = StudentStudyProfile(
            studentId = "student-invalid-age",
            studentName = "طالب",
            studentAge = "101",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي"
        )
        assertFalse(StudentExperiencePolicy.resolve(invalidAge).isConfigured)
        assertFalse(StudentExperiencePolicy.resolve(invalidAge.copy(studentAge = "abc")).isConfigured)
        assertTrue(StudentExperiencePolicy.resolve(invalidAge.copy(studentAge = "15")).isConfigured)
        assertTrue(StudentExperiencePolicy.resolve(invalidAge.copy(studentAge = "١٥")).isConfigured)
        assertTrue(StudentExperiencePolicy.resolve(invalidAge.copy(studentAge = "۱۵")).isConfigured)
    }

    @Test
    fun incompleteOrUnknownProfileIsNotConfigured() {
        val incompleteSchool = StudentExperiencePolicy.resolve(
            StudentStudyProfile(educationTrack = "مدرسي", grade = "التاسع الأساسي")
        )
        val unknown = StudentExperiencePolicy.resolve(StudentStudyProfile())

        assertFalse(incompleteSchool.isConfigured)
        assertFalse(incompleteSchool.allows(StudentEducationKind.UNIVERSITY))
        assertFalse(unknown.isConfigured)
        assertFalse(unknown.allows(StudentEducationKind.SCHOOL))
    }

    @Test
    fun universityProfileWithoutSemesterIsNotConfigured() {
        val profile = StudentStudyProfile(
            studentId = "student-incomplete-university",
            studentName = "طالب جامعي",
            studentAge = "20",
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "الطب",
            department = "الطب البشري",
            program = "طب عام",
            level = "الأول"
        )
        assertFalse(StudentExperiencePolicy.resolve(profile).isConfigured)
    }

    @Test
    fun instituteProfileDoesNotEnableSchoolOrUniversityResources() {
        val profile = StudentStudyProfile(
            studentId = "student-institute-1",
            studentName = "متدرب",
            studentAge = "19",
            educationTrack = "معهد",
            institutionId = "ye-institute-user-معهد-تجريبي",
            institutionName = "معهد تجريبي",
            program = "شبكات",
            level = "الأول"
        )
        val policy = StudentExperiencePolicy.resolve(profile)
        assertTrue(policy.isConfigured)
        assertTrue(policy.allows(StudentEducationKind.INSTITUTE))
        assertFalse(policy.allows(StudentEducationKind.SCHOOL))
        assertFalse(policy.allows(StudentEducationKind.UNIVERSITY))
    }

    @Test
    fun instituteResourceMustMatchInstituteProgramAndLevel() {
        val profile = StudentStudyProfile(
            studentId = "student-institute-resource",
            studentName = "متدرب",
            studentAge = "19",
            educationTrack = "معهد",
            institutionId = "ye-institute-user-معهد-تجريبي",
            institutionName = "معهد تجريبي",
            program = "شبكات",
            level = "المستوى 1"
        )
        val policy = StudentExperiencePolicy.resolve(profile)
        val resource = StudyRecord(
            institutionId = profile.institutionId,
            institutionName = profile.institutionName,
            educationTrack = "معهد",
            programName = "شبكات",
            levelName = "المستوى 1",
            semesterName = "",
            academicYear = "2026",
            courseCode = "NET101",
            courseName = "أساسيات الشبكات",
            updatedAtEpochMillis = 1L
        )
        assertTrue(policy.allows(resource))
        assertFalse(policy.allows(resource.copy(programName = "محاسبة")))
        assertFalse(policy.allows(resource.copy(levelName = "المستوى 2")))
    }

    @Test
    fun academicScopeChangesWhenStudentChangesGradeOrDepartment() {
        val base = StudentStudyProfile(
            studentId = "student-scope-test",
            studentName = "طالب",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي"
        )
        val first = StudentExperiencePolicy.resolve(base).studentScopeId
        val nextGrade = StudentExperiencePolicy.resolve(base.copy(grade = "التاسع الأساسي")).studentScopeId
        val anotherStudent = StudentExperiencePolicy.resolve(base.copy(studentId = "student-scope-other")).studentScopeId
        val anotherSchool = StudentExperiencePolicy.resolve(base.copy(schoolName = "مدرسة أخرى")).studentScopeId
        assertTrue(first.isNotBlank())
        assertFalse(first == nextGrade)
        assertFalse(first == anotherStudent)
        assertFalse(first == anotherSchool)
        assertFalse(StudentExperiencePolicy.resolve(base.copy(schoolName = "")).isConfigured)
    }

    @Test
    fun schoolResourcesMustMatchSchoolScopeGradeAndSystem() {
        val profile = StudentStudyProfile(
            studentId = "student-school-resources",
            studentName = "طالب تجريبي",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة تجريبية",
            institutionId = "ye-school-صنعاء-صنعاء",
            grade = "الثامن الأساسي",
            academicYear = "2026"
        )
        val policy = StudentExperiencePolicy.resolve(profile)
        fun resource(grade: String, system: String) = StudyRecord(
            institutionId = profile.institutionId,
            institutionName = "مدارس صنعاء",
            educationTrack = "مدرسي",
            levelName = grade,
            semesterName = "",
            academicYear = "2026",
            courseCode = "AR-01",
            courseName = "اللغة العربية",
            programName = system,
            updatedAtEpochMillis = 1L
        )

        assertTrue(policy.allows(resource("الثامن الأساسي", "صنعاء")))
        assertFalse(policy.allows(resource("الأول الثانوي", "صنعاء")))
        assertFalse(policy.allows(resource("الثامن الأساسي", "عدن")))
        assertFalse(policy.allows(resource("الثامن الأساسي", "صنعاء").copy(academicYear = "2025")))
    }

    @Test
    fun universityResourcesMustMatchInstitutionLevelAndSemester() {
        val profile = StudentStudyProfile(
            studentId = "student-university-resources",
            studentName = "طالب جامعي",
            studentAge = "20",
            educationTrack = "جامعي",
            institutionId = "ye-univ-sanaa",
            college = "الطب",
            department = "الطب البشري",
            program = "طب عام",
            level = "الأول",
            semester = "الأول"
        )
        val policy = StudentExperiencePolicy.resolve(profile)
        val matching = StudyRecord(
            institutionId = "ye-univ-sanaa",
            institutionName = "جامعة صنعاء",
            educationTrack = "جامعي",
            collegeName = "الطب",
            departmentName = "الطب البشري",
            programName = "طب عام",
            levelName = "الأول",
            semesterName = "الأول",
            academicYear = "2026",
            courseCode = "MED101",
            courseName = "أحياء",
            updatedAtEpochMillis = 1L
        )
        val wrongInstitution = matching.copy(institutionId = "ye-univ-aden")
        val wrongLevel = matching.copy(levelName = "الثاني")
        val wrongDepartment = matching.copy(departmentName = "قسم آخر")
        val wrongProgram = matching.copy(programName = "برنامج آخر")

        assertTrue(policy.allows(matching))
        assertFalse(policy.allows(wrongInstitution))
        assertFalse(policy.allows(wrongLevel))
        assertFalse(policy.allows(wrongDepartment))
        assertFalse(policy.allows(wrongProgram))
    }

    @Test
    fun schoolSpecificInstitutionIdentityIsAcceptedAndSeparatesSchools() {
        val base = StudentStudyProfile(
            studentId = "school-identity-student",
            studentName = "طالب",
            studentAge = "15",
            educationTrack = "مدرسي",
            region = "صنعاء",
            schoolSystem = "صنعاء",
            schoolName = "مدرسة النور",
            institutionId = com.studymaster.ai.data.catalog.YemenEducationCatalog.schoolInstitutionId(
                "صنعاء",
                com.studymaster.ai.data.catalog.SchoolSystem.SANAA,
                "مدرسة النور"
            ),
            grade = "الثامن الأساسي"
        )
        val otherSchool = base.copy(
            schoolName = "مدرسة الأمل",
            institutionId = com.studymaster.ai.data.catalog.YemenEducationCatalog.schoolInstitutionId(
                "صنعاء",
                com.studymaster.ai.data.catalog.SchoolSystem.SANAA,
                "مدرسة الأمل"
            )
        )
        val basePolicy = StudentExperiencePolicy.resolve(base)
        val otherPolicy = StudentExperiencePolicy.resolve(otherSchool)
        assertTrue(basePolicy.isConfigured)
        assertTrue(otherPolicy.isConfigured)
        assertFalse(basePolicy.contentScope.institutionId == otherPolicy.contentScope.institutionId)
        assertFalse(basePolicy.studentScopeId == otherPolicy.studentScopeId)
    }

}
