package com.studymaster.ai.data.catalog

/**
 * School curriculum index, isolated by the student's education system.
 *
 * A grade being present in this index does not mean its books or subject plan
 * have been fully verified. Each edition carries its own source and status.
 */
enum class CurriculumVerification {
    OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
    OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED,
    OFFICIAL_PUBLISHED_OUTDATED,
    OFFICIAL_SOURCE_PENDING
}

data class SchoolCurriculumEdition(
    val id: String,
    val system: SchoolSystem,
    val academicYear: String,
    val publisherLabelAr: String,
    val sourceUrl: String?,
    val verification: CurriculumVerification,
    val noteAr: String
)

data class SchoolGradeCurriculum(
    val editionId: String,
    val grade: String,
    val gradeOrder: Int,
    val subjects: List<String> = emptyList(),
    val subjectIndexComplete: Boolean = false,
    /** Link to the 2025 archive only; it is not a current-year curriculum link. */
    val archiveUrl: String? = null
)

data class SchoolCurriculumMatch(
    val edition: SchoolCurriculumEdition,
    val grade: SchoolGradeCurriculum
)

data class SchoolBookReference(
    val system: SchoolSystem,
    val grade: String,
    val subject: String,
    val title: String,
    val sourceUrl: String,
    val academicYear: String,
    val usageRights: ContentUsageRights = ContentUsageRights.UNKNOWN
)

data class SchoolCurriculumNotice(
    val system: SchoolSystem,
    val grade: String,
    val subject: String,
    val semester: String,
    val noteAr: String,
    val sourceUrl: String,
    val sourceDate: String
)

data class RegionalSchoolSubjectIndex(
    val governorate: String,
    val grade: String,
    val subjects: List<String>,
    /** Number of PDF links visibly listed by the regional portal; not a count of unique textbooks. */
    val listedPdfCount: Int,
    val sourceUrl: String,
    val verification: CurriculumVerification,
    val academicYear: String? = null
)

data class RegionalSchoolBookFileReference(
    val governorate: String,
    val grade: String,
    val subject: String,
    val title: String,
    val sourceUrl: String,
    val indexUrl: String,
    val usageRights: ContentUsageRights = ContentUsageRights.UNKNOWN
)

object YemenSchoolCurriculumCatalog {
    const val sanaaBooksPortal = "https://e-learning-moe.edu.ye/book.php"
    /** Ministry e-learning administration's official school-books Telegram channel. */
    const val sanaaOfficial1448BooksChannel = "https://t.me/Books_Yemen_new"
    /** Official e-learning books channel post announcing 1448 books on the ministry portal. */
    const val sanaaOfficial1448BooksAnnouncement = "https://t.me/Books_Yemen_new/1316"
    const val sanaaOfficialAnnouncement = "https://t.me/yemeneducationc/25335"
    const val sanaaAcademicPlan1448 = "https://t.me/yemeneducation2/43613"
    /** Official teacher timetable for semester two of the 1448/2026-2027 school year. */
    const val sanaaSecondSemesterTeacherPlan1448 = "https://t.me/yeducation2/8877"
    const val sanaaCurrentSubjectPlan1448 = "https://t.me/yeducation2/8881"
    /** Corrected ministry guidance file was re-published after a typo notice on 2026-10-27. */
    const val sanaaCurrentSubjectPlanReleaseDate = "2026-10-27"
    const val sanaaDevelopedCurricula1448 = "https://t.me/yeducation2/8891"
    /** Third-party Scribd copy of a document bearing Ministry/General Supervision headers; not an official-hosted file. */
    const val sanaaGrade12SyllabusMirror1448 = "https://www.scribd.com/document/1092262834/%D9%85%D9%82%D8%B1%D8%B1%D8%A7%D8%AA-%D8%A7%D9%84%D8%B5%D9%81-%D8%A7%D9%84%D8%AB%D8%A7%D9%84%D8%AB-%D8%A7%D9%84%D8%AB%D8%A7%D9%86%D9%88%D9%8A-1448-2027%D9%85-%D8%B9%D9%84%D9%85%D9%8A-%D8%A7%D8%AF%D8%A8%D9%8A-pdf"
    const val sanaaCurrentYearLabel = "1448هـ / 2026–2027م"
    /** Official circular restricting the newly released history books to semester two. */
    const val sanaaHistorySecondSemesterNotice = "https://t.me/yeducation2/8875"
    const val hadhramoutSubjectsPortal = "https://meoh.gov.ye/services/subjects/"
    const val adenCurriculumPlan2023 = "https://www.moe-ye.net/23399"
    const val adenSchoolTimetable2025 = "https://moe-ye.net/32641"
    const val adenBookPrintingAnnouncement2026 = "https://moe-ye.net/34787"
    const val adenReadiness2026_2027 = "https://moe-ye.net/37121"
    /** Official confirmation that Aden's 2026–2027 school year began; not a subject/book index. */
    const val adenSchoolYearLaunch2026_2027 = "https://moe-ye.net/37532"
    const val adenSchoolCalendar2026_2027 = "https://moe-ye.net/36921"
    const val adenCurrentExamReadiness2026_2027 = "https://media.aden-gov.net/news/2639"
    /** Independent third-party index; not a Ministry source or proof of approval. */
    const val adenIndependentBookIndex = "https://yembooks.com/"

