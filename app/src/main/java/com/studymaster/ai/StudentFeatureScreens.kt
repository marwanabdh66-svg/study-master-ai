package com.studymaster.ai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FeatureInk = Color(0xFF1E2B3D)
private val FeatureMuted = Color(0xFF718096)
private val FeatureLine = Color(0xFFE4E9F1)

@Composable
fun StudyGroupsScreen() {
    var selected by remember { mutableStateOf("مجموعة الصف التاسع") }
    var detail by remember { mutableStateOf(false) }
    val groups = listOf(
        Triple("مجموعة الصف التاسع", "28 عضوًا • أنشأها الأستاذ خالد", "مراجعات الدروس والموارد العامة"),
        Triple("مجموعة الرياضيات", "16 عضوًا • الأستاذ خالد", "ملخصات وأوراق عمل الرياضيات"),
        Triple("مجموعة اللغة الإنجليزية", "22 عضوًا • الأستاذة سارة", "مصادر اللغة الإنجليزية والأنشطة")
    )
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp)) {
        FeatureHeading("المجموعات الدراسية", "موارد ومشاركات تعليمية مع زملائك ومعلميك")
        Text("المجموعات والموارد المعروضة أمثلة تصميمية وليست مجموعات مرتبطة فعليًا.", color = FeatureMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
        if (!detail) {
            groups.forEach { group ->
                FeatureCard(group.first, group.second, group.third, Icons.Default.Groups) {
                    selected = group.first
                    detail = true
                }
            }
        } else {
            TextButton(onClick = { detail = false }) { Icon(Icons.Default.ArrowForward, null); Text("كل المجموعات") }
            FeatureHeading(selected, "الموارد التي شاركها أعضاء المجموعة")
            Text("هذه موارد توضيحية؛ لا يتم تنزيلها أو مشاركتها فعليًا من هذه المعاينة.", color = FeatureMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
            listOf("ملخص الوحدة الأولى.pdf", "ورقة عمل الدرس الثاني", "رابط شرح من الأستاذ", "ملاحظات الدرس").forEachIndexed { i, item ->
                FeatureCard(item, listOf("ملف تعليمي", "ورقة عمل", "مورد من الأستاذ", "ملاحظات مشتركة")[i], "متاح لأعضاء المجموعة", Icons.Default.Description) {}
            }
        }
    }
}

@Composable
fun SharedSchoolLibraryScreen() {
    var query by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf("الكل") }
    var subject by remember { mutableStateOf("كل المواد") }
    var selected by remember { mutableStateOf<String?>(null) }
    val resources = listOf(
        listOf("ملخص الجبر الأساسي", "الرياضيات", "الصف التاسع", "ملخص معتمد"),
        listOf("أوراق عمل الخلايا", "العلوم", "الصف التاسع", "رفع الأستاذ"),
        listOf("قواعد اللغة الإنجليزية", "اللغة الإنجليزية", "الصف التاسع", "ملخص معتمد"),
        listOf("مراجعة التاريخ اليمني", "الدراسات الاجتماعية", "الصف الثامن", "رفع الأستاذ"),
        listOf("مهارات القراءة", "اللغة العربية", "الصف السابع", "ملف معتمد")
    )
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
        FeatureHeading("المكتبة المدرسية المشتركة", "المواد المعتمدة وما يشاركه معلمو المدرسة")
        Text("بيانات توضيحية للمعاينة؛ ستظهر موارد المدرسة الفعلية بعد ربط حسابها.", color = FeatureMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("ابحث عن مورد أو مادة أو صف") }, leadingIcon = { Icon(Icons.Default.Search, null) }, shape = RoundedCornerShape(13.dp))
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("الكل", "الصف السابع", "الصف الثامن", "الصف التاسع").forEach { value ->
                FilterChip(selected = stage == value, onClick = { stage = value }, label = { Text(value, fontSize = 10.sp) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("كل المواد", "الرياضيات", "العلوم", "اللغة العربية", "اللغة الإنجليزية").forEach { value ->
                FilterChip(selected = subject == value, onClick = { subject = value }, label = { Text(value, fontSize = 10.sp) })
            }
        }
        Spacer(Modifier.height(8.dp))
        if (selected != null) {
            TextButton(onClick = { selected = null }) { Icon(Icons.Default.ArrowForward, null); Text("العودة إلى المكتبة") }
            FeatureHeading(selected!!, "تفاصيل المورد التعليمي")
            FeatureCard("معلومات المورد", "الصف والمادة والجهة الناشرة", "مصدر مدرسي • للاستخدام التعليمي", Icons.Default.Info) {}
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Download, null); Text("الإضافة غير متاحة في المعاينة") }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val filtered = resources.filter {
                    (stage == "الكل" || it[2] == stage) &&
                    (subject == "كل المواد" || it[1] == subject) &&
                    (query.isBlank() || it[0].contains(query, true) || it[1].contains(query, true) || it[2].contains(query, true))
                }
                items(filtered) { item ->
                    FeatureCard(item[0], "${item[1]} • ${item[2]}", item[3], Icons.Default.MenuBook) { selected = item[0] }
                }
                if (filtered.isEmpty()) item { FeatureEmpty("لا توجد موارد مطابقة", "غيّر البحث أو المرشحات لعرض موارد أخرى") }
            }
        }
    }
}

