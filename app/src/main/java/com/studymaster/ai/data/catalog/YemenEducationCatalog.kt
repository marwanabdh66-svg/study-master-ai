package com.studymaster.ai.data.catalog

/**
 * Initial Yemen education directory.
 * Higher-education entries are directory candidates, not ministry accreditation
 * confirmations. Curriculum resources still require their own source, edition,
 * academic year and usage-rights verification before being presented as official.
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
    COLLEGE("كلية"),
    INSTITUTE("معهد")
}

data class InstitutionOption(
    val id: String,
    val nameAr: String,
    val type: InstitutionType,
    val regionAr: String,
    val isSeedEntry: Boolean = true,
    val verificationStatus: String = "NEEDS_MINISTRY_VERIFICATION",
    val sourceUrl: String = "https://www.unirank.org/ye/a-z/"
)

object YemenEducationCatalog {
    const val higherEducationDirectorySource = "https://www.unirank.org/ye/a-z/"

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
    val schoolGrades = basicAndPreparatoryGrades + secondaryGrades

    // Candidate directory compiled from the 2026 uniRank Yemen A-Z listing.
    // Entries must be checked against the Ministry / relevant accreditation body.
    val institutions = listOf(
        InstitutionOption("ye-univ-al-janad", "جامعة الجند للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "تعز"),
        InstitutionOption("ye-univ-al-jazeera", "جامعة الجزيرة", InstitutionType.UNIVERSITY, "إب"),
        InstitutionOption("ye-univ-al-ahgaff", "جامعة الأحقاف", InstitutionType.UNIVERSITY, "حضرموت"),
        InstitutionOption("ye-univ-alandalus", "جامعة الأندلس للعلوم والتقنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-albaydha", "جامعة البيضاء", InstitutionType.UNIVERSITY, "البيضاء"),
        InstitutionOption("ye-univ-al-eman", "جامعة الإيمان", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-al-hikma", "جامعة الحكمة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-al-imam-shafii", "جامعة الإمام الشافعي", InstitutionType.UNIVERSITY, "حضرموت"),
        InstitutionOption("ye-univ-al-nasser", "جامعة الناصر", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-al-rayan", "جامعة الريان", InstitutionType.UNIVERSITY, "حضرموت"),
        InstitutionOption("ye-univ-al-razi", "جامعة الرازي", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-al-saeeda", "جامعة السعيدة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-amran", "جامعة عمران", InstitutionType.UNIVERSITY, "عمران"),
        InstitutionOption("ye-univ-arab-science-tech", "الجامعة العربية للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-azal-human-development", "جامعة آزال للتنمية البشرية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-azal-science-tech", "جامعة آزال للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-dar-al-salam", "جامعة دار السلام الدولية للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-emirates", "الجامعة الإماراتية الدولية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-future", "جامعة المستقبل", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-hadhramout", "جامعة حضرموت", InstitutionType.UNIVERSITY, "حضرموت"),
        InstitutionOption("ye-univ-hajjah", "جامعة حجة", InstitutionType.UNIVERSITY, "حجة"),
        InstitutionOption("ye-univ-hodeidah", "جامعة الحديدة", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-ibb", "جامعة إب", InstitutionType.UNIVERSITY, "إب"),
        InstitutionOption("ye-univ-ibn-khaldoun", "جامعة ابن خلدون", InstitutionType.UNIVERSITY, "عدن"),
        InstitutionOption("ye-univ-twintech", "الجامعة الدولية للتكنولوجيا (توأم تك)", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-iqraa", "جامعة اقرأ للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-knowledge-modern-science", "جامعة المعرفة والعلوم الحديثة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-lebanese-international", "الجامعة اللبنانية الدولية - اليمن", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-college-may-22", "كلية 22 مايو للعلوم الطبية التطبيقية", InstitutionType.COLLEGE, "تعز"),
        InstitutionOption("ye-univ-national", "الجامعة الوطنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-queen-arwa", "جامعة الملكة أروى", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-saba", "جامعة سبأ", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-sanaa", "جامعة صنعاء", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-taiz", "جامعة تعز", InstitutionType.UNIVERSITY, "تعز"),
        InstitutionOption("ye-univ-thamar", "جامعة ذمار", InstitutionType.UNIVERSITY, "ذمار"),
        InstitutionOption("ye-univ-union-science-tech", "جامعة الاتحاد للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-aden", "جامعة عدن", InstitutionType.UNIVERSITY, "عدن"),
        InstitutionOption("ye-univ-civilization", "جامعة الحضارة", InstitutionType.UNIVERSITY, "عدن"),
        InstitutionOption("ye-univ-islamic-sciences-hodeidah", "جامعة العلوم الإسلامية - الحديدة", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-modern-sciences", "جامعة العلوم الحديثة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-science-tech", "جامعة العلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemen-gulf", "جامعة اليمن والخليج للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-yemeni-jordanian", "الجامعة اليمنية الأردنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemeni", "الجامعة اليمنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemenia", "جامعة اليمنية", InstitutionType.UNIVERSITY, "أمانة العاصمة")
    )

    val universityLevels = (1..8).map { "المستوى $it" }
    val instituteLevels = (1..6).map { "المستوى $it" }
    val semesters = listOf("الفصل الأول", "الفصل الثاني", "الفصل الصيفي")

    fun institutionById(id: String): InstitutionOption? =
        institutions.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }

    fun institutionByName(name: String): InstitutionOption? =
        institutions.firstOrNull { it.nameAr.trim() == name.trim() }

    fun canonicalInstitutionId(name: String): String? =
        institutionByName(name)?.id

    fun institutionsOf(type: InstitutionType): List<InstitutionOption> =
        institutions.filter { it.type == type }

    fun isHigherEducationInstitution(id: String): Boolean =
        institutionById(id)?.type?.let {
            it == InstitutionType.UNIVERSITY || it == InstitutionType.COLLEGE
        } == true

    fun schoolScopeId(region: String, system: SchoolSystem): String {
        require(region in governorates) { "unknown Yemen governorate" }
        require(system != SchoolSystem.OTHER) { "choose a recognized school system" }
        val systemKey = if (system == SchoolSystem.SANAA) "صنعاء" else "عدن"
        val regionKey = region.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        return "ye-school-$regionKey-$systemKey"
    }

    fun institutionOptions(type: InstitutionType): List<InstitutionOption> =
        institutionsOf(type).sortedBy { it.nameAr }

    fun higherEducationOptions(): List<InstitutionOption> =
        institutions.filter { it.type == InstitutionType.UNIVERSITY || it.type == InstitutionType.COLLEGE }
            .sortedBy { it.nameAr }

    /** A provisional ID for user-entered institutes; it is not proof of accreditation. */
    fun provisionalInstituteId(name: String): String {
        val normalized = name.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        require(normalized.isNotBlank()) { "institute name is required" }
        return "ye-institute-user-$normalized"
    }
}
