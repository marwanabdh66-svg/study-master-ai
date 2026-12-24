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
        assertEquals("1448/2026-2027", edition?.academicYear)
        assertEquals(YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlan1448, edition?.sourceUrl)
        assertEquals(
            CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            edition?.verification
        )
    }


    @Test
    fun officialElearningBooksChannelIsLinkedForTheCurrent1448Edition() {
        assertEquals(
            "https://t.me/Books_Yemen_new",
            YemenSchoolCurriculumCatalog.sanaaOfficial1448BooksChannel
        )
        assertEquals(
            "https://t.me/Books_Yemen_new/1316",
            YemenSchoolCurriculumCatalog.sanaaOfficial1448BooksAnnouncement
        )
        val edition = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)
        assertEquals("1448/2026-2027", edition?.academicYear)
        assertEquals(
            CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            edition?.verification
        )
    }

    @Test
    fun gradeTwelveSyllabusMirrorIsExplicitlyThirdPartyAndNotAnOfficialHost() {
        val source = YemenSchoolCurriculumCatalog.sanaaGrade12SyllabusMirror1448
        assertTrue(source.startsWith("https://www.scribd.com/document/"))
        assertTrue(source.contains("1092262834"))
        assertFalse(source.contains("moe-ye.net"))
        assertFalse(source.contains("e-learning-moe.edu.ye"))
    }

    @Test
    fun sanaa2025BooksAreKeptAsAnOutdatedArchiveEdition() {
        val archive = YemenSchoolCurriculumCatalog.editions.single {
            it.id == "ye-school-curriculum-sanaa-2025"
        }
        assertEquals("2025", archive.academicYear)
        assertEquals(YemenSchoolCurriculumCatalog.sanaaBooksPortal, archive.sourceUrl)
        assertEquals(CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED, archive.verification)
    }

    @Test
    fun sanaaCurrentYearOfficialSubjectPlansAreLinkedSeparately() {
        assertEquals(
            "https://t.me/yeducation2/8881",
            YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlan1448
        )
        assertEquals(
            "https://t.me/yeducation2/8891",
            YemenSchoolCurriculumCatalog.sanaaDevelopedCurricula1448
        )
        assertEquals("1448هـ / 2026–2027م", YemenSchoolCurriculumCatalog.sanaaCurrentYearLabel)
        assertEquals("2026-10-27", YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlanReleaseDate)
        assertEquals(
            "https://t.me/yeducation2/8877",
            YemenSchoolCurriculumCatalog.sanaaSecondSemesterTeacherPlan1448
        )
        assertTrue(YemenSchoolCurriculumCatalog.integrityIssues().isEmpty())
    }

    @Test
    fun secondSemesterTeacherPlanDoesNotCompleteStudentBookIndex() {
        assertEquals(
            "https://t.me/yeducation2/8877",
            YemenSchoolCurriculumCatalog.sanaaSecondSemesterTeacherPlan1448
        )
        assertEquals(
            CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)?.verification
        )
    }

    @Test
    fun officialSanaaGradeAnnouncementLinksMatchThePublishedGradeOrder() {
        val expected = listOf(
            "https://t.me/yemeneducation2/42096?single",
            "https://t.me/yemeneducation2/42086?single",
            "https://t.me/yemeneducation2/42067?single",
            "https://t.me/yemeneducation2/42040?single",
            "https://t.me/yemeneducation2/42030?single",
            "https://t.me/yemeneducation2/41998?single",
            "https://t.me/yemeneducation2/41991?single",
            "https://t.me/yemeneducation2/41982?single",
            "https://t.me/yemeneducation2/41973?single",
            "https://t.me/yemeneducation2/42184",
            "https://t.me/yemeneducation2/42199?single",
            "https://t.me/yemeneducation2/42210?single"
        )
        assertEquals(
            expected,
            YemenSchoolCurriculumCatalog.archivedGradesFor(SchoolSystem.SANAA).map { it.archiveUrl }
        )
    }

    @Test
    fun currentBookReferenceCountsStayScopedToTheSelectedSanaaGrade() {
        assertEquals(3, YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.SANAA, "التاسع الأساسي"
        ).size)
        assertEquals(3, YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.SANAA, "السابع الأساسي"
        ).size)
        assertTrue(YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.ADEN, "التاسع الأساسي"
        ).isEmpty())
        assertTrue(YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.OTHER, "التاسع الأساسي"
        ).isEmpty())
    }

    @Test
    fun currentSanaaGradesNeverExposeArchived2025BookLinks() {
        assertTrue(YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.SANAA).all { it.archiveUrl == null })
    }

    @Test
    fun eachSanaaArchiveGradeHasItsOwnArchived2025BookLink() {
        val archivedGrades = YemenSchoolCurriculumCatalog.archivedGradesFor(SchoolSystem.SANAA)
        assertEquals(12, archivedGrades.size)
        assertTrue(archivedGrades.all { it.archiveUrl?.startsWith("https://t.me/yemeneducation2/") == true })
        assertEquals(12, archivedGrades.map { it.archiveUrl }.distinct().size)
        assertNull(YemenSchoolCurriculumCatalog.archivedGradeFor(SchoolSystem.ADEN, "الأول الأساسي"))
        assertNull(YemenSchoolCurriculumCatalog.archivedGradeFor(SchoolSystem.SANAA, "صف غير معروف"))
        assertTrue(YemenSchoolCurriculumCatalog.gradesFor(SchoolSystem.ADEN).all { it.archiveUrl == null })
    }

    @Test
    fun adenCurriculumDoesNotFallBackToSanaaBooks() {
        val aden = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)
        assertNotNull(aden)
        assertEquals(YemenSchoolCurriculumCatalog.adenCurriculumPlan2023, aden?.sourceUrl)
        assertEquals("2023-2024", aden?.academicYear)
        assertEquals(CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED, aden?.verification)
        assertTrue(YemenSchoolCurriculumCatalog.subjectsFor(SchoolSystem.ADEN, "الأول الأساسي").isEmpty())
    }


    @Test
    fun aden2026SchoolReadinessNewsIsNotPromotedToCurrentCurriculum() {
        val aden = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)
        assertEquals("2023-2024", aden?.academicYear)
        assertEquals(CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED, aden?.verification)
        assertEquals(
            "https://moe-ye.net/37121",
            YemenSchoolCurriculumCatalog.adenReadiness2026_2027
        )
        assertEquals(
            "https://moe-ye.net/37532",
            YemenSchoolCurriculumCatalog.adenSchoolYearLaunch2026_2027
        )
        assertEquals(
            "https://moe-ye.net/36921",
            YemenSchoolCurriculumCatalog.adenSchoolCalendar2026_2027
        )
        assertEquals(
            "https://media.aden-gov.net/news/2639",
            YemenSchoolCurriculumCatalog.adenCurrentExamReadiness2026_2027
        )
        assertTrue(YemenSchoolCurriculumCatalog.subjectsFor(
            SchoolSystem.ADEN, "الأول الأساسي"
        ).isEmpty())
    }

    @Test
    fun exactSystemAndGradeLookupIsRequired() {
        assertNotNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.SANAA, "الأول الأساسي"))
        assertNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.SANAA, "صف غير معروف"))
        assertNull(YemenSchoolCurriculumCatalog.curriculumFor(SchoolSystem.OTHER, "الأول الأساسي"))
    }

    @Test
    fun studentResourcesCannotCrossSystemsOrGrades() {
        val sanaaKey = SchoolCurriculumKey(
            SchoolSystem.SANAA, "صنعاء", "الأول الأساسي", "الرياضيات",
            "ye-school-curriculum-sanaa-1448", "1448/2026-2027"
        )
        val adenHistoricalKey = SchoolCurriculumKey(
            SchoolSystem.ADEN, "عدن", "الأول الأساسي", "الرياضيات",
            "ye-school-curriculum-aden-2023-2024", "2023-2024"
        )
        assertTrue(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "صنعاء", "الأول الأساسي", sanaaKey
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "صنعاء", "الأول الأساسي",
                sanaaKey.copy(
                    edition = "ye-school-curriculum-sanaa-2025",
                    academicYear = "2025"
                )
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.ADEN, "صنعاء", "الأول الأساسي", sanaaKey
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.SANAA, "صنعاء", "الثاني الأساسي", sanaaKey
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isResourceAllowed(
                SchoolSystem.ADEN, "عدن", "الأول الأساسي", adenHistoricalKey
            )
        )
    }

    @Test
    fun hadhramoutDirectPdfReferencesArePartialScopedAndRightsUnknown() {
        val primary = YemenSchoolCurriculumCatalog.regionalBookFilesFor("حضرموت", "الأول الأساسي")
        val secondary = YemenSchoolCurriculumCatalog.regionalBookFilesFor("حضرموت", "الأول الثانوي")
        val finalYear = YemenSchoolCurriculumCatalog.regionalBookFilesFor("حضرموت", "الثالث الثانوي")
        assertEquals(5, primary.size)
        assertEquals(7, secondary.size)
        assertEquals(6, finalYear.size)
        assertTrue((primary + secondary + finalYear).all {
            it.sourceUrl.startsWith("https://drive.google.com/file/d/") &&
                it.indexUrl == YemenSchoolCurriculumCatalog.hadhramoutSubjectsPortal &&
                it.usageRights == ContentUsageRights.UNKNOWN
        })
        assertTrue(YemenSchoolCurriculumCatalog.regionalBookFilesFor("عدن", "الأول الثانوي").isEmpty())
        assertTrue(YemenSchoolCurriculumCatalog.regionalBookFilesFor("حضرموت", "صف غير معروف").isEmpty())
        assertEquals(18, (primary + secondary + finalYear).map { it.sourceUrl }.distinct().size)
    }

    @Test
    fun hadramoutRegionalPortalIndexesAllTwelveSchoolGrades() {
        assertEquals(12, YemenSchoolCurriculumCatalog.hadhramoutSubjectIndex.size)
        assertTrue(YemenSchoolCurriculumCatalog.hadhramoutSubjectIndex.all {
            it.governorate == "حضرموت" &&
                it.sourceUrl == YemenSchoolCurriculumCatalog.hadhramoutSubjectsPortal &&
                it.verification == CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED &&
                it.subjects.isNotEmpty() && it.listedPdfCount > 0
        })
        assertTrue(YemenSchoolCurriculumCatalog.regionalSubjectsFor(
            "حضرموت", "الأول الثانوي"
        )?.subjects?.contains("الأحياء") == true)
        assertTrue(YemenSchoolCurriculumCatalog.regionalSubjectsFor(
            "عدن", "الأول الثانوي"
        ) == null)
        assertTrue(YemenSchoolCurriculumCatalog.regionalSubjectsFor(
            "حضرموت", "صف غير معروف"
        ) == null)
    }


    @Test
    fun hadhramoutPdfCountsMatchTheTwelveGradePortalListing() {
        assertEquals(
            listOf(8, 7, 8, 9, 11, 11, 14, 15, 15, 26, 32, 25),
            YemenSchoolCurriculumCatalog.hadhramoutSubjectIndex.map { it.listedPdfCount }
        )
        assertTrue(YemenSchoolCurriculumCatalog.hadhramoutSubjectIndex.all {
            it.sourceUrl == YemenSchoolCurriculumCatalog.hadhramoutSubjectsPortal &&
                it.listedPdfCount > 0
        })
    }

    @Test
    fun regionalHadramoutCurriculumDoesNotPretendToBeSanaaOrAdenSystem() {
        assertTrue(YemenSchoolCurriculumCatalog.hadhramoutSubjectIndex.all {
            it.governorate == "حضرموت"
        })
        assertEquals(CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED,
            YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)?.verification)
        assertTrue(YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)?.sourceUrl ==
            YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlan1448)
    }

    @Test
    fun secondaryBookReferencesAreFilteredBySystemAndGrade() {
        val firstSecondary = YemenSchoolCurriculumCatalog.bookReferencesFor(
            SchoolSystem.SANAA, "الأول الثانوي"
        )
        assertTrue(firstSecondary.isNotEmpty())
        assertTrue(firstSecondary.all {
            it.system == SchoolSystem.SANAA &&
                it.grade == "الأول الثانوي" &&
                it.academicYear == "2025"
        })
        assertTrue(firstSecondary.any { it.subject == "الرياضيات" })
        assertTrue(YemenSchoolCurriculumCatalog.bookReferencesFor(
            SchoolSystem.ADEN, "الأول الثانوي"
        ).isEmpty())
        assertTrue(YemenSchoolCurriculumCatalog.bookReferencesFor(
            SchoolSystem.SANAA, "الرابع الأساسي"
        ).isEmpty())
    }

    @Test
    fun officialSecondaryBookIndexContainsAllNineteenListedLinks() {
        assertEquals(19, YemenSchoolCurriculumCatalog.bookReferences.size)
        assertTrue(YemenSchoolCurriculumCatalog.bookReferences.any {
            it.sourceUrl == "https://t.me/yemeneducation2/42280" &&
                it.grade == "الأول الثانوي" && it.subject == "الرياضيات"
        })
    }

    @Test
    fun externalBookLinksDoNotImplyPlatformRedistributionRights() {
        assertTrue(YemenSchoolCurriculumCatalog.bookReferences.isNotEmpty())
        assertTrue(YemenSchoolCurriculumCatalog.bookReferences.all {
            it.usageRights == ContentUsageRights.UNKNOWN &&
                it.sourceUrl.startsWith("https://")
        })
    }

    @Test
    fun curriculumResourceKeyMustMatchSystemRegionGradeAndEdition() {
        val valid = SchoolCurriculumKey(
            schoolSystem = SchoolSystem.SANAA,
            governorate = "صنعاء",
            grade = "الأول الأساسي",
            subject = "الرياضيات",
            edition = "ye-school-curriculum-sanaa-1448",
            academicYear = "1448/2026-2027"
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
        assertFalse(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.SANAA, "صنعاء", "الأول الأساسي",
                valid.copy(academicYear = "2024")
            )
        )
        assertFalse(
            YemenSchoolCurriculumCatalog.isCurriculumKeyAllowed(
                SchoolSystem.OTHER, "صنعاء", "الأول الأساسي", valid
            )
        )
    }

    @Test
    fun eachEditionHasIndependentGradeRecordsAndStableIds() {
        val sanaaId = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.SANAA)?.id
        val adenId = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)?.id
        assertTrue(sanaaId != adenId)
        assertEquals(12, YemenSchoolCurriculumCatalog.gradeEntries.count { it.editionId == sanaaId })
        assertEquals(12, YemenSchoolCurriculumCatalog.gradeEntries.count { it.editionId == "ye-school-curriculum-sanaa-2025" })
        assertEquals(12, YemenSchoolCurriculumCatalog.gradeEntries.count { it.editionId == adenId })
    }

    @Test
    fun catalogIntegrityChecksPass() {
        assertTrue(YemenSchoolCurriculumCatalog.integrityIssues().isEmpty())
    }

    @Test
    fun currentSanaaReferencesAreForAcademicYear1448AndOfficialChannel() {
        assertEquals("https://e-learning-moe.edu.ye/book.php", YemenSchoolCurriculumCatalog.sanaaBooksPortal)
        assertEquals("https://t.me/yemeneducation2/43613", YemenSchoolCurriculumCatalog.sanaaAcademicPlan1448)
        assertEquals("1448هـ / 2026–2027م", YemenSchoolCurriculumCatalog.sanaaCurrentYearLabel)
        assertEquals(11, YemenSchoolCurriculumCatalog.currentSanaaBookReferences.size)
        assertEquals(
            listOf(
                "https://t.me/yeducation2/8784",
                "https://t.me/yeducation2/8785",
                "https://t.me/yeducation2/8786",
                "https://t.me/yeducation2/8787",
                "https://t.me/yeducation2/8788",
                "https://t.me/yeducation2/8789",
                "https://t.me/yeducation2/8790",
                "https://t.me/yeducation2/8791",
                "https://t.me/yemeneducation2/44140",
                "https://t.me/yemeneducation2/44141",
            "https://t.me/yemeneducation2/44142"
            ),
            YemenSchoolCurriculumCatalog.currentSanaaBookReferences.map { it.sourceUrl }
        )
        assertTrue(YemenSchoolCurriculumCatalog.currentSanaaBookReferences.all {
            it.system == SchoolSystem.SANAA &&
                it.academicYear == "1448/2026-2027" &&
                (it.sourceUrl.startsWith("https://t.me/yeducation2/") ||
                    it.sourceUrl.startsWith("https://t.me/yemeneducation2/")) &&
                it.usageRights == ContentUsageRights.UNKNOWN
        })
    }

    @Test
    fun gradeEightIslamicBookAppearsOnlyWithTheLaterOfficialEducationMediaReference() {
        val reference = YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.SANAA, "الثامن الأساسي"
        ).single { it.subject == "التربية الإسلامية" }
        assertEquals("https://t.me/yemeneducation2/44140", reference.sourceUrl)
        assertEquals("1448/2026-2027", reference.academicYear)
        assertEquals(ContentUsageRights.UNKNOWN, reference.usageRights)
    }

    @Test
    fun currentSanaaReferencesAreFilteredByExactGradeAndNeverShownForAden() {
        assertEquals(
            listOf("القراءة"),
            YemenSchoolCurriculumCatalog.currentBookReferencesFor(
                SchoolSystem.SANAA, "الأول الثانوي"
            ).map { it.subject }
        )
        assertTrue(
            YemenSchoolCurriculumCatalog.currentBookReferencesFor(
                SchoolSystem.ADEN, "الأول الثانوي"
            ).isEmpty()
        )
        assertTrue(
            YemenSchoolCurriculumCatalog.currentBookReferencesFor(
                SchoolSystem.SANAA, "صف غير معروف"
            ).isEmpty()
        )
    }



    @Test
    fun officialHistoryCircularLimitsTheTwoNewBooksToSemesterTwo() {
        assertEquals(
            "https://t.me/yeducation2/8875",
            YemenSchoolCurriculumCatalog.sanaaHistorySecondSemesterNotice
        )
        assertEquals(
            listOf("السادس الأساسي", "الأول الثانوي"),
            YemenSchoolCurriculumCatalog.currentSanaaCurriculumNotices.map { it.grade }
        )
        assertTrue(YemenSchoolCurriculumCatalog.currentSanaaCurriculumNotices.all {
            it.system == SchoolSystem.SANAA &&
                it.subject == "التاريخ" &&
                it.semester == "الفصل الدراسي الثاني" &&
                it.sourceDate == "2026-10-21" &&
                it.sourceUrl == YemenSchoolCurriculumCatalog.sanaaHistorySecondSemesterNotice
        })
        assertTrue(YemenSchoolCurriculumCatalog.currentNoticesFor(
            SchoolSystem.SANAA, "السادس الأساسي"
        ).single().noteAr.contains("الفصل الدراسي الثاني"))
        assertTrue(YemenSchoolCurriculumCatalog.currentNoticesFor(
            SchoolSystem.ADEN, "السادس الأساسي"
        ).isEmpty())
        assertTrue(YemenSchoolCurriculumCatalog.currentNoticesFor(
            SchoolSystem.SANAA, "صف غير معروف"
        ).isEmpty())
        assertFalse(YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.SANAA, "السادس الأساسي"
        ).any { it.subject == "التاريخ" })
        assertFalse(YemenSchoolCurriculumCatalog.currentBookReferencesFor(
            SchoolSystem.SANAA, "الأول الثانوي"
        ).any { it.subject == "التاريخ" })
    }


    @Test
    fun adenIndependentBookIndexIsClearlySeparatedFromOfficialCurriculumEvidence() {
        assertEquals(
            "https://yembooks.com/",
            YemenSchoolCurriculumCatalog.adenIndependentBookIndex
        )
        val aden = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)
        assertEquals("2023-2024", aden?.academicYear)
        assertEquals(CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED, aden?.verification)
        assertTrue(YemenSchoolCurriculumCatalog.subjectsFor(
            SchoolSystem.ADEN, "الثاني الثانوي"
        ).isEmpty())
    }

    @Test
    fun adenPrintingEvidenceDoesNotPromoteHistoricalCurriculumToCurrent() {
        assertEquals(
            "https://moe-ye.net/34787",
            YemenSchoolCurriculumCatalog.adenBookPrintingAnnouncement2026
        )
        assertEquals(
            "https://moe-ye.net/37532",
            YemenSchoolCurriculumCatalog.adenSchoolYearLaunch2026_2027
        )
        val aden = YemenSchoolCurriculumCatalog.editionFor(SchoolSystem.ADEN)
        assertEquals("2023-2024", aden?.academicYear)
        assertEquals(
            CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED,
            aden?.verification
        )
        assertTrue(
            YemenSchoolCurriculumCatalog.subjectsFor(
                SchoolSystem.ADEN, "الأول الأساسي"
            ).isEmpty()
        )
    }

}