@Composable
fun StudentAssignmentsScreen() {
    var selected by remember { mutableStateOf<String?>(null) }
    var answer by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var returned by remember { mutableStateOf(false) }
    var previewNotice by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("الكل") }
    val tasks = listOf(
        Triple("نشاط العمليات على الكسور", "الرياضيات • الدرس الثاني", "أُعيد للمراجعة"),
        Triple("واجب قراءة الدرس الثالث", "اللغة العربية • الدرس الثالث", "بانتظار التسليم"),
        Triple("تطبيق مفاهيم العلوم", "العلوم • الوحدة الأولى", "تم التسليم")
    )
    val visibleTasks = tasks.filter { filter == "الكل" || it.third == filter }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp)) {
        FeatureHeading("الواجبات والأنشطة", "أنشطة مرتبطة بالدروس — دون درجات أو اختبارات")
        Text("الأنشطة المعروضة أمثلة تصميمية وليست تكليفات واردة من مدرسة مرتبطة.", color = FeatureMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
        if (selected == null) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("الكل", "بانتظار التسليم", "أُعيد للمراجعة", "تم التسليم").forEach { value ->
                    FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value, fontSize = 10.sp) })
                }
            }
            Spacer(Modifier.height(8.dp))
            if (visibleTasks.isEmpty()) {
                FeatureEmpty("لا توجد أنشطة في هذا القسم", "ستظهر هنا الأنشطة المطابقة للحالة المحددة.")
            } else {
                visibleTasks.forEach { task ->
                    FeatureCard(task.first, task.second, task.third, Icons.Default.Assignment) {
                        selected = task.first
                        submitted = task.third == "تم التسليم"
                        returned = task.third == "أُعيد للمراجعة"
                        answer = ""
                        previewNotice = ""
                    }
                }
            }
        } else {
            TextButton(onClick = { selected = null; previewNotice = "" }) { Icon(Icons.Default.ArrowForward, null); Text("كل الأنشطة") }
            FeatureHeading(selected!!, "تعليمات الأستاذ ومرفقات الدرس")
            FeatureCard("تعليمات النشاط", "أجب مستعينًا بالدرس المرتبط.", "يمكنك كتابة الحل أو إرفاق ملف من داخل التطبيق.", Icons.Default.MenuBook) {}
            if (returned) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E8)), shape = RoundedCornerShape(13.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("أُعيد إليك للتعديل", color = FeatureInk, fontWeight = FontWeight.Bold)
                        Text("يرجى مراجعة خطوات الحل وتوضيح طريقة الوصول إلى الإجابة ثم إعادة الإرسال.", color = FeatureMuted, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(answer, { answer = it }, Modifier.fillMaxWidth().heightIn(min = 130.dp), label = { Text("اكتب حلك هنا") }, placeholder = { Text("اكتب خطوات الحل أو ملاحظاتك...") })
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { previewNotice = "إرفاق الملفات غير متاح قبل ربط خدمة الواجبات؛ يمكنك معاينة كتابة الحل هنا." }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.AttachFile, null); Text("معاينة إرفاق ملف الحل") }
            Button(onClick = { previewNotice = "تمت معاينة تجهيز الحل للإرسال؛ لم يُرسل إلى الأستاذ ولم تُحفظ تسليمات فعلية." }, modifier = Modifier.fillMaxWidth(), enabled = answer.isNotBlank() && !submitted) {
                Icon(Icons.Default.Visibility, null); Text(if (submitted) "تم التسليم في المثال" else "معاينة الإرسال")
            }
            if (previewNotice.isNotBlank()) Text(previewNotice, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
            if (submitted) Text("حالة توضيحية سابقة؛ لا يوجد إرسال فعلي.", color = FeatureMuted, fontSize = 10.sp)
        }
    }
}

