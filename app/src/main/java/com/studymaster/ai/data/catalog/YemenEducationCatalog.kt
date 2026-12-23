package com.studymaster.ai.data.catalog

/**
 * Multi-source Yemen education directory.
 * Directory inclusion is not proof of current operation or program accreditation.
 * Curriculum resources still require their own source, edition, academic year
 * and usage-rights verification before being presented as official.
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

data class CollegeOption(
    val nameAr: String,
    val departments: List<String> = emptyList()
)

data class AcademicProgramReference(
    val institutionId: String,
    val collegeNameAr: String,
    val programNameAr: String,
    val academicYearLabel: String,
    val sourceUrl: String,
    val departmentNameAr: String? = null
)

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
    const val ministryPublicUniversitiesSource = "https://moheye.net/public-universities/"
    const val ministryPrivateUniversitiesSource = "https://moheye.net/private-universities/"
    const val ministryCommunityCollegesSource = "https://www.moheye.net/community-colleges/"
    const val technicalInstituteDirectorySource = "https://www.tanseek.net/gateig.php"
    const val educationWatchSchoolDirectorySource = "https://www.education-watch.org/institutions/1?language=en"
    const val sanaaAcademicDirectorySource = "https://su.edu.ye/wp-content/uploads/2025/11/YearlyReport2025-1.pdf"
    const val sanaaProgramsSource = "https://su.edu.ye/wp-content/uploads/sites/4/2024/02/حصر-برامج-جامعة-صنعاء-انجليزي-1-1.pdf"
    const val adenAcademicDirectorySource = "https://www.aden-univ.net/pag/86"
    const val adenEngineeringDepartmentsSource = "https://www.aden-univ.net/pag/20"
    const val adenScienceDepartmentsSource = "https://www.aden-univ.net/pag/133"
    const val adenEducationDepartmentsSource = "https://www.aden-univ.net/pag/15"
    const val adenArtsDepartmentsSource = "https://arts.aden-univ.net/depts.aspx?Pageid=18&sec=0"
    const val adenDhalaaDepartmentsSource = "https://www.aden-univ.net/pag/28"
    const val sanaaScienceDepartmentsSource = "https://su.edu.ye/coss/ar/"
    const val sanaaArtsDepartmentsSource = "https://su.edu.ye/fah/ar/"
    const val taizOfficialStudentAffairsSource = "https://taiz.edu.ye/studentaffairs"
    const val ibbOfficialUniversitySource = "https://www.ibbuniv.edu.ye/"
    const val hadhramoutOfficialUniversitySource = "https://hu.edu.ye/"
    const val ministryPublicUniversitiesDirectorySource = "https://www.moheye.net/public-universities/"
    const val instituteHistoricalSource = "https://www.unicef.org/yemen/media/4061/file/IMSEA%20Market%20Assessment%20Report%20English%20Version.pdf"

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
    val primaryGrades = basicAndPreparatoryGrades.take(6)
    val schoolGrades = basicAndPreparatoryGrades + secondaryGrades

    // Initial uniRank candidates; additional Ministry and school-directory entries
    // below retain their own source and cautious verification status.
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
        InstitutionOption("ye-univ-hadhramout", "جامعة حضرموت", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = hadhramoutOfficialUniversitySource),
        InstitutionOption("ye-univ-hajjah", "جامعة حجة", InstitutionType.UNIVERSITY, "حجة"),
        InstitutionOption("ye-univ-hodeidah", "جامعة الحديدة", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-ibb", "جامعة إب", InstitutionType.UNIVERSITY, "إب", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ibbOfficialUniversitySource),
        InstitutionOption("ye-univ-ibn-khaldoun", "جامعة ابن خلدون", InstitutionType.UNIVERSITY, "عدن"),
        InstitutionOption("ye-univ-twintech", "الجامعة الدولية للتكنولوجيا (توأم تك)", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-iqraa", "جامعة اقرأ للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-knowledge-modern-science", "جامعة المعرفة والعلوم الحديثة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-lebanese-international", "الجامعة اللبنانية الدولية - اليمن", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-college-may-22", "كلية 22 مايو للعلوم الطبية التطبيقية", InstitutionType.COLLEGE, "تعز"),
        InstitutionOption("ye-univ-national", "الجامعة الوطنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-queen-arwa", "جامعة الملكة أروى", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-saba", "جامعة سبأ", InstitutionType.UNIVERSITY, "أمانة العاصمة", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-sanaa", "جامعة صنعاء", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-taiz", "جامعة تعز", InstitutionType.UNIVERSITY, "تعز", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = taizOfficialStudentAffairsSource),
        InstitutionOption("ye-univ-thamar", "جامعة ذمار", InstitutionType.UNIVERSITY, "ذمار"),
        InstitutionOption("ye-univ-union-science-tech", "جامعة الاتحاد للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-aden", "جامعة عدن", InstitutionType.UNIVERSITY, "عدن", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = adenAcademicDirectorySource),
        InstitutionOption("ye-univ-civilization", "جامعة الحضارة", InstitutionType.UNIVERSITY, "عدن"),
        InstitutionOption("ye-univ-islamic-sciences-hodeidah", "جامعة العلوم الإسلامية - الحديدة", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-modern-sciences", "جامعة العلوم الحديثة", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-science-tech", "جامعة العلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemen-gulf", "جامعة اليمن والخليج للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "الحديدة"),
        InstitutionOption("ye-univ-yemeni-jordanian", "الجامعة اليمنية الأردنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemeni", "الجامعة اليمنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-univ-yemenia", "جامعة اليمنية", InstitutionType.UNIVERSITY, "أمانة العاصمة"),
        InstitutionOption("ye-institute-dhahban-industrial", "المعهد الصناعي التقني - ذهبان", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-bani-matar-industrial", "المعهد الصناعي التقني - بني مطر", InstitutionType.INSTITUTE, "صنعاء", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-orphans-industrial", "المعهد الصناعي التقني للأيتام", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-baghdad-industrial", "المعهد الصناعي التقني - شارع بغداد", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-chinese-applied", "المعهد اليمني الصيني للعلوم التطبيقية والتقنية", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-vet-agriculture", "المعهد الفني البيطري والزراعي", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-hotel-tourism", "المعهد الوطني للفندقة والسياحة", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "HISTORICAL_CANDIDATE_NEEDS_CURRENT_CONFIRMATION", sourceUrl = "https://www.unicef.org/yemen/media/4061/file/IMSEA%20Market%20Assessment%20Report%20English%20Version.pdf"),
        InstitutionOption("ye-institute-arwa-commercial", "معهد أروى التقني التجاري", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-abdulnaser-commercial", "معهد عبد الناصر التقني التجاري", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-yemen-turkish-artisan", "المعهد اليمني التركي للحرف", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-women-training", "المعهد التقني لتدريب وتأهيل المرأة", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        // Small third-party school-directory sample; entries require direct school confirmation.
        InstitutionOption("ye-school-al-amjad-national", "مدارس الأمجاد الأهلية", InstitutionType.SCHOOL, "أمانة العاصمة", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-aljeel-aljadeed", "مدرسة الجيل الجديد", InstitutionType.SCHOOL, "أمانة العاصمة", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-amsha-girls", "مدرسة أمشة للبنات للتعليم الأساسي", InstitutionType.SCHOOL, "أبين", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-mohammed-altaheef", "مدرسة محمد محمد الطهيف", InstitutionType.SCHOOL, "أمانة العاصمة", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-omar-abdulaziz-aby", "مدرسة عمر بن عبدالعزيز الثانوية", InstitutionType.SCHOOL, "أبين", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-saleh-alaraj", "مدرسة صالح الأعرج", InstitutionType.SCHOOL, "صنعاء", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        InstitutionOption("ye-school-education-is-right", "مدرسة التعليم حق للجميع", InstitutionType.SCHOOL, "أمانة العاصمة", verificationStatus = "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION", sourceUrl = educationWatchSchoolDirectorySource),
        // Government technical institutes listed in the electronic admission portal.
        InstitutionOption("ye-institute-houban-industrial", "المعهد التقني الصناعي - الحوبان", InstitutionType.INSTITUTE, "تعز", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-dhamar-industrial", "المعهد التقني الصناعي - ذمار", InstitutionType.INSTITUTE, "ذمار", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-alhali-industrial", "المعهد التقني الصناعي - الحالي", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-alsammad-industrial", "معهد الصماد التقني الصناعي", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-machinery-marine", "المعهد التقني للآليات وعلوم البحار", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-dhamar-commercial", "المعهد التقني التجاري - ذمار", InstitutionType.INSTITUTE, "ذمار", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-jibn-vocational", "المعهد المهني الصناعي - جبن", InstitutionType.INSTITUTE, "الضالع", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-ibb-applied", "معهد إب التقني التطبيقي", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-qafr-industrial", "المعهد التقني الصناعي - القفر", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-yarim-industrial", "المعهد التقني الصناعي - يريم", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-saddah-industrial", "المعهد التقني الصناعي - السدة", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-alqaidah-vocational", "المعهد المهني الصناعي - القاعدة", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-naderah-training", "معهد التدريب المهني - النادرة", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-badan-industrial", "المعهد التقني الصناعي - بعدان", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-bayda-commercial", "المعهد التقني التجاري المعلوماتي - البيضاء", InstitutionType.INSTITUTE, "البيضاء", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-sardud-agricultural", "المعهد التقني الزراعي - سردود", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-hawk-industrial", "المعهد التقني الصناعي - الحوك", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-heavy-equipment", "المعهد التقني الصناعي للآليات والمعدات الثقيلة", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-thawra-hodeidah", "معهد الثورة التقني التجاري - الحديدة", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-bilqis-hodeidah", "معهد بلقيس التجاري للبنات - الميناء", InstitutionType.INSTITUTE, "الحديدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-khabt-medical", "معهد العلوم الطبية والتقنية - الخبت", InstitutionType.INSTITUTE, "المحويت", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-jabn-industrial", "المعهد المهني الصناعي - وصاب السافل", InstitutionType.INSTITUTE, "ذمار", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-wasabin-medical", "معهد وصابين للعلوم الطبية والتقنية", InstitutionType.INSTITUTE, "ذمار", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-thula-industrial", "المعهد التقني الصناعي - ثلا", InstitutionType.INSTITUTE, "عمران", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-khamir-industrial", "المعهد التقني الصناعي - خمر", InstitutionType.INSTITUTE, "عمران", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-amran-industrial", "المعهد التقني الصناعي - عمران", InstitutionType.INSTITUTE, "عمران", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-thawra-hajjah", "معهد الثورة التقني التجاري - حجة", InstitutionType.INSTITUTE, "حجة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-abs-industrial", "المعهد التقني الصناعي - عبس", InstitutionType.INSTITUTE, "حجة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-arwa-hajjah", "معهد أروى لبناء القدرات التقني للبنات - حجة", InstitutionType.INSTITUTE, "حجة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-finance-economics", "معهد العلوم المالية والاقتصادية", InstitutionType.INSTITUTE, "أمانة العاصمة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-aludain-health", "معهد العدين للعلوم التقنية والصحية", InstitutionType.INSTITUTE, "إب", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-21-september", "معهد 21 سبتمبر التقني - الشغادرة", InstitutionType.INSTITUTE, "حجة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-bani-aoun", "المعهد التقني - بني عون السلام", InstitutionType.INSTITUTE, "تعز", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        InstitutionOption("ye-institute-saada-commercial", "المعهد التقني التجاري - صعدة", InstitutionType.INSTITUTE, "صعدة", verificationStatus = "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = technicalInstituteDirectorySource),
        // Additional entries transcribed from Ministry directory pages. The pages are
        // directory evidence, not confirmation of current operation or program accreditation.
        InstitutionOption("ye-univ-saba-region", "جامعة إقليم سبأ", InstitutionType.UNIVERSITY, "مأرب", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-seiyun", "جامعة سيئون", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-shabwa", "جامعة شبوة", InstitutionType.UNIVERSITY, "شبوة", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-abyan", "جامعة أبين", InstitutionType.UNIVERSITY, "أبين", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-lahj", "جامعة لحج", InstitutionType.UNIVERSITY, "لحج", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-al-mahrah", "جامعة المهرة", InstitutionType.UNIVERSITY, "المهرة", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPublicUniversitiesSource),
        InstitutionOption("ye-univ-al-adel", "جامعة العادل", InstitutionType.UNIVERSITY, "عدن", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-al-arab", "جامعة العرب", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-al-ataa", "جامعة العطاء للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "تعز", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-al-riyada", "جامعة الريادة", InstitutionType.UNIVERSITY, "عدن", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-al-saeed", "جامعة السعيد", InstitutionType.UNIVERSITY, "تعز", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-al-rowad", "جامعة الرواد", InstitutionType.UNIVERSITY, "تعز", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-alawael-modern", "جامعة الأوائل الحديثة", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-archipelago-socotra", "جامعة الأرخبيل الدولية", InstitutionType.UNIVERSITY, "سقطرى", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-german-aden", "جامعة عدن الألمانية الدولية", InstitutionType.UNIVERSITY, "عدن", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-tarim-islamic", "جامعة تريم الإسلامية", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-ahl-hadith", "جامعة أهل الحديث", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-alqalam", "جامعة القلم للعلوم الإنسانية والتطبيقية", InstitutionType.UNIVERSITY, "إب", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-genius", "جامعة جينيس للعلوم والتكنولوجيا", InstitutionType.UNIVERSITY, "ذمار", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-alrasheed", "جامعة الرشيد", InstitutionType.UNIVERSITY, "أمانة العاصمة", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-yemen", "جامعة اليمن", InstitutionType.UNIVERSITY, "أمانة العاصمة", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-wasatia", "جامعة الوسطية الشرعية للعلوم الإسلامية", InstitutionType.UNIVERSITY, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-univ-islamic-world", "الجامعة الإسلامية العالمية", InstitutionType.UNIVERSITY, "لحج", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-college-community-seiyun", "كلية المجتمع سيئون", InstitutionType.COLLEGE, "حضرموت", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryCommunityCollegesSource),
        InstitutionOption("ye-univ-gulf-aden", "جامعة خليج عدن الدولية", InstitutionType.UNIVERSITY, "الضالع", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource),
        InstitutionOption("ye-college-radfan-quran", "كلية ردفان للقرآن وعلومه", InstitutionType.COLLEGE, "لحج", verificationStatus = "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION", sourceUrl = ministryPrivateUniversitiesSource)
    )

    private val academicStructures = mapOf(
        "ye-univ-sanaa" to listOf(
            CollegeOption("كلية الطب والعلوم الصحية"),
            CollegeOption("كلية طب الأسنان"),
            CollegeOption("كلية الصيدلة"),
            CollegeOption("كلية الطب البيطري"),
            CollegeOption("كلية العلوم الطبية التطبيقية"),
            CollegeOption("كلية التربية الرياضية"),
            CollegeOption("كلية التربية أرحب"),
            CollegeOption("كلية الآداب والعلوم الإنسانية", listOf(
                "قسم اللغة العربية وآدابها", "قسم الآثار والسياحة", "قسم التاريخ والعلاقات الدولية",
                "قسم الجغرافيا والجيوإنفورماتكس", "قسم الخدمة الاجتماعية", "قسم الدراسات الإسلامية",
                "قسم الفلسفة", "قسم اللغة الإنجليزية وآدابها", "قسم اللغة الفرنسية وآدابها",
                "قسم علم الاجتماع", "قسم علم النفس", "قسم المكتبات وعلم المعلومات", "قسم الدراسات الأفريقية"
            )),
            CollegeOption("كلية التجارة والاقتصاد"),
            CollegeOption("كلية الشريعة والقانون"),
            CollegeOption("كلية العلوم", listOf("قسم الفيزياء", "قسم الكيمياء", "قسم الرياضيات", "قسم العلوم الحياتية")),
            CollegeOption("كلية الهندسة"),
            CollegeOption("كلية الإعلام"),
            CollegeOption("كلية الزراعة والأغذية والبيئة"),
            CollegeOption("كلية الحاسوب وتكنولوجيا المعلومات"),
            CollegeOption("كلية التربية والآداب والعلوم خولان"),
            CollegeOption("كلية التربية الجوف"),
            CollegeOption("كلية التربية صنعاء"),
            CollegeOption("كلية التربية والعلوم الإنسانية")
        ),
        "ye-univ-aden" to listOf(
            CollegeOption("كلية التربية - عدن", listOf(
                "قسم اللغة العربية", "قسم الدراسات الإسلامية", "قسم اللغة الإنجليزية",
                "قسم الأصول والإدارة التربوية", "قسم المناهج وطرائق التدريس", "قسم التاريخ",
                "قسم الجغرافيا", "قسم علم الاجتماع والإرشاد التربوي", "قسم علم النفس",
                "قسم الكيمياء", "قسم الأحياء", "قسم الفيزياء", "قسم الرياضيات", "قسم الحاسوب",
                "قسم معلم علوم", "قسم معلم اجتماعيات"
            )),
            CollegeOption("كلية الطب والعلوم الصحية"),
            CollegeOption("كلية العلوم الإدارية"),
            CollegeOption("كلية الاقتصاد والعلوم السياسية"),
            CollegeOption("كلية الهندسة", listOf(
                "قسم العلوم الأساسية", "قسم الهندسة المدنية", "قسم الهندسة الميكانيكية",
                "قسم الهندسة الكهربائية", "قسم الهندسة المعمارية", "قسم علوم وهندسة الحاسوب",
                "قسم الهندسة الإلكترونية والاتصالات", "قسم تكنولوجيا المعلومات", "قسم الهندسة البحرية"
            )),
            CollegeOption("كلية الحقوق"),
            CollegeOption("كلية الآداب", listOf(
                "قسم التاريخ", "قسم الجغرافيا ونظم المعلومات الجغرافية", "قسم الفلسفة",
                "قسم علم الاجتماع", "قسم اللغة الفرنسية", "قسم علم النفس", "قسم الآثار والسياحة",
                "قسم الخدمة الاجتماعية", "قسم اللغة العربية وآدابها", "قسم المكتبات والمعلومات",
                "قسم اللغة والدراسات الألمانية", "قسم الفنون والتصميم",
                "قسم اللغة الإنجليزية وآدابها", "قسم الدراسات الإسلامية وعلوم القرآن"
            )),
            CollegeOption("كلية الضالع الجامعية", listOf(
                "قسم الدراسات الإسلامية", "قسم اللغة العربية", "قسم الرياضيات", "قسم الفيزياء",
                "قسم الأحياء", "قسم الكيمياء", "قسم اللغة الإنجليزية", "قسم التربية وعلم النفس",
                "قسم الحاسوب"
            )),
            CollegeOption("كلية طب الأسنان"),
            CollegeOption("كلية الصيدلة"),
            CollegeOption("كلية اللغات والترجمة"),
            CollegeOption("كلية العلوم", listOf(
                "قسم علوم الحياة", "قسم الرياضيات", "قسم الكيمياء", "قسم الفيزياء"
            )),
            CollegeOption("كلية التمريض"),
            CollegeOption("كلية الحاسوب وتكنولوجيا المعلومات"),
            CollegeOption("كلية التربية الرياضية والتغذية العلاجية"),
            CollegeOption("كلية العلوم الاجتماعية والإنسانية - التعليم عن بعد"),
            CollegeOption("كلية الإعلام")
        ),
        "ye-univ-taiz" to listOf(
            CollegeOption("كلية الطب والعلوم الصحية"),
            CollegeOption("كلية السعيد للهندسة وتقنية المعلومات"),
            CollegeOption("كلية العلوم الإدارية", listOf(
                "قسم المحاسبة", "قسم إدارة الأعمال", "قسم العلوم المالية والمصرفية",
                "قسم التسويق", "قسم علوم البيانات وتكنولوجيا المعلومات"
            )),
            CollegeOption("كلية العلوم التطبيقية", listOf(
                "قسم الأمن السيبراني", "قسم الذكاء الاصطناعي", "قسم علوم الحاسوب"
            )),
            CollegeOption("كلية الآداب", listOf(
                "قسم الجرافيكس", "قسم اللغة الإنجليزية وآدابها", "قسم الإعلام وعلوم الاتصال"
            )),
            CollegeOption("كلية التربية"),
            CollegeOption("كلية اللغات والترجمة"),
            CollegeOption("كلية الحقوق")
        ),
        "ye-univ-ibb" to listOf(
            CollegeOption("كلية القانون"),
            CollegeOption("كلية التربية"),
            CollegeOption("كلية الطب والعلوم الصحية"),
            CollegeOption("كلية طب الأسنان"),
            CollegeOption("كلية العلوم الإدارية"),
            CollegeOption("كلية الحاسبات والعلوم التطبيقية"),
            CollegeOption("كلية الآداب"),
            CollegeOption("كلية الزراعة وعلوم الأغذية")
        ),
        "ye-univ-hadhramout" to listOf(
            CollegeOption("كلية الآداب"),
            CollegeOption("كلية القانون"),
            CollegeOption("كلية البنات"),
            CollegeOption("كلية التربية - المكلا"),
            CollegeOption("كلية التربية - سقطرى"),
            CollegeOption("كلية التعليم المفتوح"),
            CollegeOption("كلية الطب والعلوم الصحية"),
            CollegeOption("كلية الهندسة والبترول"),
            CollegeOption("كلية العلوم الإدارية"),
            CollegeOption("كلية العلوم"),
            CollegeOption("كلية العلوم البيئية والأحياء البحرية"),
            CollegeOption("كلية الحاسبات وتقنية المعلومات"),
            CollegeOption("كلية التمريض")
        )
    )

    fun collegesFor(institutionId: String): List<CollegeOption> =
        academicStructures[institutionId.trim()].orEmpty()

    fun departmentsFor(institutionId: String, collegeName: String): List<String> =
        collegesFor(institutionId).firstOrNull { it.nameAr == collegeName }?.departments.orEmpty()

    /** Official faculty page used to verify the selected college and its listed departments. */
    fun collegeSourceFor(institutionId: String, collegeName: String): String? {
        if (collegesFor(institutionId).none { it.nameAr == collegeName }) return null
        return when (institutionId) {
            "ye-univ-aden" -> when (collegeName) {
                "كلية العلوم" -> adenScienceDepartmentsSource
                "كلية التربية - عدن" -> adenEducationDepartmentsSource
                "كلية الآداب" -> adenArtsDepartmentsSource
                "كلية الهندسة" -> adenEngineeringDepartmentsSource
                "كلية الضالع الجامعية" -> adenDhalaaDepartmentsSource
                else -> adenAcademicDirectorySource
            }
            "ye-univ-sanaa" -> when (collegeName) {
                "كلية العلوم" -> sanaaScienceDepartmentsSource
                "كلية الآداب والعلوم الإنسانية" -> sanaaArtsDepartmentsSource
                else -> sanaaAcademicDirectorySource
            }
            "ye-univ-taiz" -> taizOfficialStudentAffairsSource
            "ye-univ-ibb" -> ibbOfficialUniversitySource
            "ye-univ-hadhramout" -> hadhramoutOfficialUniversitySource
            else -> null
        }
    }

    private val sourcedAcademicPrograms = listOf(
        AcademicProgramReference("ye-univ-taiz", "كلية الطب والعلوم الصحية", "الطب العام والجراحة", "قبول 2026/2027", taizOfficialStudentAffairsSource),
        AcademicProgramReference("ye-univ-taiz", "كلية الطب والعلوم الصحية", "طب وجراحة الفم والأسنان", "قبول 2026/2027", taizOfficialStudentAffairsSource),
        AcademicProgramReference("ye-univ-taiz", "كلية الطب والعلوم الصحية", "الصيدلة", "قبول 2026/2027", taizOfficialStudentAffairsSource),
        AcademicProgramReference("ye-univ-taiz", "كلية الطب والعلوم الصحية", "المختبرات الطبية", "قبول 2026/2027", taizOfficialStudentAffairsSource),
        AcademicProgramReference("ye-univ-taiz", "كلية الطب والعلوم الصحية", "التمريض العالي", "قبول 2026/2027", taizOfficialStudentAffairsSource),
        AcademicProgramReference("ye-univ-ibb", "كلية الطب والعلوم الصحية", "الطب البشري", "برامج الكلية المنشورة", ibbOfficialUniversitySource),
        AcademicProgramReference("ye-univ-ibb", "كلية الطب والعلوم الصحية", "المختبرات الطبية", "برامج الكلية المنشورة", ibbOfficialUniversitySource),
        AcademicProgramReference("ye-univ-ibb", "كلية الطب والعلوم الصحية", "التغذية السريرية والحميات", "برامج الكلية المنشورة", ibbOfficialUniversitySource)
    )

    fun programReferencesFor(
        institutionId: String,
        collegeName: String,
        departmentName: String = ""
    ): List<AcademicProgramReference> = sourcedAcademicPrograms.filter { reference ->
        reference.institutionId == institutionId &&
            reference.collegeNameAr == collegeName &&
            (reference.departmentNameAr == null || reference.departmentNameAr == departmentName)
    }

    fun programReferenceFor(
        institutionId: String,
        collegeName: String,
        programName: String,
        departmentName: String = ""
    ): AcademicProgramReference? = programReferencesFor(institutionId, collegeName, departmentName)
        .firstOrNull { it.programNameAr == programName }

    fun programsFor(institutionId: String, collegeName: String, departmentName: String): List<String> {
        val sourcedPrograms = programReferencesFor(institutionId, collegeName, departmentName)
            .map { it.programNameAr }
        if (sourcedPrograms.isNotEmpty()) return sourcedPrograms
        if (institutionId == "ye-univ-sanaa" && collegeName == "كلية العلوم") {
            return when (departmentName) {
                "قسم الفيزياء" -> listOf("الفيزياء")
                "قسم الكيمياء" -> listOf("الكيمياء")
                "قسم الرياضيات" -> listOf("الرياضيات")
                "قسم العلوم الحياتية" -> listOf("العلوم الحياتية")
                else -> emptyList()
            }
        }
        if (institutionId == "ye-univ-sanaa" && collegeName == "كلية الآداب والعلوم الإنسانية") {
            return when (departmentName) {
                "قسم اللغة العربية وآدابها" -> listOf("اللغة العربية وآدابها")
                "قسم الآثار والسياحة" -> listOf("الآثار", "السياحة")
                "قسم التاريخ والعلاقات الدولية" -> listOf("التاريخ", "العلاقات الدولية")
                "قسم الجغرافيا والجيوإنفورماتكس" -> listOf("الجغرافيا ونظم المعلومات الجغرافية")
                "قسم الخدمة الاجتماعية" -> listOf("الخدمة الاجتماعية")
                "قسم الدراسات الإسلامية" -> listOf("الدراسات الإسلامية")
                "قسم الفلسفة" -> listOf("الفلسفة")
                "قسم اللغة الإنجليزية وآدابها" -> listOf("اللغة الإنجليزية وآدابها")
                "قسم اللغة الفرنسية وآدابها" -> listOf("اللغة الفرنسية وآدابها")
                "قسم علم الاجتماع" -> listOf("علم الاجتماع")
                "قسم علم النفس" -> listOf("علم النفس")
                "قسم المكتبات وعلم المعلومات" -> listOf("المكتبات وعلم المعلومات")
                "قسم الدراسات الأفريقية" -> listOf("الدراسات الأفريقية")
                else -> emptyList()
            }
        }
        if (institutionId == "ye-univ-aden" && collegeName == "كلية الهندسة") {
            return when (departmentName) {
                "قسم الهندسة المدنية" -> listOf("الهندسة المدنية")
                "قسم الهندسة الميكانيكية" -> listOf("الهندسة الميكانيكية")
                "قسم الهندسة الكهربائية" -> listOf("الهندسة الكهربائية")
                "قسم الهندسة المعمارية" -> listOf("الهندسة المعمارية")
                "قسم علوم وهندسة الحاسوب" -> listOf("علوم وهندسة الحاسوب")
                "قسم الهندسة الإلكترونية والاتصالات" -> listOf("الهندسة الإلكترونية والاتصالات")
                "قسم تكنولوجيا المعلومات" -> listOf("تكنولوجيا المعلومات")
                else -> emptyList()
            }
        }
        return emptyList()
    }

    val universityLevels = (1..8).map { "المستوى $it" }
    val instituteLevels = (1..6).map { "المستوى $it" }
    val semesters = listOf("الفصل الأول", "الفصل الثاني", "الفصل الصيفي")

    fun institutionById(id: String): InstitutionOption? =
        institutions.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) }

    fun institutionByName(name: String): InstitutionOption? {
        val normalized = normalizeArabic(name)
        if (normalized.isBlank()) return null
        return institutions.firstOrNull { normalizeArabic(it.nameAr) == normalized }
    }

    fun institutionVerificationMessageAr(id: String): String? =
        when (institutionById(id)?.verificationStatus) {
            "MINISTRY_DIRECTORY_LISTED_NEEDS_CURRENT_CONFIRMATION" ->
                "مدرجة في دليل وزارة التعليم العالي؛ الإدراج لا يثبت الاعتماد البرامجي أو استمرار تشغيل كل برنامج."
            "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION" ->
                "مدرجة في بوابة القبول الحكومية؛ يلزم تأكيد استمرار فتح المعهد والبرامج في العام الحالي."
            "HISTORICAL_CANDIDATE_NEEDS_CURRENT_CONFIRMATION" ->
                "هذا مرجع تاريخي فقط، ويحتاج إلى تحقق حديث قبل اعتماده."
            "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION" ->
                "مرشح من دليل مدارس مستقل، ويحتاج إلى تأكيد مباشر من المدرسة والجهة التعليمية."
            "NEEDS_MINISTRY_VERIFICATION" ->
                "مرشح من دليل مؤسسات مستقل؛ يلزم التحقق من إدراجه الحالي لدى الوزارة."
            else -> null
        }

    fun institutionSourceFor(id: String): String? =
        institutionById(id)?.sourceUrl?.takeIf { it.startsWith("https://") }

    fun canonicalInstitutionId(name: String): String? =
        institutionByName(name)?.id

    fun institutionsOf(type: InstitutionType): List<InstitutionOption> =
        institutions.filter { it.type == type }

    fun isHigherEducationInstitution(id: String): Boolean =
        institutionById(id)?.type?.let {
            it == InstitutionType.UNIVERSITY || it == InstitutionType.COLLEGE
        } == true || id.startsWith("ye-higher-education-user-")

    fun provisionalHigherEducationId(name: String): String {
        val normalized = name.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        require(normalized.isNotBlank()) { "institution name is required" }
        return "ye-higher-education-user-$normalized"
    }

    fun isInstituteInstitution(id: String): Boolean =
        institutionById(id)?.type == InstitutionType.INSTITUTE || id.startsWith("ye-institute-user-")

    fun schoolScopeId(region: String, system: SchoolSystem): String {
        require(region in governorates) { "unknown Yemen governorate" }
        require(system != SchoolSystem.OTHER) { "choose a recognized school system" }
        val systemKey = if (system == SchoolSystem.SANAA) "صنعاء" else "عدن"
        val regionKey = region.trim().lowercase()
            .replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-")
            .trim('-')
        return "ye-school-$regionKey-$systemKey"
    }

    /**
     * Stable local identity for a manually entered school. School names are
     * user supplied until an authoritative school directory is available.
     */
    fun schoolInstitutionId(region: String, system: SchoolSystem, schoolName: String): String {
        require(isKnownGovernorate(region)) { "unknown Yemen governorate" }
        require(system != SchoolSystem.OTHER) { "choose a recognized school system" }
        val normalizedName = normalizeArabic(schoolName)
        require(normalizedName.length in 2..120) { "school name must contain 2 to 120 characters" }
        require(normalizedName.none { it.code < 0x20 || it.code == 0x7f }) { "school name contains invalid characters" }
        val regionKey = normalizeArabic(region).replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-").trim('-')
        val schoolKey = normalizedName.replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "-").trim('-')
        val systemKey = if (system == SchoolSystem.SANAA) "sanaa" else "aden"
        return "ye-school-$regionKey-$systemKey-$schoolKey"
    }

    fun institutionOptions(type: InstitutionType): List<InstitutionOption> =
        institutionsOf(type).sortedBy { normalizeArabic(it.nameAr) }

    /** Returns directory candidates for one governorate without implying current accreditation. */
    fun institutionsInRegion(
        region: String,
        type: InstitutionType? = null
    ): List<InstitutionOption> {
        val normalizedRegion = normalizeArabic(region)
        if (normalizedRegion.isBlank()) return emptyList()
        return institutions.filter { institution ->
            normalizeArabic(institution.regionAr) == normalizedRegion &&
                (type == null || institution.type == type)
        }.sortedBy { normalizeArabic(it.nameAr) }
    }

    /** Searches only the local Yemen directory and never invents a matching institution. */
    fun searchInstitutions(
        query: String,
        type: InstitutionType? = null,
        region: String? = null
    ): List<InstitutionOption> {
        val normalizedQuery = normalizeArabic(query)
        if (normalizedQuery.isBlank()) return emptyList()
        val normalizedRegion = region?.let(::normalizeArabic)
        return institutions.filter { institution ->
            val matchesQuery = normalizeArabic(institution.nameAr).contains(normalizedQuery) ||
                normalizeArabic(institution.id).contains(normalizedQuery)
            val matchesType = type == null || institution.type == type
            val matchesRegion = normalizedRegion.isNullOrBlank() ||
                normalizeArabic(institution.regionAr) == normalizedRegion
            matchesQuery && matchesType && matchesRegion
        }.sortedBy { normalizeArabic(it.nameAr) }
    }

    fun isKnownGovernorate(region: String): Boolean =
        governorates.any { normalizeArabic(it) == normalizeArabic(region) }

    /**
     * Structural checks for the bundled directory. These checks do not verify
     * accreditation, operation status, or the completeness of any institution.
     */
    fun catalogIntegrityIssues(): List<String> = buildList {
        if (governorates.size != governorates.distinct().size) add("duplicate-governorate")
        if (institutions.map { it.id }.size != institutions.map { it.id }.distinct().size) {
            add("duplicate-institution-id")
        }
        if (institutions.any { it.id.isBlank() || it.nameAr.isBlank() }) add("blank-institution-identity")
        if (institutions.any { !isKnownGovernorate(it.regionAr) }) add("unknown-institution-region")
        if (institutions.any { !it.sourceUrl.startsWith("https://") }) add("insecure-institution-source")
        if (institutions.filter { it.type == InstitutionType.INSTITUTE }.any {
                it.verificationStatus !in setOf(
                    "HISTORICAL_CANDIDATE_NEEDS_CURRENT_CONFIRMATION",
                    "MINISTRY_ADMISSION_PORTAL_LISTED_NEEDS_CURRENT_CONFIRMATION"
                )
            }) add("institute-verification-status-mismatch")
        if (institutions.filter { it.type == InstitutionType.SCHOOL }.any {
                it.verificationStatus != "SCHOOL_DIRECTORY_CANDIDATE_NEEDS_CONFIRMATION"
            }) add("school-verification-status-mismatch")
    }

    /** Arabic search normalization: diacritics, tatweel, alef variants and spacing. */
    fun normalizeArabic(value: String): String = value.trim().lowercase()
        .replace(Regex("[\\u064B-\\u065F\\u0670\\u0640]"), "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
        .replace('ى', 'ي').replace('ة', 'ه')
        .replace(Regex("\\s+"), " ")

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
