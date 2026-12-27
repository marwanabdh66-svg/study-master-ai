package com.studymaster.ai

import android.os.Bundle
import android.app.Activity
import android.view.WindowManager
import android.os.SystemClock
import android.os.Build
import android.os.StrictMode
import android.net.Uri
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.studymaster.ai.data.catalog.YemenEducationCatalog
import com.studymaster.ai.data.catalog.AcademicCourseCatalog
import com.studymaster.ai.data.catalog.YemenSchoolCurriculumCatalog
import com.studymaster.ai.data.catalog.InstitutionType
import com.studymaster.ai.data.catalog.SchoolSystem
import com.studymaster.ai.data.local.StudentPreferences
import com.studymaster.ai.data.local.StudentProfileBackupCodec
import com.studymaster.ai.data.local.StudentExperiencePolicy
import com.studymaster.ai.data.local.StudyLibraryRepository
import com.studymaster.ai.data.local.StudyMasterDatabase
import com.studymaster.ai.data.local.StudyRecord
import com.studymaster.ai.data.local.ResourceDownloadManager
import com.studymaster.ai.data.local.ResourceDownloadWork
import com.studymaster.ai.data.local.DownloadSnapshot
import com.studymaster.ai.data.local.ResourceDownloadUrlPolicy
import com.studymaster.ai.data.local.StudentStudyProfile
import com.studymaster.ai.data.local.BookReadingProgressRepository
import com.studymaster.ai.learning.CompanionProgression
import com.studymaster.ai.learning.CompanionDialogue
import com.studymaster.ai.learning.CompanionDialogueTopic
import com.studymaster.ai.learning.StudyAchievementCatalog
import com.studymaster.ai.learning.StudentAgePresentationResolver
import com.studymaster.ai.learning.MathLabCalculator
import com.studymaster.ai.learning.ScienceLabCalculations
import com.studymaster.ai.learning.CircuitWire
import com.studymaster.ai.learning.CircuitSimulationInput
import com.studymaster.ai.learning.ElectricCircuitSimulator
import com.studymaster.ai.learning.InteractiveGeometryLab
import com.studymaster.ai.learning.ThreeDMeshViewer
import com.studymaster.ai.learning.educationalCubeMesh
import com.studymaster.ai.learning.CircuitLessonLab
import com.studymaster.ai.learning.CoordinatePlaneLab
import com.studymaster.ai.learning.FunctionGraphLab
import com.studymaster.ai.learning.FullScreenPdfBookViewer
import com.studymaster.ai.learning.BookInteractiveManifest
import com.studymaster.ai.learning.BookInteractiveManifestDecoder
import com.studymaster.ai.learning.StudyMasterLoadingCard
import com.studymaster.ai.learning.AnimatedStudyMasterLoadingLogo
import com.studymaster.ai.learning.ChemistryBiologyLab
import com.studymaster.ai.learning.UniversalLabWorkbench
import com.studymaster.ai.learning.InteractiveLesson
import com.studymaster.ai.learning.LessonStep
import com.studymaster.ai.learning.LessonProgress
import com.studymaster.ai.learning.HomeworkImageDescriptor
import com.studymaster.ai.learning.HomeworkImageIntakePolicy
import com.studymaster.ai.learning.ArabicSpeechController
import com.studymaster.ai.learning.StudyReminderCard
import com.studymaster.ai.learning.StudyReminderScheduler
import com.studymaster.ai.learning.AppNotificationController
import com.studymaster.ai.learning.QuizQuestion
import com.studymaster.ai.learning.QuizAnswer
import com.studymaster.ai.learning.QuizScoring
import com.studymaster.ai.learning.StudyPlanner
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect

class MainActivity : ComponentActivity() {
    private var usagePreferences: StudentPreferences? = null
    private var foregroundStartedAtElapsed: Long = 0L
    private val speechControllerDelegate = lazy(LazyThreadSafetyMode.NONE) {
        ArabicSpeechController(applicationContext)
    }
    private val speechController: ArabicSpeechController
        get() = speechControllerDelegate.value

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
        val preferences = StudentPreferences(applicationContext)
        usagePreferences = preferences
        lifecycleScope.launch {
            preferences.soundEffectsEnabled.collect { enabled ->
                window.decorView.isSoundEffectsEnabled = enabled
            }
        }
        val database = StudyMasterDatabase.getInstance(applicationContext)
        val libraryRepository = StudyLibraryRepository(database.studyRecordDao())
        val resourceDownloadManager = ResourceDownloadManager(applicationContext)
        val quizAttemptRepository = com.studymaster.ai.data.local.QuizAttemptRepository(database.quizAttemptDao(), database)
        lifecycleScope.launch {
            val savedProfile = preferences.profile.first()
            val policy = StudentExperiencePolicy.resolve(savedProfile)
            withContext(Dispatchers.IO) {
                resourceDownloadManager.recoverInterruptedDownloads()
                if (policy.isConfigured) {
                    ResourceDownloadWork.cancelOutsideScope(applicationContext, policy.studentScopeId)
                    resourceDownloadManager.cancelDownloadsOutsideScope(policy)
                    ResourceDownloadWork.enqueueAvailableForStudent(
                        applicationContext, savedProfile, libraryRepository
                    )
                } else {
                    ResourceDownloadWork.cancelAll(applicationContext)
                    resourceDownloadManager.cancelAllOwnedDownloads()
                }
            }
        }
        setContent {
            val themeProfile by preferences.profile.collectAsState(initial = StudentStudyProfile())
            val darkModeEnabled by preferences.darkModeEnabled.collectAsState(initial = false)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                StudyMasterTheme(studentAge = themeProfile.studentAge, darkMode = darkModeEnabled) {
                    StudyMasterApp(
                        preferences = preferences,
                        libraryRepository = libraryRepository,
                        resourceDownloadManager = resourceDownloadManager,
                        speechController = speechController,
                        quizAttemptRepository = quizAttemptRepository,
                        onSaveProfile = { profile -> lifecycleScope.launch {
                            preferences.saveProfile(profile)
                            val savedProfile = preferences.profile.first()
                            val policy = StudentExperiencePolicy.resolve(savedProfile)
                            withContext(Dispatchers.IO) {
                                if (policy.isConfigured) {
                                    ResourceDownloadWork.cancelOutsideScope(applicationContext, policy.studentScopeId)
                                    resourceDownloadManager.cancelDownloadsOutsideScope(policy)
                                    ResourceDownloadWork.enqueueAvailableForStudent(
                                        applicationContext, savedProfile, libraryRepository
                                    )
                                } else {
                                    ResourceDownloadWork.cancelAll(applicationContext)
                                    resourceDownloadManager.cancelAllOwnedDownloads()
                                }
                            }
                        } },
                        onGainExperience = { studentId -> lifecycleScope.launch { preferences.claimDailyCompanionExperience(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()), studentId) } }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        foregroundStartedAtElapsed = SystemClock.elapsedRealtime()
    }

    override fun onPause() {
        val startedAt = foregroundStartedAtElapsed
        foregroundStartedAtElapsed = 0L
        val elapsed = if (startedAt > 0L) (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L) else 0L
        val preferences = usagePreferences
        if (elapsed > 0L && preferences != null) {
            lifecycleScope.launch { preferences.recordForegroundUsage(elapsed) }
        }
        super.onPause()
    }

    override fun onDestroy() {
        if (speechControllerDelegate.isInitialized()) speechControllerDelegate.value.shutdown()
        super.onDestroy()
    }
}

private data class MainTab(val title: String, val icon: ImageVector)

@Composable
private fun StudyMasterApp(
    preferences: StudentPreferences,
    libraryRepository: StudyLibraryRepository,
    resourceDownloadManager: ResourceDownloadManager,
    speechController: ArabicSpeechController,
    quizAttemptRepository: com.studymaster.ai.data.local.QuizAttemptRepository,
    onSaveProfile: (StudentStudyProfile) -> Unit,
    onGainExperience: (String) -> Unit
) {
    val profile by preferences.profile.collectAsState(initial = StudentStudyProfile())
    val contextForReview = LocalContext.current
    val savedProfiles by preferences.savedProfiles.collectAsState(initial = emptyList())
    val profileScope = rememberCoroutineScope()
    val switchStudentProfile: (String) -> Unit = { id ->
        profileScope.launch {
            if (preferences.switchProfile(id)) {
                StudyReminderScheduler.onStudentProfileChanged(contextForReview)
                val activeProfile = preferences.profile.first()
                val activePolicy = StudentExperiencePolicy.resolve(activeProfile)
                withContext(Dispatchers.IO) {
                    if (activePolicy.isConfigured) {
                        ResourceDownloadWork.cancelOutsideScope(contextForReview, activePolicy.studentScopeId)
                        resourceDownloadManager.cancelDownloadsOutsideScope(activePolicy)
                    } else {
                        ResourceDownloadWork.cancelAll(contextForReview)
                        resourceDownloadManager.cancelAllOwnedDownloads()
                    }
                }
            }
        }
    }
    val ageUiProfile = remember(profile.studentAge) { StudentAgeUiProfileResolver.resolve(profile.studentAge) }
    val experiencePolicy = remember(profile) { StudentExperiencePolicy.resolve(profile) }
    LaunchedEffect(profile, experiencePolicy.studentScopeId) {
        if (experiencePolicy.isConfigured) {
            libraryRepository.observeCoursesForStudent(profile).collect {
                withContext(Dispatchers.IO) {
                    ResourceDownloadWork.enqueueAvailableForStudent(
                        contextForReview, profile, libraryRepository
                    )
                }
            }
        }
    }
    var showCompanionIntroduction by remember { mutableStateOf(false) }
    var showAppReviewPrompt by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }
    var showAddStudentRegistration by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1650)
        showSplash = false
    }
    LaunchedEffect(experiencePolicy.isConfigured, profile.studentId) {
        if (experiencePolicy.isConfigured && profile.studentId.isNotBlank()) {
            showCompanionIntroduction = preferences.shouldShowCompanionIntroduction(profile.studentId)
            showAppReviewPrompt = preferences.shouldShowAppReviewPrompt()
        }
    }
    val allTabs = remember {
        listOf(
            0 to MainTab("الرئيسية", Icons.Filled.Home),
            1 to MainTab("المعلم", Icons.Filled.AutoAwesome),
            2 to MainTab("كتبي", Icons.Filled.Book),
            3 to MainTab("نماذج الاختبارات", Icons.Filled.Description),
            4 to MainTab("حسابي", Icons.Filled.Person)
        )
    }
    val visibleTabs = remember(experiencePolicy.isConfigured, allTabs) {
        if (experiencePolicy.isConfigured) allTabs else listOf(allTabs[4])
    }
    var selectedDestination by remember { mutableIntStateOf(if (experiencePolicy.isConfigured) 0 else 4) }
    var accountBottomSelection by remember { mutableIntStateOf(3) }
    var navigationDirection by remember { mutableIntStateOf(1) }
    var showPastExamsDrawer by remember { mutableStateOf(false) }
    var showMainNavigationDrawer by remember { mutableStateOf(false) }
    var requestedAccountDialog by remember { mutableStateOf("") }
    var accountShortcutReturnDestination by remember { mutableIntStateOf(0) }
    var showPastExamsPage by remember { mutableStateOf(false) }
    var selectedPastExamCategory by remember { mutableStateOf("") }
    var selectedSubjectName by remember { mutableStateOf("") }
    LaunchedEffect(experiencePolicy.isConfigured) {
        selectedDestination = if (experiencePolicy.isConfigured) 0 else 4
    }
    LaunchedEffect(selectedDestination) {
        if (selectedDestination == 4) accountBottomSelection = 3
    }
    CompositionLocalProvider(LocalStudentAgeUiProfile provides ageUiProfile) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (experiencePolicy.isConfigured && !showAddStudentRegistration && selectedDestination != 0 && selectedDestination != 1 && selectedDestination != 4 && selectedDestination != 5) Surface(
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.study_master_logo),
                            contentDescription = "شعار STUDY MASTER AI",
                            modifier = Modifier.size(48.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val activeTabTitle = when (selectedDestination) {
                                5 -> "المواد الدراسية"
                                6 -> "المكتبة"
                                else -> allTabs.firstOrNull { it.first == selectedDestination }?.second?.title ?: "حسابي"
                            }
                            Text(
                                activeTabTitle,
                                color = androidx.compose.ui.graphics.Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                when (selectedDestination) {
                                    0 -> "خطوتك اليومية نحو التفوق"
                                    1 -> "مساعدك الذكي في التعلم"
                                    2 -> "كتبك وموادك الدراسية"
                                    3 -> "اختبر تقدمك ومستواك"
                                    5 -> "موادك المقررة حسب ملفك الدراسي"
                                    6 -> "كتبك ومقرراتك الدراسية"
                                    else -> "ملفك وإعداداتك الشخصية"
                                },
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.82f),
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            IconButton(onClick = { selectedDestination = 4 }) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.48f)
                                    ),
                                    shadowElevation = 2.dp
                                ) {
                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription = "فتح حسابي وإعدادات الطالب",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(10.dp).size(24.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { showPastExamsDrawer = true }) {
                                Icon(Icons.Filled.MenuOpen, contentDescription = "نماذج الاختبارات السابقة", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(25.dp))
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (experiencePolicy.isConfigured && !showAddStudentRegistration && selectedDestination == 4) {
                val accountNavItems = listOf(
                    Triple("الرئيسية", Icons.Filled.Home, 0),
                    Triple("بحث", Icons.Filled.Search, 2),
                    Triple("كتبي", Icons.Filled.AutoStories, 2),
                    Triple("المزيد", Icons.Filled.MenuBook, 4)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        tonalElevation = 8.dp
                    ) {
                        accountNavItems.forEachIndexed { index, item ->
                            val selected = accountBottomSelection == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    accountBottomSelection = index
                                    if (selectedDestination != item.third) {
                                        navigationDirection = if (item.third > selectedDestination) 1 else -1
                                        selectedDestination = item.third
                                    }
                                },
                                icon = {
                                    Surface(
                                        modifier = Modifier.size(if (selected) 40.dp else 36.dp)
                                            .animateContentSize(tween(220)),
                                        shape = RoundedCornerShape(15.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.82f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        shadowElevation = if (selected) 5.dp else 1.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                item.second,
                                                contentDescription = item.first,
                                                tint = if (selected) androidx.compose.ui.graphics.Color.White
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(if (selected) 22.dp else 20.dp)
                                            )
                                        }
                                    }
                                },
                                label = {
                                    Text(item.first, fontSize = LocalStudentAgeUiProfile.current.navigationLabelSp.sp)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            } else if (experiencePolicy.isConfigured && !showAddStudentRegistration && selectedDestination != 0 && selectedDestination != 1) NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 10.dp
            ) {
                visibleTabs.forEach { (destination, tab) ->
                    NavigationBarItem(
                        selected = selectedDestination == destination,
                        onClick = {
                            if (destination != selectedDestination) {
                                navigationDirection = if (destination > selectedDestination) 1 else -1
                                selectedDestination = destination
                            }
                        },
                        icon = {
                            val selected = selectedDestination == destination
                            Surface(
                                modifier = Modifier
                                    .size(if (selected) 46.dp else 42.dp)
                                    .animateContentSize(tween(220)),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.82f)
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                shadowElevation = if (selected) 6.dp else 1.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(
                                        targetState = selected,
                                        transitionSpec = {
                                            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                                        },
                                        label = "glass-navigation-icon"
                                    ) { active ->
                                        Icon(
                                            tab.icon,
                                            contentDescription = tab.title,
                                            tint = if (active) androidx.compose.ui.graphics.Color.White
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(if (active) 25.dp else 22.dp)
                                        )
                                    }
                                }
                            }
                        },
                        label = {
                            Text(tab.title, fontSize = LocalStudentAgeUiProfile.current.navigationLabelSp.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AnimatedContent(
                targetState = selectedDestination,
                transitionSpec = {
                    val enterOffset: (Int) -> Int = { width -> if (navigationDirection > 0) -width / 12 else width / 12 }
                    val exitOffset: (Int) -> Int = { width -> if (navigationDirection > 0) width / 16 else -width / 16 }
                    (fadeIn(tween(260)) + slideInHorizontally(tween(280), initialOffsetX = enterOffset) + scaleIn(tween(280), initialScale = 0.985f)) togetherWith
                        (fadeOut(tween(190)) + slideOutHorizontally(tween(220), targetOffsetX = exitOffset) + scaleOut(tween(220), targetScale = 0.99f))
                },
                label = "main-page-transition"
            ) { destination ->
                if (!experiencePolicy.isConfigured) {
                    ProfileScreen(profile, onSaveProfile, savedProfiles, switchStudentProfile, speechController, preferences, isInitialRegistration = true)
                } else when (destination) {
                    0 -> HomeScreen(preferences, profile, speechController, onOpenTeacher = { selectedDestination = 1 }, onOpenBooks = { selectedDestination = 2 }, onOpenCourses = { selectedDestination = 5 }, onOpenQuiz = { selectedDestination = 3 }, showQuizShortcut = true, onOpenProfile = { selectedDestination = 4 }, onOpenDrawer = { showMainNavigationDrawer = true }, onOpenSettings = { accountShortcutReturnDestination = selectedDestination; requestedAccountDialog = "settings"; selectedDestination = 4 })
                    1 -> TeacherScreen(profile, speechController)
                    2 -> BooksScreen(profile, libraryRepository, resourceDownloadManager, onOpenLibrary = { selectedDestination = 6 })
                    5 -> SubjectsScreen(
                        profile = profile,
                        preferences = preferences,
                        repository = libraryRepository,
                        onOpenSubject = { subject ->
                            selectedSubjectName = subject
                            selectedDestination = 6
                        },
                        onOpenProfile = { selectedDestination = 4 }
                    )
                    6 -> CoursesScreen(
                        profile = profile,
                        repository = libraryRepository,
                        downloader = resourceDownloadManager,
                        initialQuery = selectedSubjectName
                    )
                    3 -> PastExamsArchiveScreen(profile, selectedPastExamCategory, onBack = { selectedDestination = 0 })
                    else -> if (showAddStudentRegistration) {
                        ProfileScreen(
                            profile = StudentStudyProfile(),
                            onSave = { newProfile ->
                                onSaveProfile(newProfile)
                                showAddStudentRegistration = false
                                selectedDestination = 0
                            },
                            savedProfiles = savedProfiles,
                            onSwitchProfile = switchStudentProfile,
                            speechController = speechController,
                            preferences = preferences,
                            isInitialRegistration = true
                        )
                    } else ProfileScreen(
                        profile = profile,
                        onSave = onSaveProfile,
                        savedProfiles = savedProfiles,
                        onSwitchProfile = switchStudentProfile,
                        speechController = speechController,
                        preferences = preferences,
                        isInitialRegistration = false,
                        openAccountDialogRequest = requestedAccountDialog,
                        onAccountDialogRequestHandled = { requestedAccountDialog = "" },
                        onAccountShortcutBack = { selectedDestination = accountShortcutReturnDestination }
                    )
                }
            }
            }
            if (showMainNavigationDrawer) {
                MainNavigationDrawer(
                    profile = profile,
                    onDismiss = { showMainNavigationDrawer = false },
                    onNavigate = { destination ->
                        showMainNavigationDrawer = false
                        when (destination) {
                            "courses" -> selectedDestination = 5
                            "books" -> selectedDestination = 2
                            "downloads" -> {
                                selectedSubjectName = ""
                                selectedDestination = 6
                            }
                            "exams" -> selectedDestination = 3
                            "teacher" -> selectedDestination = 1
                            "progress" -> selectedDestination = 3
                            "settings" -> { accountShortcutReturnDestination = selectedDestination; requestedAccountDialog = "settings"; selectedDestination = 4 }
                            "about" -> { accountShortcutReturnDestination = selectedDestination; requestedAccountDialog = "about"; selectedDestination = 4 }
                            "account" -> selectedDestination = 4
                        }
                    }
                )
            }
            if (showPastExamsDrawer) {
                PastExamsSideDrawer(
                    profile = profile,
                    onDismiss = { showPastExamsDrawer = false },
                    onSelectCategory = { category ->
                        selectedPastExamCategory = category
                        showPastExamsDrawer = false
                        showPastExamsPage = true
                    }
                )
            }
            if (showPastExamsPage) {
                PastExamsArchiveScreen(
                    profile = profile,
                    category = selectedPastExamCategory,
                    onBack = { showPastExamsPage = false }
                )
            }
        }
        if (showSplash) {
            StudyMasterSplashOverlay()
        }
        if (showCompanionIntroduction) {
            CompanionIntroductionDialog(profile) {
                profileScope.launch {
                    preferences.markCompanionIntroductionShown(profile.studentId)
                    showCompanionIntroduction = false
                }
            }
        }
        if (showAppReviewPrompt && !showCompanionIntroduction) {
            AppReviewPromptDialog(
                onLater = {
                    profileScope.launch {
                        preferences.postponeAppReviewPrompt()
                        showAppReviewPrompt = false
                    }
                },
                onSubmit = { rating, feedback ->
                    profileScope.launch {
                        preferences.saveAppReviewFeedback(rating, feedback)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "ملاحظات تطبيق STUDY MASTER AI")
                            putExtra(Intent.EXTRA_TEXT, "تقييم الطالب: $rating/5 نجوم\\nالملاحظات: $feedback")
                        }
                        runCatching {
                            contextForReview.startActivity(Intent.createChooser(shareIntent, "إرسال ملاحظاتك"))
                        }
                        showAppReviewPrompt = false
                    }
                }
            )
        }
    }
    }
}


@Composable
private fun MainNavigationDrawer(
    profile: StudentStudyProfile,
    onDismiss: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val navy = androidx.compose.ui.graphics.Color(0xFF073B82)
    val blue = androidx.compose.ui.graphics.Color(0xFF0754B8)
    val paleBlue = androidx.compose.ui.graphics.Color(0xFFEAF5FF)
    val textColor = androidx.compose.ui.graphics.Color(0xFF173F78)

    Box(Modifier.fillMaxSize()) {
        // Tapping the dimmed home screen dismisses the drawer.
        androidx.compose.foundation.layout.Spacer(
            Modifier.fillMaxSize()
                .background(androidx.compose.ui.graphics.Color(0x99071935))
                .clickable(onClick = onDismiss)
        )
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.End) {
            Column(
                modifier = Modifier.fillMaxHeight()
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 340.dp)
                    .background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))
                    .clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().height(190.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(androidx.compose.ui.graphics.Color(0xFF073477), navy, blue)
                            )
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = paleBlue,
                        border = androidx.compose.foundation.BorderStroke(3.dp, androidx.compose.ui.graphics.Color(0xFF8DDCFA)),
                        modifier = Modifier.size(92.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                if (profile.companionGender == "male") R.drawable.companion_boy
                                else R.drawable.companion_girl
                            ),
                            contentDescription = "شخصية الطالب",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        profile.studentName.ifBlank { "طالبة متميزة" },
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    @Composable
                    fun DrawerEntry(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, route: String) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(47.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigate(route) }
                                .padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = blue, modifier = Modifier.size(23.dp))
                            Text(label, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    DrawerEntry("المواد الدراسية", Icons.Filled.LibraryBooks, "courses")
                    DrawerEntry("كتبي", Icons.Filled.MenuBook, "books")
                    DrawerEntry("إدارة التنزيلات", Icons.Filled.Download, "downloads")
                    DrawerEntry("نماذج الاختبارات", Icons.Filled.Assignment, "exams")
                    DrawerEntry("المعلم الذكي", Icons.Filled.SmartToy, "teacher")
                    DrawerEntry("تقدمي", Icons.Filled.EmojiEvents, "progress")
                    Spacer(Modifier.height(7.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(androidx.compose.ui.graphics.Color(0xFFDCE7F1)))
                    Spacer(Modifier.height(7.dp))
                    DrawerEntry("الإعدادات", Icons.Filled.Settings, "settings")
                    DrawerEntry("حسابي", Icons.Filled.Person, "account")
                    DrawerEntry("حول التطبيق", Icons.Filled.Info, "about")
                }

                Row(
                    modifier = Modifier.fillMaxWidth().height(57.dp)
                        .background(navy)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("إغلاق القائمة", color = androidx.compose.ui.graphics.Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.Close, contentDescription = "إغلاق القائمة", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(21.dp))
                }
            }
        }

    }
}

