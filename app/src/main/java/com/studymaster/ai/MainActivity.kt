package com.studymaster.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalContext
import com.studymaster.ai.data.repository.StudyBookRepository
import com.studymaster.ai.data.repository.ReaderRepository
import com.studymaster.ai.data.repository.DownloadQueueRepository
import com.studymaster.ai.data.local.DownloadTaskEntity
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

private val Royal = Color(0xFF173A78)
private val RoyalDeep = Color(0xFF102B5C)
private val Gold = Color(0xFFC6A45A)
private val Ink = Color(0xFF1E2B3D)
private val Muted = Color(0xFF718096)
private val Canvas = Color(0xFFF5F7FB)
private val Line = Color(0xFFE4E9F1)
private val SoftBlue = Color(0xFFEAF0FA)

private enum class Screen(val label: String) {
    HOME("الرئيسية"), BOOKS("الكتب"), TUTOR("المعلم الذكي"), PROFILE("حساب الطالب"),
    MY_BOOKS("كتبي"), DOWNLOADS("إدارة التنزيلات"), GROUPS("المجموعات الدراسية"),
    LIBRARY("المكتبة المدرسية"), ASSIGNMENTS("الواجبات والأنشطة"), MESSAGES("الرسائل مع الأستاذ"),
    SCHOOL_SEARCH("البحث عن مدرسة"), NOTIFICATIONS("الإشعارات"), BACKUP("النسخ الاحتياطي"),
    READER("قارئ الكتاب"), SCHOOL("ملف المدرسة"), TEACHER_PANEL("مساحة الأستاذ"), ADMIN_PANEL("إدارة المدرسة")
}

data class Book(val title: String, val subject: String, val grade: String, val downloaded: Boolean, val core: Boolean, val modelAssetPath: String? = null, val bookId: String = "book-${title.hashCode()}")
private val sampleBooks = listOf(
    Book("اللغة العربية", "اللغة العربية", "الصف التاسع", true, true),
    Book("الرياضيات", "الرياضيات", "الصف التاسع", true, true),
    Book("العلوم", "العلوم", "الصف التاسع", false, true),
    Book("اللغة الإنجليزية", "اللغة الإنجليزية", "الصف التاسع", true, true),
    Book("التربية الإسلامية", "التربية الإسلامية", "الصف التاسع", false, true),
    Book("التاريخ", "الدراسات الاجتماعية", "الصف التاسع", false, false)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView)
            .hide(WindowInsetsCompat.Type.statusBars())
        setContent { StudyMasterApp() }
    }
}

