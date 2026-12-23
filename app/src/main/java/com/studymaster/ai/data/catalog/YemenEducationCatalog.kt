package com.studymaster.ai.data.catalog

/**
 * Initial Yemen education directory.
 *
 * This is deliberately a small verified seed, not a claim that the directory
 * is complete. Every curriculum/resource must carry its own edition, source,
 * academic year and verification status before being presented as official.
 */
enum class EducationTrack(val labelAr: String) {
    SCHOOL("مدرسي"),
    UNIVERSITY("جامعي"),
    INSTITUTE("معهد فني أو مهني")
}

enum class SchoolSystem(val labelAr: String) {
    SANAA("نظام صنعاء"),
    ADEN("نظام عدن"),
    OTHER("نظام آخر / غير محدد")
}

enum class InstitutionType(val labelAr: String) {
    SCHOOL("مدرسة"),
    UNIVERSITY("جامعة"),
    INSTITUTE("معهد")
}

data class InstitutionOption(
    val id: String,
    val nameAr: String,
    val type: InstitutionType,
    val regionAr: String,
    val isSeedEntry: Boolean = true
)

object YemenEducationCatalog {
    val governorates = listOf(
        "أمانة العاصمة", "صنعاء", "عدن", "تعز", "إب", "ذمار",
        "الحديدة", "حضرموت", "لحج", "أبين", "شبوة", "مأرب",
        "الجوف", "صعدة", "عمران", "حجة", "المحويت", "ريمة",
        "البيضاء", "الضالع", "المهرة", "سقطرى"
    )

    val schoolSystems = SchoolSystem.values().toList()

    val secondaryGrades = listOf("الأول الثانوي", "الثاني الثانوي", "الثالث الثانوي")
    val basicAndPreparatoryGrades = listOf(
        "الأول الأساسي", "الثاني الأساسي", "الثالث الأساسي",
        "الرابع الأساسي", "الخامس الأساسي", "السادس الأساسي",
        "السابع الأساسي", "الثامن الأساسي", "التاسع الأساسي"
    )

    // Seed examples only; expand after checking each institution's identity.
    val institutions = listOf(
        InstitutionOption("ye-univ-sanaa", "جامعة صنعاء", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-aden", "جامعة عدن", InstitutionType.UNIVERSITY, "عدن")
    )

    val schoolGrades = basicAndPreparatoryGrades + secondaryGrades

    val universityLevels = (1..6).map { "المستوى $it" }
    val semesters = listOf("الفصل الأول", "الفصل الثاني", "الفصل الصيفي")

    fun institutionById(id: String): InstitutionOption? =
        institutions.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }

    fun institutionByName(name: String): InstitutionOption? =
        institutions.firstOrNull { it.nameAr.trim() == name.trim() }

    fun canonicalInstitutionId(name: String): String? =
        institutionByName(name)?.id

    fun institutionsOf(type: InstitutionType): List<InstitutionOption> =
        institutions.filter { it.type == type }

    fun schoolScopeId(region: String, system: SchoolSystem): String {
        require(region in governorates) { "unknown Yemen governorate" }
        require(system != SchoolSystem.OTHER) { "choose a recognized school system" }
        val systemKey = if (system == SchoolSystem.SANAA) "sanaa" else "aden"
        val regionKey = region.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        return "ye-school-$regionKey-$systemKey"
    }

    fun institutionOptions(type: InstitutionType): List<InstitutionOption> =
        institutionsOf(type).sortedBy { it.nameAr }

    /** A provisional ID for user-entered institutes; it is not proof of accreditation. */
    fun provisionalInstituteId(name: String): String {
        val normalized = name.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        require(normalized.isNotBlank()) { "institute name is required" }
        return "ye-institute-user-$normalized"
    }
}
