package com.studymaster.ai

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.studymaster.ai.data.repository.EducationCatalogRepository
import com.studymaster.ai.data.repository.StudentProfileRepository
import kotlinx.coroutines.launch
import java.util.UUID

private data class StudentDraft(
    val name: String = "",
    val age: String = "",
    val stage: String = "",
    val grade: String = "",
    val educationType: String = "general",
    val governorate: String = "أمانة العاصمة",
    val school: String = "",
    val university: String = "",
    val institutionId: String = "",
    val faculty: String = "",
    val specialization: String = "",
    val academicLevel: String = "",
    val curriculum: String = ""
)

@Composable
fun StudentOnboardingFlow(
    repository: StudentProfileRepository,
    onConfirmed: (String, String) -> Unit
) {
    val context = LocalContext.current
    val catalog = remember(context) { EducationCatalogRepository(context.applicationContext) }
    val prefs = remember(context) { context.getSharedPreferences("student_onboarding_draft", Context.MODE_PRIVATE) }
    fun readDraft() = StudentDraft(
        name = prefs.getString("name", "").orEmpty(),
        age = prefs.getString("age", "").orEmpty(),
        stage = prefs.getString("stage", "").orEmpty(),
        grade = prefs.getString("grade", "").orEmpty(),
        educationType = prefs.getString("educationType", "general").orEmpty(),
        governorate = prefs.getString("governorate", "أمانة العاصمة").orEmpty(),
        school = prefs.getString("school", "").orEmpty(),
        university = prefs.getString("university", "").orEmpty(),
        institutionId = prefs.getString("institutionId", "").orEmpty(),
        faculty = prefs.getString("faculty", "").orEmpty(),
        specialization = prefs.getString("specialization", "").orEmpty(),
        academicLevel = prefs.getString("academicLevel", "").orEmpty(),
        curriculum = prefs.getString("curriculum", "").orEmpty()
    )
    var draft by remember { mutableStateOf(readDraft()) }
    var page by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val stepColors = listOf(
        Color(0xFFE53935), // بيانات الطالب
        Color(0xFFF57C00), // المرحلة والصف
        Color(0xFF795548), // المؤسسة التعليمية
        Color(0xFF1769E0)  // المنهج والتأكيد
    )
    val blue = stepColors[page.coerceIn(0, stepColors.lastIndex)]
    val gold = blue.copy(alpha = 0.78f)
    val pageBackground = listOf(
        Color(0xFFFFF5F5), Color(0xFFFFF8F0),
        Color(0xFFFAF6F3), Color(0xFFF3F7FF)
    )[page.coerceIn(0, 3)]
    val ink = Color(0xFF17345C)

    val allInstitutions by catalog.observeInstitutions().collectAsState(initial = emptyList())
    val allCurricula by catalog.observeCurricula().collectAsState(initial = emptyList())
    val universityInstitutions = remember(allInstitutions) {
        allInstitutions.filter { it.institutionType == "public_university" || it.institutionType == "private_university" }
    }
    val schoolInstitutions = remember(allInstitutions) {
        allInstitutions.filter { it.institutionType == "school" }
    }
    val selectedInstitution = universityInstitutions.firstOrNull { it.institutionId == draft.institutionId }
    val availableCurricula by remember(catalog, draft.institutionId, draft.stage) {
        catalog.observeCurricula(
            institutionId = draft.institutionId.ifBlank { null },
            educationStage = draft.stage.ifBlank { null },
            gradeLevel = null
        )
    }.collectAsState(initial = emptyList())
    val curricula by remember(catalog, draft.institutionId, draft.stage, draft.grade) {
        catalog.observeCurricula(
            institutionId = draft.institutionId.ifBlank { null },
            educationStage = draft.stage.ifBlank { null },
            gradeLevel = draft.grade.ifBlank { null }
        )
    }.collectAsState(initial = emptyList())

    fun update(next: StudentDraft) {
        draft = next
        prefs.edit()
            .putString("name", next.name).putString("age", next.age)
            .putString("stage", next.stage).putString("grade", next.grade)
            .putString("educationType", next.educationType).putString("governorate", next.governorate)
            .putString("school", next.school).putString("university", next.university)
            .putString("institutionId", next.institutionId).putString("faculty", next.faculty)
            .putString("specialization", next.specialization).putString("academicLevel", next.academicLevel)
            .putString("curriculum", next.curriculum).apply()
    }

    val stageOptions = buildList {
        if (allCurricula.any { it.educationStage == "basic" }) add("basic" to "المرحلة الأساسية")
        if (allCurricula.any { it.educationStage == "secondary" }) add("secondary" to "المرحلة الثانوية")
        if (universityInstitutions.isNotEmpty()) add("university" to "المرحلة الجامعية")
    }
    val gradeOptions = availableCurricula.map { it.gradeLevel }.distinct().sorted().map { grade ->
        grade to when (draft.stage) {
            "basic" -> "الصف $grade الأساسي"
            "secondary" -> "الصف ${(grade.toIntOrNull() ?: 10) - 9} الثانوي"
            "university" -> when (grade) {
                "bachelor" -> "البكالوريوس"
                "master" -> "الماجستير"
                "doctorate" -> "الدكتوراه"
                else -> grade
            }
            else -> grade
        }
    }
    val isUniversity = draft.stage == "university"
    val selectedCurriculum = curricula.firstOrNull { it.curriculumId == draft.curriculum }
    val pageValid = when (page) {
        0 -> draft.name.isNotBlank() && (draft.age.isBlank() || (draft.age.toIntOrNull() ?: 0) in 4..100)
        1 -> draft.stage.isNotBlank() && draft.grade.isNotBlank()
        2 -> if (isUniversity) draft.institutionId.isNotBlank() else true
        else -> selectedCurriculum != null
    }

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = blue,
                onPrimary = Color.White,
                secondary = gold,
                primaryContainer = pageBackground,
                background = pageBackground,
                surface = Color.White,
                onSurface = ink,
                outline = blue.copy(alpha = 0.25f)
            )
        ) {
        Column(
            Modifier.fillMaxSize().background(pageBackground).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(26.dp), color = blue.copy(alpha = 0.10f), border = androidx.compose.foundation.BorderStroke(1.dp, blue.copy(alpha = 0.20f))) {
                Surface(modifier = Modifier.padding(7.dp), shape = RoundedCornerShape(20.dp), color = blue) {
                    Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.padding(15.dp).size(34.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("مرحباً بك في تخرجي", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("خطوة بسيطة لنجهّز تجربتك التعليمية", color = Color(0xFF62758F), fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(4) { index ->
                    Box(Modifier.weight(1f).height(if (index == page) 7.dp else 5.dp).background(if (index <= page) gold else Color(0xFFE4E9F1), RoundedCornerShape(8.dp)))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("الخطوة ${page + 1} من 4", color = blue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("${(page + 1) * 25}٪", color = Color(0xFF62758F), fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, blue.copy(alpha = 0.18f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp)) {
                    Text(listOf("لنتعرّف عليك", "اختر مسارك الدراسي", "أين تدرس؟", "اختر منهجك")[page], color = blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text(listOf("بيانات الطالب", "المرحلة والصف", "المدرسة أو الجامعة", "المنهج والتأكيد")[page], color = ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(15.dp))
                    when (page) {
                        0 -> {
                            DraftField("اسم الطالب", draft.name, { update(draft.copy(name = it)) }, accent = blue)
                            DraftField("العمر (اختياري)", draft.age, { update(draft.copy(age = it)) }, KeyboardType.Number, blue)
                        }
                        1 -> {
                            CatalogDropdown("المرحلة الدراسية", draft.stage, stageOptions, { value ->
                                update(draft.copy(stage = value, grade = "", curriculum = "", institutionId = "", university = ""))
                            }, accent = blue)
                            CatalogDropdown("الصف أو المستوى الدراسي المتاح", draft.grade, gradeOptions, { value ->
                                update(draft.copy(grade = value, academicLevel = value.takeIf { draft.stage == "university" } ?: draft.academicLevel, curriculum = ""))
                            }, accent = blue)
                            CatalogDropdown("المحافظة", draft.governorate, allInstitutions.mapNotNull { it.governorate }.distinct().sorted().map { it to it }, { update(draft.copy(governorate = it)) }, accent = blue)
                        }
                        2 -> {
                            if (isUniversity) {
                                Text("اختر جامعة من دليل المؤسسات المثبت على الجهاز.", color = Color(0xFF62758F), fontSize = 11.sp)
                                val filteredUniversities = universityInstitutions.filter { it.governorate == draft.governorate }
                                CatalogDropdown(
                                    "الجامعة",
                                    draft.institutionId,
                                    filteredUniversities.map { it.institutionId to it.name },
                                    { id ->
                                        val institution = universityInstitutions.firstOrNull { it.institutionId == id }
                                        update(draft.copy(institutionId = id, university = institution?.name.orEmpty(), curriculum = ""))
                                    },
                                    accent = blue
                                )
                                if (filteredUniversities.isEmpty()) Text("لا توجد جامعة مسجلة في الدليل لهذه المحافظة حالياً.", color = Color(0xFF9A6414), fontSize = 11.sp)
                                DraftField("الكلية", draft.faculty, { update(draft.copy(faculty = it)) }, accent = blue)
                                DraftField("التخصص", draft.specialization, { update(draft.copy(specialization = it)) }, accent = blue)
                                DraftField("المستوى الأكاديمي", draft.academicLevel, { update(draft.copy(academicLevel = it)) }, accent = blue)
                            } else {
                                val filteredSchools = schoolInstitutions.filter { it.governorate == draft.governorate }
                                Text("اختر مدرستك إذا كانت ضمن الأسماء الموثقة في الدليل. القائمة أولية وليست شاملة، ولا تثبت وحدها استمرار الترخيص أو التشغيل.", color = Color(0xFF62758F), fontSize = 11.sp)
                                if (filteredSchools.isNotEmpty()) {
                                    CatalogDropdown(
                                        "المدرسة المسجلة في الدليل",
                                        filteredSchools.firstOrNull { it.name == draft.school }?.institutionId.orEmpty(),
                                        filteredSchools.map { it.institutionId to it.name },
                                        { id ->
                                            val school = filteredSchools.firstOrNull { it.institutionId == id }
                                            update(draft.copy(school = school?.name.orEmpty()))
                                        },
                                        accent = blue
                                    )
                                    Text("المديرية: " + (filteredSchools.firstOrNull { it.name == draft.school }?.district ?: "غير محددة"), color = Color(0xFF62758F), fontSize = 10.sp)
                                } else {
                                    Text("لا توجد أسماء مدارس موثقة لهذه المحافظة في الحزمة الحالية.", color = Color(0xFF9A6414), fontSize = 11.sp)
                                }
                                DraftField("أو اكتب اسم المدرسة (غير متحقق من الدليل)", draft.school, { update(draft.copy(school = it)) }, accent = blue)
                            }
                        }
                        else -> {
                            if (curricula.isEmpty()) {
                                Text(
                                    if (isUniversity) "لا توجد برامج أكاديمية موثقة لهذه الجامعة في الدليل حالياً. لن نختلق برنامجاً أو خطة دراسية." else "لا يوجد سجل منهج مطابق للمرحلة والصف المختارين في قاعدة البيانات المحلية.",
                                    color = Color(0xFF9A6414), fontSize = 12.sp
                                )
                            } else {
                                CatalogDropdown(if (isUniversity) "البرنامج الأكاديمي الموثق" else "المنهج الدراسي المتاح", draft.curriculum, curricula.map { it.curriculumId to it.name }, { update(draft.copy(curriculum = it)) }, accent = blue)
                                selectedCurriculum?.academicYear?.let { Text("العام الدراسي: $it", color = Color(0xFF62758F), fontSize = 10.sp) }
                            }
                            Spacer(Modifier.height(7.dp))
                            Text("مراجعة البيانات", color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("الاسم: ${draft.name} • المرحلة: ${stageOptions.firstOrNull { it.first == draft.stage }?.second.orEmpty()} • الصف/المستوى: ${gradeOptions.firstOrNull { it.first == draft.grade }?.second.orEmpty()}", color = Color(0xFF62758F), fontSize = 11.sp)
                            Text("المحافظة: ${draft.governorate} • المؤسسة: ${selectedInstitution?.name ?: draft.school.ifBlank { "غير محددة" }}", color = Color(0xFF62758F), fontSize = 11.sp)
                            selectedCurriculum?.let { Text((if (isUniversity) "البرنامج: " else "المنهج: ") + it.name, color = Color(0xFF62758F), fontSize = 11.sp) }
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
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, blue.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = blue)
                        ) {
                            Icon(Icons.Default.ArrowForward, null); Text("السابق")
                        }
                        Button(
                            onClick = {
                                error = when {
                                    page == 0 && draft.name.isBlank() -> "اكتب اسم الطالب للمتابعة."
                                    page == 0 && draft.age.isNotBlank() && (draft.age.toIntOrNull() ?: 0) !in 4..100 -> "تحقق من العمر."
                                    page == 1 && (draft.stage.isBlank() || draft.grade.isBlank()) -> "اختر المرحلة والصف."
                                    page == 2 && isUniversity && draft.institutionId.isBlank() -> "اختر جامعة من الدليل."
                                    page == 3 && selectedCurriculum == null -> "لا يمكن تأكيد التسجيل دون اختيار منهج موثق متاح."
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
                                                    educationStage = draft.stage,
                                                    gradeLevel = draft.grade,
                                                    educationType = if (isUniversity) "university_program" else "general",
                                                    governorate = draft.governorate.ifBlank { null },
                                                    schoolName = draft.school.trim().ifBlank { null },
                                                    universityName = selectedInstitution?.name,
                                                    facultyName = draft.faculty.trim().ifBlank { null },
                                                    specialization = draft.specialization.trim().ifBlank { null },
                                                    academicLevel = draft.academicLevel.trim().ifBlank { null },
                                                    curriculumId = selectedCurriculum!!.curriculumId,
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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = blue,
                                disabledContainerColor = blue.copy(alpha = 0.38f),
                                contentColor = Color.White,
                                disabledContentColor = Color.White.copy(alpha = 0.85f)
                            )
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
}

@Composable
private fun CatalogDropdown(
    label: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second.orEmpty()
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(label, fontSize = 11.sp) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    focusedLabelColor = accent,
                    cursorColor = accent
                )
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (value, title) ->
                    DropdownMenuItem(text = { Text(title) }, onClick = { onSelected(value); expanded = false })
                }
            }
        }
        if (options.isEmpty()) Text("لا توجد خيارات موثقة متاحة حالياً.", color = Color(0xFF9A6414), fontSize = 10.sp)
    }
}

@Composable
private fun DraftField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            focusedLabelColor = accent,
            cursorColor = accent
        )
    )
}
