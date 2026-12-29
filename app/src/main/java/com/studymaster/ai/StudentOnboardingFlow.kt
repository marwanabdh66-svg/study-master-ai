package com.studymaster.ai

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studymaster.ai.data.local.StudentProfileEntity
import com.studymaster.ai.data.repository.StudentProfileRepository
import kotlinx.coroutines.launch
import java.util.UUID

private data class StudentDraft(
    val name: String = "",
    val age: String = "",
    val stage: String = "",
    val grade: String = "",
    val educationType: String = "حكومي",
    val governorate: String = "صنعاء",
    val school: String = "",
    val university: String = "",
    val faculty: String = "",
    val specialization: String = "",
    val academicLevel: String = "",
    val curriculum: String = "yemen"
)

@Composable
fun StudentOnboardingFlow(
    repository: StudentProfileRepository,
    onConfirmed: (String, String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("student_onboarding_draft", Context.MODE_PRIVATE) }
    fun readDraft() = StudentDraft(
        name = prefs.getString("name", "").orEmpty(),
        age = prefs.getString("age", "").orEmpty(),
        stage = prefs.getString("stage", "").orEmpty(),
        grade = prefs.getString("grade", "").orEmpty(),
        educationType = prefs.getString("educationType", "حكومي").orEmpty(),
        governorate = prefs.getString("governorate", "صنعاء").orEmpty(),
        school = prefs.getString("school", "").orEmpty(),
        university = prefs.getString("university", "").orEmpty(),
        faculty = prefs.getString("faculty", "").orEmpty(),
        specialization = prefs.getString("specialization", "").orEmpty(),
        academicLevel = prefs.getString("academicLevel", "").orEmpty(),
        curriculum = prefs.getString("curriculum", "yemen").orEmpty()
    )
    var draft by remember { mutableStateOf(readDraft()) }
    var page by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val blue = Color(0xFF1760D8)
    val gold = Color(0xFFEAA026)
    val ink = Color(0xFF17345C)

    fun update(next: StudentDraft) {
        draft = next
        prefs.edit()
            .putString("name", next.name).putString("age", next.age)
            .putString("stage", next.stage).putString("grade", next.grade)
            .putString("educationType", next.educationType).putString("governorate", next.governorate)
            .putString("school", next.school).putString("university", next.university)
            .putString("faculty", next.faculty).putString("specialization", next.specialization)
            .putString("academicLevel", next.academicLevel).putString("curriculum", next.curriculum).apply()
    }

    val titles = listOf("بيانات الطالب", "المرحلة الدراسية", "المدرسة أو الجامعة", "المنهج والتأكيد")
    val pageValid = when (page) {
        0 -> draft.name.isNotBlank() && (draft.age.isBlank() || (draft.age.toIntOrNull() ?: 0) in 4..100)
        1 -> draft.stage.isNotBlank() && draft.grade.isNotBlank()
        2 -> if (draft.stage.contains("جامع")) draft.university.isNotBlank() else true
        else -> draft.curriculum.isNotBlank()
    }

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFEAF7FF)).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Surface(shape = RoundedCornerShape(22.dp), color = blue) {
                Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.padding(17.dp).size(38.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("مرحباً بك في STUDY MASTER AI", color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("لنُعدّ مساحة التعلّم المناسبة لك", color = Color(0xFF62758F), fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(titles.size) { index ->
                    Box(Modifier.weight(1f).height(5.dp).background(if (index <= page) gold else Color(0xFFD2E2F1), RoundedCornerShape(5.dp)))
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.fillMaxWidth().padding(17.dp)) {
                    Text("الخطوة ${page + 1} من 4", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(titles[page], color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    when (page) {
                        0 -> {
                            DraftField("اسم الطالب", draft.name, { update(draft.copy(name = it)) })
                            DraftField("العمر (اختياري)", draft.age, { update(draft.copy(age = it)) }, KeyboardType.Number)
                        }
                        1 -> {
                            DraftField("المرحلة (مثال: أساسي، ثانوي، جامعي)", draft.stage, { update(draft.copy(stage = it)) })
                            DraftField("الصف أو المستوى", draft.grade, { update(draft.copy(grade = it)) })
                            DraftField("نوع التعليم (حكومي / أهلي / دولي)", draft.educationType, { update(draft.copy(educationType = it)) })
                            DraftField("المحافظة", draft.governorate, { update(draft.copy(governorate = it)) })
                        }
                        2 -> {
                            if (draft.stage.contains("جامع")) {
                                DraftField("اسم الجامعة", draft.university, { update(draft.copy(university = it)) })
                                DraftField("الكلية", draft.faculty, { update(draft.copy(faculty = it)) })
                                DraftField("التخصص", draft.specialization, { update(draft.copy(specialization = it)) })
                                DraftField("المستوى الأكاديمي", draft.academicLevel, { update(draft.copy(academicLevel = it)) })
                            } else {
                                DraftField("اسم المدرسة أو المعهد (اختياري)", draft.school, { update(draft.copy(school = it)) })
                            }
                        }
                        else -> {
                            DraftField("معرّف المنهج (مثال: yemen)", draft.curriculum, { update(draft.copy(curriculum = it)) })
                            Spacer(Modifier.height(7.dp))
                            Text("مراجعة البيانات", color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("الاسم: ${draft.name}  •  المرحلة: ${draft.stage}  •  الصف/المستوى: ${draft.grade}", color = Color(0xFF62758F), fontSize = 11.sp)
                            Text("المحافظة: ${draft.governorate}  •  المنهج: ${draft.curriculum}", color = Color(0xFF62758F), fontSize = 11.sp)
                        }
                    }
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(7.dp))
                        Text(error, color = Color(0xFFB3261E), fontSize = 11.sp)
                    }
                    Spacer(Modifier.height(15.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { if (page > 0) { page--; error = "" } },
                            enabled = page > 0 && !saving,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Icon(Icons.Default.ArrowForward, null); Text("السابق") }
                        Button(
                            onClick = {
                                error = when {
                                    page == 0 && draft.name.isBlank() -> "اكتب اسم الطالب للمتابعة."
                                    page == 0 && draft.age.isNotBlank() && (draft.age.toIntOrNull() ?: 0) !in 4..100 -> "تحقق من العمر."
                                    page == 1 && (draft.stage.isBlank() || draft.grade.isBlank()) -> "أكمل المرحلة والصف أو المستوى."
                                    page == 2 && draft.stage.contains("جامع") && draft.university.isBlank() -> "اكتب اسم الجامعة."
                                    else -> ""
                                }
                                if (error.isBlank()) {
                                    if (page < 3) page++ else {
                                        saving = true
                                        scope.launch {
                                            try {
                                                val id = UUID.randomUUID().toString()
                                                val profile = StudentProfileEntity(
                                                    studentId = id,
                                                    displayName = draft.name.trim(),
                                                    age = draft.age.toIntOrNull(),
                                                    educationStage = draft.stage.trim(),
                                                    gradeLevel = draft.grade.trim(),
                                                    educationType = draft.educationType.trim(),
                                                    governorate = draft.governorate.trim().ifBlank { null },
                                                    schoolName = draft.school.trim().ifBlank { null },
                                                    universityName = draft.university.trim().ifBlank { null },
                                                    facultyName = draft.faculty.trim().ifBlank { null },
                                                    specialization = draft.specialization.trim().ifBlank { null },
                                                    academicLevel = draft.academicLevel.trim().ifBlank { null },
                                                    curriculumId = draft.curriculum.trim(),
                                                    preferredLanguage = "ar"
                                                )
                                                repository.createProfile(profile)
                                                check(repository.confirmProfile(id)) { "تعذر تأكيد ملف الطالب." }
                                                prefs.edit().clear().apply()
                                                onConfirmed(id, draft.name.trim())
                                            } catch (e: Exception) {
                                                error = "تعذر حفظ البيانات. أعد المحاولة."
                                                saving = false
                                            }
                                        }
                                    }
                                }
                            },
                            enabled = pageValid && !saving,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = blue)
                        ) {
                            if (saving) CircularProgressIndicator(Modifier.size(17.dp), color = Color.White, strokeWidth = 2.dp)
                            else Text(if (page == 3) "تأكيد وإنشاء الملف" else "التالي")
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("تُحفظ إجاباتك على هذا الجهاز أثناء التسجيل.", color = Color(0xFF62758F), fontSize = 10.sp)
        }
    }
}

@Composable
private fun DraftField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}