@Composable
private fun PastExamsSideDrawer(
    profile: StudentStudyProfile,
    onDismiss: () -> Unit,
    onSelectCategory: (String) -> Unit
) {
    var schoolExpanded by remember { mutableStateOf(true) }
    var universityExpanded by remember { mutableStateOf(true) }
    var otherExpanded by remember { mutableStateOf(false) }
    val navy = androidx.compose.ui.graphics.Color(0xFF123D83)
    val blue = androidx.compose.ui.graphics.Color(0xFF176ED0)
    val gold = androidx.compose.ui.graphics.Color(0xFFE5BD55)
    Box(Modifier.fillMaxSize()) {
        androidx.compose.foundation.layout.Spacer(
            Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xCC071B3C)).clickable { onDismiss() }
        )
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.End) {
            Column(
                Modifier.fillMaxHeight().widthIn(max = 344.dp).fillMaxWidth(0.88f)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(androidx.compose.ui.graphics.Color(0xFFF3FAFF), androidx.compose.ui.graphics.Color.White, androidx.compose.ui.graphics.Color(0xFFEAF4FF))
                        ),
                        RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
                    )
                    .border(2.dp, gold, RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp))
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق القائمة", tint = navy)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("نماذج الاختبارات السابقة", color = navy, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("أرشيف يناسب مسارك الدراسي", color = blue, fontSize = 11.sp)
                    }
                    Image(painter = painterResource(id = R.drawable.study_master_logo), contentDescription = "شعار التطبيق", modifier = Modifier.size(42.dp))
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.88f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, gold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ملف الطالب الحالي", color = navy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            listOf(profile.studentName, profile.grade, profile.institutionName.ifBlank { profile.schoolName.ifBlank { profile.college } }).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "سيتم تحديد الاختبارات بعد إعداد الملف" },
                            color = blue, fontSize = 11.sp
                        )
                        Text("تُعرض هنا الملفات المطابقة لمرحلتك ومناهجك فقط", color = navy, fontSize = 10.sp)
                    }
                }
                PastExamDrawerGroup(
                    title = "المرحلة المدرسية",
                    subtitle = "الصفوف والمراحل حسب المنهج",
                    expanded = schoolExpanded,
                    onToggle = { schoolExpanded = !schoolExpanded },
                    items = listOf("المرحلة الأساسية", "المرحلة الإعدادية", "المرحلة الثانوية", "اختبارات الأعوام السابقة"),
                    onSelectItem = onSelectCategory
                )
                PastExamDrawerGroup(
                    title = "المرحلة الجامعية",
                    subtitle = "الجامعة والكلية والتخصص",
                    expanded = universityExpanded,
                    onToggle = { universityExpanded = !universityExpanded },
                    items = listOf("اختبارات الجامعة", "اختبارات الكلية", "اختبارات التخصص", "اختبارات المستويات والسنوات"),
                    onSelectItem = onSelectCategory
                )
                PastExamDrawerGroup(
                    title = "المعاهد والمراحل الأخرى",
                    subtitle = "حسب المؤسسة والبرنامج",
                    expanded = otherExpanded,
                    onToggle = { otherExpanded = !otherExpanded },
                    items = listOf("اختبارات المعاهد", "اختبارات البرامج المهنية", "اختبارات المراحل الأخرى"),
                    onSelectItem = onSelectCategory
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, blue)
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = blue)
                        Text("تظهر هنا حالة تنزيل النماذج المتاحة داخل التطبيق", color = navy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = blue, contentColor = androidx.compose.ui.graphics.Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, gold)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("العودة إلى الرئيسية", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PastExamsArchiveScreen(
    profile: StudentStudyProfile,
    category: String,
    onBack: () -> Unit
) {
    val navy = androidx.compose.ui.graphics.Color(0xFF123D83)
    val blue = androidx.compose.ui.graphics.Color(0xFF176ED0)
    val gold = androidx.compose.ui.graphics.Color(0xFFE5BD55)
    val policy = StudentExperiencePolicy.resolve(profile)
    Column(
        Modifier.fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color(0xFFEAF6FF),
                        androidx.compose.ui.graphics.Color.White,
                        androidx.compose.ui.graphics.Color(0xFFFFFCF2)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "العودة إلى الرئيسية", tint = navy)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("نماذج الاختبارات السابقة", color = navy, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Text(category, color = blue, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Image(
                painter = painterResource(id = R.drawable.study_master_logo),
                contentDescription = "شعار التطبيق",
                modifier = Modifier.size(42.dp)
            )
        }
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, gold),
            shadowElevation = 3.dp
        ) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ملف الطالب", color = navy, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    listOf(
                        profile.studentName,
                        profile.educationTrack,
                        profile.region,
                        profile.schoolName.ifBlank { profile.institutionName.ifBlank { profile.college } },
                        profile.grade.ifBlank { profile.level },
                        profile.program
                    ).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "لم يكتمل الملف الدراسي" },
                    color = blue,
                    fontSize = 11.sp
                )
                Text(
                    "سيقتصر الأرشيف على النماذج المطابقة لهذا الملف الدراسي.",
                    color = navy,
                    fontSize = 10.sp
                )
            }
        }
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.96f),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DDF6)),
            shadowElevation = 2.dp
        ) {
            Column(
                Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DDF6))
                ) {
                    Icon(
                        Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = blue,
                        modifier = Modifier.padding(16.dp).size(34.dp)
                    )
                }
                Text(
                    if (policy.isConfigured) "لا توجد نماذج موثقة متاحة لهذا التصنيف حالياً"
                    else "أكمل ملفك الدراسي أولاً",
                    color = navy,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Text(
                    "لن نعرض ملفات غير متحقق من مصدرها أو حقوق استخدامها. عند اعتماد نموذج مطابق سيظهر هنا مع خيار تنزيله داخل التطبيق وحفظه للاستخدام دون إنترنت.",
                    color = androidx.compose.ui.graphics.Color(0xFF55799F),
                    fontSize = 12.sp,
                    lineHeight = 19.sp
                )
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF27845D), modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("التحقق من المصدر وحقوق الاستخدام مطلوب", color = androidx.compose.ui.graphics.Color(0xFF27845D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, blue)
        ) {
            Text("العودة إلى الرئيسية", color = navy, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PastExamDrawerGroup(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    items: List<String>,
    onSelectItem: (String) -> Unit
) {
    val navy = androidx.compose.ui.graphics.Color(0xFF123D83)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFF8CC8F0)),
        shadowElevation = 3.dp
    ) {
        Column(Modifier.animateContentSize()) {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Folder, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFF2478D4))
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, color = navy, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text(subtitle, color = androidx.compose.ui.graphics.Color(0xFF55799F), fontSize = 10.sp)
                }
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = if (expanded) "طي القسم" else "توسيع القسم", tint = navy)
            }
            if (expanded) {
                items.forEachIndexed { index, item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)
                            .clickable { onSelectItem(item) },
                        shape = RoundedCornerShape(15.dp),
                        color = if (index % 2 == 0) androidx.compose.ui.graphics.Color(0xFFF0F7FF)
                            else androidx.compose.ui.graphics.Color(0xFFFFFCF2),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (index % 2 == 0) androidx.compose.ui.graphics.Color(0xFFB9DDF6)
                            else androidx.compose.ui.graphics.Color(0xFFE9D79A)
                        ),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = androidx.compose.ui.graphics.Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFE9C8C8))
                            ) {
                                Icon(
                                    Icons.Filled.PictureAsPdf,
                                    contentDescription = "ملف اختبار PDF",
                                    tint = androidx.compose.ui.graphics.Color(0xFFD94343),
                                    modifier = Modifier.padding(7.dp).size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                item,
                                Modifier.weight(1f),
                                color = navy,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                Icons.Filled.ChevronLeft,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color(0xFF2777CF),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun HomeTileArtwork(
    title: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val deep = androidx.compose.ui.graphics.Color(0xFF17365F)
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = w / 100f
        fun p(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x * unit, y * unit)
        fun rounded(x: Float, y: Float, width: Float, height: Float, color: androidx.compose.ui.graphics.Color, radius: Float = 9f) {
            drawRoundRect(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(color.copy(alpha = 0.98f), color.copy(alpha = 0.72f), deep.copy(alpha = 0.30f)),
                    start = p(x, y), end = p(x + width, y + height)
                ),
                topLeft = p(x, y),
                size = androidx.compose.ui.geometry.Size(width * unit, height * unit),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * unit)
            )
            drawRoundRect(
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.58f),
                topLeft = p(x + 2f, y + 2f),
                size = androidx.compose.ui.geometry.Size((width - 4f) * unit, 2.2f * unit),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * unit)
            )
        }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: androidx.compose.ui.graphics.Color, stroke: Float = 3f) {
            drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = stroke * unit, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        when (title) {
            "المواد الدراسية" -> {
                rounded(12f, 30f, 24f, 53f, androidx.compose.ui.graphics.Color(0xFF287FC2), 5f)
                rounded(38f, 18f, 24f, 65f, androidx.compose.ui.graphics.Color(0xFFB58B62), 5f)
                rounded(64f, 27f, 24f, 56f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                line(18f, 42f, 30f, 42f, androidx.compose.ui.graphics.Color.White, 2f)
                line(44f, 31f, 56f, 31f, androidx.compose.ui.graphics.Color.White, 2f)
                line(70f, 40f, 82f, 40f, androidx.compose.ui.graphics.Color.White, 2f)
            }
            "كتبي" -> {
                rounded(15f, 23f, 27f, 58f, androidx.compose.ui.graphics.Color(0xFF1E8CCB), 5f)
                rounded(42f, 14f, 27f, 67f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                rounded(66f, 25f, 22f, 56f, androidx.compose.ui.graphics.Color(0xFF7865D8), 5f)
                line(22f, 34f, 35f, 34f, androidx.compose.ui.graphics.Color.White, 2f)
                line(49f, 26f, 62f, 26f, androidx.compose.ui.graphics.Color.White, 2f)
                line(73f, 36f, 83f, 36f, androidx.compose.ui.graphics.Color.White, 2f)
                line(48f, 75f, 62f, 75f, deep.copy(alpha = 0.55f), 2f)
            }
            "المعلم الذكي" -> {
                line(50f, 9f, 50f, 20f, tint, 5f)
                drawCircle(androidx.compose.ui.graphics.Color(0xFFFFD45C), 5f * unit, p(50f, 8f))
                rounded(18f, 22f, 64f, 57f, androidx.compose.ui.graphics.Color(0xFF3B9CE0), 15f)
                rounded(25f, 30f, 50f, 35f, androidx.compose.ui.graphics.Color(0xFFDBF5FF), 10f)
                drawCircle(androidx.compose.ui.graphics.Color(0xFF176ED0), 5.5f * unit, p(39f, 46f))
                drawCircle(androidx.compose.ui.graphics.Color(0xFF176ED0), 5.5f * unit, p(61f, 46f))
                line(42f, 58f, 58f, 58f, androidx.compose.ui.graphics.Color(0xFF3B9CE0), 3f)
                rounded(8f, 39f, 10f, 24f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                rounded(82f, 39f, 10f, 24f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                rounded(34f, 78f, 13f, 10f, deep, 4f)
                rounded(53f, 78f, 13f, 10f, deep, 4f)
            }
            "تقدمي" -> {
                rounded(14f, 62f, 22f, 25f, androidx.compose.ui.graphics.Color(0xFF37B99C), 5f)
                rounded(40f, 42f, 22f, 45f, androidx.compose.ui.graphics.Color(0xFF3298DE), 5f)
                rounded(66f, 19f, 22f, 68f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                line(10f, 89f, 91f, 89f, deep, 3f)
                line(25f, 53f, 50f, 28f, androidx.compose.ui.graphics.Color(0xFF2C78CE), 4f)
                line(50f, 28f, 75f, 11f, androidx.compose.ui.graphics.Color(0xFF2C78CE), 4f)
                drawCircle(androidx.compose.ui.graphics.Color.White, 4f * unit, p(25f, 53f))
                drawCircle(androidx.compose.ui.graphics.Color.White, 4f * unit, p(50f, 28f))
                drawCircle(androidx.compose.ui.graphics.Color.White, 4f * unit, p(75f, 11f))
            }
            "الاختبارات" -> {
                rounded(23f, 12f, 55f, 78f, androidx.compose.ui.graphics.Color(0xFF3A8FD4), 9f)
                rounded(31f, 20f, 39f, 62f, androidx.compose.ui.graphics.Color(0xFFF9FCFF), 5f)
                rounded(42f, 10f, 17f, 14f, androidx.compose.ui.graphics.Color(0xFFFFC34D), 5f)
                for (row in 0..2) {
                    val yy = 37f + row * 14f
                    drawRoundRect(color = androidx.compose.ui.graphics.Color(0xFF39B99B), topLeft = p(37f, yy), size = androidx.compose.ui.geometry.Size(7f * unit, 7f * unit), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * unit))
                    line(49f, yy + 3f, 65f, yy + 3f, androidx.compose.ui.graphics.Color(0xFF7B9AB8), 2.5f)
                }
            }
            else -> {
                // Layered metallic gear with a raised hub.
                drawCircle(deep.copy(alpha = 0.28f), 37f * unit, p(52f, 55f))
                for (angle in 0 until 8) {
                    val rad = angle * Math.PI / 4.0
                    val cx = 50f + kotlin.math.cos(rad).toFloat() * 34f
                    val cy = 49f + kotlin.math.sin(rad).toFloat() * 34f
                    drawRoundRect(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFFFFD76A), tint, deep.copy(alpha = 0.55f))),
                        topLeft = p(cx - 8f, cy - 8f),
                        size = androidx.compose.ui.geometry.Size(16f * unit, 16f * unit),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * unit)
                    )
                }
                drawCircle(androidx.compose.ui.graphics.Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFFFFE79A), tint, deep)), 29f * unit, p(50f, 49f))
                drawCircle(androidx.compose.ui.graphics.Color(0xFFEAF6FF), 15f * unit, p(50f, 49f))
                drawCircle(deep.copy(alpha = 0.22f), 9f * unit, p(50f, 49f))
            }
        }
    }
}

