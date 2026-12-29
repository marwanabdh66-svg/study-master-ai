package com.studymaster.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val StaffBlue = Color(0xFF173A78)
private val StaffGold = Color(0xFFC6A45A)
private val StaffInk = Color(0xFF1E2B3D)
private val StaffMuted = Color(0xFF718096)
private val StaffLine = Color(0xFFE4E9F1)
private val StaffSoft = Color(0xFFEAF0FA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherWorkspaceScreen() {
    var section by remember { mutableStateOf("المحتوى") }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("الصف التاسع") }
    var expanded by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var reviewed by remember { mutableStateOf(setOf<String>()) }
    val tabs = listOf("المحتوى", "الواجبات", "الاطلاع", "الرسائل")
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("مساحة الأستاذ", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = StaffInk)
        Text("إدارة الدروس والملخصات والتواصل مع الطلاب", color = StaffMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        ScrollableTabRow(selectedTabIndex = tabs.indexOf(section), edgePadding = 0.dp, containerColor = Color.Transparent) {
            tabs.forEach { tab -> Tab(selected = section == tab, onClick = { section = tab }, text = { Text(tab, fontSize = 12.sp) }) }
        }
        Spacer(Modifier.height(12.dp))
        when (section) {
            "المحتوى" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("دروس وملخصات الصف", color = StaffInk, fontWeight = FontWeight.SemiBold)
                        Text("اختر الفصل قبل إضافة مادة تعليمية", color = StaffMuted, fontSize = 11.sp)
                    }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) { Text(selectedClass, fontSize = 11.sp); Icon(Icons.Default.ArrowDropDown, null) }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("الصف السابع", "الصف الثامن", "الصف التاسع").forEach { value ->
                                DropdownMenuItem(text = { Text(value) }, onClick = { selectedClass = value; expanded = false })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                StaffActionCard("إضافة درس أو ملخص", "رفع مادة إلى مكتبة المدرسة أو المجموعة", Icons.Default.NoteAdd) { showComposer = true }
                StaffActionCard("المكتبة المشتركة", "المواد المعتمدة والمواد المنشورة", Icons.Default.LocalLibrary) { section = "المحتوى" }
                if (showComposer) {
                    AlertDialog(
                        onDismissRequest = { showComposer = false },
                        title = { Text("إضافة مادة تعليمية") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(title, { title = it }, label = { Text("عنوان الدرس أو الملخص") }, singleLine = true)
                                OutlinedTextField(details, { details = it }, label = { Text("وصف مختصر") })
                                Text("الفصل: $selectedClass", color = StaffMuted, fontSize = 11.sp)
                            }
                        },
                        confirmButton = { TextButton(onClick = { showComposer = false; title = ""; details = "" }) { Text("حفظ كمسودة") } },
                        dismissButton = { TextButton(onClick = { showComposer = false }) { Text("إلغاء") } }
                    )
                }
            }
            "الواجبات" -> {
                Text("مراجعة تسليمات الطلاب", color = StaffInk, fontWeight = FontWeight.SemiBold)
                listOf("نشاط العمليات على الكسور", "واجب قراءة الدرس الثالث", "تطبيق مفاهيم العلوم").forEach { task ->
                    StaffActionCard(task, if (task in reviewed) "تمت مراجعة التسليم" else "تسليمات تحتاج إلى مراجعة", Icons.Default.AssignmentTurnedIn) {
                        reviewed = reviewed + task
                    }
                }
                Text("يمكن إعادة الواجب للطالب مع توضيح الأخطاء ليعدّله ويرسله مجددًا. لا تُعرض درجات أو نتائج.", color = StaffMuted, fontSize = 11.sp)
            }
            "الاطلاع" -> {
                Text("متابعة اطلاع الطلاب على الدرس", color = StaffInk, fontWeight = FontWeight.SemiBold)
                listOf("الدرس الأول — 18 طالبًا اطّلعوا", "ملخص الوحدة — 14 طالبًا اطّلعوا", "النشاط التطبيقي — 9 طلاب اطّلعوا").forEach {
                    StaffActionCard(it, "مؤشر اطلاع فقط، دون تقييم أو درجات", Icons.Default.Visibility) {}
                }
            }
            else -> {
                Text("التواصل مع الطلاب", color = StaffInk, fontWeight = FontWeight.SemiBold)
                StaffActionCard("رسائل الصف التاسع", "رسائل نصية وصوتية وصور", Icons.Default.Chat) {}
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
    val tabs = listOf("نظرة عامة", "الحسابات", "الانضمام", "الفصول", "الجداول", "الحضور", "الصلاحيات")
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("إدارة المدرسة", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = StaffInk)
        Text("مدرسة الرواد • لوحة إدارة المدرسة", color = StaffMuted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        ScrollableTabRow(selectedTabIndex = tabs.indexOf(section), edgePadding = 0.dp, containerColor = Color.Transparent) {
            tabs.forEach { tab -> Tab(selected = section == tab, onClick = { section = tab }, text = { Text(tab, fontSize = 11.sp) }) }
        }
        Spacer(Modifier.height(12.dp))
        when (section) {
            "نظرة عامة" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StaffMetric("الفصول", "12", Modifier.weight(1f))
                    StaffMetric("المعلمون", "24", Modifier.weight(1f))
                    StaffMetric("الطلاب", "360", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                StaffActionCard("طلبات الانضمام", "مراجعة بيانات الطالب والتحقق من فصله", Icons.Default.PersonAdd) { section = "الانضمام" }
                StaffActionCard("إدارة الحسابات", "إنشاء حسابات الطلاب والأساتذة وربطهم بالفصول", Icons.Default.ManageAccounts) { section = "الحسابات" }
                StaffActionCard("الجداول والحضور", "توزيع الحصص وتسجيل الحضور والغياب", Icons.Default.CalendarMonth) { section = "الجداول" }
            }
            "الحسابات" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("حسابات المدرسة", Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = StaffInk)
                    Button(onClick = { showCreate = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)) { Icon(Icons.Default.Add, null); Text("إنشاء", fontSize = 11.sp) }
                }
                listOf("أحمد محمد — طالب — الصف التاسع", "سارة علي — طالبة — الصف الثامن", "أ. خالد — معلم رياضيات").forEach {
                    StaffActionCard(it, "إدارة الربط والصلاحيات", Icons.Default.AccountCircle) {}
                }
                if (showCreate) AlertDialog(
                    onDismissRequest = { showCreate = false },
                    title = { Text("إنشاء حساب") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(accountName, { accountName = it }, label = { Text("اسم المستخدم") }, singleLine = true)
                            Box {
                                OutlinedButton(onClick = { expanded = true }) { Text("نوع الحساب: $accountType"); Icon(Icons.Default.ArrowDropDown, null) }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    listOf("طالب", "معلم", "مشرف").forEach { type -> DropdownMenuItem(text = { Text(type) }, onClick = { accountType = type; expanded = false }) }
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showCreate = false; accountName = "" }) { Text("حفظ كمسودة") } },
                    dismissButton = { TextButton(onClick = { showCreate = false }) { Text("إلغاء") } }
                )
            }
            "الانضمام" -> {
                listOf("طلب انضمام — محمد عبدالله — الصف التاسع", "طلب انضمام — أمل حسن — الصف الثامن").forEach { request ->
                    StaffActionCard(request, "بانتظار التحقق من بيانات الطالب والفصل", Icons.Default.HowToReg) {}
                }
            }
            "الفصول" -> listOf("الصف السابع — 3 فصول", "الصف الثامن — 4 فصول", "الصف التاسع — 5 فصول").forEach {
                StaffActionCard(it, "إدارة قائمة الطلاب وتكليف المعلمين", Icons.Default.Groups) {}
            }
            "الجداول" -> {
                StaffActionCard("جدول الصف التاسع", "توزيع الحصص على المعلمين والفصول", Icons.Default.CalendarMonth) {}
                StaffActionCard("تعارضات الجدول", "مراجعة التوقيت وتكليفات المعلمين", Icons.Default.EventNote) {}
            }
            "الحضور" -> {
                StaffActionCard("تسجيل حضور اليوم", "حسب صلاحيات المعلم أو الإدارة", Icons.Default.FactCheck) {}
                StaffActionCard("سجل الحضور", "عرض سجلات الحضور والغياب", Icons.Default.History) {}
            }
            else -> {
                listOf("مدير المدرسة — جميع صلاحيات الإدارة", "مشرف أكاديمي — إدارة المحتوى والفصول", "مسؤول شؤون الطلاب — الحسابات والطلبات").forEach {
                    StaffActionCard(it, "تحديد الصلاحيات المسموحة", Icons.Default.AdminPanelSettings) {}
                }
            }
        }
    }
}

@Composable
private fun StaffMetric(label: String, value: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = StaffBlue, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(label, color = StaffMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun StaffActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable { onClick() }, shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, StaffLine)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = StaffBlue, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = StaffInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = StaffMuted, fontSize = 10.sp)
            }
            Icon(Icons.Default.ChevronLeft, null, tint = StaffMuted)
        }
    }
}
