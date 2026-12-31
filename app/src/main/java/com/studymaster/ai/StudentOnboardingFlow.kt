package com.studymaster.ai

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
        Color(0xFFE53935), Color(0xFFF57C00), Color(0xFF795548),
        Color(0xFF1769E0), Color(0xFF7B3FC6)
    )
    val blue = stepColors[page.coerceIn(0, 9) % stepColors.size]
    val ink = Color(0xFF17345C)
    val skyTop = Color(0xFFBDEBFF)
    val skyBottom = Color(0xFFF4FBFF)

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
    val visiblePages = if (isUniversity) listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9) else listOf(0, 1, 2, 3, 4, 5, 9)
    val progressIndex = visiblePages.indexOf(page).coerceAtLeast(0)
    val progress = (progressIndex + 1).toFloat() / visiblePages.size
    val pageValid = when (page) {
        0 -> draft.name.isNotBlank()
        1 -> draft.age.isBlank() || (draft.age.toIntOrNull() ?: 0) in 4..100
        2 -> draft.stage.isNotBlank()
        3 -> draft.grade.isNotBlank()
        4 -> draft.governorate.isNotBlank()
        5 -> if (isUniversity) draft.institutionId.isNotBlank() else draft.school.isNotBlank()
        6, 7, 8 -> true
        else -> selectedCurriculum != null
    }
    val questionTitle = when (page) {
        0 -> "ما اسمك؟"
        1 -> "كم عمرك؟"
        2 -> "ما مرحلتك الدراسية؟"
        3 -> "ما صفك أو مستواك؟"
        4 -> "في أي محافظة تدرس؟"
        5 -> if (isUniversity) "ما جامعتك؟" else "ما اسم مدرستك؟"
        6 -> "ما كليتك؟"
        7 -> "ما تخصصك؟"
        8 -> "ما مستواك الأكاديمي؟"
        else -> "ما منهجك الدراسي؟"
    }
    val sectionTitle = when (page) {
        0, 1 -> "بياناتك الشخصية"
        2, 3 -> "مسارك الدراسي"
        4, 5 -> "مؤسستك التعليمية"
        else -> "اختيار المنهج"
    }

    fun nextPage() {
        page = when {
            page == 5 && !isUniversity -> 9
            page < 9 -> page + 1
            else -> page
        }
        error = ""
    }
    fun previousPage() {
        page = when {
            page == 9 && !isUniversity -> 5
            page > 0 -> page - 1
            else -> 0
        }
        error = ""
    }

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = blue,
                onPrimary = Color.White,
                secondary = Color(0xFFFFC857),
                primaryContainer = Color.White,
                background = skyBottom,
                surface = Color.White,
                onSurface = ink,
                outline = blue.copy(alpha = 0.25f)
            )
        ) {
            Column(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(skyTop, skyBottom, Color.White)))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OnboardingMascots(accent = blue)
                Spacer(Modifier.height(8.dp))
                Text("مرحباً بك في تخرجي", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("سنجهّز لك تجربة تناسب دراستك", color = Color(0xFF52718D), fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("السؤال ${progressIndex + 1} من ${visiblePages.size}", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${(progress * 100).toInt()}٪", color = Color(0xFF52718D), fontSize = 11.sp)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(7.dp),
                    color = blue,
                    trackColor = Color.White.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(16.dp))
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, blue.copy(alpha = 0.22f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp)) {
                        Text(sectionTitle, color = blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(7.dp))
                        Text(questionTitle, color = ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(18.dp))
                        when (page) {
                            0 -> DraftField("اكتب اسمك هنا...", draft.name, { update(draft.copy(name = it)) }, accent = blue)
                            1 -> DraftField("العمر (اختياري)", draft.age, { update(draft.copy(age = it)) }, KeyboardType.Number, blue)
                            2 -> CatalogDropdown("اختر المرحلة الدراسية", draft.stage, stageOptions, { value ->
                                update(draft.copy(stage = value, grade = "", curriculum = "", institutionId = "", university = ""))
                            }, accent = blue)
                            3 -> CatalogDropdown("اختر الصف أو المستوى", draft.grade, gradeOptions, { value ->
                                update(draft.copy(grade = value, academicLevel = value.takeIf { draft.stage == "university" } ?: draft.academicLevel, curriculum = ""))
                            }, accent = blue)
                            4 -> CatalogDropdown(
                                "المحافظة",
                                draft.governorate,
                                allInstitutions.mapNotNull { it.governorate }.distinct().sorted().map { it to it },
                                { update(draft.copy(governorate = it, institutionId = "", school = "")) },
                                accent = blue
                            )
                            5 -> {
                                if (isUniversity) {
                                    val filtered = universityInstitutions.filter { it.governorate == draft.governorate }
                                    Text("اختر الجامعة من دليل المؤسسات المثبت على الجهاز.", color = Color(0xFF52718D), fontSize = 11.sp)
                                    CatalogDropdown("الجامعة", draft.institutionId, filtered.map { it.institutionId to it.name }, { id ->
                                        val institution = universityInstitutions.firstOrNull { it.institutionId == id }
                                        update(draft.copy(institutionId = id, university = institution?.name.orEmpty(), curriculum = ""))
                                    }, accent = blue)
                                    if (filtered.isEmpty()) Text("لا توجد جامعة مسجلة في الدليل لهذه المحافظة حالياً.", color = Color(0xFF9A6414), fontSize = 11.sp)
                                } else {
                                    val filtered = schoolInstitutions.filter { it.governorate == draft.governorate }
                                    Text("يمكنك اختيار مدرسة من الدليل أو كتابة اسمها.", color = Color(0xFF52718D), fontSize = 11.sp)
                                    if (filtered.isNotEmpty()) {
                                        CatalogDropdown("المدرسة المسجلة في الدليل", filtered.firstOrNull { it.name == draft.school }?.institutionId.orEmpty(), filtered.map { it.institutionId to it.name }, { id ->
                                            update(draft.copy(school = filtered.firstOrNull { it.institutionId == id }?.name.orEmpty()))
                                        }, accent = blue)
                                    }
                                    DraftField("اسم المدرسة", draft.school, { update(draft.copy(school = it)) }, accent = blue)
                                    Text("قائمة الدليل أولية ولا تثبت وحدها استمرار الترخيص أو التشغيل.", color = Color(0xFF71849A), fontSize = 10.sp)
                                }
                            }
                            6 -> DraftField("اسم الكلية", draft.faculty, { update(draft.copy(faculty = it)) }, accent = blue)
                            7 -> DraftField("اسم التخصص", draft.specialization, { update(draft.copy(specialization = it)) }, accent = blue)
                            8 -> DraftField("المستوى الأكاديمي", draft.academicLevel, { update(draft.copy(academicLevel = it)) }, accent = blue)
                            else -> {
                                if (curricula.isEmpty()) {
                                    Text(
                                        if (isUniversity) "لا توجد برامج أكاديمية موثقة لهذه الجامعة في الدليل حالياً." else "لا يوجد منهج موثق مطابق للمرحلة والصف في قاعدة البيانات المحلية.",
                                        color = Color(0xFF9A6414), fontSize = 12.sp
                                    )
                                } else {
                                    CatalogDropdown(
                                        if (isUniversity) "البرنامج الأكاديمي الموثق" else "المنهج الدراسي المتاح",
                                        draft.curriculum,
                                        curricula.map { it.curriculumId to it.name },
                                        { update(draft.copy(curriculum = it)) },
                                        accent = blue
                                    )
                                    selectedCurriculum?.academicYear?.let {
                                        Text("العام الدراسي: $it", color = Color(0xFF71849A), fontSize = 10.sp)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("مراجعة سريعة", color = ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("الاسم: ${draft.name}  •  المرحلة: ${stageOptions.firstOrNull { it.first == draft.stage }?.second.orEmpty()}", color = Color(0xFF52718D), fontSize = 11.sp)
                                Text("الصف: ${gradeOptions.firstOrNull { it.first == draft.grade }?.second.orEmpty()}  •  المحافظة: ${draft.governorate}", color = Color(0xFF52718D), fontSize = 11.sp)
                                Text("المؤسسة: ${selectedInstitution?.name ?: draft.school.ifBlank { "غير محددة" }}", color = Color(0xFF52718D), fontSize = 11.sp)
                            }
                        }
                        if (error.isNotBlank()) {
                            Spacer(Modifier.height(9.dp))
                            Text(error, color = Color(0xFFB3261E), fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { previousPage() },
                                enabled = page > 0 && !saving,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, blue.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = blue)
                            ) {
                                Icon(Icons.Default.ArrowForward, null)
                                Text("السابق")
                            }
                            Button(
                                onClick = {
                                    error = when {
                                        page == 0 && draft.name.isBlank() -> "اكتب اسم الطالب للمتابعة."
                                        page == 1 && draft.age.isNotBlank() && (draft.age.toIntOrNull() ?: 0) !in 4..100 -> "تحقق من العمر."
                                        page == 2 && draft.stage.isBlank() -> "اختر المرحلة الدراسية."
                                        page == 3 && draft.grade.isBlank() -> "اختر الصف أو المستوى."
                                        page == 5 && isUniversity && draft.institutionId.isBlank() -> "اختر الجامعة من الدليل."
                                        page == 5 && !isUniversity && draft.school.isBlank() -> "اكتب اسم المدرسة أو اخترها."
                                        page == 9 && selectedCurriculum == null -> "اختر منهجاً موثقاً متاحاً للمتابعة."
                                        else -> ""
                                    }
                                    if (error.isBlank()) {
                                        if (page < 9) nextPage() else {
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
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = blue,
                                    disabledContainerColor = blue.copy(alpha = 0.38f),
                                    contentColor = Color.White,
                                    disabledContentColor = Color.White.copy(alpha = 0.85f)
                                )
                            ) {
                                if (saving) CircularProgressIndicator(Modifier.size(17.dp), color = Color.White, strokeWidth = 2.dp)
                                else Text(if (page == 9) "تأكيد وإنشاء الملف" else "التالي")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("تُحفظ إجاباتك على هذا الجهاز أثناء التسجيل.", color = Color(0xFF52718D), fontSize = 10.sp)
                Spacer(Modifier.height(5.dp))
                CitySkyline()
            }
        }
    }
}

@Composable
private fun OnboardingMascots(accent: Color) {
    Box(Modifier.fillMaxWidth().height(142.dp)) {
        CloudDecoration(Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 18.dp))
        CloudDecoration(Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 25.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            StudentMascot(isGirl = false, accent = Color(0xFF1769E0))
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.88f),
                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.20f))
            ) {
                Icon(Icons.Default.School, null, tint = accent, modifier = Modifier.padding(10.dp).size(25.dp))
            }
            StudentMascot(isGirl = true, accent = Color(0xFF9A55D6))
        }
    }
}