@Composable
private fun HomeScreen(
    preferences: StudentPreferences,
    profile: StudentStudyProfile,
    speechController: ArabicSpeechController,
    onOpenTeacher: () -> Unit,
    onOpenBooks: () -> Unit,
    onOpenCourses: () -> Unit,
    onOpenQuiz: () -> Unit,
    showQuizShortcut: Boolean,
    onOpenProfile: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val navy = androidx.compose.ui.graphics.Color(0xFF073B82)
    val blue = androidx.compose.ui.graphics.Color(0xFF0754B8)
    val sky = androidx.compose.ui.graphics.Color(0xFF1688E8)
    val gold = androidx.compose.ui.graphics.Color(0xFFFFD34F)
    val darkText = androidx.compose.ui.graphics.Color(0xFF173F78)
    var selectedBottom by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFF4F8FD))
    ) {
        // The Android system status bar remains native; this is the app's blue header.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth().height(62.dp)
                    .background(blue)
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(15.dp)) {
                    Icon(
                        Icons.Filled.MenuOpen,
                        contentDescription = "فتح القائمة الجانبية",
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(27.dp).clickable(onClick = onOpenDrawer)
                    )
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "الإعدادات",
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(25.dp).clickable(onClick = onOpenSettings)
                    )
                    Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "الإشعارات",
                        tint = androidx.compose.ui.graphics.Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 1.dp)
                            .size(7.dp).background(gold, CircleShape)
                    )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                    border = androidx.compose.foundation.BorderStroke(2.dp, androidx.compose.ui.graphics.Color.White),
                    modifier = Modifier.size(44.dp).clickable(onClick = onOpenProfile)
                ) {
                    Image(
                        painter = painterResource(
                            if (profile.companionGender == "male") R.drawable.companion_boy
                            else R.drawable.companion_girl
                        ),
                        contentDescription = "الملف الشخصي",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFDCEAF7)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        "مرحباً بك",
                        color = darkText,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "طالبة متميزة",
                            color = androidx.compose.ui.graphics.Color(0xFF42658E),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(Icons.Filled.Star, contentDescription = null, tint = gold, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val tiles = listOf(
                Triple("المواد الدراسية", androidx.compose.ui.graphics.Color(0xFF3989C9), onOpenCourses),
                Triple("كتبي", androidx.compose.ui.graphics.Color(0xFF1688E8), onOpenBooks),
                Triple("المعلم الذكي", androidx.compose.ui.graphics.Color(0xFF2879D8), onOpenTeacher),
                Triple("نماذج الاختبارات", androidx.compose.ui.graphics.Color(0xFF337FC0), onOpenQuiz)
            )
            tiles.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowItems.forEach { tile ->
                        Card(
                            onClick = tile.third,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFDCEAF7)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 7.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HomeTileArtwork(
                                    title = tile.first,
                                    tint = tile.second,
                                    modifier = Modifier.size(78.dp)
                                )
                                Spacer(Modifier.height(9.dp))
                                Text(
                                    tile.first,
                                    color = darkText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth().height(66.dp).background(navy)
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val navItems = listOf(
                    Triple(Icons.Filled.Home, "الرئيسية", 0),
                    Triple(Icons.Filled.EmojiEvents, "الإنجازات والاختبارات", 1),
                    Triple(Icons.Filled.Settings, "الإعدادات", 2)
                )
                navItems.forEach { item ->
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            selectedBottom = item.third
                            when (item.third) {
                                1 -> onOpenQuiz()
                                2 -> onOpenProfile()
                            }
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                item.first,
                                contentDescription = item.second,
                                tint = if (selectedBottom == item.third) gold else androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(if (selectedBottom == item.third) 29.dp else 26.dp)
                            )
                            if (selectedBottom == item.third) {
                                Spacer(Modifier.height(3.dp))
                                Box(Modifier.width(23.dp).height(3.dp).background(gold, RoundedCornerShape(4.dp)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizScreen(policy: StudentExperiencePolicy, attemptRepository: com.studymaster.ai.data.local.QuizAttemptRepository) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val questionBank = remember(context) {
        com.studymaster.ai.data.local.StudentQuestionBankRepository(
            StudyMasterDatabase.getInstance(context).studentQuestionDao()
        )
    }
    val studentQuestions by remember(policy.studentScopeId, policy.contentScope.institutionId) {
        questionBank.observeForStudent(policy, "math-basics")
    }.collectAsState(initial = emptyList())
    val demoQuestions = remember {
        listOf(
            QuizQuestion("practice-1", "general-practice", "math-basics", "ما ناتج 5 + 3؟", listOf("6", "8", "9", "10"), 1, "نجمع 5 و3 فيكون الناتج 8."),
            QuizQuestion("practice-2", "general-practice", "math-basics", "ما ناتج 4 × 2؟", listOf("6", "8", "10", "12"), 1, "4 مضروبة في 2 تساوي 8."),
            QuizQuestion("practice-3", "general-practice", "math-basics", "ما ناتج 10 ÷ 2؟", listOf("2", "4", "5", "8"), 2, "10 مقسومة على 2 تساوي 5.")
        )
    }
    val questions = remember(studentQuestions, demoQuestions) {
        if (studentQuestions.isNotEmpty()) studentQuestions.map(questionBank::toQuizQuestion) else demoQuestions
    }
    val quizInstitutionId = questions.firstOrNull()?.institutionId ?: policy.contentScope.institutionId
    val answers = remember(questions) { mutableStateMapOf<String, Int>() }
    val reviewLater = remember(questions) { mutableStateMapOf<String, Boolean>() }
    var resultText by remember { mutableStateOf("") }
    var resultFeedback by remember { mutableStateOf<List<String>>(emptyList()) }
    var remainingSeconds by remember { mutableIntStateOf(300) }
    var submitted by remember { mutableStateOf(false) }
    var showUnansweredWarning by remember { mutableStateOf(false) }
    val savedAttempts by attemptRepository.observeSubject(policy, "math-basics").collectAsState(initial = emptyList())
    LaunchedEffect(submitted) {
        while (!submitted && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
        if (remainingSeconds == 0 && !submitted) {
            val result = QuizScoring.evaluate(
                quizInstitutionId, questions,
                answers.map { QuizAnswer(it.key, it.value) }
            )
            resultText = "انتهى الوقت. النتيجة: " + result.correctAnswers + " من " +
                result.totalQuestions + " — " + result.percentage + "%."
            resultFeedback = result.feedback.map { feedback ->
                val question = questions.first { it.id == feedback.questionId }
                (if (feedback.isCorrect) "✓ " else "✗ ") + question.prompt +
                    "\nالإجابة الصحيحة: " + question.options[feedback.correctOptionIndex] +
                    (if (feedback.explanation.isBlank()) "" else "\nالتفسير: " + feedback.explanation)
            }
            submitted = true
            scope.launch {
                attemptRepository.save(
                    attemptId = UUID.randomUUID().toString(),
                    subjectId = "math-basics",
                    policy = policy,
                    result = result,
                    submittedAtEpochMillis = System.currentTimeMillis()
                )
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        StudyScreenTitle("الاختبارات والتقييم")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.5.dp, androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.9f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF102B63),
                                androidx.compose.ui.graphics.Color(0xFF24549B),
                                androidx.compose.ui.graphics.Color(0xFF48A9D8)
                            )
                        )
                    )
                    .padding(horizontal = 17.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(19.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.17f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.42f))
                ) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = "الإنجاز والتفوق",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(13.dp).size(39.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("استعد للتفوق!", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("اختبر معلوماتك وتابع نتائجك وتقدمك الدراسي.", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.84f), fontSize = 11.sp)
                }
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.2.dp, androidx.compose.ui.graphics.Color(0xFFB9D4F1).copy(alpha = 0.95f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White,
                                androidx.compose.ui.graphics.Color(0xFFE8F3FF),
                                androidx.compose.ui.graphics.Color(0xFFE8F6FF)
                            )
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFE4F2FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB8D7F4))
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = "مؤشر تقدم الإجابة",
                            tint = androidx.compose.ui.graphics.Color(0xFF2869B8),
                            modifier = Modifier.padding(7.dp).size(17.dp)
                        )
                    }
                    Text("تقدم الإجابة", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = androidx.compose.ui.graphics.Color(0xFFE5F4FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DFF2))
                    ) {
                        Text("${answers.size} / ${questions.size}",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp)
                    }
                }
                LinearProgressIndicator(
                    progress = { answers.size.toFloat() / questions.size.coerceAtLeast(1).toFloat() },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    if (answers.size == questions.size) "أجبت عن جميع الأسئلة. يمكنك إنهاء الاختبار ومراجعة النتيجة."
                    else "تبقى ${questions.size - answers.size} أسئلة دون إجابة. يمكنك مراجعتها قبل الإنهاء.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp
                )
                if (reviewLater.values.count { it } > 0) {
                    Text(
                        "أسئلة وضعتها للمراجعة لاحقاً: ${reviewLater.values.count { it }}",
                        color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.2.dp,
                if (remainingSeconds <= 60 && !submitted) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                else androidx.compose.ui.graphics.Color(0xFFD8C58C)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        if (remainingSeconds <= 60 && !submitted)
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.surface)
                            )
                        else androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF142D59),
                                androidx.compose.ui.graphics.Color(0xFF285F9E),
                                androidx.compose.ui.graphics.Color(0xFF63B9E8)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(17.dp),
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.13f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (remainingSeconds <= 60 && !submitted)
                            MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        else androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.55f)
                    )
                ) {
                    Icon(
                        Icons.Filled.Timer,
                        contentDescription = "مؤقت الاختبار",
                        tint = if (remainingSeconds <= 60 && !submitted)
                            androidx.compose.ui.graphics.Color(0xFFFFB6B6)
                        else androidx.compose.ui.graphics.Color(0xFFFFD978),
                        modifier = Modifier.padding(11.dp).size(24.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "الوقت المتبقي",
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.86f),
                        fontSize = 11.sp
                    )
                    Text(
                        "${remainingSeconds / 60} دقيقة و${remainingSeconds % 60} ثانية",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (remainingSeconds <= 60 && !submitted)
                            androidx.compose.ui.graphics.Color(0xFFFFD0D0)
                        else androidx.compose.ui.graphics.Color.White,
                        fontSize = 17.sp
                    )
                    if (remainingSeconds <= 60 && !submitted) {
                        Text(
                            "اقترب انتهاء الوقت؛ راجع إجاباتك قبل التسليم.",
                            color = androidx.compose.ui.graphics.Color(0xFFFFE3E3),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        )
                    }
                    Box(
                        Modifier.fillMaxWidth().height(4.dp)
                            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                    ) {
                        Box(
                            Modifier.fillMaxWidth((remainingSeconds / 300f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(
                                    if (remainingSeconds <= 60 && !submitted)
                                        androidx.compose.ui.graphics.Color(0xFFFFB6B6)
                                    else androidx.compose.ui.graphics.Color(0xFFFFD978),
                                    RoundedCornerShape(50)
                                )
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (submitted) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)
                        else if (remainingSeconds <= 60) androidx.compose.ui.graphics.Color(0xFFFFE2E2).copy(alpha = 0.18f)
                        else androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.17f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (remainingSeconds <= 60 && !submitted)
                            androidx.compose.ui.graphics.Color(0xFFFFB6B6).copy(alpha = 0.7f)
                        else androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        if (submitted) "مكتمل" else if (remainingSeconds <= 60) "أوشك الوقت" else "جارٍ",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = if (remainingSeconds <= 60 && !submitted)
                            androidx.compose.ui.graphics.Color(0xFFFFD0D0)
                        else androidx.compose.ui.graphics.Color(0xFFFFE7AD),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
        InfoCard(
            if (studentQuestions.isEmpty()) "تدريب عام تجريبي" else "بنكك الشخصي",
            if (studentQuestions.isEmpty()) "هذه أسئلة حسابية عامة للتجربة وليست منسوبة إلى منهج أو جامعة أو اختبار رسمي."
            else "تعرض هذه المحاولة الأسئلة التي أنشأتها أنت ضمن ملفك الدراسي. ليست أسئلة رسمية أو معتمدة من جهة تعليمية."
        )
        questions.forEachIndexed { index, question ->
            val questionAnswered = answers.containsKey(question.id)
            val flaggedForReview = reviewLater[question.id] == true
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                border = androidx.compose.foundation.BorderStroke(
                    if (questionAnswered) 1.5.dp else 1.dp,
                    if (questionAnswered) androidx.compose.ui.graphics.Color(0xFF91B9EF)
                    else androidx.compose.ui.graphics.Color(0xFFD8C58C).copy(alpha = 0.72f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (questionAnswered) 4.dp else 2.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                if (questionAnswered) listOf(
                                    androidx.compose.ui.graphics.Color(0xFFE5F0FF),
                                    androidx.compose.ui.graphics.Color(0xFFEAF6FF)
                                ) else listOf(
                                    androidx.compose.ui.graphics.Color.White,
                                    androidx.compose.ui.graphics.Color(0xFFF0F6FF)
                                )
                            )
                        )
                        .padding(horizontal = 19.dp, vertical = 17.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val questionAccent = listOf(
                            androidx.compose.ui.graphics.Color(0xFF2467B5),
                            androidx.compose.ui.graphics.Color(0xFF36A9D6),
                            androidx.compose.ui.graphics.Color(0xFF258ACB),
                            androidx.compose.ui.graphics.Color(0xFFD4A83F)
                        )[index % 4]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = questionAccent.copy(alpha = 0.13f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, questionAccent.copy(alpha = 0.25f))
                        ) {
                            Text(
                                (index + 1).toString(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                color = questionAccent,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Text(
                            question.prompt,
                            modifier = Modifier.weight(1f).padding(top = 5.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (questionAnswered)
                                androidx.compose.ui.graphics.Color(0xFFE3F3FF)
                            else androidx.compose.ui.graphics.Color(0xFFEAF2FC),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (questionAnswered) androidx.compose.ui.graphics.Color(0xFFB9DFF2)
                                else androidx.compose.ui.graphics.Color(0xFFD4E3F4)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (questionAnswered) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = androidx.compose.ui.graphics.Color(0xFF258ACB),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    if (questionAnswered) "تم اختيار إجابة" else "اختر إجابة واحدة",
                                    color = if (questionAnswered)
                                        androidx.compose.ui.graphics.Color(0xFF247FB5)
                                    else androidx.compose.ui.graphics.Color(0xFF55718F),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        androidx.compose.material3.TextButton(
                            enabled = !submitted && remainingSeconds > 0,
                            onClick = {
                                if (flaggedForReview) reviewLater.remove(question.id)
                                else reviewLater[question.id] = true
                            },
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                contentColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(if (flaggedForReview) "إزالة من قائمة المراجعة" else "راجع هذا السؤال لاحقاً")
                        }
                    }
                    question.options.forEachIndexed { optionIndex, option ->
                        val selected = answers[question.id] == optionIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) androidx.compose.ui.graphics.Color(0xFF4A91D8)
                                        else androidx.compose.ui.graphics.Color(0xFFD7E5F6),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        if (selected) listOf(
                                            androidx.compose.ui.graphics.Color(0xFFE8F5FF),
                                            androidx.compose.ui.graphics.Color(0xFFDDF0FF),
                                            androidx.compose.ui.graphics.Color(0xFFD5EBFF)
                                        ) else listOf(
                                            androidx.compose.ui.graphics.Color.White,
                                            androidx.compose.ui.graphics.Color(0xFFF0F6FF)
                                        )
                                    )
                                )
                                .clickable(enabled = !submitted && remainingSeconds > 0) {
                                    answers[question.id] = optionIndex
                                    resultText = ""
                                }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                enabled = !submitted && remainingSeconds > 0,
                                colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                    selectedColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                                    unselectedColor = androidx.compose.ui.graphics.Color(0xFF8BAACB),
                                    disabledSelectedColor = androidx.compose.ui.graphics.Color(0xFF286FC1).copy(alpha = 0.55f),
                                    disabledUnselectedColor = androidx.compose.ui.graphics.Color(0xFFB7C9DC)
                                ),
                                onClick = {
                                    if (!submitted && remainingSeconds > 0) {
                                        answers[question.id] = optionIndex
                                        resultText = ""
                                    }
                                }
                            )
                            Text(
                                option,
                                modifier = Modifier.weight(1f).padding(vertical = 9.dp),
                                color = if (selected) androidx.compose.ui.graphics.Color(0xFF173D72) else androidx.compose.ui.graphics.Color(0xFF293B55),
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (selected) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "الإجابة المحددة",
                                    tint = androidx.compose.ui.graphics.Color(0xFF2878C8),
                                    modifier = Modifier.padding(end = 8.dp).size(20.dp)
                                )
                            }
                        }
                    }
                    if (questionAnswered && !submitted) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    answers.remove(question.id)
                                    showUnansweredWarning = false
                                },
                                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                    contentColor = androidx.compose.ui.graphics.Color(0xFF286FC1)
                                )
                            ) {
                                Text("مسح إجابة هذا السؤال")
                            }
                        }
                    }
                }
            }
        }
        Button(shape = MaterialTheme.shapes.medium, enabled = !submitted, onClick = {
            if (answers.size < questions.size) {
                showUnansweredWarning = true
            } else {
            val result = QuizScoring.evaluate(
                quizInstitutionId, questions,
                answers.map { QuizAnswer(it.key, it.value) }
            )
            submitted = true
            resultText = "النتيجة: " + result.correctAnswers + " من " + result.totalQuestions +
                " — " + result.percentage + "%، غير المجاب: " + result.unansweredQuestions
            resultFeedback = result.feedback.map { feedback ->
                val question = questions.first { it.id == feedback.questionId }
                (if (feedback.isCorrect) "✓ " else "✗ ") + question.prompt +
                    "\nالإجابة الصحيحة: " + question.options[feedback.correctOptionIndex] +
                    (if (feedback.explanation.isBlank()) "" else "\nالتفسير: " + feedback.explanation)
            }
            scope.launch {
                attemptRepository.save(
                    attemptId = UUID.randomUUID().toString(),
                    subjectId = "math-basics",
                    policy = policy,
                    result = result,
                    submittedAtEpochMillis = System.currentTimeMillis()
                )
            }
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text(if (submitted) "انتهى الاختبار" else "إنهاء الاختبار وتصحيحه")
        }
        if (showUnansweredWarning && !submitted) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showUnansweredWarning = false },
                title = { Text("هناك أسئلة دون إجابة") },
                text = { Text("أجبت عن ${answers.size} من ${questions.size}. هل تريد إنهاء الاختبار الآن وتصحيح الإجابات المتاحة؟") },
                confirmButton = {
                    TextButton(onClick = {
                        showUnansweredWarning = false
                        val result = QuizScoring.evaluate(
                            quizInstitutionId, questions,
                            answers.map { QuizAnswer(it.key, it.value) }
                        )
                        submitted = true
                        resultText = "النتيجة: ${result.correctAnswers} من ${result.totalQuestions} — ${result.percentage}%، غير المجاب: ${result.unansweredQuestions}"
                        resultFeedback = result.feedback.map { feedback ->
                            val question = questions.first { it.id == feedback.questionId }
                            (if (feedback.isCorrect) "✓ " else "✗ ") + question.prompt +
                                "\\nالإجابة الصحيحة: " + question.options[feedback.correctOptionIndex] +
                                (if (feedback.explanation.isBlank()) "" else "\\nالتفسير: " + feedback.explanation)
                        }
                        scope.launch {
                            attemptRepository.save(
                                attemptId = UUID.randomUUID().toString(),
                                subjectId = "math-basics",
                                policy = policy,
                                result = result,
                                submittedAtEpochMillis = System.currentTimeMillis()
                            )
                        }
                    }) { Text("إنهاء وتصحيح") }
                },
                dismissButton = {
                    TextButton(onClick = { showUnansweredWarning = false }) { Text("العودة للأسئلة") }
                }
            )
        }
        if (resultText.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, androidx.compose.ui.graphics.Color(0xFFFFD98A).copy(alpha = 0.88f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 9.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color(0xFF12366F),
                                    androidx.compose.ui.graphics.Color(0xFF245AA8),
                                    androidx.compose.ui.graphics.Color(0xFF258ACB),
                                    androidx.compose.ui.graphics.Color(0xFF35A9D4)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.EmojiEvents,
                        contentDescription = "نتيجة الاختبار",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(42.dp)
                    )
                    Text("نتيجتك الأخيرة", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(resultText, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f), fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val correctCount = resultFeedback.count { it.startsWith("✓") }
                val answeredCount = answers.size
                val unansweredCount = (questions.size - answeredCount).coerceAtLeast(0)
                listOf(
                    Triple("إجابات صحيحة", correctCount.toString(), androidx.compose.ui.graphics.Color(0xFF258ACB)),
                    Triple("تمت الإجابة", answeredCount.toString(), androidx.compose.ui.graphics.Color(0xFF286FC1)),
                    Triple("دون إجابة", unansweredCount.toString(), androidx.compose.ui.graphics.Color(0xFFC49A38))
                ).forEach { (label, value, accent) ->
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.34f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp, horizontal = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(value, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold, fontSize = 9.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }
            val flaggedQuestions = questions.filter { reviewLater[it.id] == true }
            if (flaggedQuestions.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, androidx.compose.ui.graphics.Color(0xFFB9DFF2)
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFFE8F5FF),
                                        androidx.compose.ui.graphics.Color.White
                                    )
                                )
                            )
                            .padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "أسئلة اخترت مراجعتها",
                            color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            fontWeight = FontWeight.ExtraBold
                        )
                        flaggedQuestions.forEachIndexed { index, question ->
                            Text(
                                "${index + 1}. ${question.prompt}",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            resultFeedback.forEachIndexed { index, feedback ->
                val isCorrect = feedback.startsWith("✓")
                val reviewAccent = if (isCorrect) androidx.compose.ui.graphics.Color(0xFF258ACB)
                    else androidx.compose.ui.graphics.Color(0xFFC49A38)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, reviewAccent.copy(alpha = 0.42f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        if (isCorrect) androidx.compose.ui.graphics.Color(0xFFE6F5FF)
                                        else androidx.compose.ui.graphics.Color(0xFFFFF8E7),
                                        androidx.compose.ui.graphics.Color.White
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = reviewAccent.copy(alpha = 0.13f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, reviewAccent.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Lightbulb,
                                contentDescription = if (isCorrect) "إجابة صحيحة" else "مراجعة الإجابة",
                                tint = reviewAccent,
                                modifier = Modifier.padding(9.dp).size(21.dp)
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                "مراجعة السؤال ${index + 1}",
                                color = androidx.compose.ui.graphics.Color(0xFF173D72),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            Text(
                                feedback.removePrefix("✓ ").removePrefix("✗ "),
                                color = androidx.compose.ui.graphics.Color(0xFF40536D),
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 19.sp
                            )
                            Text(
                                if (isCorrect) "إجابة صحيحة" else "راجع الحل والتفسير",
                                color = reviewAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
        if (savedAttempts.isNotEmpty()) {
            StudySectionTitle("سجل محاولاتك المحفوظة")
            Text(
                "آخر ${savedAttempts.take(5).size} محاولات محفوظة لهذا الملف الدراسي",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            val bestAttempt = savedAttempts.maxByOrNull { it.percentage }
            val latestAttempt = savedAttempts.maxByOrNull { it.submittedAtEpochMillis }
            val averagePercentage = savedAttempts.map { it.percentage }.average().toInt()
            if (latestAttempt != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, androidx.compose.ui.graphics.Color(0xFFBFD8F2)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFFE8F5FF),
                                        androidx.compose.ui.graphics.Color.White
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.History,
                            contentDescription = "آخر محاولة",
                            tint = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            modifier = Modifier.size(25.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "آخر محاولة مكتملة",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                java.text.SimpleDateFormat("yyyy-MM-dd • HH:mm", java.util.Locale.US)
                                    .format(java.util.Date(latestAttempt.submittedAtEpochMillis)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            "${latestAttempt.percentage}٪",
                            color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
            if (bestAttempt != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFFFFD98A)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                        androidx.compose.ui.graphics.Color(0xFFFFF8E8)
                                    )
                                )
                            )
                            .padding(horizontal = 15.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = "أفضل نتيجة",
                            tint = androidx.compose.ui.graphics.Color(0xFFC49A38),
                            modifier = Modifier.size(29.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("أفضل نتيجة لك", color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.ExtraBold)
                            Text("متوسط محاولاتك: $averagePercentage٪",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${bestAttempt.percentage}٪",
                            color = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
            savedAttempts.take(5).forEachIndexed { index, attempt ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(
                        1.1.dp, androidx.compose.ui.graphics.Color(0xFFBFD8F2)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color.White,
                                        androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                        androidx.compose.ui.graphics.Color(0xFFE8F6FF)
                                    )
                                )
                            )
                            .padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = androidx.compose.ui.graphics.Color(0xFFDCEBFF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFBFD8F6))
                            ) {
                                Icon(
                                    Icons.Filled.Assessment,
                                    contentDescription = null,
                                    tint = androidx.compose.ui.graphics.Color(0xFF286BC2),
                                    modifier = Modifier.padding(10.dp).size(21.dp)
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("المحاولة ${index + 1}", fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    java.text.SimpleDateFormat("yyyy-MM-dd • HH:mm", java.util.Locale.US)
                                        .format(java.util.Date(attempt.submittedAtEpochMillis)),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            val scoreColor = when {
                                attempt.percentage >= 85 -> androidx.compose.ui.graphics.Color(0xFF168B78)
                                attempt.percentage >= 60 -> androidx.compose.ui.graphics.Color(0xFF2474CC)
                                else -> androidx.compose.ui.graphics.Color(0xFFC47B35)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = scoreColor.copy(alpha = 0.10f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, scoreColor.copy(alpha = 0.34f))
                            ) {
                                Text(
                                    "${attempt.percentage}%",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    color = scoreColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { attempt.percentage.coerceIn(0, 100) / 100f },
                            modifier = Modifier.fillMaxWidth().height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = when {
                                attempt.percentage >= 85 -> androidx.compose.ui.graphics.Color(0xFF239B83)
                                attempt.percentage >= 60 -> androidx.compose.ui.graphics.Color(0xFF347FD1)
                                else -> androidx.compose.ui.graphics.Color(0xFFD18A45)
                            },
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Text(
                            "الإجابات الصحيحة: ${attempt.correctAnswers} من ${attempt.totalQuestions}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        InfoCard("اختبارات منهجك", "سيتم تفعيل الأسئلة المرتبطة بجامعتك أو نظامك المدرسي بعد إدخال مصادر موثقة ومراجعتها.")
    }
}

@Composable
private fun TeacherRobotAvatar() {
    val deepBlue = androidx.compose.ui.graphics.Color(0xFF1456A8)
    val midBlue = androidx.compose.ui.graphics.Color(0xFF3189D8)
    val skyBlue = androidx.compose.ui.graphics.Color(0xFF77C9FF)
    val paleBlue = androidx.compose.ui.graphics.Color(0xFFEAF6FF)
    Column(
        modifier = Modifier.fillMaxSize().padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.width(52.dp).height(15.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.align(Alignment.BottomCenter).width(4.dp).height(12.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(skyBlue, deepBlue)),
                        RoundedCornerShape(50)
                    )
            )
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).size(11.dp),
                shape = CircleShape,
                color = androidx.compose.ui.graphics.Color(0xFFFFD56A),
                shadowElevation = 4.dp
            ) {}
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((-4).dp)
        ) {
            Surface(
                modifier = Modifier.size(12.dp),
                shape = CircleShape,
                color = skyBlue,
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White),
                shadowElevation = 3.dp
            ) {}
            Surface(
                modifier = Modifier.width(48.dp).height(42.dp),
                shape = RoundedCornerShape(16.dp),
                color = androidx.compose.ui.graphics.Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFF8CC7F5)),
                shadowElevation = 6.dp
            ) {
                Box(
                    Modifier.background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(androidx.compose.ui.graphics.Color.White, paleBlue, androidx.compose.ui.graphics.Color(0xFFAED5F8))
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.width(8.dp).height(10.dp),
                                shape = RoundedCornerShape(50),
                                color = androidx.compose.ui.graphics.Color(0xFF082B64),
                                shadowElevation = 2.dp
                            ) {
                                Box(Modifier.fillMaxSize().padding(1.dp).background(skyBlue, CircleShape))
                            }
                            Surface(
                                modifier = Modifier.width(8.dp).height(10.dp),
                                shape = RoundedCornerShape(50),
                                color = androidx.compose.ui.graphics.Color(0xFF082B64),
                                shadowElevation = 2.dp
                            ) {
                                Box(Modifier.fillMaxSize().padding(1.dp).background(skyBlue, CircleShape))
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Box(
                            Modifier.width(16.dp).height(4.dp)
                                .background(androidx.compose.ui.graphics.Color(0xFF3189D8), RoundedCornerShape(50))
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier.size(12.dp),
                shape = CircleShape,
                color = skyBlue,
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White),
                shadowElevation = 3.dp
            ) {}
        }
        Spacer(Modifier.height(3.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((-2).dp)
        ) {
            Box(
                Modifier.width(9.dp).height(22.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(skyBlue, deepBlue)),
                        RoundedCornerShape(50)
                    )
            )
            Surface(
                modifier = Modifier.width(36.dp).height(25.dp),
                shape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                color = androidx.compose.ui.graphics.Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF8CC7F5)),
                shadowElevation = 4.dp
            ) {
                Box(
                    Modifier.background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(androidx.compose.ui.graphics.Color(0xFF9CCCF4), androidx.compose.ui.graphics.Color.White, skyBlue)
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(9.dp),
                        shape = CircleShape,
                        color = androidx.compose.ui.graphics.Color(0xFFFFD56A),
                        shadowElevation = 2.dp
                    ) {}
                }
            }
            Box(
                Modifier.width(9.dp).height(22.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(skyBlue, deepBlue)),
                        RoundedCornerShape(50)
                    )
            )
        }
        Spacer(Modifier.height(3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(
                modifier = Modifier.width(13.dp).height(10.dp),
                shape = RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp, topStart = 3.dp, topEnd = 3.dp),
                color = midBlue,
                shadowElevation = 2.dp
            ) {}
            Surface(
                modifier = Modifier.width(13.dp).height(10.dp),
                shape = RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp, topStart = 3.dp, topEnd = 3.dp),
                color = midBlue,
                shadowElevation = 2.dp
            ) {}
        }
    }
}

