package com.studymaster.ai.data.catalog

/**
 * Source-backed university course plans.
 * A listed plan is shown only for its exact institution/program/level/semester.
 * It is not a downloadable textbook or proof of current-year validity.
 */
data class AcademicCourseReference(
    val institutionId: String,
    val collegeNameAr: String,
    val departmentNameAr: String,
    val programNameAr: String,
    val levelNameAr: String,
    val semesterNameAr: String,
    val courseNameAr: String,
    val courseCode: String,
    val creditHours: Int,
    val sourceUrl: String,
    val sourceLabel: String
)

object AcademicCourseCatalog {
    const val hadhramoutBusinessAdministrationSource =
        "https://hu.edu.ye/adminfac/en/business-adminstration/"

    private val hadhramoutBusinessFirstYear = listOf(
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "اللغة العربية 1", "ARAB 111", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "اللغة الإنجليزية 1", "ENG 112", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "الثقافة الإسلامية 1", "ISLAM 113", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "مهارات الحاسوب", "CSC 114", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "مبادئ المحاسبة 1", "ACC 115", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "مبادئ الإدارة 1", "ADM 116", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "الاقتصاد الجزئي", "ECON 117", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الأول", "الرياضيات", "MAT 118", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "اللغة العربية 2", "ARAB 121", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "اللغة الإنجليزية 2", "ENG 122", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "الثقافة الإسلامية 2", "ISLAM 123", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "مبادئ المحاسبة 2", "ACC 124", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "مبادئ الإدارة 2", "ADM 125", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "الاقتصاد الكلي", "ECON 126", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 1", "الفصل الثاني", "مبادئ الإحصاء", "ADM 127", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "إدارة المخاطر والتأمين", "ADM 211", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "القانون التجاري", "LAW 212", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "المحاسبة المالية المتوسطة", "ACC 213", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "الأساليب الكمية", "ADM 214", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "محاسبة الشركات", "ACC 215", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الأول", "إدارة التسويق 1", "ADM 216", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "مهارات الاتصال", "SSS 221", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "المراسلات التجارية باللغة الإنجليزية", "ADM 222", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "أسس البحث العلمي", "ADM 211", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "بحوث العمليات", "ADM 224", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "إدارة الموارد البشرية", "ADM 225", 4, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 2", "الفصل الثاني", "إدارة التسويق 2", "ADM 226", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "محاسبة التكاليف 1", "ACC 311", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "إدارة المنظمات الخدمية", "ADM 312", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "إدارة المصارف", "ADM 313", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "نظرية المنظمة", "MAR 314", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "إدارة الإنتاج والعمليات", "ADM 315", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الأول", "الإدارة المالية", "ADM 316", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "محاسبة التكاليف 2", "ACC 321", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "إدارة المواد والإمداد", "ADM 322", 4, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "تخطيط الإنتاج والرقابة", "ADM 323", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "قراءات إدارية باللغة الإنجليزية", "ADM 324", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "السلوك التنظيمي", "ADM 325", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 3", "الفصل الثاني", "التحليل المالي", "ADM 326", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الأول", "الإدارة الاستراتيجية 1", "ADM 411", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الأول", "المحاسبة الإدارية 1", "ACC 412", 4, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الأول", "نظم المعلومات الإدارية", "ADM 413", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الأول", "الإدارة الدولية", "ADM 414", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الأول", "نظم إدارة الجودة", "ADM 415", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الثاني", "الإدارة الاستراتيجية 2", "ADM 421", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الثاني", "التسويق الدولي", "MAR 422", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الثاني", "الإدارة الإلكترونية", "ADM 423", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الثاني", "تطبيقات الحاسوب في الإدارة", "ADM 424", 3, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة"),
        AcademicCourseReference("ye-univ-hadhramout", "كلية العلوم الإدارية", "قسم إدارة الأعمال", "إدارة الأعمال", "المستوى 4", "الفصل الثاني", "مشروع البحث", "ADM 425", 2, hadhramoutBusinessAdministrationSource, "خطة قسم إدارة الأعمال المنشورة")
    )

    fun coursesFor(
        institutionId: String,
        collegeName: String,
        departmentName: String,
        programName: String,
        levelName: String,
        semesterName: String
    ): List<AcademicCourseReference> {
        if (semesterName !in setOf("الفصل الأول", "الفصل الثاني")) return emptyList()
        return hadhramoutBusinessFirstYear.filter {
            it.institutionId == institutionId &&
                it.collegeNameAr == collegeName &&
                it.departmentNameAr == departmentName &&
                it.programNameAr == programName &&
                it.levelNameAr == levelName &&
                it.semesterNameAr == semesterName
        }
    }

    fun allReferences(): List<AcademicCourseReference> = hadhramoutBusinessFirstYear
}
