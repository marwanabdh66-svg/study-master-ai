package com.studymaster.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider

private val Navy = Color(0xFF10283F)
private val Teal = Color(0xFF16A6A6)
private val Gold = Color(0xFFE3B65C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = androidx.compose.material3.lightColorScheme(
                        primary = Teal,
                        secondary = Gold,
                        background = Color(0xFFF4F8FA),
                        surface = Color.White
                    )
                ) {
                    StudyMasterApp()
                }
            }
        }
    }
}

private data class MainTab(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun StudyMasterApp() {
    val tabs = listOf(
        MainTab("الرئيسية", Icons.Filled.Home),
        MainTab("المعلم", Icons.Filled.AutoAwesome),
        MainTab("المواد", Icons.Filled.Book),
        MainTab("الاختبارات", Icons.Filled.CheckCircle),
        MainTab("حسابي", Icons.Filled.Person)
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Color(0xFFF4F8FA),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { androidx.compose.material3.Icon(tab.icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(padding),
            color = Color(0xFFF4F8FA)
        ) {
            when (selectedTab) {
                0 -> HomeScreen()
                else -> SimpleSection(tabs[selectedTab].title)
            }
        }
    }
}

@Composable
private fun HomeScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Text("مرحباً بك في", color = Navy, fontSize = 16.sp)
        Text(
            "STUDY MASTER AI",
            color = Navy,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text("مدرستك الذكية — التعليم اليمني بين يديك", color = Teal, fontSize = 14.sp)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ابدأ رحلتك التعليمية", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "اختر مدرستك أو جامعتك وتخصصك لنجهز مكتبتك الدراسية.",
                    color = Color(0xFFE2EDF4),
                    fontSize = 14.sp
                )
            }
        }
        Text("مكتبتك التعليمية", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("ستظهر هنا مقرراتك وكتبك بعد إعداد ملفك الدراسي.", color = Navy)
                Text("المحتوى غير المتاح لن يُعرض على أنه مكتمل.", color = Color(0xFF687D8C), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SimpleSection(title: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("سيتم تنفيذ هذه الميزة ضمن مراحل المشروع.", color = Color(0xFF687D8C))
    }
}
