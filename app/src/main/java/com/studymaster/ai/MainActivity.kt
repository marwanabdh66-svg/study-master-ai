package com.studymaster.ai

import android.os.Bundle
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
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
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
import com.studymaster.ai.data.local.StudyTaskEntity
import com.studymaster.ai.data.local.StudyTaskRepository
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
import com.studymaster.ai.learning.PdfInteractiveBookReader
import com.studymaster.ai.learning.ChemistryBiologyLab
import com.studymaster.ai.learning.UniversalLabWorkbench
import com.studymaster.ai.learning.InteractiveLesson
import com.studymaster.ai.learning.LessonStep
import com.studymaster.ai.learning.LessonProgress
import com.studymaster.ai.learning.HomeworkImageDescriptor
import com.studymaster.ai.learning.HomeworkImageIntakePolicy
import com.studymaster.ai.learning.ArabicSpeechController
import com.studymaster.ai.learning.StudyReminderCard
import com.studymaster.ai.learning.QuizQuestion
import com.studymaster.ai.learning.QuizAnswer
import com.studymaster.ai.learning.QuizScoring
import com.studymaster.ai.learning.StudyPlanner
import com.studymaster.ai.learning.StudyTask
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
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
        val database = StudyMasterDatabase.getInstance(applicationContext)
        val libraryRepository = StudyLibraryRepository(database.studyRecordDao())
        val resourceDownloadManager = ResourceDownloadManager(applicationContext)
        val taskRepository = StudyTaskRepository(database.studyTaskDao(), database)
        val quizAttemptRepository = com.studymaster.ai.data.local.QuizAttemptRepository(database.quizAttemptDao(), database)
        lifecycleScope.launch {
            val savedProfile = preferences.profile.first()
            val policy = StudentExperiencePolicy.resolve(savedProfile)
            withContext(Dispatchers.IO) {
                resourceDownloadManager.recoverInterruptedDownloads()
                if (policy.isConfigured) {
                    ResourceDownloadWork.cancelOutsideScope(applicationContext, policy.studentScopeId)
                    resourceDownloadManager.cancelDownloadsOutsideScope(policy)
                } else {
                    ResourceDownloadWork.cancelAll(applicationContext)
                    resourceDownloadManager.cancelAllOwnedDownloads()
                }
            }
        }
        setContent {
            val themeProfile by preferences.profile.collectAsState(initial = StudentStudyProfile())
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                StudyMasterTheme(studentAge = themeProfile.studentAge) {
                    StudyMasterApp(
                        preferences = preferences,
                        libraryRepository = libraryRepository,
                        resourceDownloadManager = resourceDownloadManager,
                        speechController = speechController,
                        taskRepository = taskRepository,
                        quizAttemptRepository = quizAttemptRepository,
                        onSaveTask = { task, policy -> lifecycleScope.launch { taskRepository.save(task, policy) } },
                        onCompleteTask = { taskId, policy -> lifecycleScope.launch {
                            taskRepository.setCompleted(taskId, policy, true, System.currentTimeMillis())
                            preferences.claimTaskCompanionExperience(taskId, policy.contentScope.studentId)
                        } },
                        onSaveProfile = { profile -> lifecycleScope.launch {
                            preferences.saveProfile(profile)
                            val policy = StudentExperiencePolicy.resolve(profile)
                            withContext(Dispatchers.IO) {
                                if (policy.isConfigured) {
                                    ResourceDownloadWork.cancelOutsideScope(applicationContext, policy.studentScopeId)
                                    resourceDownloadManager.cancelDownloadsOutsideScope(policy)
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
    taskRepository: StudyTaskRepository,
    quizAttemptRepository: com.studymaster.ai.data.local.QuizAttemptRepository,
    onSaveTask: (StudyTaskEntity, StudentExperiencePolicy) -> Unit,
    onCompleteTask: (String, StudentExperiencePolicy) -> Unit,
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
    var showCompanionIntroduction by remember { mutableStateOf(false) }
    var showAppReviewPrompt by remember { mutableStateOf(false) }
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
            2 to MainTab("المواد", Icons.Filled.Book),
            3 to MainTab("الاختبارات", Icons.Filled.CheckCircle),
        )
    }
    val canShowPracticeQuiz = remember(experiencePolicy.showSchoolFields, profile.grade) {
        experiencePolicy.showSchoolFields && profile.grade in YemenEducationCatalog.primaryGrades
    }
    val visibleTabs = remember(experiencePolicy.isConfigured, canShowPracticeQuiz, allTabs) { when {
        !experiencePolicy.isConfigured -> emptyList()
        canShowPracticeQuiz -> allTabs
        else -> allTabs.filter { it.first != 3 }
    } }
    var selectedDestination by remember { mutableIntStateOf(if (experiencePolicy.isConfigured) 0 else 4) }
    var navigationDirection by remember { mutableIntStateOf(1) }
    LaunchedEffect(experiencePolicy.isConfigured) {
        selectedDestination = if (experiencePolicy.isConfigured) 0 else 4
    }
    LaunchedEffect(experiencePolicy.studentScopeId, canShowPracticeQuiz) {
        if (selectedDestination == 3 && !canShowPracticeQuiz) selectedDestination = 0
    }
    CompositionLocalProvider(LocalStudentAgeUiProfile provides ageUiProfile) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 3.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            navigationDirection = if (selectedDestination < 4) 1 else -1
                            selectedDestination = 4
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selectedDestination == 4) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selectedDestination == 4) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = "فتح حسابي",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(23.dp)
                            )
                            Text(
                                text = profile.studentName.ifBlank { "حسابي" }.take(13),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                            )
                            Icon(
                                Icons.Filled.ExpandMore,
                                contentDescription = "الملف الشخصي",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            "STUDY MASTER AI",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "رحلتك التعليمية الذكية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    Image(
                        painter = painterResource(id = R.drawable.study_master_logo),
                        contentDescription = "شعار STUDY MASTER AI",
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (experiencePolicy.isConfigured) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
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
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                ),
                                shadowElevation = if (selected) 5.dp else 1.dp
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
                                            tint = if (active) MaterialTheme.colorScheme.primary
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
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    }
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
                    ProfileScreen(profile, onSaveProfile, savedProfiles, switchStudentProfile)
                } else when (destination) {
                    0 -> HomeScreen(preferences, profile, experiencePolicy, taskRepository, speechController, onSaveTask, onCompleteTask, onGainExperience) { selectedDestination = 4 }
                    1 -> TeacherScreen(profile, speechController)
                    2 -> CoursesScreen(profile, libraryRepository, resourceDownloadManager)
                    3 -> if (canShowPracticeQuiz) QuizScreen(experiencePolicy, quizAttemptRepository)
                        else HomeScreen(preferences, profile, experiencePolicy, taskRepository, speechController, onSaveTask, onCompleteTask, onGainExperience) { selectedDestination = 4 }
                    else -> ProfileScreen(profile, onSaveProfile, savedProfiles, switchStudentProfile)
                }
            }
            }
            if (experiencePolicy.isConfigured) {
                CompanionRoamingOverlay(
                    profile = profile,
                    selectedDestination = selectedDestination,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
private fun HomeScreen(
    preferences: StudentPreferences,
    profile: StudentStudyProfile,
    policy: StudentExperiencePolicy,
    taskRepository: StudyTaskRepository,
    speechController: ArabicSpeechController,
    onSaveTask: (StudyTaskEntity, StudentExperiencePolicy) -> Unit,
    onCompleteTask: (String, StudentExperiencePolicy) -> Unit,
    onGainExperience: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    val studentScopeId = policy.studentScopeId
    val tasksFlow = remember(taskRepository, studentScopeId) { taskRepository.observeAll(policy) }
    val tasks by tasksFlow.collectAsState(initial = emptyList())
    val dailyStreak by preferences.companionStreak(profile.studentId).collectAsState(initial = 0)
    val bestDailyStreak by preferences.bestCompanionStreak(profile.studentId).collectAsState(initial = 0)
    var taskTitle by remember { mutableStateOf("") }
    var taskSubject by remember { mutableStateOf("") }
    var taskMinutes by remember { mutableStateOf("30") }
    var dailyPlan by remember { mutableStateOf("") }
    val companion = CompanionProgression.fromExperience(profile.companionExperience)
    val agePresentation = StudentAgePresentationResolver.resolve(profile.studentAge)
    var companionGreetingIndex by remember(profile.studentId) { mutableIntStateOf(0) }
    var dialogueTopic by remember(profile.studentId) { mutableStateOf<CompanionDialogueTopic?>(null) }
    var dialogueSpeechMessage by remember(profile.studentId) { mutableStateOf("") }
    val companionGreetings = listOf(
        "أنا رفيقك في رحلة التعلم، هيا نبدأ!",
        "كل خطوة صغيرة تقربك من هدفك.",
        "أنا فخور باستمرارك، واصل التقدم!",
        "اختر مهمة دراسية وسننجزها معاً."
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompanionAvatar(
                        stage = companion.stage,
                        gender = if (profile.companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                        size = 43.dp,
                        motionEnabled = true
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    agePresentation.greeting + " " + profile.studentName,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    agePresentation.learningHint,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(15.dp))
                        Text(dailyStreak.toString(), color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("أيام متتالية", color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.labelSmall)
                    Text(
                        "أفضل إنجاز: $bestDailyStreak",
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AgeIllustration(
                    style = agePresentation.illustrationStyle,
                    emoji = agePresentation.heroEmoji,
                    modifier = Modifier.size(76.dp)
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("رحلتك التعليمية تبدأ من هنا", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    Text(profile.institutionName.ifBlank { "جهّز مسارك الدراسي" }, color = MaterialTheme.colorScheme.onPrimary, fontSize = (20f * LocalStudentAgeUiProfile.current.headingTextScale).sp, fontWeight = FontWeight.Bold)
                    Text("مساحة تعلم تناسب عمرك ومرحلتك الدراسية.", color = MaterialTheme.colorScheme.inverseOnSurface, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                    Button(shape = MaterialTheme.shapes.medium, onClick = onOpenProfile, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                        Text(if (profile.studentName.isBlank()) "إعداد ملفي الدراسي" else "تعديل ملفي الدراسي")
                    }
                }
            }
        }
        StudyReminderCard()
        StudyProgressCard(tasks)
        WeeklyStudyScheduleCard(tasks, policy)
        StudySectionTitle("مسارك الدراسي")
        val pathSummary = when (profile.educationTrack) {
            "مدرسي" -> listOf(profile.schoolName, profile.region, profile.schoolSystem, profile.grade)
                .filter { it.isNotBlank() }.joinToString(" • ")
            "جامعي" -> listOf(profile.institutionName, profile.college, profile.department, profile.program, profile.level, profile.semester)
                .filter { it.isNotBlank() }.joinToString(" • ")
            "معهد" -> listOf(profile.institutionName, profile.program, profile.level, profile.semester)
                .filter { it.isNotBlank() }.joinToString(" • ")
            else -> "أكمل بياناتك لعرض مسارك"
        }
        InfoCard(profile.educationTrack.ifBlank { "لم تحدد المرحلة التعليمية" }, pathSummary)
        Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(
                        onClick = { companionGreetingIndex = (companionGreetingIndex + 1) % companionGreetings.size },
                        modifier = Modifier.size(88.dp)
                    ) {
                        CompanionAvatar(
                            stage = companion.stage,
                            gender = if (profile.companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                            size = 80.dp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        StudySectionTitle((if (profile.companionGender == "male") "ساحر النجوم" else "ساحرة القمر") + " • " + companion.stage.titleAr)
                        Text("رفيقك يتطور مع تقدمك في التعلم", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                    }
                }
                Text(
                    companionGreetings[companionGreetingIndex],
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                Text("اضغط على الرفيق لتظهر لك رسالة تشجيع جديدة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                Text("تحدث مع رفيقك", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CompanionDialogueTopic.MOTIVATION to "شجّعني",
                        CompanionDialogueTopic.FOCUS to "ساعدني أركز"
                    ).forEach { (topic, label) ->
                        OutlinedButton(
                            onClick = { dialogueTopic = topic },
                            modifier = Modifier.weight(1f)
                        ) { Text(label, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp) }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CompanionDialogueTopic.STUDY_PLAN to "خطة مذاكرة",
                        CompanionDialogueTopic.CELEBRATION to "احتفل بإنجازي"
                    ).forEach { (topic, label) ->
                        OutlinedButton(
                            onClick = { dialogueTopic = topic },
                            modifier = Modifier.weight(1f)
                        ) { Text(label, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp) }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CompanionDialogueTopic.REVIEW_MISTAKES to "راجع أخطائي",
                        CompanionDialogueTopic.REST_BREAK to "أحتاج استراحة"
                    ).forEach { (topic, label) ->
                        OutlinedButton(
                            onClick = { dialogueTopic = topic },
                            modifier = Modifier.weight(1f)
                        ) { Text(label, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp) }
                    }
                }
                dialogueTopic?.let { topic ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val reply = CompanionDialogue.reply(
                                topic = topic,
                                studentName = profile.studentName,
                                completedTasks = tasks.count { it.isCompleted },
                                dailyStreak = dailyStreak
                            )
                            Text(
                                reply,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = {
                                    dialogueSpeechMessage = if (speechController.speakArabic(reply)) {
                                        "بدأ تشغيل الرد الصوتي."
                                    } else {
                                        "الصوت العربي غير جاهز على هذا الجهاز؛ يمكنك قراءة الرد."
                                    }
                                }) { Text("استمع إلى الرد") }
                                Text(
                                    dialogueSpeechMessage,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                )
                            }
                            TextButton(onClick = { dialogueTopic = null }) { Text("إغلاق") }
                        }
                    }
                }
                Text("نقاط التعلم: " + companion.experience.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                LinearProgressIndicator(
                    progress = { companion.progressToNext },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(companion.nextStage?.let { "المرحلة التالية: " + it.titleAr } ?: "وصلت إلى أعلى مرحلة حالياً", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                Button(shape = MaterialTheme.shapes.medium, onClick = { onGainExperience(profile.studentId) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Text("${agePresentation.rewardEmoji} مكافأة التعلم اليومية +10")
                }
                Text("تُمنح المكافأة مرة واحدة في اليوم على هذا الجهاز.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
                Text(
                    "🔥 سلسلة الالتزام: $dailyStreak يوم • أفضل سلسلة: $bestDailyStreak يوم",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp,
                    fontWeight = FontWeight.SemiBold
                )
                StudySectionTitle("إنجازاتي التعليمية")
                val achievements = StudyAchievementCatalog.evaluate(
                    completedTasks = tasks.count { it.isCompleted },
                    experience = profile.companionExperience,
                    completedSubjects = tasks.filter { it.isCompleted }
                        .map { it.subjectName.trim() }
                        .filter(String::isNotBlank)
                        .distinctBy { it.lowercase(Locale.ROOT) }
                        .size,
                    dailyStreak = dailyStreak
                )
                achievements.forEach { achievement ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (achievement.unlocked) "🏆" else "🎯",
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        achievement.titleAr,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                    )
                                    Text(
                                        achievement.descriptionAr,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                    )
                                }
                                Text(
                                    if (achievement.unlocked) "مكتمل" else "${achievement.progress}/${achievement.requirement}",
                                    color = if (achievement.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = (10f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { achievement.progress.toFloat() / achievement.requirement.toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (achievement.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
        StudySectionTitle("خطة مذاكرتي")
        StudyTextField("المهمة الدراسية", taskTitle) { taskTitle = it }
        StudyTextField("المادة", taskSubject) { taskSubject = it }
        StudyTextField("المدة بالدقائق", taskMinutes) { taskMinutes = it.filter(Char::isDigit) }
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            val duration = taskMinutes.toIntOrNull()?.coerceIn(5, 600) ?: 30
            if (taskTitle.isNotBlank() && taskSubject.isNotBlank()) {
                onSaveTask(StudyTaskEntity(UUID.randomUUID().toString(), taskTitle.trim(), taskSubject.trim(), duration, 3, null, false, System.currentTimeMillis(), studentScopeId), policy)
                taskTitle = ""
            }
        }, enabled = taskTitle.isNotBlank() && taskSubject.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("إضافة إلى خطة المذاكرة")
        }
        if (tasks.isEmpty()) {
            Text("لم تضف مهاماً بعد.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        } else {
            tasks.forEach { task ->
                InfoCard(task.title + " • " + task.subjectName,
                    task.estimatedMinutes.toString() + " دقيقة • " + if (task.isCompleted) "مكتملة" else "قيد التنفيذ")
                if (!task.isCompleted) TextButton(shape = MaterialTheme.shapes.small, onClick = { onCompleteTask(task.taskId, policy) }) { Text("تحديد كمكتملة") }
            }
            Button(shape = MaterialTheme.shapes.medium, onClick = {
                val plan = StudyPlanner.plan(
                    tasks.map { StudyTask(it.taskId, it.subjectName, it.estimatedMinutes, it.priority, it.dueAtEpochMillis, it.isCompleted) },
                    60
                )
                dailyPlan = if (plan.isEmpty()) "لا توجد مهام متبقية." else
                    plan.joinToString(" • ") { it.subjectName + ": " + it.allocatedMinutes + " دقيقة" }
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("أنشئ خطة 60 دقيقة")
            }
            if (dailyPlan.isNotBlank()) InfoCard("خطة اليوم المقترحة", dailyPlan)
        }
        StudySectionTitle("مكتبتك التعليمية")
        InfoCard("المقررات والكتب والمحاضرات", "ستظهر المصادر المرتبطة بمؤسستك وسنتك الدراسية بعد فهرستها والتحقق منها.")
        InfoCard("أدوات التعلم", "المعلم والمختبر وأدوات المذاكرة المتاحة لمسارك. ستظهر الاختبارات والمراجعة عند توفر محتوى موثق مناسب لمرحلتك.")
        Text("المحتوى غير المتحقق منه لن يُعرض على أنه رسمي أو مكتمل.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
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
    var resultText by remember { mutableStateOf("") }
    var resultFeedback by remember { mutableStateOf<List<String>>(emptyList()) }
    var remainingSeconds by remember { mutableIntStateOf(300) }
    var submitted by remember { mutableStateOf(false) }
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Quiz, contentDescription = "الاختبارات", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(27.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("الاختبارات والتقييم", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("اختبر فهمك وتابع تقدمك", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)) {
                        Text("${questions.size} أسئلة", modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium)
                    }
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)) {
                        Text(if (submitted) "تم التسليم" else "محاولة جارية", modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        StudySectionTitle("وقت الاختبار")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = if (remainingSeconds <= 60 && !submitted)
                    MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.secondaryContainer
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                (if (remainingSeconds <= 60 && !submitted) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary).copy(alpha = 0.22f)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        if (submitted) "انتهت المحاولة" else "الوقت المتبقي",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (submitted) "تم حفظ نتيجة هذه المحاولة" else "أجب بهدوء قبل انتهاء الوقت",
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (remainingSeconds <= 60 && !submitted)
                        MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        String.format(java.util.Locale.US, "%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            LinearProgressIndicator(
                progress = (remainingSeconds / 300f).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 16.dp).height(7.dp),
                color = if (remainingSeconds <= 60 && !submitted)
                    MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.58f)
            )
        }
        InfoCard(
            if (studentQuestions.isEmpty()) "تدريب عام تجريبي" else "بنكك الشخصي",
            if (studentQuestions.isEmpty()) "هذه أسئلة حسابية عامة للتجربة وليست منسوبة إلى منهج أو جامعة أو اختبار رسمي."
            else "تعرض هذه المحاولة الأسئلة التي أنشأتها أنت ضمن ملفك الدراسي. ليست أسئلة رسمية أو معتمدة من جهة تعليمية."
        )
        val answeredCount = answers.size.coerceAtMost(questions.size)
        val answeredProgress = if (questions.isEmpty()) 0f else answeredCount.toFloat() / questions.size.toFloat()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تقدم الإجابة", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("$answeredCount من ${questions.size}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(
                    progress = answeredProgress,
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    if (submitted) "اكتملت المحاولة، يمكنك مراجعة النتيجة والتفسير أدناه."
                    else "يُحدّث المؤشر تلقائياً كلما اخترت إجابة.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        questions.forEachIndexed { index, question ->
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Surface(modifier = Modifier.size(34.dp), shape = RoundedCornerShape(11.dp),
                            color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(contentAlignment = Alignment.Center) {
                                Text((index + 1).toString(), color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        Text("السؤال ${index + 1}", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (answers.containsKey(question.id)) "تمت الإجابة" else "اختر إجابة",
                            color = if (answers.containsKey(question.id)) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (answers.containsKey(question.id)) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Text(question.prompt, color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    question.options.forEachIndexed { optionIndex, option ->
                        val selected = answers[question.id] == optionIndex
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (!submitted && remainingSeconds > 0) {
                                    answers[question.id] = optionIndex
                                    resultText = ""
                                }
                            },
                            enabled = !submitted && remainingSeconds > 0,
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                            border = androidx.compose.foundation.BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                RadioButton(selected = selected, onClick = {
                                    if (!submitted && remainingSeconds > 0) {
                                        answers[question.id] = optionIndex
                                        resultText = ""
                                    }
                                }, enabled = !submitted && remainingSeconds > 0)
                                Text(option, modifier = Modifier.weight(1f),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface)
                                if (selected) Icon(Icons.Filled.CheckCircle, contentDescription = "الإجابة المختارة",
                                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
        Button(shape = MaterialTheme.shapes.medium, enabled = !submitted, onClick = {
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
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text(if (submitted) "انتهى الاختبار" else "إنهاء الاختبار وتصحيحه")
        }
        if (resultText.isNotBlank()) {
            InfoCard("نتيجة التدريب", resultText)
            resultFeedback.forEachIndexed { index, feedback -> InfoCard("مراجعة السؤال ${index + 1}", feedback) }
        }
        if (savedAttempts.isNotEmpty()) {
            StudySectionTitle("سجل محاولاتك المحفوظة")
            savedAttempts.take(5).forEach { attempt ->
                InfoCard("محاولة • " + attempt.percentage + "%", "الصحيح: ${attempt.correctAnswers} من ${attempt.totalQuestions} • التاريخ: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(attempt.submittedAtEpochMillis))}")
            }
        }
        InfoCard("اختبارات منهجك", "سيتم تفعيل الأسئلة المرتبطة بجامعتك أو نظامك المدرسي بعد إدخال مصادر موثقة ومراجعتها.")
    }
}

@Composable
private fun TeacherScreen(profile: StudentStudyProfile, speech: ArabicSpeechController) {
    var expression by remember { mutableStateOf("2 + 3 * 4") }
    var mathResult by remember { mutableStateOf("") }
    var mass by remember { mutableStateOf("100") }
    var volume by remember { mutableStateOf("20") }
    var scienceResult by remember { mutableStateOf("") }
    var circuitSwitchClosed by remember { mutableStateOf(false) }
    var circuitResistance by remember { mutableStateOf("6") }
    var circuitMessage by remember { mutableStateOf("") }
    var geometryWidth by remember { mutableStateOf("3") }
    var geometryHeight by remember { mutableStateOf("4") }
    var geometryMessage by remember { mutableStateOf("") }
    val practiceLesson = remember {
        InteractiveLesson(
            id = "embedded-circuit-intro",
            institutionId = profile.institutionId.ifBlank { "local-practice" },
            subjectId = "science-lab-practice",
            title = "اكتشاف الدائرة الكهربائية",
            sourceReference = null,
            steps = listOf(
                LessonStep("identify", "تعرّف على المكونات", "تتكون التجربة الافتراضية من بطارية ومفتاح ومصباح وأسلاك."),
                LessonStep("connect", "افهم مسار التوصيل", "يجب أن يصل المسار من قطب البطارية إلى المصباح ثم يعود إلى القطب الآخر."),
                LessonStep("test", "اختبر المفتاح", "افتح المفتاح ولاحظ انقطاع التيار، ثم أغلقه ولاحظ نتيجة المحاكاة.")
            )
        )
    }
    var lessonProgress by remember { mutableStateOf(LessonProgress("embedded-circuit-intro", emptySet())) }
    var speechMessage by remember { mutableStateOf("") }
    var homeworkImageUri by remember { mutableStateOf<Uri?>(null) }
    var homeworkImageStatus by remember { mutableStateOf("") }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        homeworkImageUri = uri
        homeworkImageStatus = if (uri == null) "" else {
            val policy = StudentExperiencePolicy.resolve(profile)
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            val byteSize = runCatching {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            }.getOrDefault(-1L)
            val canRead = runCatching { context.contentResolver.openInputStream(uri)?.use { true } ?: false }.getOrDefault(false)
            val intake = HomeworkImageIntakePolicy.validate(
                HomeworkImageDescriptor(
                    contentUri = uri.toString(),
                    mimeType = mimeType,
                    byteSize = byteSize,
                    studentScopeId = policy.studentScopeId,
                    subjectId = null,
                    hasReadPermission = canRead
                ),
                policy.studentScopeId
            )
            val signatureValid = runCatching {
                val header = ByteArray(12)
                var count = 0
                context.contentResolver.openInputStream(uri)?.use { input ->
                    while (count < header.size) {
                        val read = input.read(header, count, header.size - count)
                        if (read <= 0) break
                        count += read
                    }
                }
                count > 0 && com.studymaster.ai.learning.HomeworkImageBytesPolicy.hasValidSignature(
                    intake.normalizedMimeType ?: mimeType,
                    header.copyOf(count)
                )
            }.getOrDefault(false)
            if (!intake.accepted) intake.safeReason
            else if (!signatureValid) "محتوى الملف لا يطابق صيغة الصورة المعلنة؛ تم رفضه."
            else "تم التحقق من الملف وصيغته الفعلية. أدخل نص السؤال يدوياً في أداة حل الواجب أدناه؛ OCR العربي غير متاح بعد."
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "المعلم الذكي", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("المعلم الذكي والمختبر", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("تعلّم بالتجربة والتطبيق", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f))
                    Text(profile.institutionName.ifBlank { "مساحة تعلمك العملية" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        StudySectionTitle("حالة خدمات التعلم")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.CloudOff,
                                contentDescription = "الخدمة السحابية غير متصلة",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "اتصال المعلم الذكي",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "الخدمة السحابية غير متصلة",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            "غير متاح",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Icon(
                        Icons.Filled.OfflineBolt,
                        contentDescription = "الأدوات المحلية",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 2.dp).size(19.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "المختبرات المحلية متاحة",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "تعمل الأدوات الحسابية والمحاكاة الموجودة على الجهاز دون اتصال. لن تظهر خدمة الذكاء الاصطناعي السحابية كمتاحة إلا بعد ربط خادم آمن والتحقق منه.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        StudySectionTitle("مختبرات الكتاب متعددة التخصصات")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(15.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Science,
                                contentDescription = "مختبرات متعددة التخصصات",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            "من الفكرة إلى التجربة",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "مساحة تطبيقية لمواد وتخصصات مختلفة",
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Text(
                    "استكشف تجارب في الرياضيات والفيزياء والكيمياء والأحياء والطب والهندسة والأمن السيبراني. غيّر المتغيرات المتاحة ولاحظ أثرها في النماذج التعليمية.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("رياضيات", "علوم", "هندسة", "تقنية").forEach { subject ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                        ) {
                            Text(
                                subject,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    "بعض التجارب نماذج أولية وليست بديلاً عن المختبرات الواقعية أو الإرشاد المتخصص.",
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.76f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        UniversalLabWorkbench(modifier = Modifier.fillMaxWidth())
        StudySectionTitle("مختبر الرياضيات")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Calculate,
                            contentDescription = "أداة الحساب",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "مساحة الحساب الفوري",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "اكتب العملية ثم اعرض الناتج في بطاقة مستقلة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        "محلي",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("أدخل العملية الحسابية", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                StudyTextField("مثال: 2 + 3 × 4", expression) { expression = it }
                Button(shape = MaterialTheme.shapes.medium, onClick = {
                    mathResult = runCatching { MathLabCalculator.evaluate(expression).toString() }
                        .getOrElse { it.message ?: "تعذر حساب التعبير" }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Icon(Icons.Filled.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("احسب الناتج")
                }
                if (mathResult.isNotBlank()) InfoCard("النتيجة", mathResult)
            }
        }
        StudySectionTitle("مختبر العلوم — الكثافة")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Science,
                            contentDescription = "مختبر الكثافة",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "تجربة قياس الكثافة",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "أدخل الكتلة والحجم لمشاهدة النتيجة والمعادلة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        "محلي",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("أدخل قياسات التجربة لحساب الكثافة", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                StudyTextField("الكتلة بالجرام", mass) { mass = it }
                StudyTextField("الحجم بالسنتيمتر المكعب", volume) { volume = it }
                Button(shape = MaterialTheme.shapes.medium, onClick = {
                    scienceResult = runCatching {
                        val result = ScienceLabCalculations.density(mass.toDouble(), volume.toDouble())
                        result.value.toString() + " " + result.unit + "\n" + result.formula
                    }.getOrElse { it.message ?: "أدخل أرقاماً صحيحة" }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Icon(Icons.Filled.Science, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("احسب الكثافة")
                }
                if (scienceResult.isNotBlank()) InfoCard("نتيجة التجربة", scienceResult)
            }
        }
        StudySectionTitle("محاكاة الدائرة الكهربائية")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CircuitLessonLab(Modifier.fillMaxWidth())
                Text(
                    "وصّل البطارية بالمفتاح والمصباح، ثم اختبر مرور التيار. هذه محاكاة تعليمية آمنة.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                StudyTextField("المقاومة بالأوم", circuitResistance) { circuitResistance = it }
                Button(shape = MaterialTheme.shapes.medium, onClick = {
                    circuitSwitchClosed = !circuitSwitchClosed
                    circuitMessage = runCatching {
                        val wires = listOf(
                            CircuitWire(ElectricCircuitSimulator.BATTERY_POSITIVE, ElectricCircuitSimulator.SWITCH_LEFT),
                            CircuitWire(ElectricCircuitSimulator.SWITCH_RIGHT, ElectricCircuitSimulator.BULB_LEFT),
                            CircuitWire(ElectricCircuitSimulator.BULB_RIGHT, ElectricCircuitSimulator.BATTERY_NEGATIVE)
                        )
                        val result = ElectricCircuitSimulator.evaluate(
                            CircuitSimulationInput(wires, circuitSwitchClosed, 12.0, circuitResistance.toDouble())
                        )
                        result.explanation + if (result.bulbLit) "\nالمصباح مضيء — التيار: ${result.currentAmps} A" else "\nالمصباح منطفئ"
                    }.getOrElse { "أدخل قيمة مقاومة صحيحة أكبر من صفر." }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Text(if (circuitSwitchClosed) "فتح المفتاح" else "إغلاق المفتاح")
                }
                if (circuitMessage.isNotBlank()) InfoCard("نتيجة الدائرة", circuitMessage)
            }
        }
        StudySectionTitle("عارض المجسمات التعليمية ثلاثية الأبعاد")
        ThreeDMeshViewer(
            mesh = remember { educationalCubeMesh() },
            modifier = Modifier.fillMaxWidth().height(250.dp)
        )
        StudySectionTitle("المستوى الإحداثي التفاعلي")
        CoordinatePlaneLab(Modifier.fillMaxWidth())
        StudySectionTitle("مختبر رسم الدوال")
        FunctionGraphLab(Modifier.fillMaxWidth())
        StudySectionTitle("مختبر الهندسة التفاعلية")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اكتشف العلاقة بين الأبعاد والمحيط والمساحة والقطر.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                StudyTextField("عرض المستطيل", geometryWidth) { geometryWidth = it }
                StudyTextField("ارتفاع المستطيل", geometryHeight) { geometryHeight = it }
                Button(shape = MaterialTheme.shapes.medium, onClick = {
                    geometryMessage = runCatching {
                        val result = InteractiveGeometryLab.rectangle(geometryWidth.toDouble(), geometryHeight.toDouble())
                        "المحيط: ${result.perimeter}\nالمساحة: ${result.area}\nالقطر: ${result.diagonal}"
                    }.getOrElse { "أدخل عرضاً وارتفاعاً أكبر من صفر." }
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                    Icon(Icons.Filled.SquareFoot, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("احسب أبعاد المستطيل")
                }
                if (geometryMessage.isNotBlank()) InfoCard("نتيجة الهندسة", geometryMessage)
            }
        }
        ChemistryBiologyLab(Modifier.fillMaxWidth())
        StudySectionTitle("درس تفاعلي داخل المختبر")
        val nextLessonStep = practiceLesson.steps.firstOrNull { it.id !in lessonProgress.completedStepIds }
        val lessonProgressPercent = lessonProgress.percentage(practiceLesson)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "تقدم الدرس",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${lessonProgress.completedStepIds.size} من ${practiceLesson.steps.size} خطوات مكتملة",
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondary
                    ) {
                        Text(
                            "${lessonProgressPercent}%",
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.onSecondary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = (lessonProgressPercent / 100f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                )
            }
        }
        if (nextLessonStep != null) {
            InfoCard(nextLessonStep.title, nextLessonStep.body)
            if (nextLessonStep.id == "connect" || nextLessonStep.id == "test") {
                CircuitLessonLab(Modifier.fillMaxWidth())
            }
            Button(shape = MaterialTheme.shapes.medium, onClick = {
                lessonProgress = lessonProgress.markCompleted(practiceLesson, nextLessonStep.id)
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Text("إكمال الخطوة")
            }
        } else {
            InfoCard("أحسنت!", "أكملت خطوات هذا النشاط التعليمي.")
            Button(shape = MaterialTheme.shapes.medium, onClick = {
                lessonProgress = LessonProgress(practiceLesson.id, emptySet())
            }) { Text("إعادة النشاط") }
        }
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            val textToRead = if (scienceResult.isNotBlank()) scienceResult else "مرحباً بك في مختبر العلوم والرياضيات."
            speechMessage = if (speech.speakArabic(textToRead)) "يتم تشغيل القراءة الصوتية."
                else "الصوت العربي غير جاهز على هذا الجهاز أو يحتاج إلى تثبيت بيانات النطق."
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("اقرأ النتيجة بالعربية") }
        if (speechMessage.isNotBlank()) Text(speechMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        StudySectionTitle("حل الواجبات بالصور")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("أرفق صورة السؤال", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("اختر صورة واضحة من جهازك لمراجعتها قبل كتابة السؤال.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(
                    shape = MaterialTheme.shapes.medium,
                    onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (homeworkImageUri == null) "اختيار صورة من الجهاز" else "تغيير الصورة")
                }
                if (homeworkImageUri != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("تم إرفاق صورة للمراجعة", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                    }
                    HomeworkImagePreview(homeworkImageUri!!)
                    InfoCard("حالة الصورة", homeworkImageStatus)
                    Text(
                        "استخراج النص العربي تلقائياً (OCR) غير متاح بعد. يمكنك كتابة السؤال في الأداة المحلية أدناه.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                    )
                } else {
                    Text("تأكد من وضوح النص والإضاءة قبل اختيار الصورة.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        InfoCard("المعلم بالذكاء الاصطناعي", "الاتصال بنموذج الذكاء الاصطناعي لم يُفعّل بعد. المختبرات الحسابية الأساسية تعمل محلياً.")
        OfflineStudyTools(profile, speech)
    }
}

@Composable
private fun CoursesScreen(profile: StudentStudyProfile, repository: StudyLibraryRepository, downloader: ResourceDownloadManager) {
    var query by remember { mutableStateOf("") }
    var downloadMessage by remember { mutableStateOf("") }
    var downloadStarting by remember { mutableStateOf(false) }
    var activeDownloadSnapshot by remember { mutableStateOf<DownloadSnapshot?>(null) }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    var activeDownloadBookId by remember { mutableStateOf("") }
    var activeDownloadWorkKey by remember { mutableStateOf("") }
    var openedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var openedBookId by remember { mutableStateOf("") }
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MenuBook, contentDescription = "المواد والمكتبة", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(30.dp))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("المواد والمكتبة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("مقرراتك وكتبك ومراجعك", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f))
                    Text(profile.institutionName.ifBlank { "مكتبتك التعليمية" }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(recordsCount.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("مصادر المكتبة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.DownloadDone, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(downloadedRecords.size.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                        Text("كتب تم تنزيلها", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        StudySectionTitle("المحتوى المرتبط بملفك")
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
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
            StudySectionTitle("استكشف مكتبتك")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            "ابحث في المقررات والكتب",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StudyTextField("اسم المادة أو رمز المقرر", query) { query = it }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                "نتائج البحث: ${visibleRecords.size}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (query.isNotBlank()) {
                            TextButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مسح البحث")
                            }
                        } else {
                            Text(
                                "إجمالي المصادر: $recordsCount",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            if (visibleRecords.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(62.dp),
                            shape = RoundedCornerShape(21.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (query.isNotBlank()) Icons.Filled.SearchOff else Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Text(
                            if (query.isNotBlank()) "لم نعثر على نتائج مطابقة"
                            else if (officialPlanCourses.isNotEmpty()) "لا توجد ملفات دراسية مرفقة بعد"
                            else "لا توجد مقررات مسجلة بعد",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (query.isNotBlank()) "جرّب كتابة اسم المادة أو رمز المقرر بطريقة مختلفة."
                            else if (officialPlanCourses.isNotEmpty()) "خطة الجامعة تعرض أسماء المقررات، أما الكتب والمحاضرات والملفات فتحتاج إلى مصدر وحقوق استخدام منفصلة."
                            else "ستظهر هنا المقررات التي يتم استيرادها والتحقق من مصدرها وخطتها الدراسية.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                        if (query.isNotBlank()) {
                            OutlinedButton(
                                onClick = { query = "" },
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null)
                                Spacer(Modifier.width(7.dp))
                                Text("مسح البحث")
                            }
                        }
                    }
                }
            } else {
                visibleRecords.forEach { record ->
                    val stableBookId = UUID.nameUUIDFromBytes(
                        listOf(profile.institutionId, profile.college, profile.department, profile.program,
                            record.courseCode, record.academicYear, record.edition.orEmpty()).joinToString("|").toByteArray()
                    ).toString()
                    val isPdfResource = record.sourceUrl?.substringBefore('?')?.substringAfterLast('.', "")?.equals("pdf", true) == true
                    val currentDownloadId = record.downloadId.takeIf { record.downloadStudentScopeId == experiencePolicy.studentScopeId }
                        ?: activeDownloadId.takeIf { activeDownloadBookId == stableBookId }
                    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(46.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (isPdfResource) Icons.Filled.PictureAsPdf else Icons.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(record.courseName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text(record.courseCode, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        if (isPdfResource) "PDF" else "مورد",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Text(
                                listOf(record.levelName, record.semesterName, record.academicYear, record.verificationStatus)
                                    .filter { it.isNotBlank() }.joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                            )
                            if (listOf(record.sourcePublisher, record.edition, record.usageRights).any { !it.isNullOrBlank() }) {
                                Text(
                                    listOf(record.sourcePublisher, record.edition, record.usageRights)
                                        .filter { !it.isNullOrBlank() }.joinToString(" • "),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                                )
                            }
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
                                                    succeeded -> "اكتمل تنزيل المورد وحُفظ في مكتبتك دون إنترنت: " + record.courseName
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
                                    if (fraction != null) {
                                        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                                    } else {
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    }
                                    Text(
                                        if (snapshot.totalBytes > 0L) {
                                            "تم تنزيل " + (snapshot.bytesDownloaded / 1024) + " من " + (snapshot.totalBytes / 1024) + " كيلوبايت"
                                        } else {
                                            "تم تنزيل " + (snapshot.bytesDownloaded / 1024) + " كيلوبايت"
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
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
                    StudySectionTitle("قارئ الكتاب دون إنترنت")
                    PdfInteractiveBookReader(
                        studentScopeId = experiencePolicy.studentScopeId,
                        bookId = openedBookId,
                        documentUri = openedPdfUri!!,
                        repository = readingProgressRepository,
                        modifier = Modifier.fillMaxWidth()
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
                    "مكتبتك المحمّلة فارغة",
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
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(42.dp),
                                    shape = RoundedCornerShape(13.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.LibraryBooks, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(savedRecord.courseName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                    Text(savedRecord.courseCode, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        if (savedIsPdf) "PDF • محفوظ" else "محفوظ",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                listOf(savedRecord.levelName, savedRecord.academicYear, savedRecord.edition)
                                    .filter { !it.isNullOrBlank() }.joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
                            if (savedDownloadId != null && savedIsPdf) {
                                Button(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                                    shape = MaterialTheme.shapes.medium,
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
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
                                    shape = MaterialTheme.shapes.medium,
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
                                                    downloadMessage = "أُزيل الملف، لكن تعذر تحديث سجل المكتبة."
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
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        StudyScreenTitle(title)
        InfoCard(cardTitle, description)
        InfoCard("المسار المرتبط", context.ifBlank { "أكمل ملفك الدراسي لتخصيص هذه الصفحة." })
        InfoCard("حالة التنفيذ", "هذه الواجهة جزء من البناء التدريجي؛ بعض الخدمات ومصادر المحتوى ستُستكمل لاحقاً.")
    }
}

@Composable
private fun ProfileScreen(profile: StudentStudyProfile, onSave: (StudentStudyProfile) -> Unit, savedProfiles: List<StudentStudyProfile>, onSwitchProfile: (String) -> Unit) {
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
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp),
        verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)
    ) {
        StudyScreenTitle("حسابي وملفي الدراسي")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(72.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CompanionAvatar(
                            stage = com.studymaster.ai.learning.CompanionStage.HATCHLING,
                            gender = if (profile.companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                            size = 66.dp,
                            motionEnabled = true
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "الملف الدراسي النشط",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        profile.studentName.ifBlank { "اسم الطالب غير محدد" },
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        listOf(
                            profile.educationTrack,
                            profile.institutionName.ifBlank { profile.schoolName },
                            profile.grade.ifBlank { profile.level }
                        ).filter(String::isNotBlank).joinToString(" • ")
                            .ifBlank { "أكمل بياناتك الدراسية أدناه" },
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        StudySectionTitle("رفيقك التعليمي")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "اختر الشخصية التي ترافق رحلتك التعليمية وتتطور مع إنجازاتك.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("female" to "ساحرة القمر", "male" to "ساحر النجوم").forEach { (value, label) ->
                        val selected = companionGender == value
                        (if (selected) Button(onClick = { companionGender = value }, modifier = Modifier.weight(1f)) { Text(label) }
                        else OutlinedButton(onClick = { companionGender = value }, modifier = Modifier.weight(1f)) { Text(label) })
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompanionAvatar(
                        stage = com.studymaster.ai.learning.CompanionStage.HATCHLING,
                        gender = if (companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE,
                        size = 112.dp,
                        motionEnabled = true
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                if (companionGender == "male") "تم اختيار ساحر النجوم" else "تم اختيار ساحرة القمر",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        if (savedProfiles.isNotEmpty()) {
            StudySectionTitle("ملفات الطلاب على هذا الجهاز")
            Text("كل ملف يحتفظ بمساره ونقاطه بشكل مستقل. أضف ملفاً جديداً أو بدّل بين الملفات المحفوظة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            savedProfiles.forEach { saved ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(saved.studentName.ifBlank { "طالب بدون اسم" }, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text(
                                listOf(saved.educationTrack, saved.institutionName.ifBlank { saved.schoolName })
                                    .filter(String::isNotBlank).joinToString(" • "),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        if (saved.studentId == profile.studentId) {
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text("الحالي", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(onClick = { onSwitchProfile(saved.studentId) }) { Text("تبديل") }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = {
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Surface(modifier = Modifier.size(38.dp), shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Security, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("النسخ الاحتياطي للملف", color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("حماية بياناتك ونقلها عند الحاجة", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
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
            shape = MaterialTheme.shapes.small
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
                modifier = Modifier.weight(1f)
            ) { Text("إنشاء نسخة") }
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
                modifier = Modifier.weight(1f)
            ) { Text("استعادة النسخة") }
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
        }
        val questionKeys = StudentRegistrationFlowPolicy.questionKeys(track)
        if (questionIndex > questionKeys.lastIndex) questionIndex = questionKeys.lastIndex.coerceAtLeast(0)
        val currentQuestion = questionKeys[questionIndex]
        val questionNumber = questionIndex + 1
        val questionTitle = when (currentQuestion) {
            "name" -> "ما اسمك؟"
            "age" -> "كم عمرك؟"
            "track" -> "ما نوع تعليمك؟"
            "region" -> "في أي محافظة تدرس؟"
            "system" -> "أي نظام دراسي تتبع؟"
            "school" -> "ما اسم مدرستك؟"
            "grade" -> "في أي صف تدرس؟"
            "universitySearch" -> "ابحث عن جامعتك"
            "institution" -> if (isInstitute) "ما اسم المعهد؟" else "ما اسم الجامعة أو الكلية؟"
            "college" -> "في أي كلية تدرس؟"
            "department" -> "ما القسم الذي تنتمي إليه؟"
            "program" -> if (isInstitute) "ما برنامجك التدريبي؟" else "ما تخصصك؟"
            "level" -> "ما مستواك الدراسي؟"
            "semester" -> "في أي فصل دراسي أنت؟"
            "year" -> "ما سنتك الأكاديمية؟"
            else -> "راجع بياناتك الدراسية"
        }
        val questionSubtitle = when (currentQuestion) {
            "name" -> "نريد أن نناديك باسمك ونرحب بك."
            "age" -> "سنضبط شكل الواجهة وطريقة الشرح بما يناسب عمرك."
            "track" -> "اختر المسار الذي تدرسه حتى نعرض لك المحتوى المناسب."
            "region" -> "سنستخدمها لتحديد المنهج والموارد الأقرب إلى منطقتك."
            "system" -> "نحتاج معرفة المنهج حتى لا تختلط عليك الكتب والمقررات."
            "school" -> "اكتب اسم المدرسة أو اخترها من النتائج المقترحة."
            "grade" -> "سنخصص الكتب والاختبارات حسب صفك الدراسي."
            "universitySearch" -> "اكتب جزءاً من الاسم للبحث في دليل الجامعات والكليات."
            "institution" -> "يمكنك اختيار اسم من الدليل أو كتابته بنفسك."
            "college" -> "اختر كليتك من القائمة أو أدخل اسمها."
            "department" -> "اكتب القسم أو اختره إذا كان متاحاً."
            "program" -> "أدخل التخصص أو البرنامج الذي تدرسه."
            "level" -> "حدد مستواك الحالي."
            "semester" -> "حدد الفصل الدراسي الحالي."
            "year" -> "اكتب السنة الأكاديمية الحالية."
            else -> "تأكد من صحة البيانات قبل حفظ ملفك."
        }
        val questionIcon = when (currentQuestion) {
            "name" -> Icons.Filled.Person
            "age" -> Icons.Filled.Cake
            "track", "college" -> Icons.Filled.School
            "region" -> Icons.Filled.Place
            "system", "school" -> Icons.Filled.AccountBalance
            "grade", "level" -> Icons.Filled.MenuBook
            "universitySearch", "institution" -> Icons.Filled.Business
            "department", "program" -> Icons.Filled.Science
            "semester", "year" -> Icons.Filled.CalendarToday
            else -> Icons.Filled.AutoAwesome
        }
        val progress = (questionNumber.toFloat() / questionKeys.size.toFloat()).coerceIn(0f, 1f)
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("رحلتك إلى التفوق", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                        Text("$questionNumber / ${questionKeys.size}", color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Surface(
                            modifier = Modifier.size(76.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = questionIcon,
                                    contentDescription = questionTitle,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(questionTitle, color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                            Text(questionSubtitle, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (key) {
                        "name" -> ProfileField("اسم الطالب", name) { name = it }
                        "age" -> ProfileField("العمر بالأرقام", age, keyboardType = KeyboardType.Number) { age = normalizeStudentAgeInput(it) }
                        "track" -> ProfileChoiceField("نوع التعليم", track, listOf("مدرسي", "جامعي", "معهد")) {
                            if (it != track) {
                                track = it; validationMessage = ""; questionDirection = 1; questionIndex = 2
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
                            val details = when (candidate.educationTrack) {
                                "مدرسي" -> listOf(candidate.region, candidate.schoolSystem, candidate.schoolName, candidate.grade)
                                "جامعي" -> listOf(candidate.institutionName, candidate.college, candidate.department, candidate.program, candidate.level, candidate.semester)
                                "معهد" -> listOf(candidate.institutionName, candidate.program, candidate.level, candidate.semester)
                                else -> emptyList()
                            }.filter { it.isNotBlank() }.joinToString(" • ")
                            InfoCard(candidate.studentName, candidate.educationTrack + " • " + details)
                            Text("يمكنك الرجوع إلى أي سؤال وتعديل إجابتك قبل الحفظ.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (questionIndex > 0) { questionDirection = -1; questionIndex = StudentRegistrationFlowPolicy.previousIndex(questionIndex, questionKeys.size); validationMessage = "" } },
                    enabled = questionIndex > 0,
                    modifier = Modifier.weight(1f).padding(end = 6.dp).heightIn(min = 54.dp),
                    shape = MaterialTheme.shapes.medium
                ) { Text("السابق", fontWeight = FontWeight.Bold) }
                Button(
                    onClick = {
                        validationMessage = when (currentQuestion) {
                            "track" -> StudentRegistrationValidator.validateIdentity(name, age, track).orEmpty()
                            "review" -> pathError(buildCandidate())
                            else -> ""
                        }
                        if (validationMessage.isBlank()) {
                            if (currentQuestion == "review") onSave(buildCandidate())
                            else { questionDirection = 1; questionIndex = StudentRegistrationFlowPolicy.nextIndex(questionIndex, questionKeys.size) }
                        }
                    },
                    modifier = Modifier.weight(1f).padding(start = 6.dp).heightIn(min = 54.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                ) { Text(if (currentQuestion == "review") "حفظ الملف" else "التالي", fontWeight = FontWeight.ExtraBold) }
            }
            if (validationMessage.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "!",
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                "يرجى مراجعة البيانات",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                validationMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}



@Composable
private fun StudyScreenTitle(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.headlineMedium
    )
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
            color = MaterialTheme.colorScheme.primary,
            shape = MaterialTheme.shapes.extraSmall
        ) {}
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge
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
        shape = MaterialTheme.shapes.small,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun ProfileChoiceField(label: String, value: String, options: List<String>, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ProfileQuestionPanel(label = label, hint = "اختر من الخيارات أو اكتب إجابتك بنفسك.") {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("اكتب $label") },
            singleLine = true,
            shape = MaterialTheme.shapes.small
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().heightIn(min = LocalStudentAgeUiProfile.current.minimumControlHeightDp.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text(
                    if (value.isBlank()) "عرض الخيارات المقترحة" else "اختر من القائمة بدلاً من الكتابة",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "عرض الخيارات")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, shape = MaterialTheme.shapes.medium) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, style = MaterialTheme.typography.bodyMedium) },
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
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(58.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = illustration,
                            contentDescription = label,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(label, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(hint, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }
            content()
        }
    }
}

@Composable
private fun InfoCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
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