@Composable
private fun TeacherScreen(profile: StudentStudyProfile, speech: ArabicSpeechController) {
    var draft by remember(profile.studentId) { mutableStateOf("") }
    var conversationMenuExpanded by remember(profile.studentId) { mutableStateOf(false) }
    var chatMessages by remember(profile.studentId) {
        mutableStateOf(
            listOf(
                false to "مرحباً بك يا بطل! أنا معلمك الذكي، كيف أستطيع مساعدتك اليوم؟",
                true to "أشرح لي درس الفيزياء",
                false to "بكل سرور، هذا شرح مبسط لموضوع الفيزياء مع أمثلة وتطبيقات تفاعلية..."
            )
        )
    }
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var homeworkImageUri by remember(profile.studentId) { mutableStateOf<Uri?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        homeworkImageUri = uri
    }
    val sendDraft = {
        val message = draft.trim()
        if (message.isNotEmpty()) {
            chatMessages = chatMessages + (true to message)
            draft = ""
        }
    }

    LaunchedEffect(chatMessages.size, homeworkImageUri) {
        // Wait for the newly added message or attachment preview to be measured.
        delay(80)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(androidx.compose.ui.graphics.Color(0xFFEAF0FF))
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color(0xFF071B58),
                            androidx.compose.ui.graphics.Color(0xFF123D91),
                            androidx.compose.ui.graphics.Color(0xFF071B58)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.study_master_logo),
                contentDescription = "شعار STUDY MASTER AI",
                modifier = Modifier.size(46.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    "المعلم الذكي",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        Modifier.size(8.dp).background(
                            androidx.compose.ui.graphics.Color(0xFF32D477), CircleShape
                        )
                    )
                    Text(
                        "متصل الآن",
                        color = androidx.compose.ui.graphics.Color(0xFFD8E8FF),
                        fontSize = 11.sp
                    )
                }
            }
            Box {
                IconButton(onClick = { conversationMenuExpanded = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "خيارات المحادثة",
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                }
                DropdownMenu(
                    expanded = conversationMenuExpanded,
                    onDismissRequest = { conversationMenuExpanded = false },
                    shape = RoundedCornerShape(18.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("محادثة جديدة", fontWeight = FontWeight.SemiBold) },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        onClick = {
                            chatMessages = emptyList()
                            homeworkImageUri = null
                            draft = ""
                            conversationMenuExpanded = false
                        }
                    )
                }
            }
        }
        }
        Box(
            Modifier.fillMaxWidth().height(2.dp).background(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color(0xFFE8D28B),
                        androidx.compose.ui.graphics.Color(0xFFFFF3C9),
                        androidx.compose.ui.graphics.Color(0xFFE8D28B)
                    )
                )
            )
        )

        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            chatMessages.forEachIndexed { index, item ->
                val (isStudent, message) = item
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isStudent) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!isStudent) {
                        Surface(
                            modifier = Modifier.size(width = 72.dp, height = 104.dp),
                            shape = RoundedCornerShape(25.dp),
                            color = androidx.compose.ui.graphics.Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                1.4.dp, androidx.compose.ui.graphics.Color(0xFFB6D0F8)
                            ),
                            shadowElevation = 5.dp
                        ) {
                            Box(
                                modifier = Modifier.background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(
                                            androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                                            androidx.compose.ui.graphics.Color(0xFFDDEBFF),
                                            androidx.compose.ui.graphics.Color(0xFFB8D2F5)
                                        )
                                    )
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                TeacherRobotAvatar()
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(
                        horizontalAlignment = if (isStudent) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.widthIn(max = 230.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (isStudent) androidx.compose.ui.graphics.Color(0xFF1768E8)
                                else androidx.compose.ui.graphics.Color(0xFFFDFDFF),
                            border = if (isStudent) null else androidx.compose.foundation.BorderStroke(
                                1.dp, androidx.compose.ui.graphics.Color(0xFFD8E2F7)
                            ),
                            shadowElevation = 3.dp
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    message,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                                    color = if (isStudent) androidx.compose.ui.graphics.Color.White
                                        else androidx.compose.ui.graphics.Color(0xFF17264A),
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    if (isStudent) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = androidx.compose.ui.graphics.Color(0xFFD5E6FF)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "الطالب",
                                    tint = androidx.compose.ui.graphics.Color(0xFF1859B8),
                                    modifier = Modifier.size(27.dp)
                                )
                            }
                        }
                    }
                }
                }
            }

            if (chatMessages.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("أمثلة إضافية", "حل مسألة", "مراجعة سريعة").forEach { suggestion ->
                        Surface(
                            modifier = Modifier.padding(horizontal = 3.dp)
                                .clickable { draft = suggestion },
                            shape = RoundedCornerShape(50),
                            color = androidx.compose.ui.graphics.Color(0xFFF8FAFF),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, androidx.compose.ui.graphics.Color(0xFFB7C9ED)
                            ),
                            shadowElevation = 1.dp
                        ) {
                            Text(
                                suggestion,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                color = androidx.compose.ui.graphics.Color(0xFF193A78),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            shape = RoundedCornerShape(30.dp),
            color = androidx.compose.ui.graphics.Color(0xFFFCFDFF),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFD4DDF2)
            ),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (homeworkImageUri != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFF4F8FF))
                    ) {
                        Row(
                            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "تم إرفاق الصورة",
                                modifier = Modifier.weight(1f),
                                color = androidx.compose.ui.graphics.Color(0xFF193A78),
                                fontSize = 12.sp
                            )
                            IconButton(onClick = { homeworkImageUri = null }) {
                                Icon(Icons.Filled.Close, contentDescription = "إزالة الصورة")
                            }
                        }
                        HomeworkImagePreview(homeworkImageUri!!)
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    IconButton(
                        onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.size(42.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFEAF0FF),
                            contentColor = androidx.compose.ui.graphics.Color(0xFF244B91)
                        )
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "إضافة مرفق")
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendDraft() }),
                            placeholder = {
                                Text("اسأل أي شيء", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color(0xFF77839A))
                            },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 5,
                            minLines = 1,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                                focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                                unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                                cursorColor = androidx.compose.ui.graphics.Color(0xFF1768E8)
                            )
                        )
                    }
                    IconButton(
                        enabled = draft.isNotBlank(),
                        onClick = { sendDraft() },
                        modifier = Modifier.size(42.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF1768E8),
                            contentColor = androidx.compose.ui.graphics.Color.White,
                            disabledContainerColor = androidx.compose.ui.graphics.Color(0xFFE7ECF5),
                            disabledContentColor = androidx.compose.ui.graphics.Color(0xFF8A96AA)
                        )
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "إرسال الرسالة")
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun BooksScreen(
    profile: StudentStudyProfile,
    repository: StudyLibraryRepository,
    downloader: ResourceDownloadManager,
    onOpenLibrary: () -> Unit
) {
    val policy = remember(profile) { StudentExperiencePolicy.resolve(profile) }
    val allBooksFlow = remember(profile) { repository.observeCoursesForStudent(profile) }
    val downloadedFlow = remember(profile) { repository.observeDownloaded(policy) }
    val allBooks by allBooksFlow.collectAsState(initial = emptyList())
    val downloadedBooks by downloadedFlow.collectAsState(initial = emptyList())
    val downloadedIds = remember(downloadedBooks) { downloadedBooks.map { it.id }.toSet() }
    var openedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var openedBookId by remember { mutableStateOf("") }
    var openedRecordId by remember { mutableStateOf(0L) }
    var interactiveManifest by remember { mutableStateOf<BookInteractiveManifest?>(null) }
    var interactivePageAssetUris by remember { mutableStateOf<Map<Int, Map<String, Uri>>>(emptyMap()) }
    var openMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(policy.studentScopeId, allBooks) {
        if (policy.isConfigured && allBooks.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                ResourceDownloadWork.enqueueAvailableForStudent(context, profile, repository)
            }
        }
    }
    val readingProgressRepository = remember(context) {
        BookReadingProgressRepository(StudyMasterDatabase.getInstance(context).bookReadingProgressDao())
    }
    LaunchedEffect(openedRecordId, openedBookId, allBooks, policy.studentScopeId) {
        interactiveManifest = null
        interactivePageAssetUris = emptyMap()
        val record = allBooks.firstOrNull { it.id == openedRecordId }
        val manifestUrl = record?.interactiveManifestUrl
        val manifestDigest = record?.interactiveManifestSha256
        if (record != null && manifestUrl != null && manifestDigest != null &&
            openedBookId.isNotBlank() && policy.isConfigured
        ) {
            val loaded = withContext(Dispatchers.IO) {
                val manifestUri = downloader.downloadVerifiedInteractiveManifest(
                    url = manifestUrl,
                    expectedSha256 = manifestDigest,
                    bookId = openedBookId,
                    policy = policy
                )
                val source = manifestUri?.let { uri ->
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                val decoded = source?.let { BookInteractiveManifestDecoder.decode(it, openedBookId) }
                if (decoded == null) null else {
                    val localAssets = decoded.pageAssets.mapValues { (_, assets) ->
                        assets.mapNotNull { asset ->
                            downloader.downloadVerifiedThreeDAsset(asset, openedBookId, policy)
                                ?.let { asset.assetId to it }
                        }.toMap()
                    }
                    decoded to localAssets
                }
            }
            interactiveManifest = loaded?.first
            interactivePageAssetUris = loaded?.second.orEmpty()
        }
    }
    var query by remember { mutableStateOf("") }
    val visibleBooks = allBooks.filter {
        query.isBlank() || it.courseName.contains(query, ignoreCase = true) ||
            it.courseCode.contains(query, ignoreCase = true)
    }
    val indexedSubjects = remember(profile) {
        when (profile.educationTrack) {
            "مدرسي" -> {
                val normalizedSystem = YemenEducationCatalog.normalizeArabic(profile.schoolSystem)
                val currentSystem = when {
                    normalizedSystem.contains("صنعاء") -> SchoolSystem.SANAA
                    normalizedSystem.contains("عدن") -> SchoolSystem.ADEN
                    else -> SchoolSystem.OTHER
                }
                val sanaaSubjects = if (currentSystem == SchoolSystem.SANAA) {
                    YemenSchoolCurriculumCatalog.currentBookReferencesFor(currentSystem, profile.grade)
                        .map { it.subject }
                } else emptyList()
                val regionalSubjects = YemenSchoolCurriculumCatalog
                    .regionalSubjectsFor(profile.region, profile.grade)?.subjects.orEmpty()
                (sanaaSubjects + regionalSubjects).distinct()
            }
            "جامعي" -> AcademicCourseCatalog.coursesFor(
                profile.institutionId, profile.college, profile.department,
                profile.program, profile.level, profile.semester
            ).map { it.courseNameAr }.distinct()
            else -> emptyList()
        }
    }
    val catalogOnlySubjects = indexedSubjects.filter { subject ->
        allBooks.none { it.courseName.contains(subject, ignoreCase = true) || subject.contains(it.courseName, ignoreCase = true) } &&
            (query.isBlank() || subject.contains(query, ignoreCase = true))
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)
    ) {
        StudyScreenTitle("كتبي")
        Text(
            "مواد وكتب صفك الدراسي",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFEAF5FF)),
            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD3E8F8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD7B95F))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.AutoStories, "كتبي الدراسية", tint = androidx.compose.ui.graphics.Color(0xFF0754B8), modifier = Modifier.size(27.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("كتبي الدراسية", color = androidx.compose.ui.graphics.Color(0xFF173F78), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("كتب ومواد ملفك الدراسي", color = androidx.compose.ui.graphics.Color(0xFF6483A5), fontSize = 11.sp)
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD7EAF8))
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(allBooks.size.toString(), color = androidx.compose.ui.graphics.Color(0xFF0754B8), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                        Text("كتاب", color = androidx.compose.ui.graphics.Color(0xFF6483A5), fontSize = 9.sp)
                    }
                }
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(17.dp),
            placeholder = { Text("ابحث باسم المادة", color = androidx.compose.ui.graphics.Color(0xFF7892AD)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث", tint = androidx.compose.ui.graphics.Color(0xFF0754B8)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF0754B8),
                unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFB8DDF5),
                focusedTextColor = androidx.compose.ui.graphics.Color(0xFF173F78),
                unfocusedTextColor = androidx.compose.ui.graphics.Color(0xFF173F78),
                focusedContainerColor = androidx.compose.ui.graphics.Color.White,
                unfocusedContainerColor = androidx.compose.ui.graphics.Color.White
            )
        )
        OutlinedButton(onClick = onOpenLibrary, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp)) {
            Icon(Icons.Filled.LibraryBooks, contentDescription = null)
            Spacer(Modifier.width(7.dp))
            Text("فتح المكتبة")
        }
        if (visibleBooks.isEmpty() && catalogOnlySubjects.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.MenuBook, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Text(
                        if (allBooks.isEmpty()) "لم تُضف مواد لهذا الصف بعد" else "لا توجد مادة بهذا الاسم",
                        color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold
                    )
                    if (allBooks.isEmpty()) {
                        Text(
                            "ستظهر هنا مواد المرحلة والصف المحددين في ملف الطالب بعد توفرها في المكتبة.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(onClick = onOpenLibrary, shape = RoundedCornerShape(16.dp)) {
                            Icon(Icons.Filled.LibraryBooks, null)
                            Spacer(Modifier.width(7.dp))
                            Text("فتح المكتبة")
                        }
                    }
                }
            }
        } else {
            catalogOnlySubjects.forEach { subject ->
                val subjectStyle = remember(subject) { resolveSubjectBookStyle(subject, "") }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, subjectStyle.accent.copy(alpha = 0.42f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SubjectBookCover(
                            title = subject,
                            code = profile.grade,
                            style = subjectStyle,
                            modifier = Modifier.width(91.dp).height(126.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(subject, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text(profile.grade, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "مادة مدرجة في فهرس صفك — ملف الكتاب لم يُربط بعد",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                            TextButton(onClick = onOpenLibrary) {
                                Icon(Icons.Filled.LibraryBooks, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("البحث عن الكتاب في المكتبة")
                            }
                        }
                    }
                }
            }
            visibleBooks.forEach { book ->
                val downloadedBook = downloadedBooks.firstOrNull { it.id == book.id }
                val isDownloaded = book.id in downloadedIds
                val savedDownloadId = downloadedBook?.downloadId
                    ?.takeIf { downloadedBook.downloadStudentScopeId == policy.studentScopeId }
                val isPdf = book.sourceUrl?.substringBefore('?')?.substringAfterLast('.', "")?.equals("pdf", true) == true
                val subjectStyle = remember(book.courseName, book.courseCode) {
                    resolveSubjectBookStyle(book.courseName, book.courseCode)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, subjectStyle.accent.copy(alpha = 0.42f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SubjectBookCover(
                            title = book.courseName,
                            code = book.courseCode,
                            style = subjectStyle,
                            modifier = Modifier.width(91.dp).height(126.dp)
                        )
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(book.courseName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text(
                                listOf(book.courseCode, book.levelName, book.semesterName).filter { it.isNotBlank() }.joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(
                                    if (isDownloaded) Icons.Filled.CheckCircle else Icons.Filled.Download,
                                    contentDescription = null,
                                    tint = if (isDownloaded) androidx.compose.ui.graphics.Color(0xFF23966B) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    when {
                                        isDownloaded -> "تم التنزيل"
                                        ResourceDownloadUrlPolicy.canDownload(book) -> "ضمن التنزيل التلقائي لملفك"
                                        else -> "متاح في المكتبة"
                                    },
                                    color = if (isDownloaded) androidx.compose.ui.graphics.Color(0xFF23966B) else MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (isDownloaded && isPdf && savedDownloadId != null) {
                                TextButton(onClick = {
                                    val localUri = downloader.completedUri(savedDownloadId, policy)
                                    if (localUri == null) {
                                        openMessage = "تعذر العثور على نسخة PDF مكتملة على الجهاز. افتح المكتبة وأعد تنزيل الكتاب."
                                    } else {
                                        openedPdfUri = localUri
                                        openedRecordId = book.id
                                        openedBookId = UUID.nameUUIDFromBytes(
                                            listOf(profile.institutionId, profile.college, profile.department,
                                                profile.program, book.courseCode, book.academicYear,
                                                book.edition.orEmpty()).joinToString("|").toByteArray()
                                        ).toString()
                                        openMessage = "تم فتح " + book.courseName + " داخل القارئ."
                                    }
                                }) {
                                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("افتح الكتاب")
                                }
                            } else if (!isDownloaded) {
                                TextButton(onClick = onOpenLibrary) {
                                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (ResourceDownloadUrlPolicy.canDownload(book)) "إدارة الكتاب في المكتبة" else "البحث عن الكتاب في المكتبة")
                                }
                            } else {
                                Text("القارئ الداخلي متاح لملفات PDF المحمّلة.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        if (openMessage.isNotBlank()) {
            Text(openMessage, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }
        if (openedPdfUri != null && openedBookId.isNotBlank()) {
            FullScreenPdfBookViewer(
                title = allBooks.firstOrNull { it.id == openedRecordId }?.courseName ?: "كتابي التفاعلي",
                studentScopeId = policy.studentScopeId,
                bookId = openedBookId,
                documentUri = openedPdfUri!!,
                repository = readingProgressRepository,
                pageObjects = interactiveManifest?.pageObjects.orEmpty(),
                pageLabBindings = interactiveManifest?.pageLabBindings.orEmpty(),
                pageAssets = interactiveManifest?.pageAssets.orEmpty(),
                pageTranslations = interactiveManifest?.pageTranslations.orEmpty(),
                pageAssetUris = interactivePageAssetUris,
                onClose = {
                    openedPdfUri = null
                    openedBookId = ""
                    openedRecordId = 0L
                    interactiveManifest = null
                    interactivePageAssetUris = emptyMap()
                }
            )
        }
    }
}

private data class SubjectBookStyle(
    val accent: androidx.compose.ui.graphics.Color,
    val deep: androidx.compose.ui.graphics.Color,
    val icon: ImageVector,
    val label: String
)

private fun resolveSubjectBookStyle(name: String, code: String): SubjectBookStyle {
    val subject = (name + " " + code).lowercase(Locale.ROOT)
    return when {
        listOf("رياضيات", "math", "algebra", "geometry", "حساب").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF2877C7), androidx.compose.ui.graphics.Color(0xFF153A78), Icons.Filled.Calculate, "الرياضيات")
        listOf("فيزياء", "physics", "كهرباء", "electric").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF20A8C7), androidx.compose.ui.graphics.Color(0xFF14536F), Icons.Filled.Bolt, "الفيزياء")
        listOf("كيمياء", "chemistry").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF9A6AD4), androidx.compose.ui.graphics.Color(0xFF4B327C), Icons.Filled.Science, "الكيمياء")
        listOf("أحياء", "احياء", "biology", "biological").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF35A879), androidx.compose.ui.graphics.Color(0xFF155D49), Icons.Filled.Eco, "الأحياء")
        listOf("إنجليزي", "انجليزي", "english").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFDAA743), androidx.compose.ui.graphics.Color(0xFF76501D), Icons.Filled.Translate, "اللغة الإنجليزية")
        listOf("عربي", "اللغة العربية", "arabic", "نحو", "بلاغة").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFB66C48), androidx.compose.ui.graphics.Color(0xFF663A35), Icons.Filled.AutoStories, "اللغة العربية")
        listOf("تاريخ", "history").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFB78B45), androidx.compose.ui.graphics.Color(0xFF684A25), Icons.Filled.HistoryEdu, "التاريخ")
        listOf("جغرافيا", "geography").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF36A7A1), androidx.compose.ui.graphics.Color(0xFF185B66), Icons.Filled.Public, "الجغرافيا")
        listOf("حاسوب", "كمبيوتر", "computer", "برمجة", "cyber").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF5577C8), androidx.compose.ui.graphics.Color(0xFF293D78), Icons.Filled.Computer, "الحاسوب")
        listOf("طب", "تمريض", "medicine", "nursing", "تشريح").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFD66D7D), androidx.compose.ui.graphics.Color(0xFF773B65), Icons.Filled.MedicalServices, "العلوم الطبية")
        listOf("قرآن", "إسلام", "اسلام", "فقه", "حديث", "إيمان", "ايمان", "سيرة").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF3C9A83), androidx.compose.ui.graphics.Color(0xFF18584F), Icons.Filled.AutoStories, "التربية الإسلامية")
        listOf("اجتماع", "مجتمع", "sociology", "مجتمع يمني").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF4A9BBA), androidx.compose.ui.graphics.Color(0xFF245273), Icons.Filled.Groups, "العلوم الاجتماعية")
        listOf("اقتصاد", "economics", "محاسبة", "accounting", "إدارة", "ادارة", "management").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF478B9D), androidx.compose.ui.graphics.Color(0xFF234B69), Icons.Filled.AccountBalance, "الاقتصاد والإدارة")
        listOf("فلسفة", "منطق", "علم النفس", "psychology").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF8B77C9), androidx.compose.ui.graphics.Color(0xFF493D7B), Icons.Filled.Psychology, "الفلسفة وعلم النفس")
        listOf("لغة", "لسانيات", "linguistics", "ترجمة", "translation").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFCA8A48), androidx.compose.ui.graphics.Color(0xFF704525), Icons.Filled.Translate, "اللغات")
        listOf("فنون", "رسم", "art").any { subject.contains(it) } ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFFD17DAA), androidx.compose.ui.graphics.Color(0xFF75446D), Icons.Filled.Palette, "الفنون")
        else ->
            SubjectBookStyle(androidx.compose.ui.graphics.Color(0xFF477FC1), androidx.compose.ui.graphics.Color(0xFF203E72), Icons.Filled.MenuBook, "المادة الدراسية")
    }
}