@Composable
private fun StudyMasterApp() {
    var screen by remember { mutableStateOf(Screen.HOME) }
    var drawerOpen by remember { mutableStateOf(false) }
    var online by remember { mutableStateOf(true) }
    var selectedBook by remember { mutableStateOf(sampleBooks.first()) }
    val appContext = LocalContext.current
    val bookRepository = remember(appContext) { StudyBookRepository(appContext) }
    val activeProfileId = "default-student-profile"
    val catalogBooks by remember(bookRepository, activeProfileId) {
        bookRepository.observeBooks(activeProfileId)
    }.collectAsState(initial = emptyList())
    LaunchedEffect(activeProfileId) {
        bookRepository.seedDefaultCatalog(activeProfileId, sampleBooks)
    }
    var language by remember { mutableStateOf("العربية") }
    var profileName by remember { mutableStateOf("مروان") }
    val go: (Screen) -> Unit = { screen = it; drawerOpen = false }
    BackHandler(screen != Screen.HOME || drawerOpen) {
        if (drawerOpen) drawerOpen = false
        else screen = if (screen == Screen.READER) Screen.BOOKS else Screen.HOME
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = lightColorScheme(
            primary = Royal, onPrimary = Color.White, secondary = Gold,
            background = Canvas, surface = Color.White, onSurface = Ink,
            outline = Line
        )) {
            Box(Modifier.fillMaxSize().background(Canvas)) {
                Column(Modifier.fillMaxSize()) {
                    RoyalHeader(
                        title = if (screen in listOf(Screen.HOME, Screen.BOOKS, Screen.TUTOR, Screen.PROFILE)) "مرحباً، $profileName" else screen.label,
                        subtitle = if (screen in listOf(Screen.HOME, Screen.BOOKS, Screen.TUTOR, Screen.PROFILE)) "بيانات ملف تجريبي  •  الصف التاسع  •  مدرسة الرواد" else "STUDY MASTER AI",
                        showMenu = screen != Screen.READER,
                        onMenu = { drawerOpen = true },
                        onProfile = { go(if (screen == Screen.READER) Screen.BOOKS else Screen.PROFILE) }
                    )
                    if (!online && screen in listOf(Screen.HOME, Screen.BOOKS, Screen.MY_BOOKS)) {
                        Row(Modifier.fillMaxWidth().background(Color(0xFFFFF5DF)).padding(horizontal = 18.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WifiOff, null, tint = Color(0xFF8A641C), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("أنت غير متصل — تظهر الكتب المنزّلة فقط", color = Color(0xFF75561C), fontSize = 12.sp)
                        }
                    }
                    AnimatedContent(screen, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "screen") { target ->
                        ScreenContent(
                            target, online, { online = !online }, selectedBook, catalogBooks, activeProfileId,
                            onBook = { selectedBook = it; go(Screen.READER) },
                            onNavigate = go, language = language, onLanguage = { language = it }, profileName = profileName, onProfileSelect = { profileName = it }
                        )
                    }
                    if (screen != Screen.READER) BottomNavigation(screen, go)
                }
                if (drawerOpen) {
                    Row(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .32f))) {
                        Column(
                            Modifier.fillMaxHeight().fillMaxWidth(.84f).background(Color.White)
                        ) {
                            Row(Modifier.fillMaxWidth().background(Royal).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.MenuBook, null, tint = Royal, modifier = Modifier.size(27.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("STUDY MASTER AI", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("القائمة الرئيسية", color = Color.White.copy(.75f), fontSize = 12.sp)
                                }
                            }
                            LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                                item { DrawerSectionTitle("التعلّم والموارد") }
                                items(listOf(
                                    Screen.MY_BOOKS, Screen.DOWNLOADS, Screen.GROUPS, Screen.LIBRARY,
                                    Screen.ASSIGNMENTS, Screen.MESSAGES
                                )) { item ->
                                    NavigationRow(item.label, iconFor(item), screen == item) { go(item) }
                                }
                                item { DrawerSectionTitle("المدرسة والتنبيهات") }
                                items(listOf(
                                    Screen.SCHOOL_SEARCH, Screen.SCHOOL, Screen.NOTIFICATIONS
                                )) { item ->
                                    NavigationRow(item.label, iconFor(item), screen == item) { go(item) }
                                }
                                item { DrawerSectionTitle("إعدادات ونسخ محلي") }
                                item {
                                    NavigationRow(Screen.BACKUP.label, iconFor(Screen.BACKUP), screen == Screen.BACKUP) { go(Screen.BACKUP) }
                                }
                                // Staff workspaces remain available for verified teacher/admin role routing only.
                            }
                        }
                        Spacer(Modifier.fillMaxSize().clickable { drawerOpen = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun RoyalHeader(title: String, subtitle: String, showMenu: Boolean, onMenu: () -> Unit, onProfile: () -> Unit) {
    Column {
        Row(
            Modifier.fillMaxWidth().background(RoyalDeep).padding(start = 14.dp, end = 16.dp, top = 13.dp, bottom = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showMenu) IconButton(onClick = onMenu) { Icon(Icons.Default.Menu, "القائمة", tint = Color.White) }
            else IconButton(onClick = onProfile) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(.78f), fontSize = 11.sp)
            }
            Box(Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(.14f)).clickable { onProfile() }, contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Color.White)
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(Gold))
    }
}

@Composable
private fun BottomNavigation(screen: Screen, go: (Screen) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 5.dp) {
        listOf(
            Triple(Screen.HOME, Icons.Default.Home, "الرئيسية"),
            Triple(Screen.BOOKS, Icons.Filled.MenuBook, "الكتب"),
            Triple(Screen.TUTOR, Icons.Default.AutoAwesome, "المعلم الذكي"),
            Triple(Screen.PROFILE, Icons.Default.Person, "حساب الطالب")
        ).forEach { (item, icon, label) ->
            NavigationBarItem(
                selected = screen == item,
                onClick = { go(item) },
                icon = { Icon(icon, null) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = Royal, selectedTextColor = Royal, indicatorColor = SoftBlue)
            )
        }
    }
}

@Composable
private fun ScreenContent(
    screen: Screen, online: Boolean, toggleOnline: () -> Unit, selectedBook: Book, catalogBooks: List<Book>, profileId: String,
    onBook: (Book) -> Unit, onNavigate: (Screen) -> Unit, language: String, onLanguage: (String) -> Unit,
    profileName: String, onProfileSelect: (String) -> Unit
) {
    when (screen) {
        Screen.HOME -> HomeScreen(online, toggleOnline, onNavigate, onBook)
        Screen.BOOKS -> BooksScreen(false, online, catalogBooks, onBook)
        Screen.MY_BOOKS -> BooksScreen(true, online, catalogBooks, onBook)
        Screen.READER -> ReaderScreen(selectedBook, profileId)
        Screen.TUTOR -> TutorScreen(online, selectedBook.title)
        Screen.PROFILE -> StudentProfilesScreen(profileName, onProfileSelect, language, onLanguage, { destination -> onNavigate(if (destination == "school") Screen.SCHOOL else Screen.BACKUP) })
        Screen.DOWNLOADS -> DownloadQueueScreen(profileId)
        Screen.ASSIGNMENTS -> StudentAssignmentsScreen()
        Screen.GROUPS -> StudyGroupsScreen()
        Screen.LIBRARY -> SharedSchoolLibraryScreen()
        Screen.MESSAGES -> MessagesScreen()
        Screen.SCHOOL_SEARCH -> SchoolDirectoryScreen { onNavigate(Screen.SCHOOL) }
        Screen.NOTIFICATIONS -> StudentNotificationsScreen()
        Screen.BACKUP -> BackupScreen(profileName)
        Screen.SCHOOL -> SchoolProfileScreen()
        Screen.TEACHER_PANEL -> TeacherPanel()
        Screen.ADMIN_PANEL -> AdminPanel()
    }
}

@Composable
private fun HomeScreen(online: Boolean, toggleOnline: () -> Unit, go: (Screen) -> Unit, onBook: (Book) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مساحتك للتعلّم", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("كتبك ومواردك وتواصلك مع الأستاذ في مكان واحد", fontSize = 11.sp, color = Muted)
                }
                Surface(shape = RoundedCornerShape(13.dp), color = if (online) Color(0xFFEAF5EF) else Color(0xFFFFF3DF)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (online) Icons.Default.Wifi else Icons.Default.WifiOff, null,
                            tint = if (online) Color(0xFF28734B) else Color(0xFF94651D), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (online) "متصل" else "دون اتصال", fontSize = 10.sp,
                            color = if (online) Color(0xFF28734B) else Color(0xFF94651D), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Royal)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("أهلاً بك في STUDY MASTER", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("تابع دروسك من كتب المنهج، واسأل معلمك عند الحاجة.", color = Color.White.copy(alpha = .84f), fontSize = 10.sp)
                        TextButton(onClick = { go(Screen.BOOKS) }, contentPadding = PaddingValues(0.dp)) {
                            Text("استكشف الكتب", color = Color(0xFFFFD98A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFFFFD98A), modifier = Modifier.size(17.dp))
                        }
                    }
                    Box(Modifier.size(62.dp).clip(RoundedCornerShape(19.dp)).background(Color.White.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MenuBook, null, tint = Color(0xFFFFD98A), modifier = Modifier.size(37.dp))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("الكتب", "مناهجك الدراسية", Icons.Filled.MenuBook, Modifier.weight(1f)) { go(Screen.BOOKS) }
                    QuickTile("المعلم الذكي", "اسأل عن دروسك", Icons.Default.AutoAwesome, Modifier.weight(1f)) { go(Screen.TUTOR) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile("الواجبات", "ملاحظات الأستاذ", Icons.Default.Assignment, Modifier.weight(1f)) { go(Screen.ASSIGNMENTS) }
                    QuickTile("مكتبة المدرسة", "الموارد المشتركة", Icons.Default.LocalLibrary, Modifier.weight(1f)) { go(Screen.LIBRARY) }
                }
            }
        }
        item {
            SectionTitle("موادك الدراسية", "كل المواد") { go(Screen.BOOKS) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Triple("الرياضيات", "∑", Color(0xFFEAF0FA)), Triple("العلوم", "⚛", Color(0xFFEAF5F0)), Triple("العربية", "أ", Color(0xFFFFF4E5))).forEach { (name, symbol, tint) ->
                    Card(
                        Modifier.weight(1f).clickable { go(Screen.BOOKS) },
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(Modifier.size(37.dp).clip(RoundedCornerShape(12.dp)).background(tint), contentAlignment = Alignment.Center) {
                                Text(symbol, color = Royal, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(name, fontSize = 10.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item {
            SectionTitle("متابعة القراءة", "فتح كتبي") { go(Screen.MY_BOOKS) }
            Card(
                Modifier.fillMaxWidth().clickable { onBook(sampleBooks[0]) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    BookCover("ع", Royal, Modifier.size(width = 53.dp, height = 69.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("اللغة العربية", fontWeight = FontWeight.Bold, color = Ink, fontSize = 13.sp)
                        Text("الصف التاسع • آخر كتاب مفتوح", color = Muted, fontSize = 10.sp)
                        Text("متابعة من موضع القراءة السابق", color = Royal, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.ChevronLeft, null, tint = Muted)
                }
            }
        }
        item {
            SectionTitle("التواصل والأنشطة", "عرض الكل") { go(Screen.ASSIGNMENTS) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow(Icons.Default.Assignment, "الواجبات والأنشطة", "تابع ملاحظات الأستاذ وحالة الإرسال") { go(Screen.ASSIGNMENTS) }
                InfoRow(Icons.Default.Chat, "الرسائل مع الأستاذ", "افتح محادثاتك المدرسية") { go(Screen.MESSAGES) }
            }
        }
        item {
            Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.fillMaxWidth().clickable { go(Screen.DOWNLOADS) }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(SoftBlue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CloudDownload, null, tint = Royal)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("إدارة تنزيلات الكتب", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (online) "تابع التنزيلات والكتب المتاحة دون اتصال" else "يمكنك فتح الكتب التي سبق تنزيلها", color = Muted, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.ChevronLeft, null, tint = Muted)
                }
            }
        }
    }
}

@Composable
private fun QuickTile(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable { onClick() }, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Royal, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(9.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ink)
                Text(subtitle, color = Muted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun BooksScreen(downloadedOnly: Boolean, online: Boolean, catalog: List<Book>, onBook: (Book) -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(if (downloadedOnly) "المنزّلة" else "الكل") }
    var actionBook by remember { mutableStateOf<Book?>(null) }
    var actionType by remember { mutableStateOf("download") }
    var subject by remember { mutableStateOf("كل المواد") }
    val books = catalog.filter {
        (!downloadedOnly || it.downloaded) &&
            (online || it.downloaded) &&
            (query.isBlank() || it.title.contains(query, true) || it.subject.contains(query, true) || it.grade.contains(query, true)) &&
            (filter != "الأساسية" || it.core) &&
            (filter != "الإضافية" || !it.core) &&
            (filter != "المنزّلة" || it.downloaded) &&
            (subject == "كل المواد" || it.subject == subject)
    }
    LazyColumn(contentPadding = PaddingValues(horizontal = 15.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (downloadedOnly) "كتبي" else "مكتبة الكتب", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("كتب المنهج حسب المرحلة والصف والمادة", color = Muted, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = SoftBlue) {
                    Column(Modifier.padding(horizontal = 11.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(books.size.toString(), color = Royal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("كتاب", color = Muted, fontSize = 9.sp)
                    }
                }
            }
            Spacer(Modifier.height(11.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Royal)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("مناهجك الدراسية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("الصف التاسع • المنهج اليمني", color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                    }
                    Icon(Icons.Default.MenuBook, null, tint = Gold, modifier = Modifier.size(27.dp))
                }
            }
            if (!online && !downloadedOnly) {
                Spacer(Modifier.height(8.dp))
                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF6E8))) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WifiOff, null, tint = Color(0xFF9A681E), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("أنت غير متصل. تظهر الكتب المنزّلة والمتاحة دون إنترنت فقط.", color = Ink, fontSize = 10.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("ابحث باسم الكتاب أو المادة أو الصف", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(13.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text("نوع الكتاب", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(end = 2.dp)
            ) {
                items(listOf("الكل", "الأساسية", "الإضافية", "المنزّلة")) { value ->
                    FilterChip(
                        selected = filter == value,
                        onClick = { filter = value },
                        label = { Text(value, fontSize = 10.sp) }
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            Text("المادة الدراسية", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(end = 2.dp)
            ) {
                items(listOf("كل المواد", "الرياضيات", "العلوم", "اللغة العربية", "اللغة الإنجليزية")) { value ->
                    FilterChip(
                        selected = subject == value,
                        onClick = { subject = value },
                        label = { Text(value, fontSize = 9.sp) }
                    )
                }
            }
        }
        items(books) { book ->
            Card(
                Modifier.fillMaxWidth().clickable { if (book.downloaded) onBook(book) },
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line)
            ) {
                Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    BookCover(
                        book.title.take(1),
                        if (book.subject == "الرياضيات") RoyalDeep else Color(0xFF426B9F),
                        Modifier.size(width = 47.dp, height = 62.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(book.title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 12.sp)
                        Text(book.subject + " • " + book.grade, color = Muted, fontSize = 10.sp)
                        Text(if (book.core) "كتاب أساسي" else "كتاب إضافي", color = Muted, fontSize = 9.sp)
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (book.downloaded) Icons.Default.CheckCircle else Icons.Default.CloudDownload,
                                null,
                                tint = if (book.downloaded) Color(0xFF287A58) else Royal,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (book.downloaded) "متاح دون إنترنت" else if (online) "متاح للتنزيل" else "غير متاح دون اتصال",
                                color = if (book.downloaded) Color(0xFF287A58) else Royal,
                                fontSize = 9.sp
                            )
                        }
                    }
                    if (book.downloaded) {
                        IconButton(onClick = { onBook(book) }) { Icon(Icons.Default.MenuBook, "فتح الكتاب", tint = Royal) }
                    } else {
                        IconButton(onClick = { actionBook = book; actionType = "download" }, enabled = online) {
                            Icon(Icons.Default.Download, "طلب التنزيل", tint = if (online) Royal else Muted)
                        }
                    }
                }
            }
        }
        if (books.isEmpty()) item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                EmptyState(
                    if (!online && !downloadedOnly) "لا توجد كتب متاحة دون اتصال" else "لا توجد كتب مطابقة",
                    if (!online && !downloadedOnly)
                        "اتصل بالإنترنت لعرض الكتب المتاحة للتنزيل، أو افتح «كتبي» للوصول إلى نسخك المحفوظة."
                    else
                        "جرّب تغيير عبارة البحث أو إزالة أحد المرشحات لعرض كتب أخرى."
                )
                if (query.isNotBlank() || filter != (if (downloadedOnly) "المنزّلة" else "الكل") || subject != "كل المواد") {
                    TextButton(onClick = {
                        query = ""
                        filter = if (downloadedOnly) "المنزّلة" else "الكل"
                        subject = "كل المواد"
                    }) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("إزالة جميع المرشحات")
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = { actionBook = catalog.firstOrNull { !it.downloaded }; actionType = "updates" },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = online
            ) {
                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("فحص تحديثات الكتب")
            }
        }
    }
    if (actionBook != null) AlertDialog(
        onDismissRequest = { actionBook = null },
        title = { Text(if (actionType == "updates") "تحديثات الكتب" else "تنزيل الكتاب") },
        text = {
            Text(
                if (actionType == "updates")
                    "ستظهر هنا إصدارات الكتب المتاحة عند ربط مصدر المناهج. لا يتم استبدال نسخة موجودة دون موافقتك."
                else
                    "الكتاب: ${actionBook!!.title}\nهذه معاينة لتفاصيل طلب التنزيل. سيظهر تقدم التنزيل بعد تنفيذ الوظيفة في مرحلة لاحقة."
            )
        },
        confirmButton = { TextButton(onClick = { actionBook = null }) { Text("حسنًا") } }
    )
}

@Composable
private fun BookCover(letter: String, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(7.dp)).background(color), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth(.7f).height(2.dp).background(Gold))
            Spacer(Modifier.height(8.dp))
            Text(letter, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 21.sp)
            Spacer(Modifier.height(7.dp))
            Box(Modifier.fillMaxWidth(.55f).height(2.dp).background(Gold))
        }
    }
}

@Composable
fun ReaderScreen(book: Book, profileId: String) {
    val context = LocalContext.current
    val readerRepository = remember(context) { ReaderRepository(context) }
    var page by remember(profileId, book.bookId) { mutableIntStateOf(1) }
    var progressLoaded by remember(profileId, book.bookId) { mutableStateOf(false) }
    var notes by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }
    var noteReady by remember(profileId, book.bookId, page) { mutableStateOf(false) }
    var showIndex by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var showTools by remember { mutableStateOf(true) }
    var showModelViewer by remember(book.title) { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var dragTotal by remember { mutableFloatStateOf(0f) }
    val isWideLayout = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
    val pageStep = if (isWideLayout) 2 else 1
    LaunchedEffect(profileId, book.bookId) {
        val saved = readerRepository.getProgress(profileId, book.bookId)
        if (saved != null) page = saved.pageIndex.coerceAtLeast(1)
        progressLoaded = true
    }
    LaunchedEffect(page, profileId, book.bookId, progressLoaded) {
        if (progressLoaded) readerRepository.savePage(profileId, book.bookId, page)
    }
    LaunchedEffect(page, profileId, book.bookId) {
        noteReady = false
        noteText = readerRepository.getPageNote(profileId, book.bookId, page)
        noteReady = true
    }
    LaunchedEffect(noteText, page, noteReady) {
        if (noteReady) {
            delay(500)
            readerRepository.saveNote(profileId, book.bookId, page, noteText)
        }
    }
    val zoomState = rememberTransformableState { zoomChange, _, _ ->
        scale = (scale * zoomChange).coerceIn(0.8f, 2.5f)
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF0F2F6)).padding(horizontal = 12.dp, vertical = 9.dp)) {
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Line)
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 5.dp, top = 5.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(book.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text("قارئ الكتاب • متابعة من الصفحة $page", color = Muted, fontSize = 10.sp)
                }
                IconButton(onClick = { showTools = !showTools }) {
                    Icon(if (showTools) Icons.Default.VisibilityOff else Icons.Default.Visibility, "إظهار أو إخفاء الأدوات", tint = Royal)
                }
            }
        }
        if (showTools) {
            Spacer(Modifier.height(7.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { showIndex = true }) {
                    Icon(Icons.Default.FormatListBulleted, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp)); Text("الفهرس", fontSize = 11.sp)
                }
                TextButton(onClick = { showSearch = true }) {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp)); Text("بحث", fontSize = 11.sp)
                }
                TextButton(onClick = { notes = !notes }) {
                    Icon(Icons.Default.EditNote, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp)); Text(if (notes) "إخفاء الملاحظات" else "ملاحظات", fontSize = 11.sp)
                }
                TextButton(onClick = { showModelViewer = !showModelViewer }) {
                    Icon(Icons.Default.ViewInAr, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp)); Text(if (showModelViewer) "الصفحات" else "مجسم 3D", fontSize = 11.sp)
                }
            }
        }
        if (showModelViewer) {
            BookModelViewerPanel(
                modelAssetPath = book.modelAssetPath,
                bookTitle = book.title,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        } else {
            Row(
                Modifier.weight(1f).fillMaxWidth()
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .transformable(zoomState)
                    .pointerInput(page, pageStep) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, amount ->
                                dragTotal += amount
                                change.consume()
                            },
                            onDragEnd = {
                                if (dragTotal < -45f) page += pageStep
                                else if (dragTotal > 45f) page = (page - pageStep).coerceAtLeast(1)
                                dragTotal = 0f
                            }
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isWideLayout) {
                    PagePaper(book.title, page + 1, Modifier.weight(1f))
                    Box(Modifier.width(2.dp).fillMaxHeight(.94f).clip(RoundedCornerShape(2.dp)).background(Color(0xFFD4D8DF)))
                    PagePaper(book.title, page, Modifier.weight(1f))
                } else {
                    PagePaper(book.title, page, Modifier.fillMaxWidth(.96f))
                }
            }
    
        }
        if (notes) {
            Spacer(Modifier.height(7.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(13.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line)
            ) {
                Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("ملاحظات الصفحة $page", color = Royal, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                    OutlinedTextField(
                        noteText,
                        { value ->
                            noteText = value
                        },
                        Modifier.fillMaxWidth(),
                        placeholder = { Text("اكتب ملاحظتك لهذا الدرس...", fontSize = 11.sp) },
                        shape = RoundedCornerShape(11.dp),
                        maxLines = 2
                    )
                }
            }
        }
        if (showTools) {
            Spacer(Modifier.height(6.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { page = (page - pageStep).coerceAtLeast(1) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "الصفحات السابقة", tint = Royal)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isWideLayout) "صفحتا $page و${page + 1}" else "الصفحة $page", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        Text("التكبير ${(scale * 100).toInt()}٪", color = Muted, fontSize = 9.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { scale = (scale - .15f).coerceAtLeast(.8f) }) { Text("−", fontSize = 18.sp) }
                        TextButton(onClick = { scale = 1f }) { Text("100٪", fontSize = 10.sp) }
                        TextButton(onClick = { scale = (scale + .15f).coerceAtMost(2.5f) }) { Text("+", fontSize = 18.sp) }
                    }
                    IconButton(onClick = { page += pageStep }) {
                        Icon(Icons.Default.ArrowForward, "الصفحات التالية", tint = Royal)
                    }
                }
            }
        }
    }
    if (showIndex) AlertDialog(
        onDismissRequest = { showIndex = false },
        title = { Text("فهرس الكتاب") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(
                    "مقدمة الكتاب" to 1,
                    "الوحدة الأولى: المفاهيم الأساسية" to 5,
                    "الدرس الأول: التعريفات" to 12,
                    "الدرس الثاني: أمثلة وتطبيقات" to 24,
                    "مراجعة الوحدة" to 36
                ).forEach { (entry, targetPage) ->
                    Card(
                        Modifier.fillMaxWidth().clickable { page = targetPage; showIndex = false },
                        shape = RoundedCornerShape(11.dp),
                        colors = CardDefaults.cardColors(containerColor = if (page == targetPage) SoftBlue else Color(0xFFF7F9FC)),
                        border = BorderStroke(1.dp, Line)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BookmarkBorder, null, tint = Royal, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(entry, Modifier.weight(1f), color = Ink, fontSize = 11.sp)
                            Text(targetPage.toString(), color = Royal, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { showIndex = false }) { Text("إغلاق") } }
    )
    if (showSearch) AlertDialog(
        onDismissRequest = { showSearch = false },
        title = { Text("بحث داخل الكتاب") },
        text = {
            Column {
                OutlinedTextField(
                    searchText, { searchText = it },
                    label = { Text("كلمة أو عبارة") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(7.dp))
                Text("نتائج مطابقة داخل فهرس هذا الكتاب:", color = Muted, fontSize = 10.sp)
                Spacer(Modifier.height(4.dp))
                val results = listOf("مقدمة الكتاب" to 1, "المفاهيم الأساسية" to 5, "التعريفات والأمثلة" to 12, "التطبيقات" to 24)
                    .filter { searchText.isNotBlank() && it.first.contains(searchText.trim(), ignoreCase = true) }
                if (searchText.isBlank()) {
                    Text("اكتب كلمة للبحث في عناوين الدروس المتاحة في الفهرس.", color = Muted, fontSize = 10.sp)
                } else if (results.isEmpty()) {
                    Text("لا توجد مطابقة في عناوين الفهرس التجريبية.", color = Muted, fontSize = 10.sp)
                } else {
                    results.forEach { (label, targetPage) ->
                        Text(
                            "$label • صفحة $targetPage",
                            Modifier.fillMaxWidth().clickable { page = targetPage; showSearch = false }.padding(vertical = 7.dp),
                            color = Royal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { showSearch = false }) { Text("بحث") } },
        dismissButton = { TextButton(onClick = { showSearch = false }) { Text("إلغاء") } }
    )
}

@Composable
private fun PagePaper(bookTitle: String, number: Int, modifier: Modifier) {
    Card(
        modifier.fillMaxHeight(),
        shape = RoundedCornerShape(7.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFA)),
        border = BorderStroke(1.dp, Color(0xFFD9D5C9))
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).background(SoftBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MenuBook, null, tint = Royal, modifier = Modifier.size(12.dp))
                }
                Spacer(Modifier.width(5.dp))
                Text(bookTitle, color = Muted, fontSize = 7.sp, maxLines = 1)
            }
            Spacer(Modifier.height(9.dp))
            Text(
                if (number <= 5) "مقدمة الوحدة" else if (number <= 12) "المفاهيم الأساسية" else "الدرس والتطبيق",
                color = Royal, fontWeight = FontWeight.Bold, fontSize = 12.sp
            )
            Spacer(Modifier.height(4.dp))
            Box(Modifier.width(35.dp).height(2.dp).clip(CircleShape).background(Gold))
            Spacer(Modifier.height(9.dp))
            Text(
                if (number <= 5) "أهداف التعلّم" else "الفكرة الرئيسة",
                color = Ink, fontWeight = FontWeight.Bold, fontSize = 8.sp
            )
            Spacer(Modifier.height(5.dp))
            repeat(3) { index ->
                Box(
                    Modifier.fillMaxWidth(if (index == 1) .76f else .96f).height(3.dp)
                        .clip(CircleShape).background(Color(0xFFD9DEE7))
                )
                Spacer(Modifier.height(5.dp))
            }
            Spacer(Modifier.height(4.dp))
            Card(
                Modifier.fillMaxWidth().height(66.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FA)),
                border = BorderStroke(1.dp, Color(0xFFDCE5F2))
            ) {
                Column(
                    Modifier.fillMaxSize().padding(7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFDCE7F5)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lightbulb, null, tint = Royal, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("رسم توضيحي للدرس", color = Muted, fontSize = 7.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("شرح مبسّط", color = Ink, fontWeight = FontWeight.Bold, fontSize = 8.sp)
            Spacer(Modifier.height(5.dp))
            repeat(4) { index ->
                Box(
                    Modifier.fillMaxWidth(if (index == 3) .68f else .94f).height(3.dp)
                        .clip(CircleShape).background(Color(0xFFD9DEE7))
                )
                Spacer(Modifier.height(5.dp))
            }
            Spacer(Modifier.height(5.dp))
            Card(
                Modifier.fillMaxWidth().height(43.dp),
                shape = RoundedCornerShape(7.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E9)),
                border = BorderStroke(1.dp, Color(0xFFEADBB8))
            ) {
                Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.Center) {
                    Text("تذكّر", color = Color(0xFF87651F), fontWeight = FontWeight.Bold, fontSize = 8.sp)
                    Spacer(Modifier.height(4.dp))
                    repeat(2) { index ->
                        Box(
                            Modifier.fillMaxWidth(if (index == 0) .9f else .65f).height(3.dp)
                                .clip(CircleShape).background(Color(0xFFE4D7B9))
                        )
                        Spacer(Modifier.height(3.dp))
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE7E2D7)))
            Spacer(Modifier.height(5.dp))
            Text(number.toString(), Modifier.fillMaxWidth(), textAlign = TextAlign.Center, color = Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun TutorScreen(online: Boolean, selectedBookTitle: String) {
    var message by remember { mutableStateOf("") }
    var general by remember { mutableStateOf(false) }
    var attachmentNotice by remember { mutableStateOf<String?>(null) }
    val sentMessages = remember { mutableStateListOf<String>() }
    Column(Modifier.fillMaxSize().background(Canvas).padding(horizontal = 15.dp, vertical = 13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("المعلم الذكي", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("مساعدة تعليمية مرتبطة بالمنهج", fontSize = 11.sp, color = Muted)
            }
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(SoftBlue), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AutoAwesome, null, tint = Royal, modifier = Modifier.size(23.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Line)
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("نطاق المحادثة", color = Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                FilterChip(selected = !general, onClick = { general = false }, label = { Text("كتاب محدد", fontSize = 10.sp) })
                Spacer(Modifier.width(5.dp))
                FilterChip(selected = general, onClick = { general = true }, label = { Text("كل المواد", fontSize = 10.sp) })
            }
        }
        Spacer(Modifier.height(10.dp))
        if (!online) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E9)),
                border = BorderStroke(1.dp, Color(0xFFF0D9AE))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WifiOff, null, tint = Color(0xFF98651D), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("المعلم الذكي يحتاج إلى اتصال", color = Color(0xFF805316), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("اتصل بالإنترنت ثم أعد فتح المحادثة لإرسال سؤالك.", color = Color(0xFF805316), fontSize = 10.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            EmptyState("المحادثة غير متاحة الآن", "يمكنك متابعة قراءة الكتب التي نزلتها مسبقًا.")
        } else {
            Card(
                Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(17.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line)
            ) {
                Column(Modifier.fillMaxSize().padding(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(34.dp).clip(CircleShape).background(SoftBlue), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.School, null, tint = Royal, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (general) "محادثة جميع المواد" else "محادثة كتاب $selectedBookTitle", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("المنهج المدرسي أولًا", color = Muted, fontSize = 9.sp)
                        }
                        Surface(shape = RoundedCornerShape(20.dp), color = SoftBlue) {
                            Text("متصل", Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = Royal, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Line)
                    if (sentMessages.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(SoftBlue), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = Royal, modifier = Modifier.size(29.dp))
                                }
                                Text("ابدأ بسؤالك عن الدرس", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("اكتب السؤال في الأسفل، وستظهر رسائلك هنا.", color = Muted, fontSize = 10.sp)
                            }
                        }
                    } else {
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(sentMessages) { item ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                    Surface(shape = RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp, bottomEnd = 13.dp), color = SoftBlue) {
                                        Text(item, Modifier.widthIn(max = 270.dp).padding(11.dp), color = Ink, fontSize = 12.sp)
                                    }
                                }
                            }
                            item {
                                Text("تم حفظ الرسالة في معاينة المحادثة فقط؛ لم يتم إرسالها إلى خدمة ذكاء اصطناعي.", color = Muted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Line)
            ) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        IconButton(onClick = { attachmentNotice = "تسجيل الصوت غير مفعّل في هذه النسخة التصميمية." }) {
                            Icon(Icons.Default.Mic, "تسجيل صوتي", tint = Royal)
                        }
                        IconButton(onClick = { attachmentNotice = "تصوير جزء من الكتاب غير مفعّل في هذه النسخة التصميمية." }) {
                            Icon(Icons.Default.PhotoCamera, "تصوير جزء من الكتاب", tint = Royal)
                        }
                        OutlinedTextField(
                            message,
                            { message = it },
                            Modifier.weight(1f),
                            placeholder = { Text("اكتب سؤالك هنا...", fontSize = 11.sp) },
                            shape = RoundedCornerShape(13.dp),
                            maxLines = 4
                        )
                        IconButton(
                            onClick = {
                                val clean = message.trim()
                                if (clean.isNotEmpty()) {
                                    sentMessages.add(clean)
                                    message = ""
                                }
                            },
                            enabled = message.isNotBlank()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, "إضافة الرسالة للمعاينة", tint = if (message.isBlank()) Muted else Royal)
                        }
                    }
                    Text("لا تُعرض أسئلة مقترحة؛ اكتب سؤالك مباشرة.", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(start = 7.dp, top = 3.dp))
                }
            }
        }
    }
    if (attachmentNotice != null) {
        AlertDialog(
            onDismissRequest = { attachmentNotice = null },
            title = { Text("الميزة غير مفعّلة بعد") },
            text = { Text(attachmentNotice ?: "") },
            confirmButton = { TextButton(onClick = { attachmentNotice = null }) { Text("حسنًا") } }
        )
    }
}

