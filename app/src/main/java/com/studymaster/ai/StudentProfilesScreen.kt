package com.studymaster.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
private val ProfileInk = Color(0xFF1E2B3D)
private val ProfileMuted = Color(0xFF718096)
private val ProfileLine = Color(0xFFE4E9F1)
private val ProfileSoft = Color(0xFFEAF0FA)

@Composable
fun StudentProfilesScreen(currentProfile: String, onSelectProfile: (String) -> Unit, language: String, onLanguage: (String) -> Unit, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("study_master_profiles", android.content.Context.MODE_PRIVATE) }
    val profiles = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString("names", null)
            if (saved.isNullOrBlank()) add("مروان") else addAll(saved.split("|").filter { it.isNotBlank() })
            if (isEmpty()) add("مروان")
        }
    }
    var showAdd by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var showDetails by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("حساب الطالب", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ProfileInk)
        Text("ملفات مستقلة على هذا الجهاز", fontSize = 11.sp, color = ProfileMuted)
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, ProfileLine)) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).then(Modifier), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = ProfileBlue, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(currentProfile, color = ProfileInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("الصف التاسع • المنهج اليمني", color = ProfileMuted, fontSize = 11.sp)
                    }
                    AssistChip(onClick = {}, label = { Text("نشط", fontSize = 10.sp) })
                }
                Spacer(Modifier.height(10.dp))
                Text("مدرسة الرواد • صنعاء", color = ProfileMuted, fontSize = 11.sp)
                TextButton(onClick = { showDetails = !showDetails }) { Text(if (showDetails) "إخفاء بيانات الملف" else "عرض بيانات الملف") }
                if (showDetails) {
                    ProfileDetail("المرحلة والصف", "التعليم الأساسي • الصف التاسع")
                    ProfileDetail("المنهج", "المنهج اليمني")
                    ProfileDetail("المدرسة", "مدرسة الرواد")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ملفات الطلاب", Modifier.weight(1f), color = ProfileInk, fontWeight = FontWeight.Bold)
            TextButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text("إضافة ملف") }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(profiles) { name ->
                Card(Modifier.fillMaxWidth().clickable { onSelectProfile(name) }, shape = RoundedCornerShape(13.dp),
                    colors = CardDefaults.cardColors(containerColor = if (name == currentProfile) ProfileSoft else Color.White),
                    border = BorderStroke(1.dp, if (name == currentProfile) ProfileBlue else ProfileLine)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountCircle, null, tint = ProfileBlue)
                        Spacer(Modifier.width(10.dp))
                        Text(name, Modifier.weight(1f), color = ProfileInk, fontWeight = FontWeight.Medium)
                        if (name == currentProfile) Text("الملف الحالي", color = ProfileBlue, fontSize = 10.sp)
                        else Icon(Icons.Default.ChevronLeft, null, tint = ProfileMuted)
                    }
                }
            }
        }
        Text("اللغة", color = ProfileInk, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "العربية", onClick = { onLanguage("العربية") }, label = { Text("العربية") })
            FilterChip(selected = language == "English", onClick = { onLanguage("English") }, label = { Text("English") })
        }
        Spacer(Modifier.height(8.dp))
        ProfileLink("المدرسة", "مدرسة الرواد — صنعاء") { onNavigate("school") }
        ProfileLink("النسخ الاحتياطي المحلي", "حفظ نسخة على هذا الجهاز") { onNavigate("backup") }
    }
    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false; newName = "" },
        title = { Text("إضافة ملف طالب") },
        text = { OutlinedTextField(newName, { newName = it }, label = { Text("اسم الطالب") }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = {
                val name = newName.trim()
                if (name.isNotBlank() && name !in profiles) {
                    profiles.add(name)
                    prefs.edit().putString("names", profiles.joinToString("|")).apply()
                    onSelectProfile(name)
                }
                showAdd = false
                newName = ""
            }, enabled = newName.isNotBlank()) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = { showAdd = false; newName = "" }) { Text("إلغاء") } }
    )
}

@Composable
private fun ProfileDetail(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, Modifier.weight(1f), color = ProfileMuted, fontSize = 11.sp)
        Text(value, color = ProfileInk, fontSize = 11.sp)
    }
}

@Composable
private fun ProfileLink(title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = ProfileInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = ProfileMuted, fontSize = 10.sp)
        }
        Icon(Icons.Default.ChevronLeft, null, tint = ProfileMuted)
    }
}