@Composable
private fun SubjectBookCover(
    title: String,
    code: String,
    style: SubjectBookStyle,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(androidx.compose.ui.graphics.Color(0xFFEAF5FF))
            .border(1.dp, style.accent.copy(alpha = 0.38f), RoundedCornerShape(15.dp))
            .padding(horizontal = 7.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            "STUDY MASTER",
            color = androidx.compose.ui.graphics.Color(0xFF6483A5),
            fontSize = 6.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(androidx.compose.ui.graphics.Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(style.icon, contentDescription = style.label, tint = style.deep, modifier = Modifier.size(25.dp))
        }
        Text(
            title,
            color = androidx.compose.ui.graphics.Color(0xFF173F78),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (code.isNotBlank()) {
            Text(code, color = androidx.compose.ui.graphics.Color(0xFF6483A5), fontSize = 7.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SubjectsScreen(
    profile: StudentStudyProfile,
    preferences: StudentPreferences,
    repository: StudyLibraryRepository,
    onOpenSubject: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    val studentBooks by remember(profile) {
        repository.observeCoursesForStudent(profile)
    }.collectAsState(initial = emptyList())
    val customSubjects by remember(profile.studentId) {
        preferences.customSubjects(profile.studentId)
    }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showAddSubject by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }
    var subjectMessage by remember { mutableStateOf("") }

    val activeTrack = remember(profile.educationTrack) {
        val track = profile.educationTrack.trim()
        when {
            track.contains("مدرس") -> "مدرسي"
            track.contains("جامع") -> "جامعي"
            track.contains("معهد") || track.contains("تقني") || track.contains("مهني") -> "معهد"
            track.isNotBlank() -> "مخصص"
            else -> ""
        }
    }

    val subjects = remember(profile, studentBooks, customSubjects) {
        val librarySubjects = studentBooks.map { it.courseName.trim() }.filter { it.isNotBlank() }
        val indexedSubjects = when (activeTrack) {
            "مدرسي" -> {
                val system = when {
                    YemenEducationCatalog.normalizeArabic(profile.schoolSystem).contains("صنعاء") -> SchoolSystem.SANAA
                    YemenEducationCatalog.normalizeArabic(profile.schoolSystem).contains("عدن") -> SchoolSystem.ADEN
                    else -> SchoolSystem.OTHER
                }
                val officialSubjects = if (system == SchoolSystem.SANAA) {
                    YemenSchoolCurriculumCatalog.currentBookReferencesFor(system, profile.grade).map { it.subject }
                } else emptyList()
                val regionalSubjects = YemenSchoolCurriculumCatalog
                    .regionalSubjectsFor(profile.region, profile.grade)?.subjects.orEmpty()
                (officialSubjects + regionalSubjects + librarySubjects).distinct()
            }
            "جامعي" -> (
                AcademicCourseCatalog.coursesFor(
                    profile.institutionId, profile.college, profile.department,
                    profile.program, profile.level, profile.semester
                ).map { it.courseNameAr } + librarySubjects
            ).distinct()
            "معهد", "مخصص" -> librarySubjects.distinct()
            else -> emptyList()
        }
        (indexedSubjects + customSubjects).filter { it.isNotBlank() }.distinct()
    }

    val trackOptions = listOf("مدرسي", "جامعي", "معهد", "مخصص")
    val navy = androidx.compose.ui.graphics.Color(0xFF173F78)
    val blue = androidx.compose.ui.graphics.Color(0xFF0754B8)
    val paleBlue = androidx.compose.ui.graphics.Color(0xFFEAF5FF)

    Column(
        modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFF7FBFF))
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .clip(GenericShape { size, _ ->
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height * 0.78f)
                    cubicTo(size.width * 0.72f, size.height * 1.02f, size.width * 0.34f, size.height * 0.78f, 0f, size.height * 0.91f)
                    close()
                })
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color(0xFF0754B8),
                            androidx.compose.ui.graphics.Color(0xFF1688E8),
                            androidx.compose.ui.graphics.Color(0xFF75D6F2)
                        )
                    )
                )
                .padding(start = 20.dp, end = 20.dp, top = 25.dp, bottom = 35.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    "المواد الدراسية",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    listOf(profile.grade, profile.level, profile.program).firstOrNull { it.isNotBlank() }
                        ?.let { "المواد المقررة • $it" }
                        ?: "موادك حسب ملفك الدراسي",
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.88f),
                    fontSize = 11.sp
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "مرحلتك الدراسية",
                color = navy,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                trackOptions.forEach { option ->
                    val selected = option == activeTrack
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) blue else androidx.compose.ui.graphics.Color.White,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) blue else androidx.compose.ui.graphics.Color(0xFFD8E8F6)
                        )
                    ) {
                        Text(
                            option,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                            color = if (selected) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFF91A6BB),
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            if (activeTrack.isNotBlank()) {
                Text(
                    when (activeTrack) {
                        "مدرسي" -> listOf(profile.schoolSystem, profile.grade).filter { it.isNotBlank() }.joinToString(" • ")
                        "جامعي" -> listOf(profile.institutionName, profile.college, profile.program, profile.level, profile.semester)
                            .filter { it.isNotBlank() }.joinToString(" • ")
                        "معهد" -> listOf(profile.institutionName, profile.program, profile.level).filter { it.isNotBlank() }.joinToString(" • ")
                        else -> profile.program.ifBlank { profile.institutionName }
                    }.ifBlank { "المواد المرتبطة بملفك الحالي" },
                    color = androidx.compose.ui.graphics.Color(0xFF6D87A2),
                    fontSize = 10.sp
                )
            }

            if (subjects.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD8E8F6)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = blue,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            "لا توجد مواد مطابقة لملفك حاليًا",
                            color = navy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "ستظهر المواد عند توفر مقررات موثوقة لمرحلتك ومؤسستك الدراسية.",
                            color = androidx.compose.ui.graphics.Color(0xFF7189A2),
                            fontSize = 11.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = onOpenProfile,
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("عرض ملفي الدراسي")
                        }
                        Button(
                            onClick = { newSubjectName = ""; subjectMessage = ""; showAddSubject = true },
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إضافة مادة")
                        }
                    }
                }
            } else {
                subjects.forEach { subject ->
                    val normalized = YemenEducationCatalog.normalizeArabic(subject)
                    val iconAndColor = when {
                        normalized.contains("عربي") || normalized.contains("لغة") ->
                            Icons.Filled.MenuBook to androidx.compose.ui.graphics.Color(0xFFD7A52C)
                        normalized.contains("رياض") || normalized.contains("حساب") ->
                            Icons.Filled.Calculate to androidx.compose.ui.graphics.Color(0xFF2878D0)
                        normalized.contains("علوم") || normalized.contains("فيزياء") ->
                            Icons.Filled.Science to androidx.compose.ui.graphics.Color(0xFF2A9B70)
                        normalized.contains("كيمي") ->
                            Icons.Filled.Hub to androidx.compose.ui.graphics.Color(0xFFB45AAB)
                        normalized.contains("احياء") || normalized.contains("بيولوج") ->
                            Icons.Filled.Biotech to androidx.compose.ui.graphics.Color(0xFF258ACB)
                        normalized.contains("حاسوب") || normalized.contains("برمج") || normalized.contains("شبك") ->
                            Icons.Filled.Computer to androidx.compose.ui.graphics.Color(0xFF3976B9)
                        normalized.contains("تاريخ") || normalized.contains("جغراف") ->
                            Icons.Filled.Public to androidx.compose.ui.graphics.Color(0xFFB88642)
                        normalized.contains("رسم") || normalized.contains("تصميم") ->
                            Icons.Filled.Palette to androidx.compose.ui.graphics.Color(0xFFAA6BC2)
                        else -> Icons.Filled.School to androidx.compose.ui.graphics.Color(0xFF4388C8)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSubject(subject) },
                        shape = RoundedCornerShape(19.dp),
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFE0ECF6)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = iconAndColor.second.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        iconAndColor.first,
                                        contentDescription = subject,
                                        tint = iconAndColor.second,
                                        modifier = Modifier.size(27.dp)
                                    )
                                }
                            }
                            Text(
                                subject,
                                modifier = Modifier.weight(1f),
                                color = navy,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                Icons.Filled.ChevronLeft,
                                contentDescription = "فتح $subject",
                                tint = blue,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }
            }
            if (subjects.isNotEmpty()) {
                OutlinedButton(
                    onClick = { newSubjectName = ""; subjectMessage = ""; showAddSubject = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("إضافة مادة")
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showAddSubject) {
        AlertDialog(
            onDismissRequest = { showAddSubject = false },
            title = { Text("إضافة مادة جديدة", color = navy, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newSubjectName,
                        onValueChange = { newSubjectName = it.take(70); subjectMessage = "" },
                        singleLine = true,
                        label = { Text("اسم المادة") },
                        placeholder = { Text("اكتب اسم المادة") }
                    )
                    if (subjectMessage.isNotBlank()) {
                        Text(subjectMessage, color = androidx.compose.ui.graphics.Color(0xFFB04444), fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = newSubjectName.trim()
                    when {
                        value.isBlank() -> subjectMessage = "اكتب اسم المادة أولاً"
                        subjects.any { it.equals(value, ignoreCase = true) } -> subjectMessage = "هذه المادة موجودة بالفعل"
                        profile.studentId.isBlank() -> subjectMessage = "تعذر تحديد ملف الطالب الحالي"
                        else -> scope.launch {
                            runCatching { preferences.addCustomSubject(profile.studentId, value) }
                                .onSuccess { showAddSubject = false; newSubjectName = "" }
                                .onFailure { subjectMessage = it.message ?: "تعذر حفظ المادة" }
                        }
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubject = false }) { Text("إلغاء") }
            },
            shape = RoundedCornerShape(22.dp),
            containerColor = androidx.compose.ui.graphics.Color.White
        )
    }
}

@Composable
private fun CoursesScreen(
    profile: StudentStudyProfile,
    repository: StudyLibraryRepository,
    downloader: ResourceDownloadManager,
    initialQuery: String = ""
) {
    var query by remember(profile, initialQuery) { mutableStateOf(initialQuery) }
    var downloadMessage by remember { mutableStateOf("") }
    var downloadStarting by remember { mutableStateOf(false) }
    var activeDownloadSnapshot by remember { mutableStateOf<DownloadSnapshot?>(null) }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    var activeDownloadBookId by remember { mutableStateOf("") }
    var activeDownloadWorkKey by remember { mutableStateOf("") }
    var openedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var openedBookId by remember { mutableStateOf("") }
    var openedRecordId by remember { mutableStateOf(0L) }
    var openedBookTitle by remember { mutableStateOf("") }
    var interactiveManifest by remember { mutableStateOf<BookInteractiveManifest?>(null) }
    var interactivePageAssetUris by remember { mutableStateOf<Map<Int, Map<String, Uri>>>(emptyMap()) }
    val context = LocalContext.current
    val readingProgressRepository = remember(context) {
        BookReadingProgressRepository(StudyMasterDatabase.getInstance(context).bookReadingProgressDao())
    }
    val scope = rememberCoroutineScope()
    val experiencePolicy = remember(profile) { StudentExperiencePolicy.resolve(profile) }
    val currentStudentScopeId by rememberUpdatedState(experiencePolicy.studentScopeId)
    LaunchedEffect(experiencePolicy.studentScopeId) {
        withContext(Dispatchers.IO) {
            if (experiencePolicy.isConfigured) {
                ResourceDownloadWork.cancelOutsideScope(context, experiencePolicy.studentScopeId)
                downloader.cancelDownloadsOutsideScope(experiencePolicy)
            } else {
                ResourceDownloadWork.cancelAll(context)
                downloader.cancelAllOwnedDownloads()
            }
        }
        downloadStarting = false
        activeDownloadId = null
        activeDownloadBookId = ""
        activeDownloadWorkKey = ""
        openedPdfUri = null
        openedBookId = ""
        openedRecordId = 0L
        openedBookTitle = ""
        interactiveManifest = null
        interactivePageAssetUris = emptyMap()
    }
    LaunchedEffect(activeDownloadId, experiencePolicy.studentScopeId) {
        val pollingId = activeDownloadId ?: return@LaunchedEffect
        while (activeDownloadId == pollingId) {
            activeDownloadSnapshot = withContext(Dispatchers.IO) {
                downloader.query(pollingId, experiencePolicy)
            }
            delay(600)
        }
        activeDownloadSnapshot = null
    }
    val uriHandler = LocalUriHandler.current
    val recordsFlow = remember(profile, query) { repository.searchForStudent(profile, query) }
    val visibleRecords by recordsFlow.collectAsState(initial = emptyList())
    val recordsCount by remember(profile) {
        repository.observeCount(StudentExperiencePolicy.resolve(profile))
    }.collectAsState(initial = 0)
    val downloadedRecordsFlow = remember(profile) {
        repository.observeDownloaded(experiencePolicy)
    }
    val downloadedRecords by downloadedRecordsFlow.collectAsState(initial = emptyList())
    LaunchedEffect(openedRecordId, openedBookId, visibleRecords, downloadedRecords, experiencePolicy.studentScopeId) {
        interactiveManifest = null
        interactivePageAssetUris = emptyMap()
        val record = (visibleRecords + downloadedRecords).firstOrNull { it.id == openedRecordId }
        val manifestUrl = record?.interactiveManifestUrl
        val manifestDigest = record?.interactiveManifestSha256
        if (record != null && manifestUrl != null && manifestDigest != null &&
            openedBookId.isNotBlank() && experiencePolicy.isConfigured
        ) {
            val loaded = withContext(Dispatchers.IO) {
                val manifestUri = downloader.downloadVerifiedInteractiveManifest(
                    url = manifestUrl,
                    expectedSha256 = manifestDigest,
                    bookId = openedBookId,
                    policy = experiencePolicy
                )
                val source = manifestUri?.let { uri ->
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                val decoded = source?.let { BookInteractiveManifestDecoder.decode(it, openedBookId) }
                if (decoded == null) null else {
                    val localAssets = decoded.pageAssets.mapValues { (_, assets) ->
                        assets.mapNotNull { asset ->
                            downloader.downloadVerifiedThreeDAsset(asset, openedBookId, experiencePolicy)
                                ?.let { asset.assetId to it }
                        }.toMap()
                    }
                    decoded to localAssets
                }
            }
            interactiveManifest = loaded?.first
            interactivePageAssetUris = loaded?.second.orEmpty()
        }
    }
    var libraryFilter by remember { mutableStateOf("all") }
    val matchingDownloadedCount = downloadedRecords.count { record ->
        query.isBlank() || record.courseName.contains(query, ignoreCase = true) ||
            record.courseCode.contains(query, ignoreCase = true)
    }
    val displayedRecords = if (libraryFilter == "downloaded") {
        downloadedRecords.filter { record ->
            record.courseName.contains(query, ignoreCase = true) ||
                record.courseCode.contains(query, ignoreCase = true)
        }
    } else visibleRecords
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        StudyScreenTitle("المكتبة")
        Text(
            "مقرراتك مرتبة حسب مرحلتك ومؤسستك الدراسية",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFFD8C58C)),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF142D59),
                                androidx.compose.ui.graphics.Color(0xFF245B9B),
                                androidx.compose.ui.graphics.Color(0xFF62B9E8)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFE8F6FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DFF2))
                ) {
                    Icon(Icons.Filled.AutoStories, contentDescription = "كتبي", tint = androidx.compose.ui.graphics.Color(0xFF286FC1), modifier = Modifier.padding(11.dp).size(27.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("المكتبة", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("كتبك ومقرراتك في مكان واحد", color = androidx.compose.ui.graphics.Color(0xFFE4F1FF), fontSize = 11.sp)
                }
                Text(recordsCount.toString(), color = androidx.compose.ui.graphics.Color(0xFFFFE3A1), fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.2.dp, androidx.compose.ui.graphics.Color(0xFFBDD8F4)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                                androidx.compose.ui.graphics.Color(0xFFEDF5FF),
                                androidx.compose.ui.graphics.Color(0xFFF1F8FF)
                            )
                        )
                    )
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text("نظرة سريعة على كتبك", fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(17.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFEAF3FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFBFD8F6)),
                        shadowElevation = 2.dp
                    ) {
                        Column(Modifier.padding(horizontal = 13.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(recordsCount.toString(), fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = androidx.compose.ui.graphics.Color(0xFF3479D8))
                            Text("مقرر مسجل", fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(17.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFE8F7FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB9DFF2)),
                        shadowElevation = 2.dp
                    ) {
                        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(downloadedRecords.size.toString(), fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = androidx.compose.ui.graphics.Color(0xFF258ACB))
                            Text("ملف محمّل", fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Text(
                    "تتحدث الأعداد تلقائياً حسب كتبك وملف الطالب الحالي.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        InfoCard("المؤسسة الحالية", profile.institutionName.ifBlank { "أكمل ملفك الدراسي أولاً" })
        val activeSchoolSystem = when (profile.schoolSystem) {
            "صنعاء" -> SchoolSystem.SANAA
            "عدن" -> SchoolSystem.ADEN
            else -> SchoolSystem.OTHER
        }
        if (profile.educationTrack == "مدرسي" && activeSchoolSystem != SchoolSystem.OTHER) {
            val schoolMatch = YemenSchoolCurriculumCatalog.curriculumFor(activeSchoolSystem, profile.grade)
            if (schoolMatch != null) {
                StudySectionTitle("منهجك المدرسي")
                InfoCard(
                    schoolMatch.edition.publisherLabelAr,
                    schoolMatch.edition.academicYear + " • " + schoolMatch.edition.verification.name
                )
                if (activeSchoolSystem == SchoolSystem.SANAA) {
                    val currentBooks = YemenSchoolCurriculumCatalog.currentBookReferencesFor(
                        activeSchoolSystem, profile.grade
                    )
                    val currentNotices = YemenSchoolCurriculumCatalog.currentNoticesFor(
                        activeSchoolSystem, profile.grade
                    )
                    if (currentBooks.isEmpty()) {
                        InfoCard(
                            "فهرسة كتب هذا الصف قيد الاستكمال",
                            "مصدر المقررات الرسمي متاح، لكن قائمة الكتب الكاملة لهذا الصف لم تُفهرس بعد. لن نعرض كتب صف آخر بديلاً عنه."
                        )
                    } else {
                        currentBooks.forEach { book ->
                            Card(
                                Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, androidx.compose.ui.graphics.Color(0xFFD8C58C).copy(alpha = 0.78f)
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                listOf(
                                                    androidx.compose.ui.graphics.Color.White,
                                                    androidx.compose.ui.graphics.Color(0xFFEDF5FF),
                                                    androidx.compose.ui.graphics.Color(0xFFF2F8FF)
                                                )
                                            )
                                        )
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(book.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text(
                                        book.subject + " • " + book.academicYear,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                    )
                                    Text(
                                        "رابط المصدر الرسمي؛ حقوق إعادة التوزيع لم تُحسم بعد.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                    )
                                    TextButton(onClick = { uriHandler.openUri(book.sourceUrl) }) {
                                        Text("فتح مرجع الكتاب")
                                    }
                                }
                            }
                        }
                    }
                    currentNotices.forEach { notice ->
                        InfoCard(
                            "تنبيه منهجي • " + notice.semester,
                            notice.noteAr
                        )
                    }
                    TextButton(onClick = { uriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlan1448) }) {
                        Text("فتح خطة المقررات الرسمية 1448")
                    }
                } else {
                    InfoCard(
                        "تنبيه بشأن نظام عدن",
                        "المتاح داخل الفهرس حالياً خطة 2023–2024 تاريخية فقط. أخبار العام 2026–2027 لا تكفي لإثبات قائمة كتب ومقررات حديثة، لذلك لن نعرض كتب صنعاء بدلاً عنها."
                    )
                    schoolMatch.edition.sourceUrl?.let { source ->
                        TextButton(onClick = { uriHandler.openUri(source) }) {
                            Text("فتح الخطة التاريخية مع توضيح عامها")
                        }
                    }
                    TextButton(onClick = { uriHandler.openUri(YemenSchoolCurriculumCatalog.adenReadiness2026_2027) }) {
                        Text("فتح مصدر الاستعداد للعام 2026–2027")
                    }
                }
            }
        }
        val regionalSchoolIndex = if (profile.educationTrack == "مدرسي") {
            YemenSchoolCurriculumCatalog.regionalSubjectsFor(profile.region, profile.grade)
        } else null
        if (regionalSchoolIndex != null) {
            StudySectionTitle("دليل المواد حسب المحافظة")
            InfoCard(
                "مواد " + regionalSchoolIndex.governorate + " • " + regionalSchoolIndex.grade,
                regionalSchoolIndex.subjects.joinToString("، ") +
                    "\nروابط PDF الظاهرة في البوابة: " + regionalSchoolIndex.listedPdfCount +
                    " • الفهرس الإقليمي لا يعني اكتمال الكتب أو حقوق تنزيلها."
            )
            TextButton(onClick = { uriHandler.openUri(regionalSchoolIndex.sourceUrl) }) {
                Text("فتح بوابة مكتب التربية بالمحافظة")
            }
        }
        val officialPlanCourses = AcademicCourseCatalog.coursesFor(
            profile.institutionId, profile.college, profile.department, profile.program,
            profile.level, profile.semester
        )
        val visiblePlanCourses = officialPlanCourses.filter {
            it.courseNameAr.contains(query, ignoreCase = true) ||
                it.courseCode.contains(query, ignoreCase = true)
        }
        if (officialPlanCourses.isNotEmpty()) {
            StudySectionTitle("مقررات خطتك الدراسية")
            Text("المقررات المنشورة لهذا الفصل: " + officialPlanCourses.size.toString(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            InfoCard("خطة موثقة من الجامعة", "هذه المقررات مرتبطة بمؤسستك وكليتك وقسمك وتخصصك ومستواك وفصلك المحدد. راجع الجامعة للتأكد من آخر تحديث للخطة.")
            if (visiblePlanCourses.isEmpty()) {
                InfoCard("لا توجد نتيجة مطابقة", "جرّب البحث باسم مقرر آخر أو برمزه.")
            }
            visiblePlanCourses.forEach { course ->
                Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(course.courseNameAr, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        Text(course.courseCode + " • " + course.creditHours.toString() + " ساعات معتمدة",
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                        Text(course.sourceLabel, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                    }
                }
            }
            TextButton(onClick = { uriHandler.openUri(AcademicCourseCatalog.hadhramoutBusinessAdministrationSource) }) {
                Text("فتح الخطة الأصلية من جامعة حضرموت")
            }
        }
        if (experiencePolicy.isConfigured && profile.institutionId.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                border = androidx.compose.foundation.BorderStroke(
                    1.2.dp, androidx.compose.ui.graphics.Color(0xFFB9D4F1).copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White,
                                    androidx.compose.ui.graphics.Color(0xFFEAF3FF),
                                    androidx.compose.ui.graphics.Color(0xFFE6F7FF)
                                )
                            )
                        )
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ابحث داخل مقرراتك", color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(19.dp),
                        placeholder = { Text("ابحث باسم الكتاب أو المادة أو رمز المقرر") },
                        leadingIcon = {
                            Icon(Icons.Filled.MenuBook, contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color(0xFF3479D8))
                        },
                        trailingIcon = {
                            if (query.isNotBlank()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "مسح البحث",
                                        tint = androidx.compose.ui.graphics.Color(0xFF286FC1))
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f),
                            focusedContainerColor = androidx.compose.ui.graphics.Color.White,
                            unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFB9DFF2),
                            focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                            cursorColor = androidx.compose.ui.graphics.Color(0xFF2467B5),
                            focusedLeadingIconColor = androidx.compose.ui.graphics.Color(0xFF3479D8),
                            unfocusedLeadingIconColor = androidx.compose.ui.graphics.Color(0xFF3479D8)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("المقررات المسجلة: " + recordsCount,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        Text(
                            if (query.isBlank()) "كل المقررات" else "نتائج البحث: " + displayedRecords.size,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold, fontSize = 11.sp
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFF1F6FF),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, androidx.compose.ui.graphics.Color(0xFFDCE8FA)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 7.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            FilterChip(
                                selected = libraryFilter == "all",
                                onClick = { libraryFilter = "all" },
                                label = { Text("كل الملفات (${visibleRecords.size})") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(15.dp),
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                    containerColor = androidx.compose.ui.graphics.Color.White,
                                    labelColor = androidx.compose.ui.graphics.Color(0xFF315D91)
                                )
                            )
                            FilterChip(
                                selected = libraryFilter == "downloaded",
                                onClick = { libraryFilter = "downloaded" },
                                label = { Text("المحمّلة دون إنترنت ($matchingDownloadedCount)") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(15.dp),
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                                    containerColor = androidx.compose.ui.graphics.Color.White,
                                    labelColor = androidx.compose.ui.graphics.Color(0xFF315D91)
                                )
                            )
                        }
                    }
                }
            }
            if (displayedRecords.isEmpty()) {
                val emptyTitle = if (libraryFilter == "downloaded") {
                    "لا توجد ملفات محمّلة مطابقة"
                } else if (officialPlanCourses.isNotEmpty()) {
                    "لا توجد ملفات دراسية مرفقة بعد"
                } else {
                    "لا توجد مقررات مسجلة بعد"
                }
                val emptyMessage = if (libraryFilter == "downloaded") {
                    "عند تنزيل كتاب أو ملف مسموح به سيظهر هنا لتتمكن من الوصول إليه دون اتصال."
                } else if (officialPlanCourses.isNotEmpty()) {
                    "خطة الجامعة تعرض أسماء المقررات، أما الكتب والمحاضرات والملفات فتحتاج إلى مصدر وحقوق استخدام منفصلة."
                } else {
                    "ستظهر هنا المقررات التي يتم استيرادها والتحقق من مصدرها وخطتها الدراسية."
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(
                        1.2.dp, androidx.compose.ui.graphics.Color(0xFFB9DFF2)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color(0xFFE7F3FF),
                                        androidx.compose.ui.graphics.Color.White,
                                        androidx.compose.ui.graphics.Color(0xFFE8F6FF)
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(76.dp),
                            shape = RoundedCornerShape(25.dp),
                            color = androidx.compose.ui.graphics.Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(
                                1.2.dp, androidx.compose.ui.graphics.Color(0xFFE5C66B)
                            ),
                            shadowElevation = 4.dp
                        ) {
                            Box(
                                modifier = Modifier.background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(
                                            androidx.compose.ui.graphics.Color(0xFF1768B8),
                                            androidx.compose.ui.graphics.Color(0xFF49B9E8),
                                            androidx.compose.ui.graphics.Color(0xFF294F98)
                                        )
                                    )
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (libraryFilter == "downloaded") Icons.Filled.CloudDownload
                                    else Icons.Filled.AutoStories,
                                    contentDescription = null,
                                    tint = androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Text(
                            emptyTitle,
                            color = androidx.compose.ui.graphics.Color(0xFF183B70),
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            emptyMessage,
                            color = androidx.compose.ui.graphics.Color(0xFF64748B),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                displayedRecords.forEachIndexed { bookIndex, record ->
                    val bookAccent = listOf(
                        androidx.compose.ui.graphics.Color(0xFF2869C8),
                        androidx.compose.ui.graphics.Color(0xFF35A9D6),
                        androidx.compose.ui.graphics.Color(0xFFD6AD4D),
                        androidx.compose.ui.graphics.Color(0xFF173F78),
                        androidx.compose.ui.graphics.Color(0xFF63BFE2),
                        androidx.compose.ui.graphics.Color(0xFF397FB2)
                    )[bookIndex % 6]
                    val stableBookId = UUID.nameUUIDFromBytes(
                        listOf(profile.institutionId, profile.college, profile.department, profile.program,
                            record.courseCode, record.academicYear, record.edition.orEmpty()).joinToString("|").toByteArray()
                    ).toString()
                    val isPdfResource = record.sourceUrl?.substringBefore('?')?.substringAfterLast('.', "")?.equals("pdf", true) == true
                    val currentDownloadId = record.downloadId.takeIf { record.downloadStudentScopeId == experiencePolicy.studentScopeId }
                        ?: activeDownloadId.takeIf { activeDownloadBookId == stableBookId }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFF9FBFF)),
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp, bookAccent.copy(alpha = 0.30f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(
                                            bookAccent.copy(alpha = 0.12f),
                                            androidx.compose.ui.graphics.Color.White,
                                            androidx.compose.ui.graphics.Color(0xFFF7FAFF)
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 8.dp, topEnd = 18.dp,
                                        bottomStart = 8.dp, bottomEnd = 18.dp
                                    ),
                                    color = bookAccent.copy(alpha = 0.13f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.4.dp, androidx.compose.ui.graphics.Color(0xFFD9BC72).copy(alpha = 0.88f)
                                    ),
                                    shadowElevation = 5.dp
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                androidx.compose.ui.graphics.Brush.linearGradient(
                                                    listOf(
                                                        bookAccent.copy(alpha = 0.96f),
                                                        bookAccent.copy(alpha = 0.82f),
                                                        androidx.compose.ui.graphics.Color(0xFF173B70)
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 15.dp, vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Surface(
                                                modifier = Modifier.width(3.dp).height(34.dp),
                                                shape = RoundedCornerShape(50),
                                                color = androidx.compose.ui.graphics.Color(0xFFFFE4A3)
                                            ) {}
                                            Icon(
                                                Icons.Filled.MenuBook,
                                                contentDescription = "كتاب " + record.courseName,
                                                tint = androidx.compose.ui.graphics.Color.White,
                                                modifier = Modifier.size(31.dp)
                                            )
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(record.courseName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
                                    Text(record.courseCode, color = bookAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isPdfResource)
                                        androidx.compose.ui.graphics.Color(0xFFE7F2FF)
                                    else androidx.compose.ui.graphics.Color(0xFFFFF4DC),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isPdfResource) androidx.compose.ui.graphics.Color(0xFFBFD8F6)
                                        else androidx.compose.ui.graphics.Color(0xFFE8D29B)
                                    )
                                ) {
                                    Text(
                                        if (isPdfResource) "كتاب PDF" else "مورد دراسي",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        color = if (isPdfResource)
                                            androidx.compose.ui.graphics.Color(0xFF286FC1)
                                        else androidx.compose.ui.graphics.Color(0xFF8A6820),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    listOf(record.levelName, record.semesterName, record.academicYear, record.verificationStatus)
                                        .filter { it.isNotBlank() }.joinToString(" • "),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp,
                                    maxLines = 2
                                )
                            }
                            Text(listOf(record.sourcePublisher, record.edition, record.usageRights)
                                .filter { !it.isNullOrBlank() }.joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                            record.sourceUrl?.let { sourceUrl ->
                                if (ResourceDownloadUrlPolicy.isAllowed(sourceUrl)) {
                                    TextButton(onClick = { uriHandler.openUri(sourceUrl) }) {
                                        Text("فتح المصدر الأصلي")
                                    }
                                }
                            }
                            val canDownload = ResourceDownloadUrlPolicy.canDownload(record)
                            Button(
                shape = MaterialTheme.shapes.medium,
                                enabled = canDownload && !downloadStarting,
                                onClick = {
                                    downloadStarting = true
                                    activeDownloadBookId = stableBookId
                                    downloadMessage = "جارٍ تجهيز مهمة التنزيل في الخلفية..."
                                    val workKey = ResourceDownloadWork.workKey(record.id, experiencePolicy.studentScopeId)
                                    activeDownloadWorkKey = workKey
                                    scope.launch {
                                        try {
                                            withContext(Dispatchers.IO) {
                                                ResourceDownloadWork.enqueue(context, record, experiencePolicy)
                                            }
                                            var finished = false
                                            var succeeded = false
                                            var cancelled = false
                                            while (!finished) {
                                                if (currentStudentScopeId != experiencePolicy.studentScopeId) {
                                                    ResourceDownloadWork.cancel(context, workKey)
                                                    val runningId = withContext(Dispatchers.IO) {
                                                        downloader.downloadIdForWorkKey(workKey)
                                                    }
                                                    if (runningId != null) {
                                                        withContext(Dispatchers.IO) { downloader.cancel(runningId, experiencePolicy) }
                                                    }
                                                    downloadMessage = "تغير ملف الطالب؛ أُلغيت مهمة التنزيل."
                                                    break
                                                }
                                                val runningId = withContext(Dispatchers.IO) {
                                                    downloader.downloadIdForWorkKey(workKey)
                                                }
                                                if (runningId != null) {
                                                    activeDownloadId = runningId
                                                    activeDownloadBookId = stableBookId
                                                    activeDownloadSnapshot = withContext(Dispatchers.IO) {
                                                        downloader.query(runningId, experiencePolicy)
                                                    }
                                                }
                                                val info = withContext(Dispatchers.IO) {
                                                    ResourceDownloadWork.workInfo(context, workKey)
                                                }
                                                if (info != null && info.state.isFinished) {
                                                    finished = true
                                                    succeeded = info.state.name == "SUCCEEDED"
                                                    cancelled = info.state.name == "CANCELLED"
                                                } else {
                                                    delay(500)
                                                }
                                            }
                                            if (finished) {
                                                downloadMessage = when {
                                                    succeeded -> "اكتمل تنزيل المورد وحُفظ في كتبي دون إنترنت: " + record.courseName
                                                    cancelled -> "تم إلغاء مهمة التنزيل وحذف الملف الجزئي."
                                                    else -> "تعذر إكمال التنزيل. تحقق من اتصال الإنترنت ومصدر الملف ثم أعد المحاولة."
                                                }
                                            }
                                        } catch (error: Exception) {
                                            downloadMessage = error.message ?: "تعذر جدولة التنزيل في الخلفية."
                                        } finally {
                                            downloadStarting = false
                                            if (activeDownloadBookId == stableBookId) {
                                                activeDownloadId = null
                                                activeDownloadBookId = ""
                                            }
                                            activeDownloadWorkKey = ""
                                            activeDownloadSnapshot = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) { Text("تنزيل للاستخدام دون إنترنت") }
                            if (downloadStarting && activeDownloadBookId == stableBookId) {
                                val snapshot = activeDownloadSnapshot
                                if (snapshot != null) {
                                    val fraction = snapshot.progress
                                    StudyMasterLoadingCard(
                                        message = if (fraction != null) {
                                            if (fraction >= 1f) "اكتمل تنزيل الكتاب بنسبة 100٪"
                                            else "جارٍ تنزيل الكتاب: ${(fraction * 100f).toInt().coerceIn(0, 99)}٪"
                                        } else {
                                            "جارٍ تنزيل الكتاب..."
                                        },
                                        detail = if (snapshot.totalBytes > 0L) {
                                            "تم تنزيل " + (snapshot.bytesDownloaded / 1024) + " من " + (snapshot.totalBytes / 1024) + " كيلوبايت"
                                        } else {
                                            "تم تنزيل " + (snapshot.bytesDownloaded / 1024) + " كيلوبايت"
                                        },
                                        progress = fraction,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                } else {
                                    StudyMasterLoadingCard(
                                        message = "جارٍ تجهيز مهمة التنزيل...",
                                        detail = downloadMessage.ifBlank { "نجهز الكتاب لبدء تنزيله إلى كتبي." },
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                }
                                OutlinedButton(
                                    shape = MaterialTheme.shapes.medium,
                                    onClick = {
                                        val cancellingId = activeDownloadId
                                        val cancellingWorkKey = activeDownloadWorkKey
                                        scope.launch {
                                            ResourceDownloadWork.cancel(context, cancellingWorkKey)
                                            val cancelled = withContext(Dispatchers.IO) {
                                                cancellingId?.let { downloader.cancel(it, experiencePolicy) } ?: true
                                            }
                                            downloadMessage = if (cancelled) "جارٍ إيقاف مهمة التنزيل وحذف الملف الجزئي..." else "تعذر إيقاف التنزيل."
                                        }
                                    }
                                ) { Text("إلغاء التنزيل") }
                            }
                            if (currentDownloadId != null && isPdfResource) {
                                Button(
                                    shape = MaterialTheme.shapes.medium,
                                    onClick = {
                                        val uri = downloader.completedUri(currentDownloadId, experiencePolicy)
                                        if (uri != null) {
                                            openedPdfUri = uri
                                            openedBookId = stableBookId
                                            openedRecordId = record.id
                                            openedBookTitle = record.courseName
                                            scope.launch {
                                                runCatching { repository.markDownloaded(record, experiencePolicy, true) }
                                                    .onFailure { downloadMessage = it.message ?: "تعذر تحديث حالة التنزيل." }
                                            }
                                            downloadMessage = "تم فتح الكتاب محلياً: ${record.courseName}"
                                        } else {
                                            val snapshot = downloader.query(currentDownloadId, experiencePolicy)
                                            downloadMessage = if (snapshot?.isActive == true) {
                                                "ما زال تنزيل الكتاب جارياً. أعد التحقق بعد اكتماله."
                                            } else {
                                                "لم يكتمل تنزيل الكتاب أو تعذر الوصول إلى الملف."
                                            }
                                        }
                                    }
                                ) { Text("تحقق وافتح الكتاب دون إنترنت") }
                            }
                            if (!canDownload) Text("التنزيل غير متاح حتى يتم التحقق من المصدر وحقوق الاستخدام.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                        }
                    }
                }
                if (downloadMessage.isNotBlank()) Text(downloadMessage, color = MaterialTheme.colorScheme.primary, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                if (openedPdfUri != null && openedBookId.isNotBlank()) {
                    FullScreenPdfBookViewer(
                        title = openedBookTitle.ifBlank { "الكتاب الدراسي" },
                        studentScopeId = experiencePolicy.studentScopeId,
                        bookId = openedBookId,
                        documentUri = openedPdfUri!!,
                        repository = readingProgressRepository,
                        pageObjects = interactiveManifest?.pageObjects.orEmpty(),
                        pageLabBindings = interactiveManifest?.pageLabBindings.orEmpty(),
                        pageAssets = interactiveManifest?.pageAssets.orEmpty(),
                pageTranslations = interactiveManifest?.pageTranslations.orEmpty(),
                        pageAssetUris = interactivePageAssetUris,
                        onClose = {
                            openedPdfUri = null
                            openedBookId = ""
                            openedRecordId = 0L
                            openedBookTitle = ""
                            interactiveManifest = null
                            interactivePageAssetUris = emptyMap()
                        }
                    )
                }
            }
        } else {
            InfoCard("أكمل إعداد مسارك الدراسي", "لن نعرض أو ننزّل أي مقررات حتى تحدد نوع التعليم والصف أو المستوى والمؤسسة والنظام الدراسي المطلوب.")
        }
        if (experiencePolicy.isConfigured) {
            StudySectionTitle("كتبي وملفاتي المحمّلة")
            if (downloadedRecords.isEmpty()) {
                InfoCard(
                    "كتبي فارغة",
                    "عند اكتمال تنزيل كتاب مسموح به سيظهر هنا، ويمكنك فتح ملفات PDF لاحقاً دون اتصال."
                )
            } else {
                downloadedRecords.forEach { savedRecord ->
                    val savedDownloadId = savedRecord.downloadId.takeIf {
                        savedRecord.downloadStudentScopeId == experiencePolicy.studentScopeId
                    }
                    val savedIsPdf = savedRecord.sourceUrl?.substringBefore('?')
                        ?.substringAfterLast('.', "")?.equals("pdf", true) == true
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                savedRecord.courseName + " • " + savedRecord.courseCode,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                listOf(savedRecord.levelName, savedRecord.academicYear, savedRecord.edition)
                                    .filter { !it.isNullOrBlank() }.joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                            )
                            if (savedDownloadId != null && savedIsPdf) {
                                Button(
                                    onClick = {
                                        val localUri = downloader.completedUri(savedDownloadId, experiencePolicy)
                                        if (localUri == null) {
                                            downloadMessage = "الملف غير موجود محلياً أو لم يعد مكتملاً؛ أعد تنزيله من مصدره المسموح."
                                        } else {
                                            openedPdfUri = localUri
                                            openedBookId = UUID.nameUUIDFromBytes(
                                                listOf(
                                                    profile.institutionId, profile.college, profile.department,
                                                    profile.program, savedRecord.courseCode,
                                                    savedRecord.academicYear, savedRecord.edition.orEmpty()
                                                ).joinToString("|").toByteArray()
                                            ).toString()
                                            openedRecordId = savedRecord.id
                                            openedBookTitle = savedRecord.courseName
                                            downloadMessage = "تم فتح الكتاب من التخزين المحلي."
                                        }
                                    }
                                ) { Text("افتح الكتاب دون إنترنت") }
                            } else {
                                Text(
                                    "الملف محفوظ، لكن فتح هذا النوع من الملفات داخل القارئ غير متاح حالياً.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                )
                            }
                            if (savedDownloadId != null) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val removed = withContext(Dispatchers.IO) {
                                                downloader.cancel(savedDownloadId, experiencePolicy)
                                            }
                                            if (removed) {
                                                runCatching {
                                                    repository.markDownloaded(savedRecord, experiencePolicy, false)
                                                }.onSuccess {
                                                    downloadMessage = "أُزيل الملف من هذا الجهاز."
                                                }.onFailure {
                                                    downloadMessage = "أُزيل الملف، لكن تعذر تحديث سجل كتبي."
                                                }
                                            } else {
                                                downloadMessage = "تعذر إزالة الملف؛ تحقق من وجوده وصلاحية نطاق الطالب."
                                            }
                                        }
                                    }
                                ) { Text("إزالة من جهازي") }
                            }
                        }
                    }
                }
            }
        }
        InfoCard("حقوق المصادر", "لا يتيح التطبيق تنزيل مورد إلا إذا كانت حقوق استخدامه تسمح بذلك.")
    }
}

@Composable
private fun SectionScreen(title: String, cardTitle: String, description: String, context: String) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)
    ) {
        StudyScreenTitle(title)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            )
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp).size(28.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        cardTitle,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                    Text(
                        description,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.84f),
                        fontSize = 12.sp
                    )
                }
            }
        }
        StudySectionTitle("مسارك في هذا القسم")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.1.dp, androidx.compose.ui.graphics.Color(0xFFB9D4F1)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.White,
                                androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                androidx.compose.ui.graphics.Color(0xFFE8F6FF)
                            )
                        )
                    )
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text("الارتباط الدراسي", fontWeight = FontWeight.Bold)
                }
                Text(
                    context.ifBlank { "أكمل ملفك الدراسي لتخصيص المحتوى وفق مرحلتك ومؤسستك." },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp).size(20.dp)
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("المحتوى التعليمي", fontWeight = FontWeight.SemiBold)
                        Text(
                            "تظهر المواد والأنشطة المرتبطة بهذا القسم وفق المحتوى المتاح فعلياً، دون إنشاء بيانات أو نتائج وهمية.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFD4C9F2)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFF8F6FF),
                                androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                androidx.compose.ui.graphics.Color.White
                            )
                        )
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("حالة القسم", fontWeight = FontWeight.Bold)
                    Text(
                        "يجري استكمال مصادر المحتوى والخدمات المرتبطة بهذا القسم. ستظهر العناصر المتاحة عند تفعيلها، ولن تُعرض العناصر غير الجاهزة كأنها تعمل.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentProfileSummaryScreen(
    profile: StudentStudyProfile,
    onAddStudent: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    val cards = listOf(
        "الطالب" to profile.studentName,
        "العمر" to profile.studentAge,
        "نوع التعليم" to profile.educationTrack,
        "المحافظة" to profile.region,
        "النظام الدراسي" to profile.schoolSystem,
        "المدرسة" to profile.schoolName,
        "الجامعة أو المؤسسة" to profile.institutionName,
        "الكلية" to profile.college,
        "القسم" to profile.department,
        "التخصص أو البرنامج" to profile.program,
        "الصف" to profile.grade,
        "المستوى" to profile.level,
        "الفصل الدراسي" to profile.semester,
        "السنة الأكاديمية" to profile.academicYear
    ).filter { it.second.isNotBlank() }
    val colors = listOf(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.surfaceVariant
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)
    ) {
        StudyScreenTitle("ملفي الدراسي المعتمد")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(27.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.3.dp, androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.82f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF102B63),
                                androidx.compose.ui.graphics.Color(0xFF24549B),
                                androidx.compose.ui.graphics.Color(0xFF3C83B8)
                            )
                        )
                    )
                    .padding(17.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.16f)
                ) {
                    Icon(
                        Icons.Filled.School,
                        contentDescription = "الملف الدراسي",
                        tint = androidx.compose.ui.graphics.Color(0xFFFFD978),
                        modifier = Modifier.padding(13.dp).size(30.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        profile.studentName.ifBlank { "ملفي الدراسي" },
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        listOf(profile.educationTrack, profile.grade.ifBlank { profile.level })
                            .filter { it.isNotBlank() }.joinToString(" • ")
                            .ifBlank { "بيانات المسار الدراسي" },
                        color = androidx.compose.ui.graphics.Color(0xFFDCEBFF),
                        fontSize = 11.sp
                    )
                    Text(
                        "ملخص بياناتك التعليمية المعتمدة",
                        color = androidx.compose.ui.graphics.Color(0xFFFFE7A6),
                        fontSize = 10.sp
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFB9D4F1)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                androidx.compose.ui.graphics.Color(0xFFE8F6FF),
                                androidx.compose.ui.graphics.Color.White
                            )
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "بيانات مقفلة",
                    tint = androidx.compose.ui.graphics.Color(0xFF416FA8),
                    modifier = Modifier.size(32.dp)
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("بياناتك الدراسية للعرض فقط", fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color(0xFF244875))
                    Text("يمكنك مراجعة بيانات المسار الدراسي المعتمد من هذه الصفحة.",
                        color = androidx.compose.ui.graphics.Color(0xFF607B9C),
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(21.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("بيانات الملف", fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("${cards.size} بيانات مسجلة في هذا الملف",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        cards.forEachIndexed { index, item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp, androidx.compose.ui.graphics.Color(0xFFC8DCF3)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White,
                                    androidx.compose.ui.graphics.Color(0xFFEDF5FF),
                                    androidx.compose.ui.graphics.Color(0xFFEAF6FF)
                                )
                            )
                        )
                        .padding(horizontal = 15.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFFFF5D9),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, androidx.compose.ui.graphics.Color(0xFFE7C66F)
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            (index + 1).toString(),
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            color = androidx.compose.ui.graphics.Color(0xFF8B6A24),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.first, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.second, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFB9D4F1)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFEAF4FF),
                                androidx.compose.ui.graphics.Color(0xFFF1F0FF),
                                androidx.compose.ui.graphics.Color.White
                            )
                        )
                    )
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color(0xFF477FC0),
                    modifier = Modifier.size(25.dp)
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "ملفك الدراسي في مكان واحد",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "يمكنك مراجعة بياناتك التعليمية المسجلة هنا بسهولة.",
                        color = androidx.compose.ui.graphics.Color(0xFF607B9C),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        Button(
            onClick = onOpenDownloads,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFF1688E8),
                contentColor = androidx.compose.ui.graphics.Color.White
            )
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("إدارة التنزيلات وكتبي", fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = onAddStudent,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = androidx.compose.ui.graphics.Color.White)
        ) {
            Icon(Icons.Filled.PersonAdd, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("إضافة طالب جديد", fontWeight = FontWeight.Bold)
        }

    }
}