@Composable
private fun CloudDecoration(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy((-5).dp)) {
        Surface(Modifier.size(19.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.82f)) {}
        Surface(Modifier.size(27.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.9f)) {}
        Surface(Modifier.size(width = 32.dp, height = 15.dp), shape = RoundedCornerShape(20.dp), color = Color.White.copy(alpha = 0.9f)) {}
    }
}

@Composable
private fun CitySkyline() {
    Row(
        Modifier.fillMaxWidth().height(45.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(25.dp, 34.dp, 28.dp, 40.dp, 23.dp, 32.dp, 26.dp).forEachIndexed { index, height ->
            Column(
                Modifier.width(27.dp).height(height).background(
                    if (index % 2 == 0) Color(0xFFB7D8E8).copy(alpha = 0.65f) else Color(0xFF9FC7DC).copy(alpha = 0.65f),
                    RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)
                ).padding(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(2) {
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        Surface(Modifier.size(4.dp), shape = RoundedCornerShape(1.dp), color = Color.White.copy(alpha = 0.85f)) {}
                        Surface(Modifier.size(4.dp), shape = RoundedCornerShape(1.dp), color = Color.White.copy(alpha = 0.85f)) {}
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentMascot(isGirl: Boolean, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                modifier = Modifier.size(66.dp),
                shape = CircleShape,
                color = if (isGirl) Color(0xFFFFD8C8) else Color(0xFFFFDDBF),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
            ) {}
            Surface(
                modifier = Modifier.offset(y = (-17).dp).size(width = 58.dp, height = 27.dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                color = if (isGirl) Color(0xFF75442F) else Color(0xFF493126)
            ) {}
            Row(
                modifier = Modifier.offset(y = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Surface(Modifier.size(5.dp), shape = CircleShape, color = Color(0xFF25364D)) {}
                Surface(Modifier.size(5.dp), shape = CircleShape, color = Color(0xFF25364D)) {}
            }
            Surface(
                modifier = Modifier.offset(y = 19.dp).size(width = 18.dp, height = 8.dp),
                shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                color = Color(0xFFE87979)
            ) {}
        }
        Spacer(Modifier.height(3.dp))
        Surface(
            modifier = Modifier.size(width = 48.dp, height = 30.dp),
            shape = RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
            color = accent
        ) {}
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
                shape = RoundedCornerShape(16.dp),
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
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            focusedLabelColor = accent,
            cursorColor = accent
        )
    )
}