@Composable
fun SchoolDirectoryScreen(onOpenSchool: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var governorate by remember { mutableStateOf("كل المحافظات") }
    var selectedSchool by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var requested by remember { mutableStateOf(false) }
    val schools = listOf(
        Triple("مدرسة الرواد", "شارع حدة • صنعاء", "تعليم عام"),
        Triple("مدرسة الوحدة", "حي التحرير • صنعاء", "تعليم عام"),
        Triple("مدرسة الأمل", "شملان • صنعاء", "تعليم عام"),
        Triple("مدرسة النور", "المنصورة • عدن", "تعليم عام"),
        Triple("مدرسة السلام", "كريتر • عدن", "تعليم عام"),
        Triple("مدرسة الحكمة", "وسط المدينة • تعز", "تعليم عام"),
        Triple("مدرسة المستقبل", "شارع العدين • إب", "تعليم عام"),
        Triple("مدرسة النهضة", "شارع صنعاء • الحديدة", "تعليم عام")
    )
    val filtered = schools.filter { school ->
        (governorate == "كل المحافظات" || school.second.contains(governorate)) &&
            (query.isBlank() || listOf(school.first, school.second, school.third).any { field -> field.contains(query.trim(), ignoreCase = true) })
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp)) {
        FeatureHeading("البحث عن مدرسة", "ابحث باسم المدرسة أو الحي أو المنطقة")
        Text("النتائج المعروضة بيانات تجريبية للمعاينة وليست دليلًا على وجود المدرسة أو اعتمادها.", color = FeatureMuted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 9.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; selectedSchool = null; requested = false },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اسم المدرسة أو المنطقة") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(13.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("المحافظة", color = FeatureMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("كل المحافظات", "صنعاء", "عدن", "تعز", "إب", "الحديدة").forEach { value ->
                FilterChip(
                    selected = governorate == value,
                    onClick = { governorate = value; selectedSchool = null; requested = false },
                    label = { Text(value, fontSize = 10.sp) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            FeatureEmpty("لا توجد نتائج مطابقة", "جرّب اسمًا آخر أو اكتب اسم الحي أو المنطقة.")
        } else {
            filtered.forEach { school ->
                val isSelected = selectedSchool == school
                Card(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable {
                        selectedSchool = school
                        requested = false
                    },
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White),
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else FeatureLine)
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.School, null, tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(school.first, color = FeatureInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(school.second, color = FeatureMuted, fontSize = 10.sp)
                            Text(school.third + " • نتيجة تجريبية", color = FeatureMuted, fontSize = 9.sp)
                        }
                        Icon(if (isSelected) Icons.Default.CheckCircle else Icons.Default.ChevronLeft, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        if (selectedSchool != null) {
            val school = selectedSchool!!
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, FeatureLine)) {
                Column(Modifier.padding(12.dp)) {
                    Text("المدرسة المحددة", color = FeatureMuted, fontSize = 10.sp)
                    Text(school.first, color = FeatureInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(school.second + " • " + school.third, color = FeatureMuted, fontSize = 10.sp)
                    Text("اختيار النتيجة لا يعني توثيق المدرسة أو قبول الانضمام.", color = FeatureMuted, fontSize = 10.sp)
                    TextButton(onClick = onOpenSchool) {
                        Text("معاينة ملف المدرسة")
                        Icon(Icons.Default.ChevronLeft, null)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { requested = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.PersonAdd, null)
                Spacer(Modifier.width(6.dp))
                Text("معاينة طلب الانضمام")
            }
            if (requested) {
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("طلب انضمام تجريبي", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("المدرسة: ${school.first}", color = FeatureInk, fontSize = 11.sp)
                        Text("ستراجع إدارة المدرسة بيانات الطالب والمرحلة والصف قبل اعتماد الانضمام. لم يُرسل أي طلب فعلي ولم تتغير عضوية الحساب.", color = FeatureMuted, fontSize = 10.sp)
                    }
                }
            }
        } else {
            Text("حدد مدرسة من النتائج لعرض ملفها ومعاينة مسار طلب الانضمام.", color = FeatureMuted, fontSize = 11.sp)
        }
    }
}

@Composable
fun SchoolProfileScreen() {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp)) {
        FeatureHeading("ملف المدرسة", "مدرسة الرواد • صنعاء")
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E8)), border = BorderStroke(1.dp, Color(0xFFF0D9AE))) {
            Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Color(0xFF98651D))
                Spacer(Modifier.width(8.dp))
                Text("هذا ملف تعريفي تجريبي. ظهور المدرسة في البحث لا يثبت اعتمادها أو صحة بياناتها.", color = Color(0xFF805316), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(9.dp))
        FeatureCard("معلومات المدرسة", "الاسم والنوع", "مدرسة تعليم عام • صنعاء، اليمن • غير موثقة", Icons.Default.School) {}
        FeatureCard("الموقع الجغرافي", "العنوان المسجل في المثال", "شارع حدة، أمانة العاصمة", Icons.Default.LocationOn) {}
        FeatureCard("المواد والمراحل", "النطاق التعليمي المعلن", "الصفوف الأساسية والثانوية • يحتاج إلى تحقق", Icons.Default.MenuBook) {}
        FeatureCard("التواصل", "قنوات المدرسة", "الرسائل داخل التطبيق بعد اعتماد الربط", Icons.Default.ContactPhone) {}
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) { Text(if (expanded) "إخفاء حالة الانضمام" else "عرض حالة الانضمام") }
        if (expanded) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, FeatureLine)) {
                Column(Modifier.padding(12.dp)) {
                    Text("حالة الارتباط بالمدرسة", color = FeatureInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("غير مرتبط — لم يُرسل طلب انضمام فعلي.", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                    Text("بعد تقديم الطلب، تتحقق إدارة المدرسة من بيانات الطالب والمرحلة والصف. لا تصبح العضوية معتمدة إلا بعد الموافقة.", color = FeatureMuted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun StudentNotificationsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var notices by remember { mutableStateOf(StudyNotificationCenter.all(context)) }
    var filter by remember { mutableStateOf("الكل") }
    val refresh: () -> Unit = { notices = StudyNotificationCenter.all(context) }
    val unreadCount = notices.count { !it.read }
    val visibleNotices = notices.filter { filter == "الكل" || !it.read }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("الإشعارات", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = FeatureInk)
                Text("تنبيهات الكتب والتحديثات والرسائل", fontSize = 11.sp, color = FeatureMuted)
            }
            if (unreadCount > 0) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text("$unreadCount جديد", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ابقَ على اطلاع", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("ستجد هنا تحديثات كتبك والرسائل والتنبيهات المهمة.", color = Color.White.copy(alpha = .84f), fontSize = 10.sp)
                }
                Icon(Icons.Default.NotificationsActive, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                listOf("الكل", "غير مقروءة").forEach { value ->
                    FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(value, fontSize = 10.sp) })
                }
            }
            TextButton(
                onClick = {
                    StudyNotificationCenter.markAllRead(context)
                    refresh()
                },
                enabled = unreadCount > 0
            ) { Text("قراءة الكل", fontSize = 10.sp) }
        }
        Spacer(Modifier.height(6.dp))
        if (visibleNotices.isEmpty()) {
            FeatureEmpty(
                if (filter == "غير مقروءة") "لا توجد إشعارات غير مقروءة" else "لا توجد إشعارات بعد",
                if (filter == "غير مقروءة") "أنت مطّلع على جميع التنبيهات." else "ستظهر هنا تنبيهات الكتب والتحديثات والرسائل الواردة."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(visibleNotices, key = { it.id }) { notice ->
                    FeatureCard(
                        notice.title,
                        notice.message,
                        java.text.SimpleDateFormat("dd/MM/yyyy • HH:mm", java.util.Locale.getDefault()).format(java.util.Date(notice.createdAt)) +
                            if (notice.read) " • تمت القراءة" else " • جديد — اضغط لتمييزه كمقروء",
                        if (notice.read) Icons.Default.Drafts else Icons.Default.Notifications
                    ) {
                        StudyNotificationCenter.markRead(context, notice.id)
                        refresh()
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureHeading(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(3.dp).height(34.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.secondary))
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = FeatureInk)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, fontSize = 11.sp, color = FeatureMuted)
        }
    }
    Spacer(Modifier.height(13.dp))
}

@Composable
private fun FeatureCard(title: String, subtitle: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onClick() }, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, FeatureLine)) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = FeatureInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = FeatureMuted, fontSize = 10.sp)
                Text(detail, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = FeatureMuted, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun FeatureEmpty(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.SearchOff, null, tint = FeatureMuted, modifier = Modifier.size(34.dp))
        Text(title, color = FeatureInk, fontWeight = FontWeight.Bold)
        Text(subtitle, color = FeatureMuted, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}
