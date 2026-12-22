package com.studymaster.ai.data.catalog

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EducationResourceTest {
    private fun resource(
        verification: ContentVerification = ContentVerification.UNVERIFIED,
        rights: ContentUsageRights = ContentUsageRights.UNKNOWN
    ) = EducationResource(
        resourceId = "resource-1",
        academicIdentity = AcademicIdentity(
            institutionId = "ye-univ-sanaa",
            institutionName = "جامعة صنعاء",
            track = EducationTrack.UNIVERSITY,
            regionName = "أمانة العاصمة",
            collegeName = "كلية اختبار",
            gradeOrLevel = "المستوى الأول",
            semester = "الفصل الأول",
            academicYear = "2026/2027"
        ),
        title = "مقرر تجريبي",
        resourceType = "BOOK",
        sourceName = "جهة النشر",
        sourceUrl = "https://example.org/resource",
        edition = "الطبعة الأولى",
        publishedYear = "2026",
        verification = verification,
        usageRights = rights
    )

    @Test
    fun unknownResourceCannotBePresentedAsOfficial() {
        assertFalse(resource().canBePresentedAsOfficial())
    }

    @Test
    fun officialStatusRequiresSourceAndEdition() {
        assertTrue(resource(ContentVerification.OFFICIALLY_VERIFIED).canBePresentedAsOfficial())
    }

    @Test
    fun unknownRightsDoNotAllowPlatformDownload() {
        assertFalse(resource(rights = ContentUsageRights.UNKNOWN).canBeDownloadedByPlatform())
    }

    @Test
    fun permissionGrantedAllowsDownload() {
        assertTrue(resource(rights = ContentUsageRights.PERMISSION_GRANTED).canBeDownloadedByPlatform())
    }

    @Test
    fun institutionIdentityMustMatchExactly() {
        assertTrue(resource().belongsTo("ye-univ-sanaa"))
        assertFalse(resource().belongsTo("ye-univ-aden"))
    }
}