@Composable
private fun ProfileScreen(profile: StudentStudyProfile, onSave: (StudentStudyProfile) -> Unit, savedProfiles: List<StudentStudyProfile>, onSwitchProfile: (String) -> Unit, speechController: ArabicSpeechController, preferences: StudentPreferences, isInitialRegistration: Boolean, openAccountDialogRequest: String = "", onAccountDialogRequestHandled: () -> Unit = {}, onAccountShortcutBack: () -> Unit = {}) {
    var isAddingStudentProfile by remember(profile.studentId) { mutableStateOf(false) }
    var isEditingProfile by remember(profile.studentId) { mutableStateOf(false) }
    val showRegistrationFlow = isInitialRegistration || isAddingStudentProfile || isEditingProfile
    val registrationWindow = LocalActivity.current?.window
    DisposableEffect(Unit) {
        registrationWindow?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        onDispose {
            registrationWindow?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
    }
    var name by remember(profile.studentName) { mutableStateOf(profile.studentName) }
    var companionGender by remember(profile.companionGender) { mutableStateOf(profile.companionGender) }
    var age by remember(profile.studentAge) { mutableStateOf(profile.studentAge) }
    var track by remember(profile.educationTrack) { mutableStateOf(profile.educationTrack) }
    var region by remember(profile.region) { mutableStateOf(profile.region) }
    var system by remember(profile.schoolSystem) { mutableStateOf(profile.schoolSystem) }
    var institutionId by remember(profile.institutionId) { mutableStateOf(profile.institutionId) }
    var institution by remember(profile.institutionName) { mutableStateOf(profile.institutionName) }
    var institutionSearchQuery by remember(profile.studentId) { mutableStateOf("") }
    var instituteSearchQuery by remember(profile.studentId) { mutableStateOf("") }
    var schoolSearchQuery by remember(profile.studentId) { mutableStateOf("") }
    var school by remember(profile.schoolName) { mutableStateOf(profile.schoolName) }
    var college by remember(profile.college) { mutableStateOf(profile.college) }
    var department by remember(profile.department) { mutableStateOf(profile.department) }
    var program by remember(profile.program) { mutableStateOf(profile.program) }
    var grade by remember(profile.grade) { mutableStateOf(profile.grade) }
    var level by remember(profile.level) { mutableStateOf(profile.level) }
    var semester by remember(profile.semester) { mutableStateOf(profile.semester) }
    var year by remember(profile.academicYear) { mutableStateOf(profile.academicYear) }
    var validationMessage by remember { mutableStateOf("") }
    var questionIndex by remember(profile.studentId) { mutableIntStateOf(0) }
    var questionDirection by remember(profile.studentId) { mutableIntStateOf(1) }
    var backupText by remember { mutableStateOf("") }
    var backupMessage by remember { mutableStateOf("") }
    var backupPassphrase by remember { mutableStateOf("") }
    var stableStudentId by remember(profile.studentId) {
        mutableStateOf(profile.studentId.ifBlank { UUID.randomUUID().toString() })
    }
    val isSchool = track == "مدرسي"
    val isUniversity = track == "جامعي"
    val isInstitute = track == "معهد"
    val profileRequiredFields = when (track) {
        "مدرسي" -> listOf(name, age, track, school, region, system, grade)
        "جامعي" -> listOf(name, age, track, institution, college, department, program, level, semester)
        "معهد" -> listOf(name, age, track, institution, program, level)
        else -> listOf(name, age, track)
    }
    val completedProfileFields = profileRequiredFields.count { it.isNotBlank() }
    val profileCompletion = completedProfileFields.toFloat() / profileRequiredFields.size.coerceAtLeast(1)
    val curriculumUriHandler = LocalUriHandler.current
    val schoolMatches = remember(school, region) {
        if (school.trim().length < 2) emptyList()
        else YemenEducationCatalog.searchInstitutions(school, InstitutionType.SCHOOL, region)
    }
    val universityMatches = remember(institutionSearchQuery) {
        if (institutionSearchQuery.trim().length < 2) emptyList()
        else YemenEducationCatalog.searchInstitutions(institutionSearchQuery, InstitutionType.UNIVERSITY) +
            YemenEducationCatalog.searchInstitutions(institutionSearchQuery, InstitutionType.COLLEGE)
    }
    val instituteMatches = remember(instituteSearchQuery) {
        if (instituteSearchQuery.trim().length < 2) emptyList()
        else YemenEducationCatalog.searchInstitutions(instituteSearchQuery, InstitutionType.INSTITUTE)
    }

    fun buildCandidate(): StudentStudyProfile {
        val schoolScopeId = if (
            isSchool && region in YemenEducationCatalog.governorates &&
                system in setOf("صنعاء", "عدن") && school.trim().length in 2..120
        ) {
            YemenEducationCatalog.schoolInstitutionId(
                region,
                if (system == "صنعاء") SchoolSystem.SANAA else SchoolSystem.ADEN,
                school
            )
        } else institutionId.trim()
        return StudentStudyProfile(
            name.trim(), age.trim(), track, region.trim(), system.trim(), schoolScopeId,
            institution.trim().ifBlank { school.trim() }, school.trim(), college.trim(), department.trim(),
            program.trim(), grade.trim(), level.trim(), semester.trim(), year.trim(),
            if (stableStudentId == profile.studentId) profile.companionExperience else 0, stableStudentId
        ).copy(companionGender = companionGender)
    }

    fun pathError(candidate: StudentStudyProfile): String {
        val policy = StudentExperiencePolicy.resolve(candidate)
        val missing = when (track) {
            "مدرسي" -> when {
                school.trim().length !in 2..120 -> "أدخل اسم المدرسة بشكل صحيح (من حرفين إلى 120 حرفاً)."
                region !in YemenEducationCatalog.governorates -> "اختر محافظة من القائمة."
                system !in setOf("صنعاء", "عدن") -> "اختر نظام صنعاء أو عدن."
                grade !in YemenEducationCatalog.schoolGrades -> "اختر الصف الدراسي."
                else -> ""
            }
            "جامعي" -> when {
                institution.isBlank() || institutionId.isBlank() -> "اختر الجامعة أو الكلية الجامعية."
                !YemenEducationCatalog.isHigherEducationInstitution(institutionId) -> "اختر مؤسسة من الدليل المتاح."
                college.isBlank() -> "أدخل أو اختر الكلية."
                department.isBlank() -> "أدخل أو اختر القسم."
                program.isBlank() -> "أدخل أو اختر التخصص."
                level.isBlank() -> "اختر المستوى الدراسي."
                semester.isBlank() -> "اختر الفصل الدراسي."
                else -> ""
            }
            "معهد" -> when {
                institution.isBlank() || institutionId.isBlank() -> "أدخل اسم المعهد."
                !YemenEducationCatalog.isInstituteInstitution(institutionId) -> "تحقق من اسم المعهد."
                program.isBlank() -> "أدخل البرنامج التدريبي."
                level.isBlank() -> "اختر المستوى الدراسي."
                else -> ""
            }
            else -> "اختر نوع التعليم أولاً."
        }
        return if (!policy.isConfigured || missing.isNotBlank()) {
            missing.ifBlank { "راجع بيانات المسار الدراسي." }
        } else ""
    }

    Column(
        Modifier.fillMaxSize()
            .background(if (showRegistrationFlow) androidx.compose.ui.graphics.Color(0xFFF5FAFF) else MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                if (showRegistrationFlow) PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                else PaddingValues(LocalStudentAgeUiProfile.current.pagePaddingDp.dp)
            ),
        verticalArrangement = Arrangement.spacedBy(if (showRegistrationFlow) 12.dp else LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)
    ) {
        if (!showRegistrationFlow) {
        var accountDialog by remember { mutableStateOf("") }
        var accountShortcutReturn by remember { mutableStateOf(false) }
        val closeAccountDialog = {
            accountDialog = ""
            if (accountShortcutReturn) {
                accountShortcutReturn = false
                onAccountShortcutBack()
            }
        }
        LaunchedEffect(openAccountDialogRequest) {
            if (openAccountDialogRequest.isNotBlank()) {
                accountShortcutReturn = true
                accountDialog = openAccountDialogRequest
                onAccountDialogRequestHandled()
            }
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(58.dp)
                    .clip(
                        GenericShape { size, _ ->
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width, size.height * 0.72f)
                            quadraticTo(size.width * 0.72f, size.height * 1.12f, size.width * 0.48f, size.height * 0.78f)
                            quadraticTo(size.width * 0.22f, size.height * 0.48f, 0f, size.height * 0.82f)
                            close()
                        }
                    )
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(Color(0xFF0754B8), Color(0xFF1688E8), Color(0xFF75D6F2))
                        )
                    )
                    .border(1.dp, Color(0xFFD7B95F), RoundedCornerShape(15.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.study_master_logo),
                    contentDescription = "شعار التطبيق",
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp).size(36.dp)
                )
                Text(
                    "حسابي",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp
                )
                IconButton(
                    onClick = { accountDialog = "settings" },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "الإعدادات",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.88f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF102B63),
                                androidx.compose.ui.graphics.Color(0xFF24549B),
                                androidx.compose.ui.graphics.Color(0xFF3C83B8)
                            )
                        )
                    )
                    .padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(58.dp),
                    shape = CircleShape,
                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.13f),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFFFFD978).copy(alpha = 0.78f)),
                    shadowElevation = 3.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = "صورة ملف الطالب",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(37.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        name.ifBlank { "ملف الطالب" },
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        listOf(profile.educationTrack, profile.grade.ifBlank { profile.level }, profile.program.ifBlank { profile.department })
                            .filter(String::isNotBlank).joinToString(" • ").ifBlank { "ملف الطالب الدراسي" },
                        color = Color(0xFFFFE3A1),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Icon(
                    Icons.Filled.Star,
                    contentDescription = "طالب متميز",
                    tint = androidx.compose.ui.graphics.Color(0xFFFFD166),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        OutlinedButton(
            onClick = { isEditingProfile = true; questionIndex = 0; validationMessage = "" },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F))
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null, tint = Color(0xFF0754B8))
            Spacer(Modifier.width(7.dp))
            Text("تعديل الملف الشخصي", color = Color(0xFF0754B8), fontWeight = FontWeight.Bold)
        }

        val soundEnabled by preferences.soundEffectsEnabled.collectAsState(initial = true)
        val totalUsageMillis by preferences.totalUsageMillis.collectAsState(initial = 0L)
        val accountScope = rememberCoroutineScope()
        var availableArabicVoices by remember { mutableStateOf<List<com.studymaster.ai.learning.ArabicVoiceOption>>(emptyList()) }
        var selectedArabicVoice by remember { mutableStateOf(speechController.selectedArabicVoiceName().orEmpty()) }
        var voiceSpeechRate by remember { mutableFloatStateOf(speechController.speechRate()) }
        var voiceSpeechPitch by remember { mutableFloatStateOf(speechController.speechPitch()) }
        var voiceLoadAttempted by remember { mutableStateOf(false) }
        val accountContext = LocalContext.current
        LaunchedEffect(accountDialog) {
            if (accountDialog == "sound") {
                voiceLoadAttempted = true
                speechController.loadArabicVoices { voices ->
                    availableArabicVoices = voices
                    selectedArabicVoice = speechController.selectedArabicVoiceName().orEmpty()
                }
            }
        }
        val accountActions = listOf(
            Triple("الإعدادات", Icons.Filled.Settings, "settings"),
            Triple("الصوت", Icons.Filled.VolumeUp, "sound"),
            Triple("مدة الاستخدام", Icons.Filled.Timer, "usage"),
            Triple("تبديل الحساب", Icons.Filled.SwitchAccount, "switch"),
            Triple("ترقية الخطة", Icons.Filled.Star, "upgrade"),
            Triple("إدارة التخزين والبيانات", Icons.Filled.Storage, "storage"),
            Triple("مركز الخصوصية", Icons.Filled.Security, "privacy"),
            Triple("حول التطبيق", Icons.Filled.Info, "about"),
            Triple("مشاركة التطبيق", Icons.Filled.Share, "share")
        )
        val accountIconTints = listOf(
            androidx.compose.ui.graphics.Color(0xFF1769E0),
            androidx.compose.ui.graphics.Color(0xFF8B4DCE),
            androidx.compose.ui.graphics.Color(0xFFE6A11A),
            androidx.compose.ui.graphics.Color(0xFF19A66A),
            androidx.compose.ui.graphics.Color(0xFFD49A16),
            androidx.compose.ui.graphics.Color(0xFF2465C7),
            androidx.compose.ui.graphics.Color(0xFF19A6A0),
            androidx.compose.ui.graphics.Color(0xFF1688E8),
            androidx.compose.ui.graphics.Color(0xFF0754B8)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        accountActions.forEachIndexed { index, (label, icon, key) ->
            val iconTint = accountIconTints[index]
            Card(
                modifier = Modifier.fillMaxWidth().heightIn(min = 49.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (accountDialog == key)
                        androidx.compose.ui.graphics.Color(0xFFE5EEFF)
                    else androidx.compose.ui.graphics.Color(0xFFFAFCFF)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    if (accountDialog == key) 1.6.dp else 1.dp,
                    if (accountDialog == key) androidx.compose.ui.graphics.Color(0xFFD9B85F)
                    else androidx.compose.ui.graphics.Color(0xFFDCE8F6)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (accountDialog == key) 6.dp else 3.dp),
                onClick = { accountDialog = key }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                if (accountDialog == key) listOf(
                                    androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                                    androidx.compose.ui.graphics.Color(0xFFFFFCF1),
                                    androidx.compose.ui.graphics.Color(0xFFDCEEFF)
                                ) else listOf(
                                    androidx.compose.ui.graphics.Color(0xFFFFFFFF),
                                    androidx.compose.ui.graphics.Color(0xFFF3F7FF),
                                    androidx.compose.ui.graphics.Color(0xFFEAF2FF)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = iconTint.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, iconTint.copy(alpha = 0.20f))
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.padding(7.dp).size(21.dp)
                        )
                    }
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Icon(
                        Icons.Filled.ChevronLeft,
                        contentDescription = "فتح $label",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        }
        when (accountDialog) {
            "settings" -> Dialog(
                onDismissRequest = { closeAccountDialog() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(66.dp).clip(
                                GenericShape { size, _ -> moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height * .78f); quadraticTo(size.width * .65f, size.height * 1.08f, size.width * .42f, size.height * .78f); quadraticTo(size.width * .2f, size.height * .52f, 0f, size.height * .82f); close() }
                            ).background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF0754B8), Color(0xFF1688E8), Color(0xFF75D6F2))))
                        ) {
                            IconButton(onClick = { closeAccountDialog() }, modifier = Modifier.align(Alignment.CenterStart)) { Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White) }
                            Text("الإعدادات", modifier = Modifier.align(Alignment.Center), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFD7B95F)))
                        Text("إدارة تفضيلات تجربتك التعليمية", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        val notificationsEnabled by preferences.notificationsEnabled.collectAsState(initial = true)
                        val darkModeEnabled by preferences.darkModeEnabled.collectAsState(initial = false)
                        var notificationSystemAllowed by remember(accountContext) {
                            mutableStateOf(AppNotificationController.hasSystemPermission(accountContext))
                        }
                        LaunchedEffect(accountDialog, profile.studentId, notificationsEnabled) {
                            if (accountDialog == "settings") {
                                notificationSystemAllowed = AppNotificationController.hasSystemPermission(accountContext)
                                StudyReminderScheduler.onGlobalNotificationsChanged(accountContext, notificationsEnabled)
                            }
                        }
                        SettingsOptionCard(Icons.Filled.Notifications, "الإشعارات", if (notificationsEnabled) "مفعّلة لجميع تنبيهات التطبيق" else "متوقفة لجميع تنبيهات التطبيق", onClick = {
                            accountScope.launch {
                                val enabled = !notificationsEnabled
                                notificationSystemAllowed = AppNotificationController.setGlobalEnabled(accountContext, preferences, enabled)
                                StudyReminderScheduler.onGlobalNotificationsChanged(accountContext, enabled)
                            }
                        }) {
                            Switch(checked = notificationsEnabled, onCheckedChange = { enabled ->
                                accountScope.launch {
                                    notificationSystemAllowed = AppNotificationController.setGlobalEnabled(accountContext, preferences, enabled)
                                    StudyReminderScheduler.onGlobalNotificationsChanged(accountContext, enabled)
                                }
                            })
                        }
                        if (notificationsEnabled && !notificationSystemAllowed) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E5)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    "مفتاح الإشعارات مفعّل، لكن إذن إشعارات الجهاز غير متاح. لن تظهر إشعارات النظام حتى تسمح بها من إعدادات Android. يمكنك متابعة استخدام التطبيق؛ لن ننقلك إلى أي شاشة خارجية.",
                                    modifier = Modifier.padding(13.dp),
                                    color = Color(0xFF76591C),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        SettingsOptionCard(Icons.Filled.DarkMode, "الوضع الليلي", if (darkModeEnabled) "المظهر الداكن مفعّل" else "المظهر الفاتح مفعّل", onClick = { accountScope.launch { preferences.setDarkModeEnabled(!darkModeEnabled) } }) { Switch(checked = darkModeEnabled, onCheckedChange = { enabled -> accountScope.launch { preferences.setDarkModeEnabled(enabled) } }) }
                        SettingsOptionCard(Icons.Filled.Language, "اللغة", "العربية", onClick = {}) { Icon(Icons.Filled.Check, contentDescription = "اللغة الحالية", tint = Color(0xFF1688E8)) }
                        SettingsOptionCard(Icons.Filled.Info, "حول التطبيق", "معلومات التطبيق والإصدار", onClick = { accountDialog = "about" }) { Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = Color(0xFF7890AA)) }
                        SettingsOptionCard(Icons.Filled.Security, "مركز الخصوصية", "البيانات والأذونات المحلية", onClick = { accountDialog = "privacy" }) { Icon(Icons.Filled.ChevronLeft, contentDescription = null, tint = Color(0xFF7890AA)) }
                        Spacer(Modifier.weight(1f))
                        Text("Study Master AI", modifier = Modifier.align(Alignment.CenterHorizontally), color = Color(0xFF9AAEC4), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            "sound" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = androidx.compose.ui.graphics.Color(0xFFF5F8FF),
                tonalElevation = 12.dp,
                title = { Text("أصوات المساعد الذكي") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "اختر صوت المساعد الذكي من الأصوات العربية المثبتة على جهازك. يمكنك تجربة كل صوت قبل اعتماده، وسيُحفظ اختيارك تلقائياً.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("سرعة القراءة", fontWeight = FontWeight.SemiBold)
                        Text(
                            when {
                                voiceSpeechRate < 0.9f -> "بطيئة وواضحة"
                                voiceSpeechRate > 1.15f -> "سريعة"
                                else -> "متوسطة"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Slider(
                            value = voiceSpeechRate,
                            onValueChange = {
                                voiceSpeechRate = it
                                speechController.setSpeechRate(it)
                            },
                            valueRange = 0.75f..1.35f
                        )
                        OutlinedButton(
                            onClick = {
                                voiceSpeechRate = 1.0f
                                voiceSpeechPitch = 1.0f
                                speechController.setSpeechRate(1.0f)
                                speechController.setSpeechPitch(1.0f)
                                val currentVoice = selectedArabicVoice.ifBlank { availableArabicVoices.firstOrNull()?.name.orEmpty() }
                                if (currentVoice.isNotBlank()) {
                                    speechController.selectArabicVoice(currentVoice)
                                    selectedArabicVoice = currentVoice
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("إعادة ضبط إعدادات الصوت")
                        }
                        Text("حدة الصوت", fontWeight = FontWeight.SemiBold)
                        Text(
                            when {
                                voiceSpeechPitch < 0.95f -> "أكثر عمقاً"
                                voiceSpeechPitch > 1.08f -> "أعلى نبرة"
                                else -> "طبيعية"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Slider(
                            value = voiceSpeechPitch,
                            onValueChange = {
                                voiceSpeechPitch = it
                                speechController.setSpeechPitch(it)
                            },
                            valueRange = 0.8f..1.25f
                        )
                        OutlinedButton(
                            onClick = { speechController.previewArabicVoice(selectedArabicVoice.ifBlank { availableArabicVoices.firstOrNull()?.name.orEmpty() }) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = availableArabicVoices.isNotEmpty(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("استمع إلى الإعدادات الحالية")
                        }
                        OutlinedButton(
                            onClick = { speechController.stopSpeaking() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null)
                            Spacer(Modifier.width(7.dp))
                            Text("إيقاف الصوت التجريبي")
                        }
                        when {
                            availableArabicVoices.isNotEmpty() -> availableArabicVoices.forEachIndexed { index, voice ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (speechController.selectArabicVoice(voice.name)) selectedArabicVoice = voice.name
                                    },
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (selectedArabicVoice == voice.name) 1.5.dp else 1.dp,
                                        if (selectedArabicVoice == voice.name) androidx.compose.ui.graphics.Color(0xFF6D8FE8)
                                        else androidx.compose.ui.graphics.Color(0xFFD8E5F6)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .background(
                                                androidx.compose.ui.graphics.Brush.linearGradient(
                                                    if (selectedArabicVoice == voice.name) listOf(
                                                        androidx.compose.ui.graphics.Color(0xFFDCEBFF),
                                                        androidx.compose.ui.graphics.Color(0xFFECE5FF),
                                                        androidx.compose.ui.graphics.Color(0xFFF7F9FF)
                                                    ) else listOf(
                                                        androidx.compose.ui.graphics.Color.White,
                                                        androidx.compose.ui.graphics.Color(0xFFF0F6FF)
                                                    )
                                                )
                                            )
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        RadioButton(
                                            selected = selectedArabicVoice == voice.name,
                                            onClick = {
                                                if (speechController.selectArabicVoice(voice.name)) selectedArabicVoice = voice.name
                                            }
                                        )
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("صوت عربي ${index + 1}", fontWeight = FontWeight.Bold)
                                            Text(
                                                voice.label,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                if (speechController.previewArabicVoice(voice.name)) selectedArabicVoice = voice.name
                                            }
                                        ) { Text("تجربة") }
                                    }
                                }
                            }
                            voiceLoadAttempted -> Text(
                                "لم يعثر الجهاز على أصوات عربية مثبتة حالياً. يمكنك تثبيت بيانات تحويل النص إلى كلام باللغة العربية من إعدادات تحويل النص إلى كلام في جهازك، ثم العودة إلى هنا.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            else -> StudyMasterLoadingCard(
                                message = "جارٍ تجهيز الأصوات العربية...",
                                detail = "لحظات ونجهز خيارات الصوت المتاحة على جهازك.",
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        if (availableArabicVoices.isNotEmpty()) {
                            Text(
                                "الأصوات المتاحة تعتمد على محرك تحويل النص إلى كلام المثبّت في جهازك. قد تظهر أصوات إضافية بعد تثبيت حزم صوت عربية.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("تم") } }
            )
            "usage" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = androidx.compose.ui.graphics.Color(0xFFF5F8FF),
                tonalElevation = 12.dp,
                title = { Text("مدة الاستخدام", color = androidx.compose.ui.graphics.Color(0xFF244875), fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val totalMinutes = totalUsageMillis / 60_000L
                        val hours = totalMinutes / 60L
                        val minutes = totalMinutes % 60L
                        Text("إجمالي وقت استخدام التطبيق على هذا الجهاز:", color = androidx.compose.ui.graphics.Color(0xFF607B9C))
                        Text(if (hours > 0L) "$hours ساعة و$minutes دقيقة" else "$minutes دقيقة", color = androidx.compose.ui.graphics.Color(0xFF244875), fontWeight = FontWeight.Bold)
                        Text("يُحسب الوقت أثناء بقاء التطبيق في الواجهة فقط. رصيد الاشتراك والوقت المتبقي غير متاحين قبل تفعيل نظام الخطط.", color = androidx.compose.ui.graphics.Color(0xFF607B9C))
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("حسناً") } }
            )
            "upgrade" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = Color(0xFFF5F8FF),
                title = { Text("ترقية الخطة", color = Color(0xFF0754B8), fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFEAF5FF), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F))) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("الخطة الحالية: الأساسية", color = Color(0xFF0754B8), fontWeight = FontWeight.Bold)
                                Text("المحتوى الدراسي الأساسي المطابق لملف الطالب.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text("مزايا الترقية المخطط لها:", color = Color(0xFF173F78), fontWeight = FontWeight.Bold)
                        Text("• سعة أكبر لحزم الكتب والمجسمات التفاعلية.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        Text("• قواميس وترجمات محلية إضافية دون إنترنت.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        Text("• مساحة أكبر لحفظ الموارد التعليمية.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        Text("نظام الاشتراكات والدفع غير مفعّل بعد. هذه معلومات تعريفية فقط ولا يتم خصم أي مبلغ.", color = Color(0xFF8A6A22), style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("حسناً") } }
            )
            "storage" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = Color(0xFFF5F8FF),
                title = { Text("إدارة التخزين والبيانات", color = Color(0xFF0754B8), fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تُدار حزم الكتب والملفات التفاعلية من قسم إدارة التنزيلات داخل التطبيق.", color = Color(0xFF607B9C))
                        Text("عرض إجمالي المساحة والتحقق الجماعي من سلامة الحزم وحذف حزمة بعينها من صفحة حسابي لم يُربط بعد بواجهة إدارة التخزين.", color = Color(0xFF8A6A22), style = MaterialTheme.typography.bodySmall)
                        Text("لن نعرض رقم مساحة تقديريًا أو ندّعي فحص بصمات لم يُنفّذ.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("تم") } }
            )
            "privacy" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = Color(0xFFF5F8FF),
                title = { Text("مركز الخصوصية", color = Color(0xFF0754B8), fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("بيانات الملف الحالي", color = Color(0xFF173F78), fontWeight = FontWeight.Bold)
                        Text("الاسم: " + profile.studentName, color = Color(0xFF607B9C))
                        Text("المسار: " + profile.educationTrack, color = Color(0xFF607B9C))
                        Text("الصف / المستوى: " + profile.grade.ifBlank { profile.level }, color = Color(0xFF607B9C))
                        Text("التخصص: " + profile.program.ifBlank { profile.department }, color = Color(0xFF607B9C))
                        Divider(color = Color(0xFFDCE8F6))
                        Text("يُستخدم نطاق ملف الطالب لعزل الكتب والاختبارات المحفوظة على الجهاز. لا تُرسل ملفات الكتب من مركز الخصوصية.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        Text("يمكنك مراجعة أذونات التطبيق من إعدادات Android يدويًا. لا ينتقل التطبيق إلى شاشة خارجية تلقائيًا.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        Text("تصدير بيانات الخصوصية ومسح ذاكرة الترجمة المنفصلة غير متاحين بعد، وسيُضافان بعد تنفيذ واختبار آمن.", color = Color(0xFF8A6A22), style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("تم") } }
            )
            "about" -> Dialog(
                onDismissRequest = { closeAccountDialog() },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(66.dp).clip(
                                GenericShape { size, _ -> moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height * .78f); quadraticTo(size.width * .65f, size.height * 1.08f, size.width * .42f, size.height * .78f); quadraticTo(size.width * .2f, size.height * .52f, 0f, size.height * .82f); close() }
                            ).background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF0754B8), Color(0xFF1688E8), Color(0xFF75D6F2))))
                        ) {
                            IconButton(onClick = { closeAccountDialog() }, modifier = Modifier.align(Alignment.CenterStart)) { Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White) }
                            Text("حول التطبيق", modifier = Modifier.align(Alignment.Center), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFD7B95F)))
                        Spacer(Modifier.weight(1f))
                        Surface(modifier = Modifier.size(166.dp), shape = CircleShape, color = Color.White, border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD7B95F)), shadowElevation = 5.dp) {
                            Box(contentAlignment = Alignment.Center) { Image(painter = painterResource(R.drawable.study_master_logo), contentDescription = "شعار Study Master AI", modifier = Modifier.size(140.dp), contentScale = ContentScale.Fit) }
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("Study Master AI", color = Color(0xFF0754B8), fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        Text("تعلم بذكاء .. حقق المزيد", color = Color(0xFF173F78), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text("تطبيق تعليمي متطور لجميع طلاب اليمن", color = Color(0xFF7187A2), fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color(0xFFEAF5FF), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F))) {
                            Text("الإصدار v1.0.0", modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFF0754B8), fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }
            "share" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = Color(0xFFF5F8FF),
                title = { Text("مشاركة التطبيق", color = Color(0xFF0754B8), fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(painterResource(R.drawable.study_master_logo), contentDescription = "شعار التطبيق", modifier = Modifier.size(64.dp))
                        Text("Study Master AI", color = Color(0xFF173F78), fontWeight = FontWeight.Bold)
                        Text("لا يتوفر رابط تنزيل عام موثق أو رمز QR حاليًا. يمكنك مشاركة بطاقة تعريف التطبيق عبر قائمة Android عند اختيار المشاركة.", color = Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "Study Master AI"); putExtra(Intent.EXTRA_TEXT, "Study Master AI - رفيقك الذكي للتعلّم") }
                        accountDialog = ""
                        accountContext.startActivity(Intent.createChooser(shareIntent, "مشاركة Study Master AI"))
                    }) { Text("مشاركة") }
                },
                dismissButton = { TextButton(onClick = { accountDialog = "" }) { Text("إغلاق") } }
            )
            "switch" -> AlertDialog(
                onDismissRequest = { accountDialog = "" },
                shape = RoundedCornerShape(29.dp),
                containerColor = androidx.compose.ui.graphics.Color(0xFFF5F8FF),
                tonalElevation = 12.dp,
                title = {
                    Text(
                        "تبديل الحساب",
                        color = androidx.compose.ui.graphics.Color(0xFF244875),
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("اختر ملف الطالب الذي تريد الانتقال إليه على هذا الجهاز.", color = androidx.compose.ui.graphics.Color(0xFF607B9C))
                        savedProfiles.forEach { saved ->
                            OutlinedButton(
                                onClick = {
                                    onSwitchProfile(saved.studentId)
                                    accountDialog = ""
                                },
                                enabled = saved.studentId != profile.studentId,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(15.dp)
                            ) {
                                Text(if (saved.studentId == profile.studentId) "${saved.studentName} • الحالي" else saved.studentName.ifBlank { "ملف طالب" })
                            }
                        }
                        if (savedProfiles.size <= 1) {
                            Text("لا يوجد حساب طالب آخر محفوظ حالياً. يمكنك إضافة طالب جديد من قسم الملفات.", color = androidx.compose.ui.graphics.Color(0xFF607B9C), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { accountDialog = "" }) { Text("إغلاق") } }
            )
        }

        if (savedProfiles.isNotEmpty()) {
            StudySectionTitle("ملفات الطلاب على هذا الجهاز")
            Text("كل ملف يحتفظ بمساره ونقاطه بشكل مستقل. أضف ملفاً جديداً أو بدّل بين الملفات المحفوظة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            savedProfiles.forEach { saved ->
                val isCurrentProfile = saved.studentId == profile.studentId
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(23.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(
                        if (isCurrentProfile) 1.4.dp else 1.dp,
                        if (isCurrentProfile) androidx.compose.ui.graphics.Color(0xFF9FC5EE)
                        else androidx.compose.ui.graphics.Color(0xFFD4E3F5)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrentProfile) 4.dp else 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    if (isCurrentProfile) listOf(
                                        androidx.compose.ui.graphics.Color(0xFFE5F1FF),
                                        androidx.compose.ui.graphics.Color(0xFFF0EDFF),
                                        androidx.compose.ui.graphics.Color.White
                                    ) else listOf(
                                        androidx.compose.ui.graphics.Color.White,
                                        androidx.compose.ui.graphics.Color(0xFFF1F6FD)
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = "ملف طالب", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                saved.studentName.ifBlank { "طالب بدون اسم" },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                listOf(saved.educationTrack, saved.institutionName.ifBlank { saved.schoolName }, saved.grade.ifBlank { saved.level })
                                    .filter(String::isNotBlank).joinToString(" • ").ifBlank { "لم يكتمل المسار الدراسي" },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        if (isCurrentProfile) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "الملف الحالي", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                                Text("الحالي", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            OutlinedButton(onClick = { onSwitchProfile(saved.studentId) }) {
                                Text("تبديل")
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    isAddingStudentProfile = true
                    questionIndex = 0
                    stableStudentId = UUID.randomUUID().toString()
                    name = ""; age = ""; track = ""; region = ""; system = ""; institutionId = ""; institution = ""
                    school = ""; college = ""; department = ""; program = ""; grade = ""; level = ""; semester = ""; year = ""
                    validationMessage = ""; backupText = ""; backupMessage = ""; backupPassphrase = ""; companionGender = "female"; institutionSearchQuery = ""; instituteSearchQuery = ""; schoolSearchQuery = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("إضافة ملف طالب جديد") }
        }
        if (profile.profileUpdatedAtEpochMillis > 0L) {
            val updatedAt = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date(profile.profileUpdatedAtEpochMillis))
            Text("آخر تحديث للملف: $updatedAt", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        }
        Text("سنخصص التطبيق حسب بياناتك، ولن نعرض محتوى خارج مسارك الدراسي.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        if (profile.studentId.isNotBlank() && stableStudentId == profile.studentId) {
        StudySectionTitle("النسخ الاحتياطي للملف")
        Text(
            "تُشفّر النسخة بكلمة مرور تختارها. استخدم كلمة مرور قوية واحفظها في مكان منفصل؛ لا يمكن استعادة النسخة دونها.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
        )
        OutlinedTextField(
            value = backupPassphrase,
            onValueChange = { backupPassphrase = it; backupMessage = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("كلمة مرور النسخة (10 أحرف على الأقل)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF648FD0),
                unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFC8D9EE),
                focusedLabelColor = androidx.compose.ui.graphics.Color(0xFF315F9B),
                cursorColor = androidx.compose.ui.graphics.Color(0xFF315F9B)
            )
        )
        OutlinedTextField(
            value = backupText,
            onValueChange = { backupText = it; backupMessage = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("رمز النسخة الاحتياطية") },
            minLines = 3,
            maxLines = 6,
            shape = MaterialTheme.shapes.small
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (backupPassphrase.length < 10) {
                        backupMessage = "اكتب كلمة مرور لا تقل عن 10 أحرف."
                    } else {
                        backupText = StudentProfileBackupCodec.encode(profile, backupPassphrase.toCharArray())
                        backupPassphrase = ""
                        backupMessage = "تم إنشاء نسخة مشفرة. انسخ النص واحفظ كلمة المرور بشكل منفصل."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = androidx.compose.ui.graphics.Color(0xFF315F9B)),
                border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFF9DBCE3))
            ) { Text("إنشاء نسخة", fontWeight = FontWeight.Bold) }
            Button(
                onClick = {
                    val restored = if (backupPassphrase.length < 10) null else StudentProfileBackupCodec.decode(backupText, backupPassphrase.toCharArray())
                    backupPassphrase = ""
                    val identityError = restored?.let {
                        StudentRegistrationValidator.validateIdentity(it.studentName, it.studentAge, it.educationTrack)
                    }
                    val valid = restored != null && identityError == null &&
                        StudentExperiencePolicy.resolve(restored).isConfigured
                    if (valid && restored != null) {
                        onSave(restored)
                        backupMessage = "تم التحقق من النسخة وبدء استعادة الملف."
                    } else {
                        backupMessage = identityError ?: "تعذر فك النسخة. تحقق من النص وكلمة المرور والمسار الدراسي."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF477FC2),
                    contentColor = androidx.compose.ui.graphics.Color.White
                )
            ) { Text("استعادة النسخة", fontWeight = FontWeight.Bold) }
        }
        if (backupMessage.isNotBlank()) {
            Text(
                backupMessage,
                color = if (backupMessage.startsWith("تم")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
            )
        }
        }
        }
        val questionKeys = StudentRegistrationFlowPolicy.questionKeys(track)
        if (questionIndex > questionKeys.lastIndex) questionIndex = questionKeys.lastIndex.coerceAtLeast(0)
        val currentQuestion = questionKeys[questionIndex]
        val questionNumber = questionIndex + 1
        val questionTitle = when (currentQuestion) {
            "companion" -> "اختر شخصيتك"
            "name" -> "ما اسمك؟"
            "age" -> "كم عمرك؟"
            "track" -> "ما نوع تعليمك؟"
            "region" -> "في أي محافظة تدرس؟"
            "system" -> "أي نظام دراسي تتبع؟"
            "school" -> "ما اسم مدرستك؟"
            "grade" -> "في أي صف تدرس؟"
            "universitySearch" -> "ابحث عن جامعتك"
            "instituteSearch" -> "ابحث عن معهدك"
            "institution" -> if (isInstitute) "ما اسم المعهد؟" else "ما اسم الجامعة أو الكلية؟"
            "college" -> "في أي كلية تدرس؟"
            "department" -> "ما القسم الذي تنتمي إليه؟"
            "program" -> if (isInstitute) "ما برنامجك التدريبي؟" else "ما تخصصك؟"
            "level" -> "ما مستواك الدراسي؟"
            "semester" -> "في أي فصل دراسي أنت؟"
            "year" -> "ما سنتك الأكاديمية؟"
            "review" -> "ملفي الشخصي"
            else -> "راجع بياناتك الدراسية"
        }
        val questionSubtitle = when (currentQuestion) {
            "companion" -> "اختر الرفيق الذي سيرافقك في رحلتك الدراسية."
            "name" -> "نريد أن نناديك باسمك ونرحب بك."
            "age" -> "سنضبط شكل الواجهة وطريقة الشرح بما يناسب عمرك."
            "track" -> "اختر المسار الذي تدرسه حتى نعرض لك المحتوى المناسب."
            "region" -> "سنستخدمها لتحديد المنهج والموارد الأقرب إلى منطقتك."
            "system" -> "نحتاج معرفة المنهج حتى لا تختلط عليك الكتب والمقررات."
            "school" -> "اكتب اسم المدرسة أو اخترها من النتائج المقترحة."
            "grade" -> "سنخصص الكتب والاختبارات حسب صفك الدراسي."
            "universitySearch" -> "اكتب جزءاً من الاسم للبحث في دليل الجامعات والكليات."
            "instituteSearch" -> "اكتب اسم المعهد للعثور عليه في دليل المؤسسات التدريبية."
            "institution" -> "يمكنك اختيار اسم من الدليل أو كتابته بنفسك."
            "college" -> "اختر كليتك من القائمة أو أدخل اسمها."
            "department" -> "اكتب القسم أو اختره إذا كان متاحاً."
            "program" -> "أدخل التخصص أو البرنامج الذي تدرسه."
            "level" -> "حدد مستواك الحالي."
            "semester" -> "حدد الفصل الدراسي الحالي."
            "year" -> "اكتب السنة الأكاديمية الحالية."
            "review" -> ""
            else -> "تأكد من صحة البيانات قبل حفظ ملفك."
        }
        val questionIcon = when (currentQuestion) {
            "companion" -> Icons.Filled.AutoAwesome
            "name" -> Icons.Filled.Person
            "age" -> Icons.Filled.Cake
            "track", "college" -> Icons.Filled.School
            "region" -> Icons.Filled.Place
            "system", "school" -> Icons.Filled.AccountBalance
            "grade", "level" -> Icons.Filled.MenuBook
            "universitySearch", "instituteSearch", "institution" -> Icons.Filled.Business
            "department", "program" -> Icons.Filled.Science
            "semester", "year" -> Icons.Filled.CalendarToday
            else -> Icons.Filled.AutoAwesome
        }
        val progress = (questionNumber.toFloat() / questionKeys.size.toFloat()).coerceIn(0f, 1f)
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = 116.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFF0754B8),
                                androidx.compose.ui.graphics.Color(0xFF1688E8),
                                androidx.compose.ui.graphics.Color(0xFF75D6F2)
                            )
                        ),
                        shape = GenericShape { size, _ ->
                            androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width, size.height * 0.78f)
                                quadraticTo(size.width * 0.73f, size.height * 1.08f, size.width * 0.5f, size.height * 0.88f)
                                quadraticTo(size.width * 0.27f, size.height * 0.68f, 0f, size.height * 0.86f)
                                close()
                            }
                        }
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(
                        questionTitle,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 25.sp,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            AnimatedContent(
                targetState = currentQuestion,
                transitionSpec = {
                    val enterOffset: (Int) -> Int = { width -> if (questionDirection > 0) -width / 3 else width / 3 }
                    val exitOffset: (Int) -> Int = { width -> if (questionDirection > 0) width / 4 else -width / 4 }
                    (slideInHorizontally(animationSpec = tween(300), initialOffsetX = enterOffset) + fadeIn(tween(250))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(220), targetOffsetX = exitOffset) + fadeOut(tween(180)))
                },
                label = "registration-question-transition"
            ) { key ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (key) {
                        "companion" -> {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    Triple("female", "فتاة", R.drawable.companion_girl),
                                    Triple("male", "صبي", R.drawable.companion_boy)
                                ).forEach { (gender, label, portrait) ->
                                    val selected = companionGender == gender
                                    Card(
                                        modifier = Modifier.weight(1f).height(268.dp).clickable { companionGender = gender },
                                        shape = RoundedCornerShape(25.dp),
                                        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) androidx.compose.ui.graphics.Color(0xFFD7B95F)
                                            else androidx.compose.ui.graphics.Color(0xFFB8DDF5)
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 5.dp else 2.dp)
                                    ) {
                                        Column(
                                            Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.White),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                Modifier.fillMaxWidth().weight(1f)
                                                    .background(androidx.compose.ui.graphics.Color(0xFFEAF5FF)),
                                                contentAlignment = Alignment.BottomCenter
                                            ) {
                                                Image(
                                                    painter = painterResource(id = portrait),
                                                    contentDescription = label,
                                                    modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                                                    contentScale = ContentScale.Fit,
                                                    alignment = Alignment.BottomCenter
                                                )
                                            }
                                            Text(
                                                label,
                                                modifier = Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Color.White).padding(vertical = 13.dp),
                                                color = androidx.compose.ui.graphics.Color(0xFF173F78),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "name" -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CompanionAvatar(
                                    stage = com.studymaster.ai.learning.CompanionStage.HATCHLING,
                                    gender = if (companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                                    size = 104.dp,
                                    motionEnabled = true,
                                    mood = CompanionMood.FRIENDLY
                                )
                                ProfileField("اسم الطالب", name) { name = it }
                            }
                        }
                        "age" -> ProfileField("العمر بالأرقام", age, keyboardType = KeyboardType.Number) { age = normalizeStudentAgeInput(it) }
                        "track" -> ProfileChoiceField("نوع التعليم", track, listOf("مدرسي", "جامعي", "معهد")) {
                            if (it != track) {
                                track = it; validationMessage = ""; questionDirection = 1; questionIndex = 3
                                region = ""; system = ""; institutionSearchQuery = ""; instituteSearchQuery = ""; schoolSearchQuery = ""
                                school = ""; grade = ""; institutionId = ""; institution = ""; college = ""; department = ""
                                program = ""; level = ""; semester = ""; year = ""
                            }
                        }
                        "region" -> ProfileChoiceField("المحافظة أو المنطقة", region, YemenEducationCatalog.governorates) { region = it }
                        "system" -> ProfileChoiceField("النظام المدرسي", system, listOf("صنعاء", "عدن")) { system = it }
                        "school" -> {
                            ProfileField("اسم المدرسة", school) { school = it }
                            val matches = schoolMatches
                            if (matches.isNotEmpty()) ProfileChoiceField("مدارس مقترحة", school, matches.map { it.nameAr }) { school = it }
                        }
                        "grade" -> ProfileChoiceField("الصف الدراسي", grade, YemenEducationCatalog.schoolGrades) { grade = it }
                        "universitySearch" -> {
                            ProfileField("ابحث عن الجامعة أو الكلية", institutionSearchQuery) { institutionSearchQuery = it }
                            val matches = universityMatches
                            if (matches.isNotEmpty()) ProfileChoiceField("نتائج الدليل", institution, matches.distinctBy { it.id }.map { it.nameAr } + "مؤسسة أخرى (إدخال يدوي)") { selected ->
                                if (selected == "مؤسسة أخرى (إدخال يدوي)") { institution = ""; institutionId = "" }
                                else { institution = selected; institutionId = YemenEducationCatalog.canonicalInstitutionId(selected).orEmpty() }
                                college = ""; department = ""; program = ""
                            }
                        }
                        "instituteSearch" -> {
                            ProfileField("ابحث عن المعهد", instituteSearchQuery) { instituteSearchQuery = it }
                            val matches = instituteMatches
                            if (matches.isNotEmpty()) ProfileChoiceField("نتائج دليل المعاهد", institution, matches.map { it.nameAr } + "معهد آخر (إدخال يدوي)") { selected ->
                                if (selected == "معهد آخر (إدخال يدوي)") { institution = ""; institutionId = "" }
                                else { institution = selected; institutionId = YemenEducationCatalog.canonicalInstitutionId(selected).orEmpty() }
                                program = ""; level = ""; semester = ""; year = ""
                            }
                        }
                        "institution" -> {
                            ProfileField("اسم المؤسسة التعليمية", institution) {
                                institution = it
                                institutionId = YemenEducationCatalog.canonicalInstitutionId(it)
                                    ?: if (isInstitute) YemenEducationCatalog.provisionalInstituteId(it) else YemenEducationCatalog.provisionalHigherEducationId(it)
                            }
                            if (isInstitute) {
                                val matches = instituteMatches
                                if (matches.isNotEmpty()) ProfileChoiceField("معاهد مقترحة", institution, matches.map { it.nameAr }) {
                                    institution = it; institutionId = YemenEducationCatalog.canonicalInstitutionId(it).orEmpty()
                                }
                            }
                        }
                        "college" -> {
                            val options = YemenEducationCatalog.collegesFor(institutionId).map { it.nameAr }
                            if (options.isNotEmpty()) ProfileChoiceField("الكلية", college, options) { college = it; department = ""; program = "" }
                            else ProfileField("الكلية", college) { college = it }
                        }
                        "department" -> {
                            val options = YemenEducationCatalog.departmentsFor(institutionId, college)
                            if (options.isNotEmpty()) ProfileChoiceField("القسم", department, options) { department = it; program = "" }
                            else ProfileField("القسم", department) { department = it }
                        }
                        "program" -> {
                            val options = YemenEducationCatalog.programsFor(institutionId, college, department)
                            if (options.isNotEmpty() && isUniversity) ProfileChoiceField("التخصص", program, options) { program = it }
                            else ProfileField(if (isInstitute) "البرنامج التدريبي" else "التخصص", program) { program = it }
                        }
                        "level" -> ProfileChoiceField("المستوى الدراسي", level, if (isInstitute) YemenEducationCatalog.instituteLevels else YemenEducationCatalog.universityLevels) { level = it }
                        "semester" -> ProfileChoiceField("الفصل الدراسي", semester, YemenEducationCatalog.semesters) { semester = it }
                        "year" -> ProfileField("السنة الأكاديمية", year) { year = it }
                        "review" -> {
                            val candidate = buildCandidate()
                            val stageValue = when (candidate.educationTrack) {
                                "مدرسي" -> candidate.grade.ifBlank { candidate.educationTrack }
                                "جامعي" -> listOf(candidate.college, candidate.program, candidate.level)
                                    .filter { it.isNotBlank() }.joinToString(" • ").ifBlank { candidate.educationTrack }
                                "معهد" -> listOf(candidate.program, candidate.level)
                                    .filter { it.isNotBlank() }.joinToString(" • ").ifBlank { candidate.educationTrack }
                                else -> candidate.educationTrack
                            }
                            val subjectValue = when (candidate.educationTrack) {
                                "جامعي", "معهد" -> candidate.program.ifBlank { candidate.department }.ifBlank { "تُحدد لاحقًا" }
                                else -> "تُحدد حسب المنهج"
                            }
                            ProfileConfirmationCard(
                                studentName = candidate.studentName,
                                studentAge = candidate.studentAge,
                                stage = stageValue,
                                subject = subjectValue,
                                companionGender = candidate.companionGender
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentQuestion != "review") OutlinedButton(
                    onClick = { if (questionIndex > 0) { questionDirection = -1; questionIndex = StudentRegistrationFlowPolicy.previousIndex(questionIndex, questionKeys.size); validationMessage = "" } },
                    enabled = questionIndex > 0,
                    modifier = Modifier.weight(1f).padding(end = 6.dp).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = androidx.compose.foundation.BorderStroke(1.3.dp, androidx.compose.ui.graphics.Color(0xFFB8DDF5)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = androidx.compose.ui.graphics.Color(0xFF173F78),
                        disabledContentColor = androidx.compose.ui.graphics.Color(0xFF9DB5CA)
                    )
                ) { Text("السابق", fontWeight = FontWeight.ExtraBold) }
                Button(
                    onClick = {
                        validationMessage = when (currentQuestion) {
                            "track" -> StudentRegistrationValidator.validateIdentity(name, age, track).orEmpty()
                            "review" -> pathError(buildCandidate())
                            else -> ""
                        }
                        if (validationMessage.isBlank()) {
                            if (currentQuestion == "review") {
                                onSave(buildCandidate())
                                isEditingProfile = false
                                isAddingStudentProfile = false
                            } else {
                                questionDirection = 1
                                questionIndex = StudentRegistrationFlowPolicy.nextIndex(questionIndex, questionKeys.size)
                            }
                        }
                    },
                    modifier = (if (currentQuestion == "review" || questionIndex == 0) Modifier.fillMaxWidth() else Modifier.weight(1f).padding(start = 6.dp)).heightIn(min = 54.dp),
                    shape = RoundedCornerShape(26.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF0754B8),
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    if (currentQuestion == "review") {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                            Text("تم التأكيد", fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("التالي", fontWeight = FontWeight.ExtraBold)
                            Icon(Icons.Filled.ChevronLeft, contentDescription = null, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            if (validationMessage.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFFFF5F3),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, androidx.compose.ui.graphics.Color(0xFFE8B8B2)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = "تنبيه",
                            tint = androidx.compose.ui.graphics.Color(0xFFB65B55),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            validationMessage,
                            modifier = Modifier.weight(1f),
                            color = androidx.compose.ui.graphics.Color(0xFF8F4542),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}



@Composable
private fun StudyScreenTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(width = 5.dp, height = 29.dp),
            color = MaterialTheme.colorScheme.tertiary,
            shape = RoundedCornerShape(50)
        ) {}
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 21.sp
        )
    }
}

