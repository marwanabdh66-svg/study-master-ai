package com.studymaster.ai.learning

data class HomeworkImageDescriptor(
    val contentUri: String,
    val mimeType: String,
    val byteSize: Long,
    val studentScopeId: String,
    val subjectId: String?,
    val hasReadPermission: Boolean
)

data class HomeworkImageIntakeResult(
    val accepted: Boolean,
    val safeReason: String,
    val normalizedMimeType: String? = null
)

/** Validates a user-selected image before any optional backend/OCR processing. */
object HomeworkImageIntakePolicy {
    const val MAX_IMAGE_BYTES = 12L * 1024L * 1024L
    private val supportedTypes = setOf("image/jpeg", "image/png", "image/webp")

    fun validate(image: HomeworkImageDescriptor, activeStudentScopeId: String): HomeworkImageIntakeResult {
        if (activeStudentScopeId.isBlank() || image.studentScopeId != activeStudentScopeId)
            return HomeworkImageIntakeResult(false, "الصورة لا تتبع ملف الطالب الحالي.")
        if (!image.hasReadPermission)
            return HomeworkImageIntakeResult(false, "تعذر الوصول إلى الصورة المختارة.")
        if (!image.contentUri.startsWith("content://"))
            return HomeworkImageIntakeResult(false, "مصدر الصورة غير صالح.")
        val mime = image.mimeType.trim().lowercase()
        if (mime !in supportedTypes)
            return HomeworkImageIntakeResult(false, "صيغة الصورة غير مدعومة.")
        if (image.byteSize <= 0 || image.byteSize > MAX_IMAGE_BYTES)
            return HomeworkImageIntakeResult(false, "حجم الصورة غير مناسب؛ اختر صورة أصغر.")
        if (image.subjectId != null && image.subjectId.isBlank())
            return HomeworkImageIntakeResult(false, "المادة المحددة غير صالحة.")
        return HomeworkImageIntakeResult(true, "الصورة جاهزة للمعالجة عند توفر خدمة التحليل.", mime)
    }
}