@Composable
private fun ProfileScreen(language: String, onLanguage: (String) -> Unit, go: (Screen) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(54.dp).clip(CircleShape).background(SoftBlue), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = Royal, modifier = Modifier.size(30.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column { Text("مروان", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp); Text("الصف التاسع • مدرسة الرواد", color = Muted, fontSize = 12.sp) }
                }
            }
        }
        item { SectionTitle("ملفات الطلاب", "إدارة الملفات") { go(Screen.PROFILE) }; InfoRow(Icons.Default.PersonAdd, "إضافة ملف طالب", "ملفات مستقلة وكتب منفصلة") {} }
        item {
            Text("اللغة", fontWeight = FontWeight.Bold, color = Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = language == "العربية", onClick = { onLanguage("العربية") }, label = { Text("العربية") })
                FilterChip(selected = language == "English", onClick = { onLanguage("English") }, label = { Text("English") })
            }
        }
        item { InfoRow(Icons.Default.School, "المدرسة", "مدرسة الرواد — صنعاء") { go(Screen.SCHOOL) } }
        item { InfoRow(Icons.Default.Storage, "النسخ الاحتياطي المحلي", "إدارة نسخة بيانات هذا الجهاز") { go(Screen.BACKUP) } }
    }
}

@Composable
private fun DownloadsScreen() {
    var tab by remember { mutableStateOf("قيد التنزيل") }
    var paused by remember { mutableStateOf(false) }
    var cancelled by remember { mutableStateOf(false) }
    var retried by remember { mutableStateOf(false) }
    var showStorage by remember { mutableStateOf(false) }
    val tabs = listOf("قيد التنزيل", "مكتملة", "تحتاج مراجعة")
    Column(Modifier.fillMaxSize().background(Canvas).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("إدارة التنزيلات", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("تابع حالة كتبك ومساحة التخزين", color = Muted, fontSize = 11.sp)
            }
            Surface(shape = RoundedCornerShape(12.dp), color = SoftBlue) {
                Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudDownload, null, tint = Royal, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("2 عناصر", color = Royal, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Royal)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مكتبتك في مكان واحد", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("تابع العناصر المكتملة والمتوقفة والتي تحتاج إلى مراجعة.", color = Color.White.copy(alpha = .82f), fontSize = 10.sp)
                }
                Icon(Icons.Default.FolderOpen, null, tint = Gold, modifier = Modifier.size(29.dp))
            }
        }
        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            tabs.forEach { value ->
                FilterChip(selected = tab == value, onClick = { tab = value }, label = { Text(value, fontSize = 10.sp) })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (tab) {
            "قيد التنزيل" -> if (cancelled) {
                EmptyState("لا توجد عناصر قيد التنزيل", "يمكنك اختيار كتاب آخر من صفحة الكتب")
            } else {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BookCover("ع", Royal, Modifier.size(width = 48.dp, height = 62.dp))
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text("كتاب اللغة العربية", fontWeight = FontWeight.Bold, color = Ink, fontSize = 13.sp)
                                Text("الصف التاسع • كتاب أساسي", color = Muted, fontSize = 10.sp)
                                Spacer(Modifier.height(5.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(if (paused) Icons.Default.PauseCircle else Icons.Default.Downloading, null, tint = Royal, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (paused) "متوقف مؤقتًا" else "جارٍ التنزيل", color = Royal, fontSize = 10.sp)
                                }
                            }
                            Text(if (retried) "18%" else "42%", color = Royal, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(progress = { if (retried) .18f else .42f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Royal, trackColor = SoftBlue)
                        Spacer(Modifier.height(7.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (paused) "بانتظار الاستئناف" else "جارٍ تجهيز الملف", color = Muted, fontSize = 10.sp)
                            Text("بيانات توضيحية", color = Muted, fontSize = 9.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OutlinedButton(onClick = { paused = !paused }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(5.dp)) {
                                Icon(if (paused) Icons.Default.PlayArrow else Icons.Default.Pause, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (paused) "استئناف" else "إيقاف مؤقت", fontSize = 10.sp)
                            }
                            OutlinedButton(onClick = { cancelled = true }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(5.dp)) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إلغاء", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            "مكتملة" -> Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    BookCover("E", Color(0xFF426B9F), Modifier.size(width = 43.dp, height = 56.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("كتاب اللغة الإنجليزية", color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("الصف التاسع • متاح دون اتصال", color = Muted, fontSize = 10.sp)
                        Text("اكتمل التنزيل • إصدار توضيحي", color = Color(0xFF287A58), fontSize = 10.sp)
                    }
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF287A58))
                }
            }
            else -> Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudOff, null, tint = Color(0xFFB7791F), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("تعذر إكمال تنزيل كتاب العلوم", color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("انقطع الاتصال أثناء التنزيل", color = Muted, fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text("الحل المقترح: تحقق من اتصال الإنترنت ثم أعد المحاولة.", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { retried = true; cancelled = false; tab = "قيد التنزيل" }) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("إعادة المحاولة", fontSize = 10.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth().clickable { showStorage = true }, shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Storage, null, tint = Royal, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("مساحة التخزين", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("اعرض المساحة المطلوبة والمتاحة قبل التنزيل", color = Muted, fontSize = 10.sp)
                }
                Icon(Icons.Default.ChevronLeft, null, tint = Muted)
            }
        }
        if (showStorage) AlertDialog(
            onDismissRequest = { showStorage = false },
            title = { Text("مساحة التخزين") },
            text = { Text("في هذه المعاينة التصميمية لا تُقرأ مساحة الجهاز الفعلية بعد. ستظهر هنا المساحة المطلوبة والمتاحة عند تنفيذ الوظيفة لاحقًا.") },
            confirmButton = { TextButton(onClick = { showStorage = false }) { Text("حسنًا") } }
        )
    }
}


@Composable
private fun DownloadQueueScreen(profileId: String) {
    val context = LocalContext.current
    val repository = remember(context) { DownloadQueueRepository(context) }
    val tasks by remember(repository, profileId) { repository.observe(profileId) }
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf("الكل") }
    var pendingDelete by remember { mutableStateOf<DownloadTaskEntity?>(null) }
    val tabs = listOf("الكل", "قيد التنزيل", "مكتملة", "متوقفة")
    val visible = tasks.filter { task ->
        when (selectedTab) {
            "قيد التنزيل" -> task.status == "queued" || task.status == "downloading"
            "مكتملة" -> task.status == "completed"
            "متوقفة" -> task.status == "paused" || task.status == "failed" || task.status == "cancelled"
            else -> true
        }
    }
    Column(Modifier.fillMaxSize().background(Canvas).padding(horizontal = 15.dp, vertical = 13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("إدارة التنزيلات", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("حالة تنزيلات كتب هذا الملف الدراسي", color = Muted, fontSize = 11.sp)
            }
            Surface(color = SoftBlue, shape = RoundedCornerShape(12.dp)) {
                Text("\${tasks.size} مهمة", Modifier.padding(horizontal = 11.dp, vertical = 8.dp), color = Royal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            tabs.forEach { tab -> FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab, fontSize = 10.sp) }) }
        }
        Spacer(Modifier.height(8.dp))
        if (visible.isEmpty()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(16.dp)) {
                EmptyState("لا توجد تنزيلات هنا", "ستظهر مهام الكتب عند إضافة مصادر الكتب المعتمدة.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                items(visible, key = { it.taskId }) { task ->
                    val percent = if (task.totalBytes != null && task.totalBytes > 0L) (task.downloadedBytes.toFloat() / task.totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
                    val statusLabel = when (task.status) {
                        "queued" -> "في قائمة الانتظار"
                        "downloading" -> "جارٍ التنزيل"
                        "paused" -> "متوقف مؤقتًا"
                        "completed" -> "اكتمل التنزيل"
                        "failed" -> "تعذر التنزيل"
                        "cancelled" -> "أُلغي التنزيل"
                        else -> task.status
                    }
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(15.dp)) {
                        Column(Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BookCover("ك", Royal, Modifier.size(width = 42.dp, height = 54.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(task.bookId, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                                    Text(statusLabel, color = if (task.status == "failed") Color(0xFFB7791F) else Royal, fontSize = 10.sp)
                                    Text("\${task.downloadedBytes / 1024} KB" + (task.totalBytes?.let { " من \${it / 1024} KB" } ?: ""), color = Muted, fontSize = 9.sp)
                                }
                                Text(if (task.status == "completed") "100%" else if (task.totalBytes != null && task.totalBytes > 0L) "\${(percent * 100).toInt()}%" else "—", color = Royal, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { if (task.status == "completed") 1f else percent }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Royal, trackColor = SoftBlue)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                when (task.status) {
                                    "downloading", "queued" -> OutlinedButton(onClick = { scope.launch { repository.pause(task.taskId) } }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(5.dp)) {
                                        Icon(Icons.Default.Pause, null, modifier = Modifier.size(14.dp)); Text("إيقاف", fontSize = 10.sp)
                                    }
                                    "paused", "failed" -> Button(onClick = { repository.resume(task.taskId) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(5.dp)) {
                                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(14.dp)); Text("استئناف", fontSize = 10.sp)
                                    }
                                    else -> Spacer(Modifier.weight(1f))
                                }
                                if (task.status != "completed" && task.status != "cancelled") {
                                    OutlinedButton(onClick = { pendingDelete = task }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(5.dp)) {
                                        Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp)); Text("إلغاء", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    pendingDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("إلغاء التنزيل") },
            text = { Text("هل تريد إلغاء تنزيل \${task.bookId} وحذف الملف الجزئي؟") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.cancel(task.taskId, deletePartialFile = true) }
                    pendingDelete = null
                }) { Text("إلغاء وحذف") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("رجوع") } }
        )
    }
}

@Composable
private fun MessagesScreen() {
    val messages = remember { mutableStateListOf("مرحبًا، يمكنك كتابة رسالتك هنا." to false) }
    var text by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp).imePadding()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Line),
            shape = RoundedCornerShape(17.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(43.dp).clip(CircleShape).background(SoftBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.School, null, tint = Royal, modifier = Modifier.size(23.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("محادثة الأستاذ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("رسائل نصية ومرفقات تعليمية", fontSize = 10.sp, color = Muted)
                }
                Icon(Icons.Default.ChatBubbleOutline, null, tint = Royal, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FB)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Royal, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    "هذه معاينة محلية؛ إرسال الرسائل إلى الأستاذ غير مربوط بعد.",
                    color = Muted, fontSize = 10.sp
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(messages) { message ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.second) Arrangement.Start else Arrangement.End
                ) {
                    Column(
                        Modifier.widthIn(max = 290.dp),
                        horizontalAlignment = if (message.second) Alignment.Start else Alignment.End
                    ) {
                        Surface(
                            color = if (message.second) Color.White else SoftBlue,
                            shape = RoundedCornerShape(
                                topStart = 15.dp, topEnd = 15.dp,
                                bottomEnd = if (message.second) 15.dp else 4.dp,
                                bottomStart = if (message.second) 4.dp else 15.dp
                            ),
                            border = BorderStroke(1.dp, Line)
                        ) {
                            Text(message.first, Modifier.padding(horizontal = 13.dp, vertical = 10.dp), color = Ink, fontSize = 13.sp)
                        }
                        Text(
                            if (message.second) "أنت • معاينة محلية" else "رسالة نموذجية",
                            Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            color = Muted, fontSize = 9.sp
                        )
                    }
                }
            }
        }
        notice?.let {
            Text(it, Modifier.fillMaxWidth().padding(bottom = 5.dp), color = Muted, fontSize = 10.sp)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(17.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Column(Modifier.padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { notice = "الرسائل الصوتية غير مفعّلة في هذه النسخة." }) {
                        Icon(Icons.Default.Mic, "رسالة صوتية", tint = Royal)
                    }
                    IconButton(onClick = { notice = "إرفاق الصور والملفات غير مفعّل في هذه النسخة." }) {
                        Icon(Icons.Default.AttachFile, "إرفاق ملف", tint = Royal)
                    }
                    OutlinedTextField(
                        text, { text = it },
                        Modifier.weight(1f),
                        placeholder = { Text("اكتب رسالتك...", fontSize = 12.sp) },
                        shape = RoundedCornerShape(13.dp),
                        maxLines = 4
                    )
                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                messages.add(text.trim() to true)
                                text = ""
                                notice = "أُضيفت الرسالة إلى المعاينة المحلية فقط."
                            }
                        },
                        enabled = text.isNotBlank()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "إضافة الرسالة", tint = if (text.isNotBlank()) Royal else Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupScreen(profileName: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var status by remember { mutableStateOf("لم يتم إنشاء نسخة احتياطية بعد.") }
    var savedAt by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("النسخ الاحتياطي المحلي", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text("إنشاء ملف محلي على هذا الجهاز يتضمن ملخص بيانات ملف الطالب النشط.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text("الملف الذي ستُحفظ بياناته", color = Muted, fontSize = 10.sp)
                Text(profileName, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("الصف التاسع • المنهج اليمني • بيانات مدرسية نموذجية", color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        InfoRow(Icons.Default.Storage, "مكان النسخة", "مساحة التطبيق الداخلية على هذا الجهاز") {}
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(13.dp)) {
                Text(status, color = Ink, fontSize = 12.sp)
                if (savedAt.isNotBlank()) Text(savedAt, color = Muted, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            try {
                val payload = org.json.JSONObject()
                    .put("app", "STUDY MASTER AI")
                    .put("profile", org.json.JSONObject()
                        .put("student", profileName)
                        .put("grade", "الصف التاسع")
                        .put("school", "مدرسة الرواد")
                        .put("curriculum", "المنهج اليمني"))
                    .put("createdAt", System.currentTimeMillis())
                    .toString()
                context.openFileOutput("study-master-local-backup.json", android.content.Context.MODE_PRIVATE).use {
                    it.write(payload.toByteArray(Charsets.UTF_8))
                }
                status = "تم إنشاء ملف النسخة الاحتياطية المحلي لملف $profileName."
                savedAt = "الملف: study-master-local-backup.json"
            } catch (error: Exception) {
                status = "تعذر إنشاء النسخة. تحقق من مساحة الجهاز ثم أعد المحاولة."
                savedAt = ""
            }
        }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Icon(Icons.Default.Save, null); Spacer(Modifier.width(6.dp)); Text("إنشاء نسخة احتياطية")
        }
        Text("هذه نسخة محلية لملخص بيانات الملف النشط على الجهاز الحالي؛ لا تتضمن نقلًا إلى جهاز آخر أو مزامنة سحابية أو استعادة تلقائية.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun TeacherPanel() { TeacherWorkspaceScreen() }

@Composable
private fun AdminPanel() { SchoolAdministrationScreen() }

@Composable
private fun SimpleListScreen(title: String, subtitle: String, rows: List<String>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink); Text(subtitle, color = Muted, fontSize = 12.sp) }
        items(rows) { row -> InfoRow(Icons.Default.ChevronLeft, row, "فتح التفاصيل") {} }
    }
}

@Composable
private fun SectionTitle(title: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(action, color = Royal, fontSize = 11.sp, modifier = Modifier.clickable { onClick() })
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(15.dp)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(37.dp).clip(RoundedCornerShape(11.dp)).background(SoftBlue), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Royal, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 12.sp); Text(subtitle, color = Muted, fontSize = 10.sp) }
            Icon(Icons.Default.ChevronLeft, null, tint = Muted)
        }
    }
}

