package com.studymaster.ai.data.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YemenSchoolCurriculumCatalogTest {
    @Test
    fun eachSchoolSystemHasItsOwnTwelveGradeIndex() {
        assertEquals(12, YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.SANAA).size)
        assertEquals(12, YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.ADEN).size)
        assertEquals(0, YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.OTHER).size)
    }

    @Test
    fun sanaaEditionIsTiedToItsOfficialBooksPortalAndYearAnnouncement() {
        val edition = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)
        assertNotNull(edition)
        assertEquals("2025", edition?.academicYear)
        assertEquals(YemenSchoolCurriculumCatalog.sanaaBooksPortal, edition?.sourceUrl)
        assertEquals(
            CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            edition?.verification
        )
    }

    @Test
    fun eachSanaaGradeHasItsOwnOfficial2025AnnouncementLink() {
        val sanaaGrades = YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.SANAA)
        assertTrue(sanaaGrades.all { it.announcementUrl?.startsWith("https://t.me/yemeneducation2/") == true })
        assertEquals(12, sanaaGrades.map { it.announcementUrl }.distinct().size)
        assertTrue(YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.ADEN).all { it.announcementUrl == null })
    }

    @Test
    fun adenCurriculumDoesNotFallBackToSanaaBooks() {
        val aden = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)
        assertNotNull(aden)
        assertNull(aden?.sourceUrl)
        assertEquals(CurriculumVerification.OFFICIAL_SOURCE_PENDING, aden?.verification)
        assertTrue(YemenSchoolCurriculumCatalog.subjectsFor(SchoolSystem.ADEN, "الأول الأساسي").isEmpty())
    }

    @Test
    fun exactSystemAndGradeLookupIsRequired() {
        assertNotNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.SANAA, "الأول الأساسي"))
        assertNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.SANAA, "صف غير معروف"))
        assertNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.OTHER, "الأول الأساسي"))
    }

    @Test
    fun studentResourcesCannotCrossSystemsOrGrades() {
        assertTrue(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "الأول الأساسي", SchoolSystem.SANAA, "الأول الأساسي"
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "الأول الأساسي", SchoolSystem.ADEN, "الأول الأساسي"
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "الأول الأساسي", SchoolSystem.SANAA, "الثاني الأساسي"
            )
        )
    }

    @Test
    fun curriculumResourceKeyMustMatchSystemRegionGradeAndEdition() {
        val valid = SchoolCurriculumKey(
            schoolSystem = SchoolSystem.SANAA,
            governorate = "صنعاء",
            grade = "الأول الأساسي",
            subject = "الرياضيات",
            edition = "ye-school-curriculum-sanaa-2025",
            academicYear = "2025"
        )
        assertTrue(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.SANAA, "صنعاء", "الأول الأساسي", valid
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.ADEN, "صنعاء", "الأول الأساسي", valid
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.SANAA, "عدن", "الأول الأساسي", valid
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.SANAA, "صنعاء", "الثاني الأساسي", valid
            )
        )
    }

    @Test
    fun eachEditionHasIndependentGradeRecordsAndStableIds() {
        val sanaaId = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)?.id
        val adenId = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)?.id
        assertTrue(sanaaId != adenId)
        assertEquals(12, YemenSchoolCurriculumCatalog.gradeEntries.count { it.editionId == sanaaId })
        assertEquals(12, YemenSchoolCurriculumCatalog.gradeEntries.count { it.editionId == adenId })
    }

    @Test
    fun catalogIntegrityChecksPass() {
        assertTrue(YemenSchoolCurriculumCatalog.integrityIssues().isEmpty())
    }
}
