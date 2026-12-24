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
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.combinedClickable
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    private lateinit var speechController: ArabicSpeechController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
        speechController = ArabicSpeechController(this)
        val preferences = StudentPreferences(applicationContext)
        val database = StudyMasterDatabase.getInstance(applicationContext)
        val libraryRepository = StudyLibraryRepository(database.studyRecordDao())
        val resourceDownloadManager = ResourceDownloadManager(applicationContext)
        val taskRepository = StudyTaskRepository(database.studyTaskDao(), database)
        val quizAttemptRepository = com.studymaster.ai.data.local.QuizAttemptRepository(database.quizAttemptDao(), database)
        lifecycleScope.launch {
            val savedProfile = preferences.profile.first()
            val policy = StudentExperiencePolicy.resolve(savedProfile)
            if (policy.isConfigured) {
                resourceDownloadManager.cancelDownloadsOutsideScope(policy)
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
                            if (policy.isConfigured) {
                                resourceDownloadManager.cancelDownloadsOutsideScope(policy)
                            }
                        } },
                        onGainExperience = { studentId -> lifecycleScope.launch { preferences.claimDailyCompanionExperience(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()), studentId) } }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (::speechController.isInitialized) speechController.shutdown()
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
                if (activePolicy.isConfigured) {
                    resourceDownloadManager.cancelDownloadsOutsideScope(activePolicy)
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
            4 to MainTab("حسابي", Icons.Filled.Person)
        )
    }
    val canShowPracticeQuiz = remember(experiencePolicy.showSchoolFields, profile.grade) {
        experiencePolicy.showSchoolFields && profile.grade in YemenEducationCatalog.primaryGrades
    }
    val visibleTabs = remember(experiencePolicy.isConfigured, canShowPracticeQuiz, allTabs) { when {
        !experiencePolicy.isConfigured -> listOf(allTabs[4])
        canShowPracticeQuiz -> allTabs
        else -> allTabs.filter { it.first != 3 }
    } }
    var selectedDestination by remember { mutableIntStateOf(if (experiencePolicy.isConfigured) 0 else 4) }
    var longPressedDestination by remember { mutableIntStateOf(-1) }
    LaunchedEffect(longPressedDestination) {
        if (longPressedDestination >= 0) {
            delay(1600)
            longPressedDestination = -1
        }
    }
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
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.study_master_logo),
                        contentDescription = "شعار STUDY MASTER AI",
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("STUDY MASTER AI", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("رحلتك التعليمية الذكية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                        Text(
                            text = profile.studentName.ifBlank { "طالبنا" }.take(14),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
                visibleTabs.forEach { (destination, tab) ->
                    NavigationBarItem(
                        selected = selectedDestination == destination,
                        onClick = { selectedDestination = destination },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = null,
                                modifier = Modifier.combinedClickable(
                                    onClick = { selectedDestination = destination },
                                    onLongClick = { longPressedDestination = destination }
                                )
                            )
                        },
                        label = {
                            if (longPressedDestination == destination) {
                                Text(tab.title, fontSize = LocalStudentAgeUiProfile.current.navigationLabelSp.sp)
                            }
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
    ) { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = MaterialTheme.colorScheme.background) {
            AnimatedContent(
                targetState = selectedDestination,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { it / 18 }) togetherWith
                        (fadeOut(tween(120)) + slideOutHorizontally(tween(120)) { -it / 18 })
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
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "ملاحظات تطبيق STUDY MASTER AI")
                        putExtra(Intent.EXTRA_TEXT, "تقييم الطالب: $rating/5 نجوم\\nالملاحظات: $feedback")
                    }
                    contextForReview.startActivity(Intent.createChooser(shareIntent, "إرسال ملاحظاتك"))
                    profileScope.launch {
                        preferences.completeAppReviewPrompt()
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
        Text(agePresentation.greeting + " " + profile.studentName, color = MaterialTheme.colorScheme.onSurface, fontSize = (17f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        Text(agePresentation.learningHint, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        StudyReminderCard()
        StudyProgressCard(tasks)
        WeeklyStudyScheduleCard(tasks, policy)
        Text("STUDY MASTER AI", color = MaterialTheme.colorScheme.onSurface, fontSize = (27f * LocalStudentAgeUiProfile.current.headingTextScale).sp, fontWeight = FontWeight.ExtraBold)
        Text("مدرستك الذكية — التعليم اليمني بين يديك", color = MaterialTheme.colorScheme.primary, fontSize = (14f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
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
        StudyScreenTitle("الاختبارات والتقييم")
        InfoCard("الوقت المتبقي", "${remainingSeconds / 60} دقيقة و${remainingSeconds % 60} ثانية")
        InfoCard(
            if (studentQuestions.isEmpty()) "تدريب عام تجريبي" else "بنكك الشخصي",
            if (studentQuestions.isEmpty()) "هذه أسئلة حسابية عامة للتجربة وليست منسوبة إلى منهج أو جامعة أو اختبار رسمي."
            else "تعرض هذه المحاولة الأسئلة التي أنشأتها أنت ضمن ملفك الدراسي. ليست أسئلة رسمية أو معتمدة من جهة تعليمية."
        )
        questions.forEachIndexed { index, question ->
            Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text((index + 1).toString() + ". " + question.prompt, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    question.options.forEachIndexed { optionIndex, option ->
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RadioButton(selected = answers[question.id] == optionIndex, onClick = {
                                if (!submitted && remainingSeconds > 0) {
                                    answers[question.id] = optionIndex
                                    resultText = ""
                                }
                            })
                            Text(option, color = MaterialTheme.colorScheme.onSurface)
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
        StudyScreenTitle("المعلم الذكي والمختبر")
        InfoCard("المسار الدراسي", profile.institutionName.ifBlank { "أكمل ملفك الدراسي لتخصيص الشروحات." })
        InfoCard(
            "اتصال المعلم الذكي",
            "خدمة الذكاء الاصطناعي السحابية غير متصلة حالياً. المختبرات المحلية تعمل دون ادعاء وجود نموذج سحابي، وسيظهر توفر الخدمة بعد ربط خادم آمن والتحقق منه."
        )
        StudySectionTitle("مختبرات الكتاب متعددة التخصصات")
        InfoCard(
            "من الفكرة إلى التجربة",
            "اختر تجربة من الرياضيات أو الفيزياء أو الكيمياء أو الأحياء أو الطب أو الهندسة أو الأمن السيبراني، ثم غيّر المتغيرات وشاهد أثرها. هذه نماذج أولية قابلة للتوسع وربطها بأجهزة وموضوعات كل درس."
        )
        UniversalLabWorkbench(modifier = Modifier.fillMaxWidth())
        StudySectionTitle("مختبر الرياضيات")
        StudyTextField("عملية حسابية", expression) { expression = it }
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            mathResult = runCatching { MathLabCalculator.evaluate(expression).toString() }
                .getOrElse { it.message ?: "تعذر حساب التعبير" }
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("احسب") }
        if (mathResult.isNotBlank()) InfoCard("النتيجة", mathResult)
        StudySectionTitle("مختبر العلوم — الكثافة")
        StudyTextField("الكتلة بالجرام", mass) { mass = it }
        StudyTextField("الحجم بالسنتيمتر المكعب", volume) { volume = it }
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            scienceResult = runCatching {
                val result = ScienceLabCalculations.density(mass.toDouble(), volume.toDouble())
                result.value.toString() + " " + result.unit + "\n" + result.formula
            }.getOrElse { it.message ?: "أدخل أرقاماً صحيحة" }
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("احسب الكثافة") }
        if (scienceResult.isNotBlank()) InfoCard("نتيجة التجربة", scienceResult)
        StudySectionTitle("محاكاة الدائرة الكهربائية")
        CircuitLessonLab(Modifier.fillMaxWidth())
        InfoCard("التجربة الافتراضية", "وصّل البطارية بالمفتاح والمصباح، ثم أغلق المفتاح لمشاهدة مرور التيار. هذه محاكاة تعليمية آمنة وليست تحكماً بكهرباء حقيقية.")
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
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text(if (circuitSwitchClosed) "فتح المفتاح" else "إغلاق المفتاح")
        }
        if (circuitMessage.isNotBlank()) InfoCard("نتيجة الدائرة", circuitMessage)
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
        StudyTextField("عرض المستطيل", geometryWidth) { geometryWidth = it }
        StudyTextField("ارتفاع المستطيل", geometryHeight) { geometryHeight = it }
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            geometryMessage = runCatching {
                val result = InteractiveGeometryLab.rectangle(geometryWidth.toDouble(), geometryHeight.toDouble())
                "المحيط: ${result.perimeter}\nالمساحة: ${result.area}\nالقطر: ${result.diagonal}"
            }.getOrElse { "أدخل عرضاً وارتفاعاً أكبر من صفر." }
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("احسب أبعاد المستطيل") }
        if (geometryMessage.isNotBlank()) InfoCard("نتيجة الهندسة", geometryMessage)
        ChemistryBiologyLab(Modifier.fillMaxWidth())
        StudySectionTitle("درس تفاعلي داخل المختبر")
        val nextLessonStep = practiceLesson.steps.firstOrNull { it.id !in lessonProgress.completedStepIds }
        val lessonProgressPercent = lessonProgress.percentage(practiceLesson)
        InfoCard("تقدم الدرس", "${lessonProgressPercent}% — ${lessonProgress.completedStepIds.size} من ${practiceLesson.steps.size} خطوات")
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
        Button(shape = MaterialTheme.shapes.medium, onClick = {
            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("اختيار صورة من الجهاز") }
        if (homeworkImageUri != null) {
            InfoCard("حالة الصورة", homeworkImageStatus)
            HomeworkImagePreview(homeworkImageUri!!)
            Text("الصورة معروضة للمعاينة، لكن استخراج النص العربي تلقائياً (OCR) غير متاح بعد. يمكنك كتابة السؤال في الأداة المحلية أدناه.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        }
        InfoCard("المعلم بالذكاء الاصطناعي", "الاتصال بنموذج الذكاء الاصطناعي لم يُفعّل بعد. المختبرات الحسابية الأساسية تعمل محلياً.")
        OfflineStudyTools(profile, speech)
    }
}

@Composable
private fun CoursesScreen(profile: StudentStudyProfile, repository: StudyLibraryRepository, downloader: ResourceDownloadManager) {
    var query by remember { mutableStateOf("") }
    var downloadMessage by remember { mutableStateOf("") }
    var activeDownloadId by remember { mutableStateOf<Long?>(null) }
    var activeDownloadBookId by remember { mutableStateOf("") }
    var openedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var openedBookId by remember { mutableStateOf("") }
    val context = LocalContext.current
    val readingProgressRepository = remember(context) {
        BookReadingProgressRepository(StudyMasterDatabase.getInstance(context).bookReadingProgressDao())
    }
    val scope = rememberCoroutineScope()
    val experiencePolicy = remember(profile) { StudentExperiencePolicy.resolve(profile) }
    LaunchedEffect(experiencePolicy.studentScopeId) {
        activeDownloadId = null
        activeDownloadBookId = ""
        openedPdfUri = null
        openedBookId = ""
    }
    val uriHandler = LocalUriHandler.current
    val recordsFlow = remember(profile, query) { repository.searchForStudent(profile, query) }
    val visibleRecords by recordsFlow.collectAsState(initial = emptyList())
    val recordsCount by remember(profile) {
        repository.observeCount(StudentExperiencePolicy.resolve(profile))
    }.collectAsState(initial = 0)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(LocalStudentAgeUiProfile.current.pagePaddingDp.dp), verticalArrangement = Arrangement.spacedBy(LocalStudentAgeUiProfile.current.sectionSpacingDp.dp)) {
        StudyScreenTitle("المواد والمكتبة")
        InfoCard("المؤسسة الحالية", profile.institutionName.ifBlank { "أكمل ملفك الدراسي أولاً" })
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
            StudyTextField("ابحث باسم المادة أو رمزها", query) { query = it }
            Text("عدد المقررات المسجلة: " + recordsCount.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            if (visibleRecords.isEmpty()) {
                InfoCard(
                    if (officialPlanCourses.isNotEmpty()) "لا توجد ملفات دراسية مرفقة بعد" else "لا توجد مقررات مسجلة بعد",
                    if (officialPlanCourses.isNotEmpty()) "خطة الجامعة تعرض أسماء المقررات، أما الكتب والمحاضرات والملفات فتحتاج إلى مصدر وحقوق استخدام منفصلة." else "ستظهر هنا المقررات التي يتم استيرادها والتحقق من مصدرها وخطتها الدراسية."
                )
            } else {
                visibleRecords.forEach { record ->
                    val stableBookId = UUID.nameUUIDFromBytes(
                        listOf(profile.institutionId, profile.college, profile.department, profile.program,
                            record.courseCode, record.academicYear, record.edition.orEmpty()).joinToString("|").toByteArray()
                    ).toString()
                    val isPdfResource = record.sourceUrl?.substringBefore('?')?.substringAfterLast('.', "")?.equals("pdf", true) == true
                    val currentDownloadId = record.downloadId.takeIf { record.downloadStudentScopeId == experiencePolicy.studentScopeId }
                        ?: activeDownloadId.takeIf { activeDownloadBookId == stableBookId }
                    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(record.courseName + " • " + record.courseCode, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Text(listOf(record.levelName, record.semesterName, record.academicYear, record.verificationStatus)
                                .filter { it.isNotBlank() }.joinToString(" • "), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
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
                                enabled = canDownload,
                                onClick = {
                                    downloadMessage = try {
                                        val id = downloader.enqueue(record, experiencePolicy)
                                        activeDownloadId = id
                                        activeDownloadBookId = stableBookId
                                        scope.launch {
                                            runCatching { repository.attachDownload(record, experiencePolicy, id) }
                                                .onFailure { downloadMessage = it.message ?: "تعذر حفظ رقم التنزيل." }
                                        }
                                        "بدأ تنزيل: " + record.courseName + " (رقم " + id.toString() + ")"
                                    } catch (error: IllegalArgumentException) {
                                        error.message ?: "تعذر بدء التنزيل"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) { Text("تنزيل للاستخدام دون إنترنت") }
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
    var formStep by remember { mutableIntStateOf(0) }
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
        StudyScreenTitle("إعداد مدرستك الذكية")
        StudySectionTitle("اختر رفيقك التعليمي")
        Text("اختر رفيقك الخيالي: ساحر النجوم أو ساحرة القمر. سيرافقك ويتطور مع إنجازاتك.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("female" to "ساحرة القمر", "male" to "ساحر النجوم").forEach { (value, label) ->
                val selected = companionGender == value
                (if (selected) Button(onClick = { companionGender = value }) { Text(label) } else OutlinedButton(onClick = { companionGender = value }) { Text(label) })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            CompanionAvatar(stage = com.studymaster.ai.learning.CompanionStage.HATCHLING, gender = if (companionGender == "male") CompanionGender.MALE else CompanionGender.FEMALE, size = 112.dp)
        }
        if (savedProfiles.isNotEmpty()) {
            StudySectionTitle("ملفات الطلاب على هذا الجهاز")
            Text("كل ملف يحتفظ بمساره ونقاطه بشكل مستقل. أضف ملفاً جديداً أو بدّل بين الملفات المحفوظة.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            savedProfiles.forEach { saved ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(saved.studentName.ifBlank { "طالب بدون اسم" }, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text(listOf(saved.educationTrack, saved.institutionName.ifBlank { saved.schoolName }).filter(String::isNotBlank).joinToString(" • "), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    }
                    if (saved.studentId == profile.studentId) {
                        Text("الحالي", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    } else {
                        OutlinedButton(onClick = { onSwitchProfile(saved.studentId) }) { Text("تبديل") }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    stableStudentId = UUID.randomUUID().toString()
                    name = ""; age = ""; track = ""; region = ""; system = ""; institutionId = ""; institution = ""
                    school = ""; college = ""; department = ""; program = ""; grade = ""; level = ""; semester = ""; year = ""
                    formStep = 0; validationMessage = ""; backupText = ""; backupMessage = ""; backupPassphrase = ""; companionGender = "female"; institutionSearchQuery = ""; instituteSearchQuery = ""; schoolSearchQuery = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("إضافة ملف طالب جديد") }
        }
        if (profile.profileUpdatedAtEpochMillis > 0L) {
            val updatedAt = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date(profile.profileUpdatedAtEpochMillis))
            Text("آخر تحديث للملف: $updatedAt", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        }
        Text("سنخصص التطبيق حسب بياناتك، ولن نعرض محتوى خارج مسارك الدراسي.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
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
        Text("الخطوة ${formStep + 1} من 3", color = MaterialTheme.colorScheme.primary, fontSize = (13f * LocalStudentAgeUiProfile.current.bodyTextScale).sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress = { (formStep + 1) / 3f },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        )

        if (formStep == 0) {
            StudySectionTitle("بيانات الطالب")
            ProfileField("اسم الطالب", name) { name = it }
            ProfileField("العمر بالأرقام", age, keyboardType = KeyboardType.Number) { age = normalizeStudentAgeInput(it) }
            ProfileChoiceField("نوع التعليم", track, listOf("مدرسي", "جامعي", "معهد")) {
                if (it != track) {
                    track = it
                    validationMessage = ""
                    region = ""
                    system = ""
                    institutionSearchQuery = ""
                    instituteSearchQuery = ""
                    schoolSearchQuery = ""
                    school = ""
                    grade = ""
                    institutionId = ""
                    institution = ""
                    college = ""
                    department = ""
                    program = ""
                    level = ""
                    semester = ""
                    year = ""
                }
            }
        }

        if (formStep == 1 && isSchool) {
            StudySectionTitle("المسار المدرسي")
            ProfileChoiceField("المحافظة أو المنطقة", region, YemenEducationCatalog.governorates) { region = it }
            ProfileChoiceField("النظام المدرسي", system, listOf("صنعاء", "عدن")) { system = it }
            ProfileField("ابحث عن المدرسة", schoolSearchQuery) {
                schoolSearchQuery = it
            }
            val schoolOptions = YemenEducationCatalog.searchInstitutions(
                schoolSearchQuery,
                InstitutionType.SCHOOL,
                region
            )
            if (schoolOptions.isNotEmpty()) {
                ProfileChoiceField("نتائج دليل المدارس", school, schoolOptions.map { it.nameAr }) {
                    school = it
                }
            }
            ProfileField("اسم المدرسة", school) { school = it }
            ProfileChoiceField("الصف الدراسي", grade, YemenEducationCatalog.schoolGrades) { grade = it }
            val selectedSchoolSystem = when (system) {
                "صنعاء" -> SchoolSystem.SANAA
                "عدن" -> SchoolSystem.ADEN
                else -> SchoolSystem.OTHER
            }
            val curriculumEdition = YemenSchoolCurriculumCatalog.editionFor(selectedSchoolSystem)
            if (curriculumEdition != null) {
                val curriculumMessage = when (curriculumEdition.verification) {
                    com.studymaster.ai.data.catalog.CurriculumVerification.OFFICIAL_PUBLICATION_INDEXED_SUBJECTS_PENDING ->
                        "تتوفر إحالات رسمية محددة للعام 1448هـ / 2026–2027م، وما زالت فهرسة مواد وكتب بقية الصفوف قيد الاستكمال."
                    com.studymaster.ai.data.catalog.CurriculumVerification.OFFICIAL_SOURCE_PENDING ->
                        "سيتم عرض كتب نظام عدن بعد التحقق من مصادرها الرسمية، ولن تختلط بكتب نظام صنعاء."
                    com.studymaster.ai.data.catalog.CurriculumVerification.OFFICIAL_PUBLISHED_OUTDATED ->
                        "خطة عدن الرسمية المفهرسة المتاحة تعود إلى 2023–2024. يتوفر تقويم مدرسي ومتابعة اختبارات للعام 2026–2027، لكنهما لا يتضمنان فهرس المواد والكتب لكل صف؛ لذلك لن تُعرض كمنهج حالي."
                    com.studymaster.ai.data.catalog.CurriculumVerification.OFFICIAL_REGIONAL_PORTAL_SUBJECT_LISTED ->
                        "تتوفر بيانات مواد من مصدر تعليمي إقليمي، وتخضع مطابقتها لنظام مدرستك للتحقق."
                }
                Text(
                    curriculumMessage,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
            }
            if (selectedSchoolSystem == SchoolSystem.SANAA) {
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaAcademicPlan1448)
                }) {
                    Text("فتح الخطة الدراسية 1448هـ / 2026–2027م")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaSecondSemesterTeacherPlan1448)
                }) {
                    Text("فتح الخطة الدراسية للمعلمين للفصل الثاني 1448هـ")
                }
                Text(
                    "مرجع تنظيمي للمعلمين للفصل الثاني، وليس فهرس كتب أو بديلاً عن مقررات كل صف.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaBooksPortal)
                }) {
                    Text("فتح بوابة الكتب الدراسية الرسمية")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaOfficial1448BooksChannel)
                }) {
                    Text("متابعة قناة الكتب الرسمية للعام 1448هـ")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaOfficial1448BooksAnnouncement)
                }) {
                    Text("فتح إعلان توفر مناهج 1448هـ على بوابة الوزارة")
                }
                Text(
                    "ملف المقررات المنشور بعد التصحيح بتاريخ 27 أكتوبر 2026؛ لا تعتمد النسخة الأولية السابقة التي نُبّه إلى وجود خطأ مطبعي فيها.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaCurrentSubjectPlan1448)
                }) {
                    Text("فتح المقررات الدراسية المصححة لجميع المواد 1448هـ")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaDevelopedCurricula1448)
                }) {
                    Text("فتح مقررات الكتب المطورة 1448هـ")
                }
                if (grade == "الثالث الثانوي") {
                    Text(
                        "تتوفر معاينة مستقلة لوثيقة توزيع مقررات الصف الثالث الثانوي 1448. النسخة مستضافة على Scribd وليست على خادم الوزارة؛ تحمل الصفحات ترويسة الوزارة والإدارة العامة للتوجيه، لكن جهة الرفع وحقوق إعادة النشر غير متحققة. لا تُعامل كنسخة رسمية معتمدة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                    )
                    TextButton(onClick = {
                        curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.sanaaGrade12SyllabusMirror1448)
                    }) {
                        Text("معاينة توزيع مقررات الثالث الثانوي 1448 (نسخة مستقلة)")
                    }
                }
            }
            if (selectedSchoolSystem == SchoolSystem.ADEN) {
                Text(
                    "يوجد فهرس كتب مستقل يعرض بعض كتب عدن لعام 2026، لكنه ليس موقعاً رسمياً للوزارة؛ استخدمه للاستكشاف فقط ولا يُعد إثباتاً لاعتماد الكتاب أو ملاءمته لمدرستك.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.adenIndependentBookIndex)
                }) {
                    Text("استعراض فهرس عدن المستقل 2026 (غير رسمي)")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.adenReadiness2026_2027)
                }) {
                    Text("فتح خبر الاستعداد للعام الدراسي 2026–2027 (ليس فهرس مناهج)")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.adenBookPrintingAnnouncement2026)
                }) {
                    Text("فتح خبر مناقصة طباعة الكتب 2026 (لا يحدد مواد الصفوف)")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.adenSchoolCalendar2026_2027)
                }) {
                    Text("فتح التقويم المدرسي لعدن 2026–2027 (مرجع زمني فقط)")
                }
                TextButton(onClick = {
                    curriculumUriHandler.openUri(YemenSchoolCurriculumCatalog.adenCurrentExamReadiness2026_2027)
                }) {
                    Text("فتح متابعة اختبارات عدن 2026–2027 (ليست قائمة مقررات)")
                }
            }
            val sanaaGradeBooksUrl = YemenSchoolCurriculumCatalog.archivedGradeFor(
                selectedSchoolSystem, grade
            )?.archiveUrl
            if (sanaaGradeBooksUrl != null) {
                TextButton(onClick = { curriculumUriHandler.openUri(sanaaGradeBooksUrl) }) {
                    Text("فتح إعلان كتب 2025 (أرشيف)")
                }
            }
            val currentBookReferences = YemenSchoolCurriculumCatalog.currentBookReferencesFor(
                selectedSchoolSystem, grade
            )
            if (selectedSchoolSystem == SchoolSystem.SANAA && currentBookReferences.isEmpty()) {
                Text(
                    "لم تُفهرس بعد إحالات كتب موثقة لهذا الصف للعام 1448هـ / 2026–2027م؛ ولن تُعرض كتب 2025 كبديل.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
            }
            if (selectedSchoolSystem == SchoolSystem.SANAA) {
                Text(
                    "إحالات الكتب التي أمكن توثيقها لهذا الصف: ${currentBookReferences.size}. هذا عدد المراجع المتاحة فقط، وليس دليلاً على اكتمال قائمة مواد الصف أو مقرراته.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
            }
            currentBookReferences.forEach { book ->
                TextButton(onClick = { curriculumUriHandler.openUri(book.sourceUrl) }) {
                    Text(book.title)
                }
            }
            val currentCurriculumNotices = YemenSchoolCurriculumCatalog.currentNoticesFor(
                selectedSchoolSystem, grade
            )
            currentCurriculumNotices.forEach { notice ->
                Text(
                    notice.noteAr,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                TextButton(onClick = {
                    curriculumUriHandler.openUri(notice.sourceUrl)
                }) {
                    Text("فتح تعميم المقررات للفصل الدراسي الثاني")
                }
            }
            val regionalSubjectReference = YemenSchoolCurriculumCatalog.regionalSubjectsFor(region, grade)
            if (regionalSubjectReference != null) {
                Text(
                    "مواد ظاهرة في مرجع حضرموت الإقليمي: " + regionalSubjectReference.subjects.joinToString("، ") +
                        ". وتعرض البوابة " + regionalSubjectReference.listedPdfCount + " ملف PDF لهذا الصف (قد تشمل نسخاً وأنشطة متعددة). هذا مرجع إقليمي منفصل وليس بديلاً عن تحديد نظام المنهج.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                )
                TextButton(onClick = {
                    curriculumUriHandler.openUri(regionalSubjectReference.sourceUrl)
                }) {
                    Text("فتح فهرس كتب ومواد حضرموت")
                }
                val regionalBookFiles = YemenSchoolCurriculumCatalog.regionalBookFilesFor(region, grade)
                if (regionalBookFiles.isNotEmpty()) {
                    Text(
                        "روابط مباشرة لبعض ملفات هذا الصف (${regionalBookFiles.size}) من البوابة الإقليمية. القائمة جزئية ولا تعني اكتمال كتب الصف، وحقوق إعادة التوزيع غير مؤكدة.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
                    )
                    regionalBookFiles.forEach { file ->
                        TextButton(onClick = { curriculumUriHandler.openUri(file.sourceUrl) }) {
                            Text(file.title)
                        }
                    }
                }
            }
            Text("سيتم تخصيص المحتوى حسب المحافظة والنظام والصف.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        }

        if (formStep == 1 && isUniversity) {
            StudySectionTitle("المسار الجامعي")
            ProfileField("ابحث عن الجامعة أو الكلية", institutionSearchQuery) {
                institutionSearchQuery = it
            }
            val universityOptions = YemenEducationCatalog.searchInstitutions(
                institutionSearchQuery,
                InstitutionType.UNIVERSITY
            ) + YemenEducationCatalog.searchInstitutions(
                institutionSearchQuery,
                InstitutionType.COLLEGE
            )
            ProfileChoiceField(
                "نتائج دليل الجامعات والكليات",
                institution,
                universityOptions.distinctBy { it.id }.map { it.nameAr } + "مؤسسة أخرى (إدخال يدوي)"
            ) { selected ->
                if (selected == "مؤسسة أخرى (إدخال يدوي)") {
                    institution = ""
                    institutionId = ""
                } else {
                    institution = selected
                    institutionId = YemenEducationCatalog.canonicalInstitutionId(selected).orEmpty()
                }
                college = ""
                department = ""
                program = ""
            }
            if (institutionId.isBlank() || institutionId.startsWith("ye-higher-education-user-")) {
                ProfileField("اسم الجامعة أو الكلية غير المدرجة", institution) {
                    institution = it
                    institutionId = YemenEducationCatalog.canonicalInstitutionId(it)
                        ?: if (it.isBlank()) "" else YemenEducationCatalog.provisionalHigherEducationId(it)
                }
            }
            Text(
                YemenEducationCatalog.institutionVerificationMessageAr(institutionId)
                    ?: "الدليل مرجعي أولي، والمؤسسة غير المدرجة تحصل على معرف محلي مؤقت لا يثبت الترخيص.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp
            )
            val institutionSource = YemenEducationCatalog.institutionSourceFor(institutionId)
            if (institutionSource != null) {
                TextButton(onClick = { curriculumUriHandler.openUri(institutionSource) }) {
                    Text("فتح مصدر إدراج المؤسسة")
                }
            }
            val collegeOptions = YemenEducationCatalog.collegesFor(institutionId)
            if (collegeOptions.isNotEmpty()) {
                ProfileChoiceField("الكلية", college, collegeOptions.map { it.nameAr }) {
                    college = it
                    department = ""
                    program = ""
                }
            } else {
                ProfileField("الكلية", college) { college = it }
            }
            val collegeSource = YemenEducationCatalog.collegeSourceFor(institutionId, college)
            if (collegeSource != null) {
                TextButton(onClick = { curriculumUriHandler.openUri(collegeSource) }) {
                    Text("عرض صفحة الكلية الرسمية والأقسام المنشورة")
                }
            }
            val departmentOptions = YemenEducationCatalog.departmentsFor(institutionId, college)
            if (departmentOptions.isNotEmpty()) {
                ProfileChoiceField("القسم", department, departmentOptions) {
                    department = it
                    program = ""
                }
            } else {
                ProfileField("القسم", department) { department = it }
            }
            val programOptions = YemenEducationCatalog.programsFor(institutionId, college, department)
            if (programOptions.isNotEmpty()) {
                ProfileChoiceField("التخصص", program, programOptions) { program = it }
            } else {
                ProfileField("التخصص", program) { program = it }
            }
            val selectedProgramReference = YemenEducationCatalog.programReferenceFor(
                institutionId, college, program, department
            )
            if (selectedProgramReference != null) {
                TextButton(onClick = { curriculumUriHandler.openUri(selectedProgramReference.sourceUrl) }) {
                    Text("مصدر التخصص: " + selectedProgramReference.academicYearLabel)
                }
            }
            ProfileChoiceField("المستوى الدراسي", level, YemenEducationCatalog.universityLevels) { level = it }
            ProfileChoiceField("الفصل الدراسي", semester, YemenEducationCatalog.semesters) { semester = it }
            ProfileField("السنة الأكاديمية", year) { year = it }
        }

        if (formStep == 1 && isInstitute) {
            StudySectionTitle("مسار المعهد")
            ProfileField("ابحث عن المعهد", instituteSearchQuery) {
                instituteSearchQuery = it
            }
            val instituteOptions = YemenEducationCatalog.searchInstitutions(
                instituteSearchQuery,
                InstitutionType.INSTITUTE
            )
            if (instituteOptions.isNotEmpty()) {
                ProfileChoiceField("نتائج دليل المعاهد", institution, instituteOptions.map { it.nameAr }) { selected ->
                    institution = selected
                    institutionId = YemenEducationCatalog.canonicalInstitutionId(selected).orEmpty()
                }
            }
            ProfileField("اسم المعهد", institution) {
                institution = it
                institutionId = YemenEducationCatalog.canonicalInstitutionId(it)
                    ?: if (it.isBlank()) "" else YemenEducationCatalog.provisionalInstituteId(it)
            }
            Text("بيانات المعاهد تاريخية وغير مكتملة؛ تحقق من استمرار عمل المعهد واعتماده. الاسم غير المدرج يحصل على معرف محلي مؤقت فقط.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = (11f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
            ProfileField("البرنامج التدريبي", program) { program = it }
            ProfileChoiceField("المستوى الدراسي", level, YemenEducationCatalog.instituteLevels) { level = it }
            ProfileChoiceField("الفصل الدراسي", semester, YemenEducationCatalog.semesters) { semester = it }
            ProfileField("السنة الأكاديمية", year) { year = it }
        }

        if (formStep == 2) {
            val candidate = buildCandidate()
            val summary = when (candidate.educationTrack) {
                "مدرسي" -> listOf(candidate.region, candidate.schoolSystem, candidate.schoolName, candidate.grade)
                "جامعي" -> listOf(candidate.institutionName, candidate.college, candidate.department, candidate.program, candidate.level, candidate.semester)
                "معهد" -> listOf(candidate.institutionName, candidate.program, candidate.level, candidate.semester)
                else -> emptyList()
            }.filter { it.isNotBlank() }.joinToString(" • ")
            StudySectionTitle("مراجعة المسار الدراسي")
            InfoCard(candidate.studentName, candidate.educationTrack + " • " + summary)
            InfoCard("حماية المحتوى", "لن تظهر الكتب أو المقررات أو التنزيلات إلا إذا تطابقت مع هوية الطالب ومؤسسته ومرحلته.")
        }

        if (validationMessage.isNotBlank()) {
            Text(validationMessage, color = MaterialTheme.colorScheme.error, fontSize = (12f * LocalStudentAgeUiProfile.current.bodyTextScale).sp)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (formStep > 0) {
                OutlinedButton(
                    onClick = { formStep--; validationMessage = "" },
                    modifier = Modifier.weight(1f).heightIn(min = LocalStudentAgeUiProfile.current.minimumControlHeightDp.dp),
                    shape = MaterialTheme.shapes.small
                ) { Text("السابق") }
            }
            Button(
                onClick = {
                    validationMessage = when (formStep) {
                        0 -> StudentRegistrationValidator.validateIdentity(name, age, track).orEmpty()
                        1 -> pathError(buildCandidate())
                        else -> pathError(buildCandidate())
                    }
                    if (validationMessage.isBlank()) {
                        if (formStep < 2) {
                            formStep++
                        } else {
                            onSave(buildCandidate())
                        }
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = LocalStudentAgeUiProfile.current.minimumControlHeightDp.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (formStep == 2) "حفظ الملف الدراسي" else "التالي")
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
        label.contains("اسم") -> "👤"
        label.contains("عمر") -> "🎂"
        label.contains("محافظ") || label.contains("منطقة") -> "📍"
        label.contains("نظام") -> "🏫"
        label.contains("مدرسة") -> "🏫"
        label.contains("جامعة") || label.contains("كلية") -> "🎓"
        label.contains("قسم") || label.contains("تخصص") || label.contains("برنامج") -> "📚"
        label.contains("صف") || label.contains("مستوى") || label.contains("فصل") -> "📖"
        label.contains("سنة") -> "🗓️"
        else -> "✨"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                        Text(illustration, fontSize = 30.sp)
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
