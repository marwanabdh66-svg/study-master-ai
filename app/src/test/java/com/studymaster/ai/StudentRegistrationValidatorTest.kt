package com.studymaster.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StudentRegistrationValidatorTest {
    @Test
    fun acceptsValidIdentityWithArabicAgeDigits() {
        assertNull(StudentRegistrationValidator.validateIdentity("مروان", "١٨", "جامعي"))
    }

    @Test
    fun acceptsPersianAgeDigitsAndTrimsName() {
        assertNull(StudentRegistrationValidator.validateIdentity("  أحمد  ", "۲۱", "مدرسي"))
    }

    @Test
    fun rejectsBlankOrTooShortNames() {
        assertEquals("أدخل اسم الطالب.", StudentRegistrationValidator.validateIdentity("   ", "18", "جامعي"))
        assertEquals("يجب أن يكون الاسم بين حرفين و60 حرفاً.", StudentRegistrationValidator.validateIdentity("م", "18", "جامعي"))
    }

    @Test
    fun rejectsOverlongAndControlCharacterNames() {
        assertEquals("يجب أن يكون الاسم بين حرفين و60 حرفاً.", StudentRegistrationValidator.validateIdentity("أ".repeat(61), "18", "جامعي"))
        assertEquals("أزل الرموز غير الصالحة من الاسم.", StudentRegistrationValidator.validateIdentity("مروان\nأحمد", "18", "جامعي"))
    }

    @Test
    fun validatesAgeRangeAndRejectsMalformedAge() {
        listOf("", "abc", "2", "101", "٣٫٥").forEach { age ->
            assertEquals("أدخل عمراً صحيحاً بين 3 و100.", StudentRegistrationValidator.validateIdentity("مروان", age, "جامعي"))
        }
        assertNull(StudentRegistrationValidator.validateIdentity("مروان", "٣", "معهد"))
        assertNull(StudentRegistrationValidator.validateIdentity("مروان", "١٠٠", "مدرسي"))
    }

    @Test
    fun rejectsUnsupportedEducationTrack() {
        assertEquals("اختر نوع التعليم.", StudentRegistrationValidator.validateIdentity("مروان", "18", "غير محدد"))
    }
}