@Composable
private fun DrawerSectionTitle(title: String) {
    Text(
        title,
        color = Muted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 13.dp, bottom = 5.dp)
    )
}

@Composable
private fun NavigationRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) SoftBlue else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) Royal else Muted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(13.dp))
        Text(title, color = if (selected) Royal else Ink, fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        if (selected) {
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(6.dp).clip(CircleShape).background(Gold))
        }
    }
}

private fun iconFor(screen: Screen) = when (screen) {
    Screen.MY_BOOKS -> Icons.Filled.MenuBook
    Screen.DOWNLOADS -> Icons.Default.CloudDownload
    Screen.GROUPS -> Icons.Default.Groups
    Screen.LIBRARY -> Icons.Default.LocalLibrary
    Screen.ASSIGNMENTS -> Icons.Default.Assignment
    Screen.MESSAGES -> Icons.Default.Chat
    Screen.SCHOOL_SEARCH, Screen.SCHOOL -> Icons.Default.School
    Screen.NOTIFICATIONS -> Icons.Default.Notifications
    Screen.BACKUP -> Icons.Default.Storage
    Screen.TEACHER_PANEL -> Icons.Default.CoPresent
    Screen.ADMIN_PANEL -> Icons.Default.AdminPanelSettings
    else -> Icons.Default.ChevronLeft
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Inbox, null, tint = Muted, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}