@Composable
private fun StudySectionTitle(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(
            modifier = Modifier.size(width = 4.dp, height = 24.dp),
            color = MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(50)
        ) {}
        Text(
            text = title,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StudyTextField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        modifier = Modifier.fillMaxWidth().heightIn(min = LocalStudentAgeUiProfile.current.minimumControlHeightDp.dp),
        singleLine = true,
        shape = RoundedCornerShape(19.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF0754B8),
            unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFB8DDF5),
            focusedLabelColor = androidx.compose.ui.graphics.Color(0xFF0754B8),
            unfocusedLabelColor = androidx.compose.ui.graphics.Color(0xFF6483A5),
            cursorColor = androidx.compose.ui.graphics.Color(0xFF0754B8),
            focusedTextColor = androidx.compose.ui.graphics.Color(0xFF173F78),
            unfocusedTextColor = androidx.compose.ui.graphics.Color(0xFF173F78),
            focusedContainerColor = androidx.compose.ui.graphics.Color.White,
            unfocusedContainerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.94f)
        )
    )
}

@Composable
private fun ProfileChoiceField(label: String, value: String, options: List<String>, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val navy = MaterialTheme.colorScheme.onSurface
    val blue = MaterialTheme.colorScheme.primary
    val sky = MaterialTheme.colorScheme.outlineVariant
    val gold = MaterialTheme.colorScheme.secondary
    ProfileQuestionPanel(label = label, hint = "اختر من الخيارات أو اكتب إجابتك بنفسك.") {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اكتب $label") },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = blue,
                unfocusedBorderColor = sky,
                focusedLabelColor = blue,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = blue,
                focusedTextColor = navy,
                unfocusedTextColor = navy,
                focusedContainerColor = androidx.compose.ui.graphics.Color.White,
                unfocusedContainerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
            )
        )
        Box {
            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = LocalStudentAgeUiProfile.current.minimumControlHeightDp.dp)
                    .clickable { expanded = true },
                shape = RoundedCornerShape(19.dp),
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.94f),
                border = androidx.compose.foundation.BorderStroke(1.4.dp, if (value.isNotBlank()) gold else sky),
                shadowElevation = 2.dp
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, sky)
                    ) {
                        Icon(
                            if (value.isNotBlank()) Icons.Filled.CheckCircle else Icons.Filled.ListAlt,
                            contentDescription = null,
                            tint = if (value.isNotBlank()) blue else navy,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (value.isBlank()) "الخيارات المقترحة" else value,
                            color = navy,
                            fontWeight = if (value.isBlank()) FontWeight.Medium else FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            if (value.isBlank()) "اضغط لعرض الاختيارات المتاحة" else "اضغط لتغيير الاختيار",
                            color = androidx.compose.ui.graphics.Color(0xFF6483A5),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Icon(Icons.Filled.ExpandMore, contentDescription = "عرض الخيارات", tint = blue)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.background(androidx.compose.ui.graphics.Color.White)
            ) {
                options.forEach { option ->
                    val selected = option == value
                    DropdownMenuItem(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            .background(
                                if (selected) androidx.compose.ui.graphics.Color(0xFFEAF5FF)
                                else androidx.compose.ui.graphics.Color.White,
                                RoundedCornerShape(12.dp)
                            ),
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Text(
                                    option,
                                    modifier = Modifier.weight(1f),
                                    color = navy,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                if (selected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "الخيار المحدد", tint = blue, modifier = Modifier.size(19.dp))
                                }
                            }
                        },
                        onClick = { onChange(option); expanded = false }
                    )
                }
            }
        }
    }
}
@Composable
private fun ProfileField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    ProfileQuestionPanel(label = label, hint = "اكتب إجابتك في المساحة أدناه.") {
        StudyTextField(label, value, keyboardType, onChange)
    }
}

