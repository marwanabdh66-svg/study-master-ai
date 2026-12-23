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
    val announcementUrl: String? = null
)

data class SchoolCurriculumMatch(
    val edition: SchoolCurriculumEdition,
    val grade: SchoolGradeCurriculum
)

object YemenSchoolCurriculumCatalog {
    const val sanaaBooksPortal = "https://e-learning-moe.edu.ye/book.php"
    const val sanaaOfficialAnnouncement = "https://t.me/yemeneducationc/25335"
    const val hadhramoutSubjectsPortal = "https://meoh.gov.ye/services/subjects/"

    private val grades = YemenEducationCatalog.schoolGrades
    private val sanaaGradeAnnouncements = listOf(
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
            id = "ye-school-curriculum-sanaa-2025",
            system = SchoolSystem.SANAA,
            academicYear = "2025",
            publisherLabelAr = "وزارة التربية والتعليم والبحث العلمي — صنعاء",
            sourceUrl = sanaaBooksPortal,
            verification = CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING,
            noteAr = "أُعلن رسمياً عن إتاحة كتب الصفوف من الأول الأساسي إلى الثالث الثانوي لعام 2025؛ يلزم فهرسة مواد كل صف وطبعاتها قبل عرضها كقائمة مكتملة."
        ),
        SchoolCurriculumEdition(
            id = "ye-school-curriculum-aden-pending",
            system = SchoolSystem.ADEN,
            academicYear = "غير محدد",
            publisherLabelAr = "جهة المناهج التابعة لنظام عدن",
            sourceUrl = null,
            verification = CurriculumVerification.OFFICIAL_SOURCE_PENDING,
            noteAr = "لم يُعتمد بعد مصدر رسمي مباشر قابل للتحقق لطبعات الكتب وخطة المواد؛ لا تُستخدم كتب نظام صنعاء بديلاً."
        )
    )

    val gradeEntries: List<SchoolGradeCurriculum> = editions.flatMap { edition ->
        grades.mapIndexed { index, grade ->
            SchoolGradeCurriculum(
                editionId = edition.id,
                grade = grade,
                gradeOrder = index + 1,
                announcementUrl = if (edition.system == SchoolSystem.SANAA) {
                    sanaaGradeAnnouncements[index]
                } else null
            )
        }
    }

    fun editionFor(system: SchoolSystem): SchoolCurriculumEdition? =
        editions.firstOrNull { it.system == system }

    fun gradesFor(system: SchoolSystem): List<SchoolGradeCurriculum> {
        val edition = editionFor(system) ?: return emptyList()
        return gradeEntries.filter { it.editionId == edition.id }.sortedBy { it.gradeOrder }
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
        if (system == SchoolSystem.OTHER || edition.academicYear == "غير محدد") return false
        return key.isValid() &&
            key.schoolSystem == system &&
            YemenEducationCatalog.normalizeArabic(key.governorate) ==
                YemenEducationCatalog.normalizeArabic(governorate) &&
            YemenEducationCatalog.normalizeArabic(key.grade) ==
                YemenEducationCatalog.normalizeArabic(grade) &&
            key.edition == edition.id &&
            key.academicYear == edition.academicYear
    }

    fun isResourceAllowed(
        system: SchoolSystem,
        grade: String,
        resourceSystem: SchoolSystem,
        resourceGrade: String
    ): Boolean {
        if (system == SchoolSystem.OTHER || system != resourceSystem) return false
        val studentGrade = YemenEducationCatalog.normalizeArabic(grade)
        val itemGrade = YemenEducationCatalog.normalizeArabic(resourceGrade)
        return studentGrade.isNotBlank() && studentGrade == itemGrade &&
            curriculumFor(system, grade) != null
    }

    fun integrityIssues(): List<String> = buildList {
        if (editions.map { it.id }.distinct().size != editions.size) add("duplicate-edition-id")
        if (editions.any { it.id.isBlank() || it.publisherLabelAr.isBlank() }) add("blank-edition-identity")
        if (editions.filter { it.system == SchoolSystem.SANAA }.any {
                it.sourceUrl != sanaaBooksPortal ||
                    it.verification != CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING
            }) add("sanaa-source-mismatch")
        if (editions.filter { it.system == SchoolSystem.ADEN }.any {
                it.sourceUrl != null ||
                    it.verification != CurriculumVerification.OFFICIAL_SOURCE_PENDING
            }) add("aden-source-must-remain-pending")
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
                it.announcementUrl?.startsWith("https://t.me/") != true
            }) add("sanaa-grade-announcement-missing")
        if (gradeEntries.filter { it.editionId == "ye-school-curriculum-aden-pending" }.any {
                it.announcementUrl != null
            }) add("aden-must-not-use-sanaa-announcements")
        if (gradeEntries.any { it.subjectIndexComplete && it.subjects.isEmpty() }) {
            add("complete-subject-index-is-empty")
        }
    }
}
