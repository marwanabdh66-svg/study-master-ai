package com.studymaster.ai.data.catalog

import org.junit.Assert.*
import org.junit.Test

class ResourcePublicationPolicyTest {
    private fun resource(
        verification: ContentVerification = ContentVerification.OFFICIALLY_VERIFIED,
        rights: ContentUsageRights = ContentUsageRights.UNKNOWN
    ) = EducationResource(
        resourceId = "book-1",
        academicIdentity = AcademicIdentity(
            "sanaa", "جامعة صنعاء", EducationTrack.UNIVERSITY, "صنعاء",
            collegeName = "الهندسة", departmentName = "المدنية",
            programName = "هندسة مدنية", gradeOrLevel = "الأول",
            semester = "الأول", academicYear = "2026-2027"
        ),
        title = "كتاب مقرر",
        resourceType = "PDF",
        sourceName = "الجهة الناشرة",
        sourceUrl = "https://example.org/book.pdf",
        edition = "1448",
        publishedYear = "2026",
        verification = verification,
        usageRights = rights
    )

    @Test fun unknownRightsNeverPermitPlatformDownload() {
        val decision = ResourcePublicationPolicy.evaluate(resource(), "sanaa")
        assertEquals(ResourceVisibility.PRESENTABLE, decision.visibility)
        assertTrue("redistribution_rights_not_granted" in decision.reasons)
    }

    @Test fun explicitOpenLicenseAllowsDownloadWhenOfficialAndInScope() {
        val decision = ResourcePublicationPolicy.evaluate(
            resource(rights = ContentUsageRights.OPEN_LICENSE), "sanaa"
        )
        assertEquals(ResourceVisibility.DOWNLOADABLE, decision.visibility)
    }

    @Test fun sourceCheckedResourceIsDiscoveryOnly() {
        val decision = ResourcePublicationPolicy.evaluate(
            resource(verification = ContentVerification.SOURCE_CHECKED,
                rights = ContentUsageRights.OPEN_LICENSE), "sanaa"
        )
        assertEquals(ResourceVisibility.DISCOVERY_ONLY, decision.visibility)
    }

    @Test fun institutionMismatchAndInsecureUrlsAreHidden() {
        assertEquals(
            ResourceVisibility.HIDDEN,
            ResourcePublicationPolicy.evaluate(resource(), "aden").visibility
        )
        assertEquals(
            ResourceVisibility.HIDDEN,
            ResourcePublicationPolicy.evaluate(resource().copy(sourceUrl = "http://example.org"), "sanaa").visibility
        )
    }

    @Test fun malformedOrUnsafeSourceUrlsAreHiddenBeforePublication() {
        listOf(
            "https://",
            "https:///missing-host",
            "https://user:pass@example.org/book.pdf",
            "https://example.org/book.pdf#page=2",
            "https://example.org:8443/book.pdf",
            "https://localhost/book.pdf",
            "https://router.local/book.pdf",
            "https://intranet/book.pdf",
            "https://2130706433/book.pdf",
            "https://127.0.0.1/book.pdf",
            "https://[::1]/book.pdf",
            "http://example.org/book.pdf"
        ).forEach { url ->
            val decision = ResourcePublicationPolicy.evaluate(
                resource().copy(sourceUrl = url), "sanaa"
            )
            assertEquals("must hide $url", ResourceVisibility.HIDDEN, decision.visibility)
            assertTrue("must explain $url", "secure_source_missing" in decision.reasons)
        }
    }

    @Test fun rejectedResourceIsAlwaysHidden() {
        assertEquals(
            ResourceVisibility.HIDDEN,
            ResourcePublicationPolicy.evaluate(
                resource(ContentVerification.REJECTED, ContentUsageRights.OPEN_LICENSE), "sanaa"
            ).visibility
        )
    }
}