@Composable
private fun ProfileQuestionPanel(
    label: String,
    hint: String = "اختر الإجابة المناسبة، ويمكنك الكتابة عندما تحتاج.",
    content: @Composable ColumnScope.() -> Unit
) {
    val illustration = when {
        label.contains("اسم") -> Icons.Filled.Person
        label.contains("عمر") -> Icons.Filled.Cake
        label.contains("محافظ") || label.contains("منطقة") -> Icons.Filled.Place
        label.contains("نظام") || label.contains("مدرسة") -> Icons.Filled.AccountBalance
        label.contains("جامعة") || label.contains("كلية") -> Icons.Filled.School
        label.contains("قسم") || label.contains("تخصص") || label.contains("برنامج") -> Icons.Filled.Science
        label.contains("صف") || label.contains("مستوى") || label.contains("فصل") -> Icons.Filled.MenuBook
        label.contains("سنة") -> Icons.Filled.CalendarToday
        else -> Icons.Filled.AutoAwesome
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, androidx.compose.ui.graphics.Color(0xFFD7EAF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(androidx.compose.ui.graphics.Color.White, androidx.compose.ui.graphics.Color(0xFFF4FAFF))
                    )
                )
                .padding(horizontal = 17.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(76.dp),
                shape = RoundedCornerShape(24.dp),
                color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                border = androidx.compose.foundation.BorderStroke(1.3.dp, androidx.compose.ui.graphics.Color(0xFFD7B95F)),
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = illustration,
                        contentDescription = label,
                        tint = androidx.compose.ui.graphics.Color(0xFF0754B8),
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Text(
                label,
                color = androidx.compose.ui.graphics.Color(0xFF173F78),
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                hint,
                color = androidx.compose.ui.graphics.Color(0xFF6483A5),
                style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            content()
        }
    }
}

@Composable
private fun ProfileConfirmationCard(
    studentName: String,
    studentAge: String,
    stage: String,
    subject: String,
    companionGender: String
) {
    val primaryBlue = androidx.compose.ui.graphics.Color(0xFF0754B8)
    val darkBlue = androidx.compose.ui.graphics.Color(0xFF173F78)
    val girlSelected = companionGender != "male"
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFF7FBFF)),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD7EAF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Box(
                modifier = Modifier.size(126.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(100.dp),
                    color = androidx.compose.ui.graphics.Color(0xFFEAF5FF),
                    border = androidx.compose.foundation.BorderStroke(3.dp, primaryBlue)
                ) {
                    Image(
                        painter = painterResource(
                            id = if (girlSelected) R.drawable.companion_girl else R.drawable.companion_boy
                        ),
                        contentDescription = if (girlSelected) "شخصية الفتاة المختارة" else "شخصية الصبي المختارة",
                        modifier = Modifier.fillMaxSize().padding(5.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).size(34.dp),
                    shape = RoundedCornerShape(100.dp),
                    color = androidx.compose.ui.graphics.Color(0xFF20A66A),
                    border = androidx.compose.foundation.BorderStroke(2.dp, androidx.compose.ui.graphics.Color.White),
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "تم التحقق",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                val rows = listOf(
                    "الاسم" to studentName.ifBlank { "—" },
                    "العمر" to studentAge.takeIf { it.isNotBlank() }?.let { "$it سنة" }.orEmpty().ifBlank { "—" },
                    "المرحلة" to stage.ifBlank { "—" },
                    "المادة" to subject.ifBlank { "—" }
                )
                rows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            label,
                            modifier = Modifier.weight(0.78f),
                            color = darkBlue,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Surface(
                            modifier = Modifier.weight(1.55f).heightIn(min = 44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = androidx.compose.ui.graphics.Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD9EAF7))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    value,
                                    color = darkBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegistrationReviewCard(
    studentName: String,
    details: List<Pair<String, String>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFFEAF5FF)),
        border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFB8DDF5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFD7B95F))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF0754B8),
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "ملفك الدراسي",
                        color = androidx.compose.ui.graphics.Color(0xFF6483A5),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        studentName,
                        color = androidx.compose.ui.graphics.Color(0xFF173F78),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
            HorizontalDivider(color = androidx.compose.ui.graphics.Color(0xFFB8DDF5))
            details.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        item.first,
                        modifier = Modifier.weight(0.9f),
                        color = androidx.compose.ui.graphics.Color(0xFF6483A5),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        item.second,
                        modifier = Modifier.weight(1.3f),
                        color = androidx.compose.ui.graphics.Color(0xFF173F78),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (index != details.lastIndex) {
                    HorizontalDivider(color = androidx.compose.ui.graphics.Color(0xFFD6EAF8))
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SettingsOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            trailing()
        }
    }
}

private fun CompanionIntroductionDialog(
    profile: StudentStudyProfile,
    onDismiss: () -> Unit
) {
    val companionName = if (profile.companionGender == "male") "ساحر النجوم" else "ساحرة القمر"
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompanionAvatar(
                    stage = com.studymaster.ai.learning.CompanionStage.HATCHLING,
                    gender = if (profile.companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                    size = 112.dp,
                    motionEnabled = true
                )
                Text(
                    "مرحباً " + profile.studentName.ifBlank { "يا صديقي" } + "!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "أنا " + companionName + "، رفيقك الخيالي في STUDY MASTER AI. سأرافقك في رحلتك، وأساعدك على تنظيم مذاكرتك، وأشجعك عندما تتعب، وأحتفل معك بكل تقدم تحققه.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "لا نحتاج إلى الكمال؛ نحتاج إلى خطوة صغيرة كل يوم. هيا نصنع مستقبلاً رائعاً بالمثابرة!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("لنبدأ رحلتنا!")
                }
            }
        }
    }
}


@Composable
private fun AppReviewPromptDialog(
    onLater: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onLater,
        title = { Text("الرجاء تقييم التطبيق", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("رأيك يساعدنا على تحسين تجربتك التعليمية. كيف تقيّم التطبيق؟")
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    (1..5).forEach { value ->
                        IconButton(onClick = { rating = value }) {
                            Icon(
                                imageVector = if (value <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = "$value نجوم",
                                tint = if (value <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it.take(1000) },
                    label = { Text("ملاحظاتك (اختياري)") },
                    placeholder = { Text("ما الذي أعجبك؟ وما الذي تريد تحسينه؟") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (rating > 0) onSubmit(rating, feedback.trim()) }, enabled = rating > 0) {
                Text("إرسال التقييم والملاحظات")
            }
        },
        dismissButton = { TextButton(onClick = onLater) { Text("لاحقاً") } }
    )
}


@Composable
private fun StudyMasterSplashOverlay() {
    StudyMasterSplashDesign()
}
