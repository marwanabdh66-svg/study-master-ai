package com.studymaster.ai.data.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YemenEducationCatalogTest {
    @Test
    fun higherEducationCandidateIdsAreUniqueAndNotMarkedAccredited() {
        val entries = YemenEducationCatalog.higherEducationOptions().filter {
            it.sourceUrl == YemenEducationCatalog.higherEducationDirectorySource
        }
        assertEquals(45, entries.size)
        assertEquals(entries.size, entries.map { it.id }.distinct().size)
        assertTrue(entries.all { it.verificationStatus == "NEEDS_MINISTRY_VERIFICATION" })
    }

    @Test
    fun schoolCatalogContainsAllTwelveGradesAndBothSystems() {
        assertEquals(12, YemenEducationCatalog.schoolGrades.size)
        assertTrue(YemenEducationCatalog.schoolGrades.contains("التاسع الأساسي"))
        assertTrue(YemenEducationCatalog.schoolGrades.contains("الثالث الثانوي"))
        assertEquals("ye-school-صنعاء-صنعاء", YemenEducationCatalog.schoolScopeId("صنعاء", SchoolSystem.SANAA))
        assertEquals("ye-school-عدن-عدن", YemenEducationCatalog.schoolScopeId("عدن", SchoolSystem.ADEN))
    }

    @Test
    fun collegeAndDepartmentListsAreScopedToTheirUniversity() {
        val sanaaColleges = YemenEducationCatalog.collegesFor("ye-univ-sanaa")
        val adenColleges = YemenEducationCatalog.collegesFor("ye-univ-aden")
        assertTrue(sanaaColleges.any { it.nameAr == "كلية العلوم" })
        assertTrue(adenColleges.any { it.nameAr == "كلية الهندسة" })
        assertTrue(YemenEducationCatalog.collegesFor("ye-univ-taiz").any { it.nameAr == "كلية العلوم التطبيقية" })
        assertTrue(YemenEducationCatalog.collegesFor("ye-univ-ibb").any { it.nameAr == "كلية طب الأسنان" })
        assertTrue(YemenEducationCatalog.collegesFor("ye-univ-hadhramout").any { it.nameAr == "كلية الهندسة والبترول" })
        assertEquals(
            YemenEducationCatalog.taizOfficialStudentAffairsSource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-taiz", "كلية العلوم التطبيقية")
        )
        assertEquals(
            YemenEducationCatalog.ibbOfficialUniversitySource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-ibb", "كلية القانون")
        )
        assertEquals(
            YemenEducationCatalog.hadhramoutOfficialUniversitySource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-hadhramout", "كلية التمريض")
        )
        assertTrue(
            YemenEducationCatalog.departmentsFor("ye-univ-taiz", "كلية العلوم الإدارية")
                .containsAll(listOf("قسم المحاسبة", "قسم إدارة الأعمال", "قسم علوم البيانات وتكنولوجيا المعلومات"))
        )
        assertTrue(YemenEducationCatalog.collegesFor("unknown-university").isEmpty())
        assertTrue(
            YemenEducationCatalog.departmentsFor("ye-univ-aden", "كلية الهندسة")
                .contains("قسم الهندسة المدنية")
        )
        assertTrue(
            YemenEducationCatalog.departmentsFor("ye-univ-aden", "كلية الهندسة")
                .contains("قسم الهندسة البحرية")
        )
        assertTrue(
            YemenEducationCatalog.departmentsFor("ye-univ-aden", "كلية العلوم")
                .containsAll(listOf("قسم علوم الحياة", "قسم الكيمياء", "قسم الفيزياء", "قسم الرياضيات"))
        )
        assertTrue(
            YemenEducationCatalog.departmentsFor("ye-univ-aden", "كلية الآداب")
                .contains("قسم الدراسات الإسلامية وعلوم القرآن")
        )
        assertEquals(
            YemenEducationCatalog.adenScienceDepartmentsSource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-aden", "كلية العلوم")
        )
        assertEquals(
            YemenEducationCatalog.adenArtsDepartmentsSource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-aden", "كلية الآداب")
        )
        assertEquals(
            YemenEducationCatalog.sanaaScienceDepartmentsSource,
            YemenEducationCatalog.collegeSourceFor("ye-univ-sanaa", "كلية العلوم")
        )
        assertTrue(YemenEducationCatalog.collegeSourceFor("ye-univ-taiz", "كلية غير موجودة") == null)
    }

    @Test
    fun specializationsAreReturnedOnlyForKnownAcademicBranches() {
        assertTrue(
            YemenEducationCatalog.programsFor(
                "ye-univ-aden",
                "كلية الهندسة",
                "قسم الهندسة المدنية"
            ).contains("الهندسة المدنية")
        )
        assertTrue(
            YemenEducationCatalog.programsFor(
                "ye-univ-sanaa",
                "كلية العلوم",
                "قسم الكيمياء"
            ).contains("الكيمياء")
        )
        assertTrue(
            YemenEducationCatalog.programsFor(
                "ye-univ-taiz",
                "كلية العلوم",
                "قسم الكيمياء"
            ).isEmpty()
        )
    }

    @Test
    fun sourceBackedProgramsStayScopedToTheirUniversityAndCollege() {
        val taiz = YemenEducationCatalog.programsFor(
            "ye-univ-taiz", "كلية الطب والعلوم الصحية", ""
        )
        assertTrue(taiz.containsAll(listOf(
            "الطب العام والجراحة", "طب وجراحة الفم والأسنان", "الصيدلة",
            "المختبرات الطبية", "التمريض العالي"
        )))
        val ibb = YemenEducationCatalog.programsFor(
            "ye-univ-ibb", "كلية الطب والعلوم الصحية", ""
        )
        assertTrue(ibb.containsAll(listOf(
            "الطب البشري", "المختبرات الطبية", "التغذية السريرية والحميات"
        )))
        assertTrue(
            YemenEducationCatalog.programsFor("ye-univ-taiz", "كلية العلوم الإدارية", "")
                .isEmpty()
        )
        val reference = YemenEducationCatalog.programReferenceFor(
            "ye-univ-taiz", "كلية الطب والعلوم الصحية", "الطب العام والجراحة"
        )
        assertEquals("قبول 2026/2027", reference?.academicYearLabel)
        assertEquals(YemenEducationCatalog.taizOfficialStudentAffairsSource, reference?.sourceUrl)
        assertTrue(
            YemenEducationCatalog.programReferenceFor(
                "ye-univ-ibb", "كلية الطب والعلوم الصحية", "برنامج غير موجود"
            ) == null
        )
    }

    @Test
    fun officialUniversityCoursesAreStrictlyScopedToTheSelectedStudentPath() {
        val firstSemester = AcademicCourseCatalog.coursesFor(
            "ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 1", "الفصل الأول"
        )
        assertEquals(8, firstSemester.size)
        assertTrue(firstSemester.any { it.courseCode == "ACC 115" && it.creditHours == 3 })
        val secondSemester = AcademicCourseCatalog.coursesFor(
            "ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 1", "الفصل الثاني"
        )
        assertEquals(7, secondSemester.size)
        val fourthYearSecond = AcademicCourseCatalog.coursesFor(
            "ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 4", "الفصل الثاني"
        )
        assertEquals(5, fourthYearSecond.size)
        assertTrue(fourthYearSecond.any { it.courseCode == "ADM 425" && it.creditHours == 2 })
        assertEquals(49, AcademicCourseCatalog.allReferences().size)
        assertTrue(AcademicCourseCatalog.coursesFor(
            "ye-univ-taiz", "كلية العلوم الإدارية", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 1", "الفصل الأول"
        ).isEmpty())
        assertTrue(AcademicCourseCatalog.coursesFor(
            "ye-univ-hadhramout", "كلية القانون", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 1", "الفصل الأول"
        ).isEmpty())
        assertTrue(AcademicCourseCatalog.coursesFor(
            "ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال",
            "إدارة الأعمال", "المستوى 2", "الفصل الأول"
        ).isEmpty())
        assertTrue(firstSemester.all {
            it.sourceUrl == AcademicCourseCatalog.hadhramoutBusinessAdministrationSource
        })
    }

    @Test
    fun publicUniversityDirectoryEntriesHaveExplicitVerificationAndSource() {
        val ids = listOf(
            "ye-univ-aden", "ye-univ-hadhramout", "ye-univ-taiz", "ye-univ-saba",
            "ye-univ-seiyun", "ye-univ-shabwa", "ye-univ-abyan", "ye-univ-lahj",
            "ye-univ-al-mahrah"
        )
        ids.forEach { id ->
            val institution = YemenEducationCatalog.institutionById(id)
            assertEquals("MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", institution?.verificationStatus)
            assertTrue(YemenEducationCatalog.institutionSourceFor(id)?.startsWith("https://") == true)
        }
    }

    @Test
    fun unlistedHigherEducationInstitutionCanUseClearlyProvisionalScope() {
        val provisional = YemenEducationCatalog.provisionalHigherEducationId("جامعة افتراضية")
        assertTrue(provisional.startsWith("ye-higher-education-user-"))
        assertTrue(YemenEducationCatalog.isHigherEducationInstitution(provisional))
    }

    @Test
    fun instituteCandidatesRemainMarkedAsHistorical() {
        val institutes = YemenEducationCatalog.institutionOptions(InstitutionType.INSTITUTE)
        val historical = institutes.filter {
            it.verificationStatus == "HISTORICAL_CANDIDATE_NEEDS_CURRENT_CONFIRMATION"
        }
        assertTrue(historical.isNotEmpty())
        assertTrue(historical.all { it.sourceUrl == YemenEducationCatalog.instituteHistoricalSource })
    }
    @Test
    fun directorySearchNormalizesArabicAndReturnsOnlyRealCatalogEntries() {
        val results = YemenEducationCatalog.searchInstitutions("جامِعة صنعاء")
        assertEquals(listOf("ye-univ-sanaa"), results.map { it.id })
        assertTrue(YemenEducationCatalog.searchInstitutions("لا توجد جامعة").isEmpty())
        assertTrue(YemenEducationCatalog.searchInstitutions("   ").isEmpty())
    }

    @Test
    fun directoryFiltersByGovernorateAndInstitutionType() {
        val adenUniversities = YemenEducationCatalog.institutionsInRegion("عدن", InstitutionType.UNIVERSITY)
        assertTrue(adenUniversities.any { it.id == "ye-univ-aden" })
        assertTrue(adenUniversities.all { it.type == InstitutionType.UNIVERSITY })
        assertEquals(
            "مدرجة في دليل وزارة التعليم العالي؛ الإدراج لا يثبت الاعتماد البرامجي أو استمرار تشغيل كل برنامج.",
            YemenEducationCatalog.institutionVerificationMessageAr("ye-univ-seiyun")
        )
        assertEquals(
            YemenEducationCatalog.ministryPublicUniversitiesSource,
            YemenEducationCatalog.institutionSourceFor("ye-univ-seiyun")
        )
        assertTrue(YemenEducationCatalog.institutionVerificationMessageAr("unknown-id") == null)
        assertTrue(YemenEducationCatalog.institutionsInRegion("منطقة غير موجودة").isEmpty())
        assertTrue(
            YemenEducationCatalog.searchInstitutions("جامعة", InstitutionType.UNIVERSITY, "عدن")
                .all { it.regionAr == "عدن" && it.type == InstitutionType.UNIVERSITY }
        )
    }

    @Test
    fun catalogIntegrityChecksPassForBundledDirectory() {
        assertTrue(YemenEducationCatalog.catalogIntegrityIssues().isEmpty())
        assertTrue(YemenEducationCatalog.isKnownGovernorate("أَمَانَة العَاصِمَة"))
        assertFalse(YemenEducationCatalog.isKnownGovernorate("مدينة غير يمنية"))
    }

    @Test
    fun canonicalInstitutionLookupAcceptsArabicDiacritics() {
        assertEquals("ye-univ-sanaa", YemenEducationCatalog.canonicalInstitutionId("جَامِعَة صَنْعَاء"))
        assertEquals("ye-univ-aden", YemenEducationCatalog.canonicalInstitutionId("جامعة عَدَن"))
    }

    @Test
    fun schoolIdentityIsScopedToSchoolRegionAndEducationSystem() {
        val first = YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.SANAA, "مدرسة النور")
        val sameAfterNormalization = YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.SANAA, "مَدْرَسَة النور")
        val otherSchool = YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.SANAA, "مدرسة الأمل")
        val otherSystem = YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.ADEN, "مدرسة النور")
        assertEquals(first, sameAfterNormalization)
        assertTrue(first != otherSchool)
        assertTrue(first != otherSystem)
    }

    @Test
    fun schoolIdentityRejectsInvalidRegionSystemAndName() {
        assertTrue(runCatching { YemenEducationCatalog.schoolInstitutionId("غير معروفة", SchoolSystem.SANAA, "مدرسة") }.isFailure)
        assertTrue(runCatching { YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.OTHER, "مدرسة") }.isFailure)
        assertTrue(runCatching { YemenEducationCatalog.schoolInstitutionId("صنعاء", SchoolSystem.SANAA, " ") }.isFailure)
    }

    @Test
    fun ministryDirectoryEntriesKeepTheirSourceAndProvisionalVerificationStatus() {
        val ministryEntries = YemenEducationCatalog.higherEducationOptions().filter {
            it.verificationStatus == "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION"
        }
        assertTrue(ministryEntries.size >= 20)
        assertTrue(ministryEntries.all {
            it.sourceUrl == YemenEducationCatalog.ministryPublicUniversitiesSource ||
                it.sourceUrl == YemenEducationCatalog.ministryPrivateUniversitiesSource ||
                it.sourceUrl == YemenEducationCatalog.ministryCommunityCollegesSource
        })
        assertTrue(ministryEntries.any { it.id == "ye-univ-shabwa" })
        assertTrue(ministryEntries.any { it.id == "ye-univ-al-adel" })
    }

    @Test
    fun governmentTechnicalInstitutesComeFromAdmissionPortalWithCautiousStatus() {
        val entries = YemenEducationCatalog.institutionOptions(InstitutionType.INSTITUTE).filter {
            it.verificationStatus == "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION"
        }
        assertTrue(entries.size >= 40)
        assertTrue(entries.all { it.sourceUrl == YemenEducationCatalog.technicalInstituteDirectorySource })
        assertTrue(entries.any { it.id == "ye-institute-dhahban-industrial" })
        assertTrue(entries.any { it.id == "ye-institute-saada-commercial" })
    }

    @Test
    fun ministryCommunityCollegeEntryHasItsOwnSourceAndStableIdentity() {
        val college = YemenEducationCatalog.institutionById("ye-college-community-seiyun")
        assertEquals("كلية المجتمع سيئون", college?.nameAr)
        assertEquals(InstitutionType.COLLEGE, college?.type)
        assertEquals(YemenEducationCatalog.ministryCommunityCollegesSource, college?.sourceUrl)
    }

    @Test
    fun schoolDirectoryCandidatesAreSearchableAndRemainUnverified() {
        val schools = YemenEducationCatalog.searchInstitutions(
            "الأمجاد",
            InstitutionType.SCHOOL,
            "أمانة العاصمة"
        )
        assertTrue(schools.any { it.id == "ye-school-al-amjad-national" })
        assertTrue(schools.all {
            it.verificationStatus == "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION" &&
                it.sourceUrl == YemenEducationCatalog.educationWatchSchoolDirectorySource
        })
        assertTrue(YemenEducationCatalog.searchInstitutions("أمشة", InstitutionType.SCHOOL, "عدن").isEmpty())
    }

}