    private val grades = YemenEducationCatalog.schoolGrades
    private val sanaaArchiveBookLinks = listOf(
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

    val editions = listOf(
        SchoolCurriculumEdition(
            id = "ye-school-curriculum-sanaa-1448",
            system = SchoolSystem.SANAA,
            academicYear = "1448/2026-2027",
            publisherLabelAr = "وزارة التربية والتعليم والبحث العلمي — صنعاء",
            sourceUrl = sanaaCurrentSubjectPlan1448,
            verification = CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            noteAr = "مصدر المقررات الرسمي للعام 1448هـ / 2026–2027م متاح، لكن فهرسة مواد وكتب كل صف داخل التطبيق لم تكتمل بعد."
        ),
        SchoolCurriculumEdition(
            id = "ye-school-curriculum-sanaa-2025",
            system = SchoolSystem.SANAA,
            academicYear = "2025",
            publisherLabelAr = "وزارة التربية والتعليم والبحث العلمي — صنعاء",
            sourceUrl = sanaaBooksPortal,
            verification = CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED,
            noteAr = "إحالات كتب 2025 محفوظة للأرشيف فقط، ولا تستخدم بديلاً عن مقررات 1448 الحالية."
        ),
        SchoolCurriculumEdition(
            id = "ye-school-curriculum-aden-2023-2024",
            system = SchoolSystem.ADEN,
            academicYear = "2023-2024",
            publisherLabelAr = "وزارة التربية والتعليم — عدن",
            sourceUrl = adenCurriculumPlan2023,
            verification = CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED,
            noteAr = "تتوفر خطة مقررات رسمية منشورة للصفوف 1–12 للعام 2023-2024، لكنها تاريخية. توجد أخبار رسمية عن طباعة كتب وتقويم مدرسي واختبارات للعام 2026–2027، لكنها لا تنشر فهرس المواد والكتب لكل صف أو طبعاتها؛ لذلك لا تثبت خطة عدن الحالية. لا تُستخدم كتب نظام صنعاء بديلاً."
        )
    )

    val gradeEntries: List<SchoolGradeCurriculum> = editions.flatMap { edition ->
        grades.mapIndexed { index, grade ->
            SchoolGradeCurriculum(
                editionId = edition.id,
                grade = grade,
                gradeOrder = index + 1,
                archiveUrl = if (edition.id == "ye-school-curriculum-sanaa-2025") {
                    sanaaArchiveBookLinks[index]
                } else null
            )
        }
    }

    /** Official-channel book references published for the 1448/2026-2027 school year. */
    val currentSanaaBookReferences = listOf(
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "القراءة", "القراءة — ثاني ثانوي (طبعة 1448/2027)", "https://t.me/yeducation2/8784", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "القراءة", "القراءة — أول ثانوي (طبعة 1448/2027)", "https://t.me/yeducation2/8785", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "الثامن الأساسي", "التاريخ", "التاريخ — ثامن أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8786", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "السابع الأساسي", "التاريخ", "التاريخ — سابع أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8787", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الأساسي", "اللغة العربية", "لغتي العربية — أول أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8788", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "التاسع الأساسي", "اللغة العربية", "لغتي العربية — تاسع أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8789", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "التاسع الأساسي", "القرآن الكريم وعلومه", "القرآن الكريم وعلومه — تاسع أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8790", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "السابع الأساسي", "اللغة العربية", "لغتي العربية — سابع أساسي (طبعة 1448/2027)", "https://t.me/yeducation2/8791", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "الثامن الأساسي", "التربية الإسلامية", "كتاب الإسلامية — ثامن أساسي (1448هـ)", "https://t.me/yemeneducation2/44140", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "التاسع الأساسي", "التربية الإسلامية", "التربية الإسلامية — تاسع أساسي، الجزء الأول (1448هـ)", "https://t.me/yemeneducation2/44141", "1448/2026-2027"),
        SchoolBookReference(SchoolSystem.SANAA, "السابع الأساسي", "التاريخ", "التاريخ — سابع أساسي (1448هـ)", "https://t.me/yemeneducation2/44142", "1448/2026-2027")
    )

    fun currentBookReferencesFor(system: SchoolSystem, grade: String): List<SchoolBookReference> {
        if (system != SchoolSystem.SANAA) return emptyList()
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return currentSanaaBookReferences.filter {
            it.system == system &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    /** Official scope notices are kept separate from book links: a circular is not a textbook. */
    val currentSanaaCurriculumNotices = listOf(
        SchoolCurriculumNotice(
            SchoolSystem.SANAA,
            "السادس الأساسي",
            "التاريخ",
            "الفصل الدراسي الثاني",
            "تعميم رسمي بتاريخ 21 أكتوبر 2026: مقرر التاريخ للصف السادس في الفصل الدراسي الثاني من الكتاب المطوّر الذي صدر حديثاً فقط.",
            sanaaHistorySecondSemesterNotice,
            "2026-10-21"
        ),
        SchoolCurriculumNotice(
            SchoolSystem.SANAA,
            "الأول الثانوي",
            "التاريخ",
            "الفصل الدراسي الثاني",
            "تعميم رسمي بتاريخ 21 أكتوبر 2026: مقرر التاريخ للصف الأول الثانوي في الفصل الدراسي الثاني من الكتاب المطوّر الذي صدر حديثاً فقط.",
            sanaaHistorySecondSemesterNotice,
            "2026-10-21"
        )
    )

    fun currentNoticesFor(system: SchoolSystem, grade: String): List<SchoolCurriculumNotice> {
        if (system != SchoolSystem.SANAA) return emptyList()
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return currentSanaaCurriculumNotices.filter {
            it.system == system &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    /** Subject index transcribed from the Ministry Education Office portal in Hadramout. */
    val hadhramoutSubjectIndex: List<RegionalSchoolSubjectIndex> = listOf(
        RegionalSchoolSubjectIndex("حضرموت", "الأول الأساسي", listOf("الرياضيات", "اللغة العربية", "القرآن الكريم والتربية الإسلامية", "العلوم"), 8, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الثاني الأساسي", listOf("الرياضيات", "اللغة العربية", "القرآن الكريم والتربية الإسلامية", "العلوم"), 7, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الثالث الأساسي", listOf("الاجتماعيات", "الرياضيات", "اللغة العربية", "العلوم", "القرآن الكريم والتربية الإسلامية"), 8, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الرابع الأساسي", listOf("الاجتماعيات", "التربية الإسلامية", "اللغة العربية", "الرياضيات", "العلوم", "القرآن الكريم"), 9, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الخامس الأساسي", listOf("التربية الإسلامية", "التاريخ", "الرياضيات", "الجغرافيا", "اللغة العربية", "العلوم", "التربية الوطنية", "القرآن الكريم"), 11, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "السادس الأساسي", listOf("التربية الإسلامية", "التاريخ", "الرياضيات", "الجغرافيا", "اللغة العربية", "العلوم", "التربية الوطنية", "القرآن الكريم"), 11, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "السابع الأساسي", listOf("التربية الإسلامية", "التاريخ", "اللغة الإنجليزية", "الجغرافيا", "الرياضيات", "اللغة العربية", "العلوم", "التربية الوطنية", "القرآن الكريم"), 14, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الثامن الأساسي", listOf("التربية الإسلامية", "التاريخ", "اللغة الإنجليزية", "الجغرافيا", "الرياضيات", "اللغة العربية", "العلوم", "التربية الوطنية", "القرآن الكريم"), 15, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "التاسع الأساسي", listOf("التربية الإسلامية", "التاريخ", "اللغة الإنجليزية", "الجغرافيا", "الرياضيات", "اللغة العربية", "العلوم", "التربية الوطنية", "القرآن الكريم"), 15, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الأول الثانوي", listOf("الأحياء", "اللغة الإنجليزية", "الإيمان", "الجغرافيا", "التاريخ", "الحاسوب", "الرياضيات", "الفقه والحديث", "السيرة النبوية", "الفيزياء", "القرآن الكريم", "الكيمياء", "القراءة", "المجتمع اليمني", "النحو والصرف", "النصوص"), 26, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الثاني الثانوي", listOf("الأحياء", "اللغة الإنجليزية", "الاقتصاد", "الإيمان", "التاريخ", "الحديث والفقه", "الحاسوب", "الجغرافيا", "الرياضيات الأدبية", "الرياضيات العلمية", "السيرة النبوية", "الفيزياء", "القرآن الكريم", "القراءة", "الكيمياء", "النحو والصرف", "النصوص", "علم الاجتماع"), 32, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED),
        RegionalSchoolSubjectIndex("حضرموت", "الثالث الثانوي", listOf("الأحياء", "اللغة الإنجليزية", "الإيمان", "التاريخ", "الجغرافيا", "الحديث والفقه", "الرياضيات العلمية", "الرياضيات الأدبية", "السيرة النبوية", "الفلسفة", "القرآن الكريم", "الفيزياء", "القراءة", "الكيمياء", "المنطق", "النحو والصرف", "النصوص", "علم النفس", "علم الخرائط"), 25, hadhramoutSubjectsPortal, CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED)
    )

    /** Partial, directly-linked sample from the Hadhramout Ministry portal; not a complete grade index. */
    val hadhramoutBookFileReferences: List<RegionalSchoolBookFileReference> = listOf(
        RegionalSchoolBookFileReference("حضرموت", "الأول الأساسي", "الرياضيات", "رياضيات الصف الأول — الجزء 1", "https://drive.google.com/file/d/1xJkSA2DpeSCgrPFsMtQbJj2hRQXmj3M3/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الأساسي", "الرياضيات", "رياضيات الصف الأول — الجزء 2", "https://drive.google.com/file/d/1UdG6cV4385urOv48pAvQZ_g7NW-sG5O0/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الأساسي", "اللغة العربية", "اللغة العربية الصف الأول — الجزء 2", "https://drive.google.com/file/d/1d05t6o7aHsZch0uYp1yE5L_tvPo5YIX3/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الأساسي", "القرآن الكريم والتربية الإسلامية", "القرآن والتربية الإسلامية الصف الأول — الجزء 2", "https://drive.google.com/file/d/1ZMxUYU1Nw8W5FK40PJy7NlUCZk3EnQs_/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الأساسي", "العلوم", "العلوم الصف الأول — الجزء 1", "https://drive.google.com/file/d/1898BWc7pl1SZtqlUD1iuM6CthHjBBkv6/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "الأحياء", "الأحياء — أول ثانوي", "https://drive.google.com/file/d/1aDRGUJs_6TYQ_J39o2AswgttMwNQL1cq/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "اللغة الإنجليزية", "اللغة الإنجليزية — أول ثانوي (دروس)", "https://drive.google.com/file/d/1UvTqbrXbwCiBQkxPMZV6mf1NcFWtYWC_/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "اللغة الإنجليزية", "اللغة الإنجليزية — أول ثانوي (تمارين)", "https://drive.google.com/file/d/1emcAfkFpdbpW-dDyQh593_2xITz-Rt1Z/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "الحاسوب", "الحاسوب — أول ثانوي", "https://drive.google.com/file/d/1XeRFrPdEJ1C1u9wqaXoXkbE7cmdhAg7Y/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "الرياضيات", "الرياضيات — أول ثانوي (الجزء 1)", "https://drive.google.com/file/d/1jJbmTmfpqYoBsq2g807p2z6bIY2gEPSn/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "الفيزياء", "الفيزياء — أول ثانوي", "https://drive.google.com/file/d/1TiWLxHNKz1fzMfF99YS4siST6_J38FBd/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الأول الثانوي", "الكيمياء", "الكيمياء — أول ثانوي", "https://drive.google.com/file/d/1KfIIjE-LNtP5hvi5jAvckbCHzyP4Tb0R/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "الأحياء", "الأحياء — ثالث ثانوي", "https://drive.google.com/file/d/1cepZh1qgFrP-rznAolw3MZY7Gm0WhsT0/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "اللغة الإنجليزية", "اللغة الإنجليزية — ثالث ثانوي (دروس)", "https://drive.google.com/file/d/1AmLdjzla_l5z3NR6aitntb9PGvmMR2EK/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "التاريخ", "التاريخ — ثالث ثانوي", "https://drive.google.com/file/d/139EXpEr5zouCCJNPM_jp7hZJOiAAcQh6/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "الرياضيات العلمية", "الرياضيات العلمية — ثالث ثانوي", "https://drive.google.com/file/d/18HbXPe3TERHKEVBXe-Zv9o6_wlJ2HhEU/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "الفيزياء", "الفيزياء — ثالث ثانوي", "https://drive.google.com/file/d/1qFQXBy4KyMCt9Si1P27Wt7y_y7oMywBw/view", hadhramoutSubjectsPortal),
        RegionalSchoolBookFileReference("حضرموت", "الثالث الثانوي", "الكيمياء", "الكيمياء — ثالث ثانوي", "https://drive.google.com/file/d/1KrBQDHT91MPE4hYFJK_2MRRHNR7MibpC/view", hadhramoutSubjectsPortal)
    )

    fun regionalBookFilesFor(governorate: String, grade: String): List<RegionalSchoolBookFileReference> {
        val region = YemenEducationCatalog.normalizeArabic(governorate)
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return hadhramoutBookFileReferences.filter {
            YemenEducationCatalog.normalizeArabic(it.governorate) == region &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    fun regionalSubjectsFor(governorate: String, grade: String): RegionalSchoolSubjectIndex? {
        val region = YemenEducationCatalog.normalizeArabic(governorate)
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return hadhramoutSubjectIndex.firstOrNull {
            YemenEducationCatalog.normalizeArabic(it.governorate) == region &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    /** Official-channel references indexed by subject; links are external and rights remain unconfirmed. */
    val bookReferences = listOf(
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "الأدب والنصوص", "الأدب والنصوص — أول ثانوي", "https://t.me/yemeneducation2/42274", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "الفقه", "الفقه — أول ثانوي", "https://t.me/yemeneducation2/42275", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "الأدب والنصوص", "الأدب والنصوص 1 — أول ثانوي", "https://t.me/yemeneducation2/42276", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "الأدب والنصوص", "الأدب والنصوص — ثاني ثانوي", "https://t.me/yemeneducation2/42277", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "الرياضيات", "الرياضيات — أول ثانوي", "https://t.me/yemeneducation2/42278", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "الرياضيات", "الرياضيات — أول ثانوي (رابط إضافي)", "https://t.me/yemeneducation2/42280", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "الأدب والنصوص", "الأدب والنصوص — ثالث ثانوي", "https://t.me/yemeneducation2/42279", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "الرياضيات", "الرياضيات — ثالث ثانوي", "https://t.me/yemeneducation2/42281", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "الفقه", "الفقه — ثاني ثانوي", "https://t.me/yemeneducation2/42282", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "اللغة الإنجليزية", "اللغة الإنجليزية (Course) — أول ثانوي", "https://t.me/yemeneducation2/42284", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "اللغة الإنجليزية", "اللغة الإنجليزية (Workbook) — ثاني ثانوي", "https://t.me/yemeneducation2/42285", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "الفقه", "الفقه — ثالث ثانوي", "https://t.me/yemeneducation2/42291", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "السيرة", "السيرة — ثالث ثانوي", "https://t.me/yemeneducation2/42292", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "النحو والصرف", "النحو والصرف — أول ثانوي", "https://t.me/yemeneducation2/42418", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الأول الثانوي", "السيرة", "السيرة — أول ثانوي", "https://t.me/yemeneducation2/42419", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "السيرة", "السيرة — ثاني ثانوي", "https://t.me/yemeneducation2/42420", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثاني الثانوي", "النحو والصرف", "النحو والصرف — ثاني ثانوي", "https://t.me/yemeneducation2/42421", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "الأدب والنصوص والنقد", "الأدب والنصوص والنقد — ثالث ثانوي", "https://t.me/yemeneducation2/42442", "2025"),
        SchoolBookReference(SchoolSystem.SANAA, "الثالث الثانوي", "القراءة", "القراءة — ثالث ثانوي", "https://t.me/yemeneducation2/42448", "2025")
    )

    fun bookReferencesFor(system: SchoolSystem, grade: String): List<SchoolBookReference> {
        if (system != SchoolSystem.SANAA) return emptyList()
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return bookReferences.filter {
            it.system == system &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    fun editionFor(system: SchoolSystem): SchoolCurriculumEdition? =
        editions.firstOrNull { it.system == system }

    fun gradesFor(system: SchoolSystem): List<SchoolGradeCurriculum> {
        val edition = editionFor(system) ?: return emptyList()
        return gradeEntries.filter { it.editionId == edition.id }.sortedBy { it.gradeOrder }
    }

    /** Archived editions are queried explicitly so historical links never leak into the current grade view. */
    fun archivedGradesFor(system: SchoolSystem): List<SchoolGradeCurriculum> {
        if (system != SchoolSystem.SANAA) return emptyList()
        return gradeEntries
            .filter { it.editionId == "ye-school-curriculum-sanaa-2025" }
            .sortedBy { it.gradeOrder }
    }

    fun archivedGradeFor(system: SchoolSystem, grade: String): SchoolGradeCurriculum? {
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        return archivedGradesFor(system).firstOrNull {
            YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        }
    }

    /** Exact system + edition lookup; never falls back to the other administration. */
    fun curriculumFor(system: SchoolSystem, grade: String): SchoolCurriculumMatch? {
        if (system == SchoolSystem.OTHER) return null
        val edition = editionFor(system) ?: return null
        val normalizedGrade = YemenEducationCatalog.normalizeArabic(grade)
        val entry = gradeEntries.firstOrNull {
            it.editionId == edition.id &&
                YemenEducationCatalog.normalizeArabic(it.grade) == normalizedGrade
        } ?: return null
        return SchoolCurriculumMatch(edition, entry)
    }

    fun subjectsFor(system: SchoolSystem, grade: String): List<String> =
        curriculumFor(system, grade)?.grade?.subjects.orEmpty()

    /** Exact key gate for school resources; requires a known edition and never crosses systems. */
    fun isCurriculumKeyAllowed(
        system: SchoolSystem,
        governorate: String,
        grade: String,
        key: SchoolCurriculumKey
    ): Boolean {
        val edition = editionFor(system) ?: return false
        if (system == SchoolSystem.OTHER ||
            edition.verification == CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED ||
            edition.academicYear == "غير محدد"
        ) return false
        return key.isValid() &&
            key.schoolSystem == system &&
            YemenEducationCatalog.normalizeArabic(key.governorate) ==
                YemenEducationCatalog.normalizeArabic(governorate) &&
            YemenEducationCatalog.normalizeArabic(key.grade) ==
                YemenEducationCatalog.normalizeArabic(grade) &&
            key.edition == edition.id &&
            key.academicYear == edition.academicYear
    }

    /** A resource is usable only when every curriculum identity field matches exactly. */
    fun isResourceAllowed(
        system: SchoolSystem,
        governorate: String,
        grade: String,
        resourceKey: SchoolCurriculumKey
    ): Boolean = isCurriculumKeyAllowed(system, governorate, grade, resourceKey)

    fun integrityIssues(): List<String> = buildList {
        if (!sanaaCurrentSubjectPlan1448.startsWith("https://t.me/yeducation2/") ||
            sanaaCurrentSubjectPlanReleaseDate != "2026-10-27" ||
            !sanaaDevelopedCurricula1448.startsWith("https://t.me/yeducation2/") ||
            !sanaaHistorySecondSemesterNotice.startsWith("https://t.me/yeducation2/") ||
            sanaaOfficial1448BooksChannel != "https://t.me/Books_Yemen_new" ||
            sanaaOfficial1448BooksAnnouncement != "https://t.me/Books_Yemen_new/1316" ||
            sanaaSecondSemesterTeacherPlan1448 != "https://t.me/yeducation2/8877") {
            add("sanaa-current-subject-plan-source-mismatch")
        }
        if (currentSanaaCurriculumNotices.size != 2 ||
            currentSanaaCurriculumNotices.any {
                it.system != SchoolSystem.SANAA ||
                    it.subject != "التاريخ" ||
                    it.semester != "الفصل الدراسي الثاني" ||
                    it.sourceUrl != sanaaHistorySecondSemesterNotice ||
                    it.sourceDate != "2026-10-21"
            } ||
            currentSanaaCurriculumNotices.map { it.grade }.distinct().size != 2
        ) add("sanaa-history-semester-notice-mismatch")
        if (!adenReadiness2026_2027.startsWith("https://moe-ye.net/") ||
            adenSchoolYearLaunch2026_2027 != "https://moe-ye.net/37532" ||
            !adenSchoolCalendar2026_2027.startsWith("https://moe-ye.net/") ||
            !adenCurrentExamReadiness2026_2027.startsWith("https://media.aden-gov.net/") ||
            adenIndependentBookIndex != "https://yembooks.com/") {
            add("aden-readiness-source-mismatch")
        }
        if (editions.map { it.id }.distinct().size != editions.size) add("duplicate-edition-id")
        if (editions.any { it.id.isBlank() || it.publisherLabelAr.isBlank() }) add("blank-edition-identity")
        val sanaaCurrentEdition = editions.firstOrNull { it.id == "ye-school-curriculum-sanaa-1448" }
        val sanaaArchiveEdition = editions.firstOrNull { it.id == "ye-school-curriculum-sanaa-2025" }
        if (sanaaCurrentEdition?.system != SchoolSystem.SANAA ||
            sanaaCurrentEdition.academicYear != "1448/2026-2027" ||
            sanaaCurrentEdition.sourceUrl != sanaaCurrentSubjectPlan1448 ||
            sanaaCurrentEdition.verification != CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING
        ) add("sanaa-current-edition-mismatch")
        if (sanaaArchiveEdition?.system != SchoolSystem.SANAA ||
            sanaaArchiveEdition.academicYear != "2025" ||
            sanaaArchiveEdition.sourceUrl != sanaaBooksPortal ||
            sanaaArchiveEdition.verification != CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED
        ) add("sanaa-archive-edition-mismatch")
        if (editions.filter { it.system == SchoolSystem.ADEN }.any {
                it.sourceUrl != adenCurriculumPlan2023 ||
                    it.academicYear != "2023-2024" ||
                    it.verification != CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED
            }) add("aden-historical-source-mismatch")
        if (gradeEntries.any { it.editionId !in editions.map(SchoolCurriculumEdition::id) }) {
            add("orphan-grade-edition")
        }
        if (gradeEntries.groupBy { it.editionId to it.gradeOrder }.any { it.value.size > 1 }) {
            add("duplicate-grade-order")
        }
        if (gradeEntries.any { it.gradeOrder !in 1..12 || it.grade !in grades }) {
            add("invalid-school-grade")
        }
        if (gradeEntries.filter { it.editionId == "ye-school-curriculum-sanaa-2025" }.any {
                it.archiveUrl?.startsWith("https://t.me/") != true
            }) add("sanaa-grade-announcement-missing")
        if (gradeEntries.filter { it.editionId == "ye-school-curriculum-sanaa-1448" }.any {
                it.archiveUrl != null
            }) add("current-sanaa-edition-must-not-expose-2025-archive-links")
        if (gradeEntries.filter { it.editionId == "ye-school-curriculum-aden-2023-2024" }.any {
                it.archiveUrl != null
            }) add("aden-must-not-use-sanaa-announcements")
        if (gradeEntries.any { it.subjectIndexComplete && it.subjects.isEmpty() }) {
            add("complete-subject-index-is-empty")
        }
        if (hadhramoutBookFileReferences.size != 18 ||
            hadhramoutBookFileReferences.any {
                it.governorate != "حضرموت" ||
                    it.indexUrl != hadhramoutSubjectsPortal ||
                    !it.sourceUrl.startsWith("https://drive.google.com/file/d/") ||
                    it.usageRights != ContentUsageRights.UNKNOWN
            } ||
            hadhramoutBookFileReferences.map { it.sourceUrl }.distinct().size != hadhramoutBookFileReferences.size
        ) add("hadhramout-book-file-reference-invalid")
        if (hadhramoutSubjectIndex.size != 12 ||
            hadhramoutSubjectIndex.map { it.grade }.distinct().size != 12 ||
            hadhramoutSubjectIndex.any {
                it.governorate != "حضرموت" ||
                    it.sourceUrl != hadhramoutSubjectsPortal ||
                    it.verification != CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED ||
                    it.subjects.isEmpty() ||
                    it.listedPdfCount <= 0
            }) add("hadhramout-regional-index-invalid")
        if (bookReferences.any {
                it.system != SchoolSystem.SANAA ||
                    it.academicYear != "2025" ||
                    !it.sourceUrl.startsWith("https://t.me/yemeneducation2/") ||
                    it.usageRights != ContentUsageRights.UNKNOWN
            }) add("book-reference-provenance-mismatch")
        if (currentSanaaBookReferences.size != 11 || currentSanaaBookReferences.any {
                it.system != SchoolSystem.SANAA ||
                    it.academicYear != "1448/2026-2027" ||
                    !(it.sourceUrl.startsWith("https://t.me/yeducation2/") ||
                        it.sourceUrl.startsWith("https://t.me/yemeneducation2/")) ||
                    it.usageRights != ContentUsageRights.UNKNOWN
            }) add("current-sanaa-book-reference-provenance-mismatch")
        if (currentSanaaBookReferences.any { curriculumFor(it.system, it.grade) == null }) {
            add("current-sanaa-book-reference-grade-missing")
        }
        if (bookReferences.any { curriculumFor(it.system, it.grade) == null }) {
            add("book-reference-grade-missing")
        }
    }
}
