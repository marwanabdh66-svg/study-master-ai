package com.studymaster.ai

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val ProfileBlue = Color(0xFF173A78)
private val ProfileDeep = Color(0xFF102B5C)
private val ProfileGold = Color(0xFFC6A45A)
private val ProfileInk = Color(0xFF1E2B3D)
private val ProfileMuted = Color(0xFF718096)
private val ProfileLine = Color(0xFFE4E9F1)
private val ProfileSoft = Color(0xFFEAF0FA)
private val ProfileCanvas = Color(0xFFF5F7FB)

@Composable
fun StudentProfilesScreen(
    currentProfile: String,
    onSelectProfile: (String) -> Unit,
    language: String,
    onLanguage: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("study_master_profiles", Context.MODE_PRIVATE) }
    val profiles = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString("names", null)
            if (saved.isNullOrBlank()) add("مروان")
            else addAll(saved.split("|").filter { it.isNotBlank() })
            if (isEmpty()) add("مروان")
        }
    }
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var profileMessage by remember { mutableStateOf("") }
    var showDetails by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(ProfileCanvas).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("حساب الطالب", color = ProfileInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("إدارة ملفات الطلاب على هذا الجهاز", color = ProfileMuted, fontSize = 11.sp)
            }
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(ProfileSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ManageAccounts, null, tint = ProfileBlue, modifier = Modifier.size(23.dp))
            }
        }
        Spacer(Modifier.height(13.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(19.dp),
            colors = CardDefaults.cardColors(containerColor = ProfileDeep),
            border = BorderStroke(1.dp, ProfileBlue)
        ) {
            Column(Modifier.fillMaxWidth().padding(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(53.dp).clip(CircleShape).background(Color.White.copy(alpha = .14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(31.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("الملف النشط", color = Color.White.copy(alpha = .75f), fontSize = 10.sp)
                        Text(currentProfile, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("الصف التاسع • المنهج اليمني", color = Color.White.copy(alpha = .78f), fontSize = 10.sp)
                    }
                    Surface(shape = RoundedCornerShape(9.dp), color = Color.White.copy(alpha = .13f)) {
                        Text("نشط", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color.White, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(ProfileGold.copy(alpha = .75f)))
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("بيانات المدرسة والصف", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Text("بيانات نموذجية قابلة للتخصيص لاحقًا", color = Color.White.copy(alpha = .7f), fontSize = 10.sp)
                    }
                    TextButton(onClick = { showDetails = !showDetails }) {
                        Text(if (showDetails) "إخفاء" else "عرض", color = Color.White, fontSize = 11.sp)
                        Icon(if (showDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }
                if (showDetails) {
                    Spacer(Modifier.height(5.dp))
                    ProfileDetail("المرحلة والصف", "بيانات نموذجية", true)
                    ProfileDetail("المنهج", "غير مربوط بملف منهج فعلي", true)
                    ProfileDetail("المدرسة", "غير موثقة حاليًا", true)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ملفات الطلاب", color = ProfileInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("${profiles.size} ملفات على هذا الجهاز • اختر الملف النشط", color = ProfileMuted, fontSize = 10.sp)
            }
            FilledTonalButton(
                onClick = { newName = ""; profileMessage = ""; showAdd = true },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = ProfileSoft, contentColor = ProfileBlue)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة ملف", fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(9.dp))
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            profiles.forEach { name ->
                val selected = name == currentProfile
                Card(
                    Modifier.fillMaxWidth().clickable { onSelectProfile(name) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (selected) ProfileSoft else Color.White),
                    border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) ProfileBlue else ProfileLine)
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(37.dp).clip(RoundedCornerShape(11.dp))
                                .background(if (selected) ProfileBlue else ProfileSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = if (selected) Color.White else ProfileBlue, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(name, Modifier.weight(1f), color = ProfileInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        if (selected) {
                            Icon(Icons.Default.CheckCircle, null, tint = ProfileBlue, modifier = Modifier.size(19.dp))
                        } else {
                            Text("تبديل", color = ProfileBlue, fontSize = 10.sp)
                            Icon(Icons.Default.ChevronLeft, null, tint = ProfileMuted, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("اللغة", color = ProfileInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "العربية", onClick = { onLanguage("العربية") }, label = { Text("العربية", fontSize = 11.sp) })
            FilterChip(selected = language == "English", onClick = { onLanguage("English") }, label = { Text("English", fontSize = 11.sp) })
        }
        Spacer(Modifier.height(5.dp))
        ProfileLink("المدرسة", "مدرسة الرواد — صنعاء", Icons.Default.School) { onNavigate("school") }
        ProfileLink("النسخ الاحتياطي المحلي", "حفظ نسخة على هذا الجهاز", Icons.Default.FolderZip) { onNavigate("backup") }
    }

    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false; newName = "" },
        shape = RoundedCornerShape(20.dp),
        title = { Text("إضافة ملف طالب", color = ProfileInk, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("أدخل اسم الطالب للملف الجديد.", color = ProfileMuted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it; profileMessage = "" },
                    label = { Text("اسم الطالب") },
                    singleLine = true,
                    isError = profileMessage.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (profileMessage.isNotBlank()) {
                    Text(profileMessage, color = Color(0xFFB3261E), fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val name = newName.trim()
                when {
                    name.isBlank() -> profileMessage = "اكتب اسم الطالب أولًا."
                    profiles.any { it.equals(name, ignoreCase = true) } -> profileMessage = "يوجد ملف بهذا الاسم بالفعل."
                    profiles.size >= 8 -> profileMessage = "وصلت إلى الحد الأقصى: 8 ملفات على هذا الجهاز."
                    else -> {
                        profiles.add(name)
                        prefs.edit().putString("names", profiles.joinToString("|")).apply()
                        onSelectProfile(name)
                        showAdd = false
                        newName = ""
                        profileMessage = ""
                    }
                }
            }, enabled = newName.isNotBlank()) { Text("إضافة", color = ProfileBlue) }
        },
        dismissButton = { TextButton(onClick = { showAdd = false; newName = ""; profileMessage = "" }) { Text("إلغاء", color = ProfileMuted) } }
    )
}

@Composable
private fun ProfileDetail(label: String, value: String, onDark: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, Modifier.weight(1f), color = if (onDark) Color.White.copy(alpha = .7f) else ProfileMuted, fontSize = 10.sp)
        Text(value, color = if (onDark) Color.White else ProfileInk, fontSize = 10.sp)
    }
}

@Composable
private fun ProfileLink(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White)
            .clickable { onClick() }.padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(ProfileSoft), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = ProfileBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = ProfileInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = ProfileMuted, fontSize = 9.sp)
        }
        Icon(Icons.Default.ChevronLeft, null, tint = ProfileMuted, modifier = Modifier.size(18.dp))
    }
    Spacer(Modifier.height(6.dp))
}
