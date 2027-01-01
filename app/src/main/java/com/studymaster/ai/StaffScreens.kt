package com.studymaster.ai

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val StaffInk = Color(0xFF1E2B3D)
private val StaffMuted = Color(0xFF718096)
private val StaffLine = Color(0xFFE4E9F1)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherWorkspaceScreen() {
    var section by remember { mutableStateOf("المحتوى") }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("الصف التاسع") }
    var expanded by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var selectedAssignment by remember { mutableStateOf<String?>(null) }
    var reviewNote by remember { mutableStateOf("") }
    var selectedResource by remember { mutableStateOf<String?>(null) }
    var assignmentNotice by remember { mutableStateOf("") }
    var draftNotice by remember { mutableStateOf("") }
    val tabs = listOf("المحتوى", "الواجبات", "اطلاع الطلاب", "الرسائل")
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("مساحة الأستاذ", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = StaffInk)
                Text("إدارة المحتوى والتواصل مع فصولك", color = StaffMuted, fontSize = 11.sp)
            }
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("أستاذ", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مرحبًا بك في مساحة عملك", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("اختر الفصل ثم تابع دروسك وواجباتك ورسائلك.", color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                }
                Icon(Icons.Default.AutoStories, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        ScrollableTabRow(selectedTabIndex = tabs.indexOf(section), edgePadding = 0.dp, containerColor = Color.Transparent, divider = {}) {
            tabs.forEach { tab ->
                Tab(selected = section == tab, onClick = { section = tab; selectedAssignment = null; selectedResource = null; reviewNote = ""; assignmentNotice = "" }, text = { Text(tab, fontSize = 11.sp, maxLines = 1) })
            }
        }
        Spacer(Modifier.height(12.dp))
        when (section) {
            "المحتوى" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("المحتوى التعليمي", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("اختر الفصل لإدارة مواده", color = StaffMuted, fontSize = 10.sp)
                    }
                    Box {
                        OutlinedButton(onClick = { expanded = true }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp)) {
                            Text(selectedClass, fontSize = 10.sp)
                            Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(17.dp))
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("الصف السابع", "الصف الثامن", "الصف التاسع").forEach { value ->
                                DropdownMenuItem(text = { Text(value) }, onClick = { selectedClass = value; selectedResource = null; expanded = false })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                StaffActionCard("إضافة درس أو ملخص", "إعداد مادة تعليمية للفصل المحدد", Icons.Default.NoteAdd) { showComposer = true }
                if (draftNotice.isNotBlank()) {
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EditNote, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(7.dp))
                            Text(draftNotice, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                        }
                    }
                }
                StaffActionCard("مكتبة المدرسة المشتركة", "تصفح المواد المعتمدة والمنشورة", Icons.Default.LocalLibrary) { selectedResource = "مكتبة المدرسة المشتركة" }
                StaffActionCard("موارد المجموعات", "مشاركة مواد تعليمية مع مجموعاتك", Icons.Default.Groups) { selectedResource = "موارد المجموعات" }
                Text("مواد حديثة", color = StaffInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 7.dp))
                StaffActionCard("ملخص الوحدة الثانية", "رياضيات • $selectedClass • مسودة", Icons.Default.Description) { selectedResource = "ملخص الوحدة الثانية" }
                StaffActionCard("شرح الدرس الرابع", "علوم • $selectedClass • منشور للمكتبة", Icons.Default.MenuBook) { selectedResource = "شرح الدرس الرابع" }
                if (selectedResource != null) {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(selectedResource ?: "", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("الفصل: $selectedClass", color = StaffInk, fontSize = 10.sp)
                            Text("معاينة حالة المادة ومكان مشاركتها في المكتبة أو المجموعة.", color = StaffMuted, fontSize = 10.sp)
                            Text("هذه المادة مثال تصميمي؛ لا يوجد نشر أو رفع فعلي حتى ربط خدمة المحتوى.", color = StaffMuted, fontSize = 10.sp)
                            TextButton(onClick = { selectedResource = null }) { Text("إغلاق التفاصيل", fontSize = 10.sp) }
                        }
                    }
                }
                Text("المواد الظاهرة أمثلة توضيحية وليست منشورات فعلية.", color = StaffMuted, fontSize = 10.sp)
                if (showComposer) {
                    AlertDialog(
                        onDismissRequest = { showComposer = false; title = ""; details = "" },
                        title = { Text("إضافة مادة تعليمية") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(title, { title = it }, label = { Text("عنوان الدرس أو الملخص") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(details, { details = it }, label = { Text("وصف مختصر") }, modifier = Modifier.fillMaxWidth())
                                Text("الفصل المحدد: $selectedClass", color = StaffMuted, fontSize = 11.sp)
                                Text("أدخل عنوانًا واضحًا قبل حفظ المسودة. الحفظ هنا محلي داخل حالة الشاشة التجريبية ولا ينشر المادة.", color = StaffMuted, fontSize = 10.sp)
                            }
                        },
                        confirmButton = {
                            TextButton(
                                enabled = title.isNotBlank(),
                                onClick = {
                                    draftNotice = "مسودة معاينة: ${title.trim()} • $selectedClass. لم تُنشر أو تُرفع."
                                    showComposer = false
                                    title = ""
                                    details = ""
                                }
                            ) { Text("حفظ كمسودة") }
                        },
                        dismissButton = { TextButton(onClick = { showComposer = false; title = ""; details = "" }) { Text("إلغاء") } }
                    )
                }
            }
            "الواجبات" -> {
                Text("مراجعة أعمال الطلاب", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("يمكنك توضيح الأخطاء وإعداد إعادة الواجب ليعدّله الطالب.", color = StaffMuted, fontSize = 10.sp)
                if (assignmentNotice.isNotBlank()) {
                    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Text(assignmentNotice, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, modifier = Modifier.padding(11.dp))
                    }
                }
                Text("التسليمات المعروضة أمثلة تصميمية وليست أعمال طلاب فعلية.", color = StaffMuted, fontSize = 10.sp)
                Spacer(Modifier.height(9.dp))
                listOf("نشاط العمليات على الكسور", "واجب قراءة الدرس الثالث", "تطبيق مفاهيم العلوم").forEach { task ->
                    StaffActionCard(task, if (selectedAssignment == task) "قيد المراجعة" else "تسليم بانتظار مراجعة الأستاذ", Icons.Default.AssignmentTurnedIn) { selectedAssignment = task }
                    if (selectedAssignment == task) {
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(12.dp)) {
                                Text("مراجعة: $task", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                OutlinedTextField(reviewNote, { reviewNote = it }, label = { Text("ملاحظات التصحيح وإعادة الواجب") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    OutlinedButton(onClick = { selectedAssignment = null; reviewNote = "" }, modifier = Modifier.weight(1f)) { Text("إغلاق", fontSize = 10.sp) }
                                    Button(onClick = { assignmentNotice = if (reviewNote.isBlank()) "أضف ملاحظة توضح ما يحتاج الطالب إلى مراجعته قبل إعادة الواجب." else "تمت معاينة إعادة الواجب مع الملاحظات؛ لم يُرسل شيء إلى الطالب." }, modifier = Modifier.weight(1f)) { Text("معاينة الإعادة", fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
                Text("لا تُعرض درجات أو نتائج تقييمية في مساحة الأستاذ.", color = StaffMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
            }
            "اطلاع الطلاب" -> {
                Text("متابعة الاطلاع على الدروس", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("مؤشرات اطلاع فقط لمساعدتك على معرفة ما تم فتحه.", color = StaffMuted, fontSize = 10.sp)
                Text("أرقام الاطلاع المعروضة تجريبية وليست إحصاءات فعلية.", color = StaffMuted, fontSize = 10.sp)
                Spacer(Modifier.height(9.dp))
                listOf("الدرس الأول", "ملخص الوحدة", "النشاط التطبيقي").forEachIndexed { index, item ->
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Visibility, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(item, color = StaffInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text(listOf("18","14","9")[index] + " اطّلعوا", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { listOf(.78f,.61f,.39f)[index] }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primaryContainer)
                        }
                    }
                }
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("صندوق الرسائل", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("محادثات الطلاب المرتبطة بفصولك", color = StaffMuted, fontSize = 10.sp)
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text("معاينة", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                    }
                }
                Spacer(Modifier.height(9.dp))
                StaffConversationPreview(
                    "أحمد محمد",
                    "الصف التاسع • $selectedClass",
                    "أستاذ، لدي استفسار حول واجب الرياضيات.",
                    "رسالة نصية",
                    Icons.Default.Person
                )
                StaffConversationPreview(
                    "سارة علي",
                    "الصف الثامن",
                    "أرفقت صورة الحل لمراجعته.",
                    "مرفق صورة",
                    Icons.Default.Image
                )
                StaffConversationPreview(
                    "مجموعة $selectedClass",
                    "قناة الفصل",
                    "تواصل الفصل والمواد المرسلة من الأستاذ.",
                    "مجموعة دراسية",
                    Icons.Default.Groups
                )
                Text(
                    "المحادثات المعروضة أمثلة تصميمية؛ لن تُرسل أو تستقبل رسائل فعلية قبل ربط خدمة التواصل.",
                    color = StaffMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolAdministrationScreen() {
    var section by remember { mutableStateOf("نظرة عامة") }
    var showCreate by remember { mutableStateOf(false) }
    var accountName by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("طالب") }
    var expanded by remember { mutableStateOf(false) }
    var selectedRequest by remember { mutableStateOf<String?>(null) }
    var requestNotice by remember { mutableStateOf("") }
    var selectedAdminItem by remember { mutableStateOf<String?>(null) }
    val tabs = listOf("نظرة عامة", "الحسابات", "الانضمام", "الفصول", "الجداول", "الحضور", "نطاقات العمل")
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("إدارة المدرسة", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = StaffInk)
                Text("تنظيم الحسابات والفصول والموارد", color = StaffMuted, fontSize = 11.sp)
            }
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AdminPanelSettings, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("الإدارة", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(Modifier.fillMaxWidth().padding(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مدرسة الرواد", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("صنعاء • ملف المدرسة", color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                    }
                    Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text("إدارة الوصول والطلبات والعمليات المدرسية من مكان واحد.", color = Color.White.copy(alpha = .9f), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        ScrollableTabRow(selectedTabIndex = tabs.indexOf(section), edgePadding = 0.dp, containerColor = Color.Transparent, divider = {}) {
            tabs.forEach { tab -> Tab(selected = section == tab, onClick = { section = tab; selectedAdminItem = null; selectedRequest = null }, text = { Text(tab, fontSize = 10.sp, maxLines = 1) }) }
        }
        Spacer(Modifier.height(12.dp))
        when (section) {
            "نظرة عامة" -> {
                Text("ملخص المدرسة", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("نظرة سريعة على أقسام الإدارة والمهام اليومية.", color = StaffMuted, fontSize = 10.sp)
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StaffMetric("حسابات الطلاب", "—", Modifier.weight(1f))
                    StaffMetric("الهيئة التعليمية", "—", Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StaffMetric("طلبات الانضمام", "—", Modifier.weight(1f))
                    StaffMetric("الفصول الدراسية", "—", Modifier.weight(1f))
                }
                Text("الأقسام الإدارية", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 14.dp, bottom = 7.dp))
                StaffActionCard("طلبات الانضمام", "مراجعة بيانات الطالب والمرحلة والصف", Icons.Default.PersonAdd) { section = "الانضمام" }
                StaffActionCard("حسابات المدرسة", "إدارة حسابات الطلاب والمعلمين المرتبطة بالمدرسة", Icons.Default.ManageAccounts) { section = "الحسابات" }
                StaffActionCard("الفصول الدراسية", "تنظيم الفصول وربط الطلاب والمعلمين", Icons.Default.Groups) { section = "الفصول" }
                StaffActionCard("الجداول الدراسية", "توزيع الحصص على المعلمين والفصول", Icons.Default.CalendarMonth) { section = "الجداول" }
                StaffActionCard("الحضور والغياب", "فتح سجل الحضور وفق صلاحيات الإدارة", Icons.Default.FactCheck) { section = "الحضور" }
                StaffActionCard("مكتبة المدرسة", "المواد المعتمدة وما ينشره المعلمون", Icons.Default.LocalLibrary) { selectedAdminItem = "مكتبة المدرسة" }
                if (selectedAdminItem == "مكتبة المدرسة") {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("مكتبة المدرسة المشتركة", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("معاينة المواد المعتمدة حسب المرحلة والصف والمادة، مع توضيح حالة النشر ومصدر المادة.", color = StaffInk, fontSize = 10.sp)
                            Text("لا توجد مواد فعلية مرتبطة في هذه المعاينة.", color = StaffMuted, fontSize = 10.sp)
                        }
                    }
                }
                Text("الأرقام والبيانات الفعلية ستظهر بعد ربط حسابات المدرسة.", color = StaffMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
            }
            "الحسابات" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("حسابات المدرسة", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("إدارة حسابات الطلاب والأساتذة", color = StaffMuted, fontSize = 10.sp)
                    }
                    Button(onClick = { accountName = ""; showCreate = true }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp)) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)); Text("إنشاء", fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("الحسابات المعروضة أمثلة تصميمية وليست حسابات مرتبطة.", color = StaffMuted, fontSize = 10.sp)
                listOf("أحمد محمد — طالب — الصف التاسع", "سارة علي — طالبة — الصف الثامن", "أ. خالد — معلم رياضيات").forEach { account ->
                    StaffActionCard(account, if (selectedAdminItem == account) "تم تحديد الحساب للمعاينة" else "عرض بيانات الربط ونطاق الوصول", Icons.Default.AccountCircle) { selectedAdminItem = account }
                }
                if (selectedAdminItem in listOf("أحمد محمد — طالب — الصف التاسع", "سارة علي — طالبة — الصف الثامن", "أ. خالد — معلم رياضيات")) {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(selectedAdminItem ?: "", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("معاينة بيانات الحساب", color = StaffInk, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Text("الفصل والمواد والصلاحيات ستُعرض من سجل المدرسة بعد ربط الحسابات.", color = StaffMuted, fontSize = 10.sp)
                            Text("لا يمكن تعديل حساب فعلي من هذه الشاشة التجريبية.", color = StaffMuted, fontSize = 10.sp)
                        }
                    }
                }
                if (showCreate) AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("إنشاء حساب مدرسي") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(accountName, { accountName = it }, label = { Text("اسم المستخدم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Box {
                                OutlinedButton(onClick = { expanded = true }) { Text("نوع الحساب: $accountType", fontSize = 11.sp); Icon(Icons.Default.ArrowDropDown, null) }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    listOf("طالب", "معلم", "مشرف فصل").forEach { type -> DropdownMenuItem(text = { Text(type) }, onClick = { accountType = type; expanded = false }) }
                                }
                            }
                            Text("يمكن للمدرسة إنشاء حساب طالب أو معلم أو مشرف فصل فقط. إنشاء الحساب لا يمنح صلاحيات إدارة المدرسة العليا؛ اعتمادها حصري لفريق تخرجي.", color = StaffMuted, fontSize = 10.sp)
                            if (accountName.isBlank()) Text("أدخل اسم المستخدم للمتابعة.", color = Color(0xFF9B4A36), fontSize = 10.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(enabled = accountName.isNotBlank(), onClick = {
                            requestNotice = "معاينة إنشاء حساب $accountType باسم ${accountName.trim()} — لم يُنشأ حساب فعلي."
                            showCreate = false
                            accountName = ""
                        }) { Text("معاينة الحساب") }
                    },
                    dismissButton = { TextButton(onClick = { showCreate = false }) { Text("إلغاء") } }
                )
            }
            "الانضمام" -> {
                Text("طلبات الانضمام", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("تحقق من المدرسة والصف قبل اعتماد الطلب.", color = StaffMuted, fontSize = 10.sp)
                Text("الطلبات المعروضة أمثلة تصميمية وليست طلبات حقيقية.", color = StaffMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                if (requestNotice.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(requestNotice, color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, modifier = Modifier.padding(11.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                listOf("محمد عبدالله — الصف التاسع", "أمل حسن — الصف الثامن").forEach { request ->
                    StaffActionCard(request, if (selectedRequest == request) "تم فتح تفاصيل الطلب" else "بانتظار التحقق من البيانات", Icons.Default.HowToReg) { selectedRequest = request }
                    if (selectedRequest == request) {
                        Card(shape = RoundedCornerShape(13.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(12.dp)) {
                                Text("تفاصيل الطلب", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text("راجع اسم الطالب والمرحلة والصف والفصل المقترح قبل اتخاذ القرار.", color = StaffInk, fontSize = 10.sp)
                                Text("اختيارات القرار في هذه الشاشة للمعاينة فقط، ولا تغيّر عضوية أي طالب.", color = StaffMuted, fontSize = 10.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { selectedRequest = null }, modifier = Modifier.weight(1f)) { Text("إغلاق", fontSize = 10.sp) }
                                    Button(
                                        onClick = {
                                            requestNotice = "تمت معاينة قرار الاعتماد للطلب: $request. لم يُرسل أو يُحفظ قرار فعلي."
                                            selectedRequest = null
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("معاينة الاعتماد", fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
            "الفصول" -> {
                Text("الفصول الدراسية", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("اختر فصلًا لمعاينة تفاصيله وربط الطلاب والمعلمين.", color = StaffMuted, fontSize = 10.sp)
                Text("بيانات الفصول المعروضة أمثلة تصميمية.", color = StaffMuted, fontSize = 10.sp)
                Spacer(Modifier.height(7.dp))
                listOf("الصف السابع • الفصل أ", "الصف الثامن • الفصل أ", "الصف الثامن • الفصل ب", "الصف التاسع • الفصل أ").forEach { classroom ->
                    StaffActionCard(classroom, if (selectedAdminItem == classroom) "تم تحديد الفصل" else "قائمة الطلاب وتكليف المعلمين", Icons.Default.Groups) { selectedAdminItem = classroom }
                }
                if (selectedAdminItem != null) {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(selectedAdminItem ?: "", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("تظهر هنا قائمة الطلاب والمعلمون والمواد بعد ربط بيانات المدرسة.", color = StaffInk, fontSize = 10.sp)
                        }
                    }
                }
            }
            "الجداول" -> {
                Text("الجداول الدراسية", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("اختر عنصرًا لمعاينة تفاصيل تنظيم الجدول.", color = StaffMuted, fontSize = 10.sp)
                Text("الجداول والتكليفات الحالية أمثلة غير معتمدة.", color = StaffMuted, fontSize = 10.sp)
                StaffActionCard("جدول الصف التاسع", "توزيع الحصص على المعلمين والفصول", Icons.Default.CalendarMonth) { selectedAdminItem = "جدول الصف التاسع" }
                StaffActionCard("تعارضات الجدول", "مراجعة الأوقات والتكليفات", Icons.Default.EventNote) { selectedAdminItem = "تعارضات الجدول" }
                StaffActionCard("توزيع المعلمين", "مراجعة تغطية المواد والفصول", Icons.Default.CoPresent) { selectedAdminItem = "توزيع المعلمين" }
                if (selectedAdminItem in listOf("جدول الصف التاسع", "تعارضات الجدول", "توزيع المعلمين")) {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Text("معاينة: $selectedAdminItem\nستظهر تفاصيل الحصص والمعلمين بعد إدخال جدول المدرسة المعتمد.", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            "الحضور" -> {
                Text("الحضور والغياب", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("تسجيل الحضور متاح حسب صلاحيات المستخدم.", color = StaffMuted, fontSize = 10.sp)
                Text("لا توجد سجلات فعلية مرتبطة حاليًا؛ العناصر التالية للمعاينة.", color = StaffMuted, fontSize = 10.sp)
                StaffActionCard("تسجيل حضور اليوم", "معاينة واجهة تسجيل الحضور للفصل", Icons.Default.FactCheck) { selectedAdminItem = "تسجيل حضور اليوم" }
                StaffActionCard("سجل الحضور", "معاينة سجل الحضور اليومي للفصول", Icons.Default.History) { selectedAdminItem = "سجل الحضور" }
                if (selectedAdminItem in listOf("تسجيل حضور اليوم", "سجل الحضور")) {
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(selectedAdminItem ?: "", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text("سيظهر هنا اختيار الفصل والتاريخ وقائمة الطلاب عند ربط سجلات المدرسة. لا يتم تسجيل حضور فعلي من هذه المعاينة.", color = StaffInk, fontSize = 10.sp)
                        }
                    }
                }
            }
            "نطاقات العمل" -> {
                Text("نطاقات العمل داخل المدرسة", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("استعرض نطاقات المسؤولية المعتمدة دون منح أو تعديل صلاحيات الحسابات.", color = StaffMuted, fontSize = 10.sp)
                Text("صلاحيات إدارة المدرسة العليا يمنحها فريق تخرجي حصريًا عبر تطبيق إداري منفصل سيُصمم لاحقًا. هذه الصفحة للعرض فقط.", color = StaffMuted, fontSize = 10.sp)
                val roles = listOf(
                    "إدارة المدرسة المعتمدة — حسب الصلاحيات الممنوحة",
                    "الإشراف الأكاديمي — المحتوى والفصول",
                    "شؤون الطلاب — الحسابات والطلبات"
                )
                roles.forEach { role ->
                    StaffActionCard(role, if (selectedAdminItem == role) "تفاصيل الدور معروضة" else "معاينة نطاق الوصول", Icons.Default.AdminPanelSettings) { selectedAdminItem = role }
                }
                if (selectedAdminItem in roles) {
                    val scope = when (selectedAdminItem) {
                        roles[0] -> "إدارة أقسام المدرسة وفق الصلاحيات التي اعتمدها فريق التطبيق لهذا الحساب."
                        roles[1] -> "متابعة المحتوى التعليمي والفصول ومراجعة نشر المواد."
                        else -> "مراجعة حسابات الطلاب وطلبات الانضمام والتحقق من بيانات الصف."
                    }
                    Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.padding(12.dp)) {
                            Text("نطاق الدور", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(scope, color = StaffInk, fontSize = 10.sp)
                            Text("لا يمكن منح دور الإدارة أو توسيع صلاحياته من هذه الشاشة؛ اعتمادها وتعديلها وإلغاؤها من اختصاص فريق التطبيق.", color = StaffMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffConversationPreview(
    name: String,
    context: String,
    preview: String,
    kind: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, StaffLine)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, color = StaffInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                        modifier = Modifier.weight(1f))
                    Text(kind, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp)
                }
                Text(context, color = StaffMuted, fontSize = 9.sp)
                Text(preview, color = StaffInk, fontSize = 10.sp, maxLines = 2)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = StaffMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun StaffMetric(label: String, value: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = MaterialTheme.colorScheme.primary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(label, color = StaffMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StaffActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = StaffInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = StaffMuted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = StaffMuted, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
fun DownloadQueueScreen() {
    var tab by remember { mutableStateOf("الكل") }
    var active by remember { mutableStateOf("جاري التنزيل") }
    var progress by remember { mutableFloatStateOf(.42f) }
    var failed by remember { mutableStateOf(true) }
    var completed by remember { mutableStateOf(true) }
    var showStorage by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val stats = remember { android.os.StatFs(context.filesDir.path) }
    val available = stats.availableBytes
    val required = 180L * 1024L * 1024L
    val fmt: (Long) -> String = { bytes -> String.format(java.util.Locale.US, "%.0f MB", bytes / 1024.0 / 1024.0) }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("إدارة التنزيلات", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = StaffInk)
                Text("تحكم في كتبك المتاحة على هذا الجهاز", fontSize = 11.sp, color = StaffMuted)
            }
            Icon(Icons.Default.CloudDownload, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مساحة الجهاز", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("المساحة المتاحة داخل التطبيق", color = Color.White.copy(alpha = .78f), fontSize = 10.sp)
                    }
                    Text(fmt(available), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(progress = { (available.toDouble() / (available + required).toDouble()).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(8.dp)), color = MaterialTheme.colorScheme.secondary, trackColor = Color.White.copy(alpha = .22f))
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("المطلوب التقديري " + fmt(required), color = Color.White.copy(alpha = .82f), fontSize = 10.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showStorage = true }, contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                        Text("التفاصيل", color = Color(0xFFFFD98A), fontSize = 10.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
        ) {
            listOf("الكل", "قيد الانتظار", "مكتملة", "فاشلة").forEach { value ->
                FilterChip(
                    selected = tab == value,
                    onClick = { tab = value },
                    label = { Text(value, fontSize = 10.sp, maxLines = 1) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            if (tab == "الكل" || tab == "قيد الانتظار") item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.MenuBook, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("كتاب اللغة العربية", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("الصف التاسع • تنزيل تجريبي", color = StaffMuted, fontSize = 10.sp)
                            }
                            Text(if (active == "متوقف مؤقتًا") "متوقف" else if (active == "أُلغي") "أُلغي" else (progress * 100).toInt().toString() + "٪", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(11.dp))
                        LinearProgressIndicator(progress = { if (active == "أُلغي") 0f else progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(8.dp)), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.primaryContainer)
                        Spacer(Modifier.height(5.dp))
                        Text(if (active == "متوقف مؤقتًا") "التنزيل متوقف مؤقتًا" else if (active == "أُلغي") "تم إلغاء عنصر المعاينة" else "جاري تجهيز الكتاب • عنصر توضيحي للواجهة", color = StaffMuted, fontSize = 10.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OutlinedButton(onClick = { active = if (active == "متوقف مؤقتًا") "جاري التنزيل" else "متوقف مؤقتًا" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp, vertical = 6.dp), enabled = active != "أُلغي") {
                                Icon(if (active == "متوقف مؤقتًا") Icons.Default.PlayArrow else Icons.Default.Pause, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp)); Text(if (active == "متوقف مؤقتًا") "استئناف" else "إيقاف مؤقت", fontSize = 10.sp)
                            }
                            OutlinedButton(onClick = { active = "أُلغي" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 5.dp, vertical = 6.dp), enabled = active != "أُلغي") {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("إلغاء", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            if ((tab == "الكل" || tab == "فاشلة") && failed) item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF0E9)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ErrorOutline, null, tint = Color(0xFFB45C36))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("كتاب العلوم", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("تعذر اكتمال التنزيل • عنصر توضيحي", color = StaffMuted, fontSize = 10.sp)
                        }
                        TextButton(onClick = { failed = false }) { Text("إعادة المحاولة", fontSize = 10.sp) }
                    }
                }
            }
            if ((tab == "الكل" || tab == "مكتملة") && completed) item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFEAF5EF)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF28734B))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("كتاب اللغة الإنجليزية", color = StaffInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("مكتمل • متاح دون اتصال — عنصر توضيحي", color = StaffMuted, fontSize = 10.sp)
                            Text("يمكن فتحه من صفحة كتبي عند ربط مكتبة الكتب.", color = MaterialTheme.colorScheme.primary, fontSize = 9.sp)
                        }
                        Icon(Icons.Default.ChevronLeft, null, tint = StaffMuted)
                    }
                }
            }
            val hasItems = when (tab) {
                "قيد الانتظار" -> active != "أُلغي"
                "مكتملة" -> completed
                "فاشلة" -> failed
                else -> true
            }
            if (!hasItems || (tab == "الكل" && active == "أُلغي" && !failed && !completed)) item {
                Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, null, tint = StaffMuted, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(7.dp))
                        Text("لا توجد عناصر في هذا القسم", color = StaffInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("ستظهر حالة الكتب هنا عند توفر مهام تنزيل فعلية.", color = StaffMuted, fontSize = 10.sp)
                    }
                }
            }
        }
        Text("المعروض حاليًا حالات تصميمية؛ لم يُربط محرك تنزيل الكتب بعد.", color = StaffMuted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(top = 5.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
    if (showStorage) AlertDialog(
        onDismissRequest = { showStorage = false },
        title = { Text("مساحة التخزين") },
        text = { Text("المساحة المتاحة في مساحة التطبيق: " + fmt(available) + "\nالمساحة التقديرية المطلوبة للكتاب التالي: " + fmt(required) + "\nسيعتمد فحص المساحة النهائي على حجم ملف المنهج الفعلي.") },
        confirmButton = { TextButton(onClick = { showStorage = false }) { Text("إغلاق") } }
    )
}
