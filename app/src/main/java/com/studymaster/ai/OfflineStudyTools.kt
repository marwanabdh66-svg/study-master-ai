package com.studymaster.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studymaster.ai.data.local.ReviewCardEntity
import com.studymaster.ai.data.local.ReviewCardRepository
import com.studymaster.ai.data.local.StudentQuestionBankRepository
import com.studymaster.ai.data.local.StudentQuestionEntity
import com.studymaster.ai.data.local.StudentExperiencePolicy
import com.studymaster.ai.data.local.StudyMasterDatabase
import com.studymaster.ai.data.local.StudyTaskEntity
import com.studymaster.ai.data.local.StudyScheduleRepository
import com.studymaster.ai.learning.StudyTask
import com.studymaster.ai.learning.StudyProgressAnalytics
import com.studymaster.ai.learning.WeeklyStudySlot
import com.studymaster.ai.learning.WeeklyStudySchedulePolicy
import com.studymaster.ai.learning.SchedulableStudyTask
import com.studymaster.ai.learning.StudyTimeWindow
import com.studymaster.ai.learning.WeeklyStudyScheduleEngine
import com.studymaster.ai.learning.ArabicSpeechController
import com.studymaster.ai.learning.OfflineScienceAssistant
import com.studymaster.ai.learning.OfflineLanguagePractice
import com.studymaster.ai.learning.LanguageExercise
import com.studymaster.ai.learning.StepByStepMathSolver
import kotlinx.coroutines.launch
import java.util.UUID

private object HomeworkExpressionParser {
    private val expression = Regex("([+\\-]?[0-9٠-٩]+(?:[٫.][0-9٠-٩]+)?)\\s*([+\\-×*/÷])\\s*([+\\-]?[0-9٠-٩]+(?:[٫.][0-9٠-٩]+)?)")
    fun solve(text: String): String {
        val match = expression.find(text) ?: throw IllegalArgumentException("لم أجد عملية حسابية بسيطة. راجع النص المكتوب أو أدخل العددين والعملية.")
        val left = match.groupValues[1]
        val operator = match.groupValues[2]
        val right = match.groupValues[3]
        val result = StepByStepMathSolver.solve(left, operator, right)
        return result.steps.joinToString("\n") { it.title + ": " + it.explanation } +
            "\nالناتج: " + result.result
    }
}

@Composable
internal fun OfflineStudyTools(profile: com.studymaster.ai.data.local.StudentStudyProfile, speech: ArabicSpeechController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val policy = remember(profile) { StudentExperiencePolicy.resolve(profile) }
    val database = remember(context) { StudyMasterDatabase.getInstance(context) }
    val reviewRepository = remember(database) { ReviewCardRepository(database.reviewCardDao(), database) }
    val questionRepository = remember(database) { StudentQuestionBankRepository(database.studentQuestionDao()) }
    val studentQuestions by remember(policy.studentScopeId, policy.contentScope.institutionId) {
        questionRepository.observeForStudent(policy, "math-basics")
    }.collectAsState(initial = emptyList())
    val dueCardsFlow = remember(policy.studentScopeId, policy.contentScope.institutionId) {
        reviewRepository.observeDue(policy, System.currentTimeMillis())
    }
    val dueCards by dueCardsFlow.collectAsState(initial = emptyList())

    var homeworkText by remember { mutableStateOf("") }
    var homeworkAnswer by remember { mutableStateOf("") }
    var left by remember { mutableStateOf("12") }
    var right by remember { mutableStateOf("3") }
    var operator by remember { mutableStateOf("÷") }
    var mathAnswer by remember { mutableStateOf("") }
    var scienceA by remember { mutableStateOf("100") }
    var scienceB by remember { mutableStateOf("20") }
    var scienceType by remember { mutableStateOf("density") }
    var scienceAnswer by remember { mutableStateOf("") }
    var languagePrompt by remember { mutableStateOf("اكتب عكس كلمة hot باللغة الإنجليزية.") }
    var languageExpected by remember { mutableStateOf("cold") }
    var languageInput by remember { mutableStateOf("") }
    var languageResult by remember { mutableStateOf("") }
    var voiceMessage by remember { mutableStateOf("") }
    var cardPrompt by remember { mutableStateOf("") }
    var cardAnswer by remember { mutableStateOf("") }
    var cardMessage by remember { mutableStateOf("") }
    var revealedCardIds by remember { mutableStateOf(emptySet<String>()) }
    var scheduleDay by remember { mutableStateOf("1") }
    var scheduleStart by remember { mutableStateOf("480") }
    var scheduleDuration by remember { mutableStateOf("45") }
    var scheduleSecondStart by remember { mutableStateOf("540") }
    var scheduleSecondDuration by remember { mutableStateOf("30") }
    var scheduleMessage by remember { mutableStateOf("") }
    var questionPrompt by remember { mutableStateOf("") }
    var questionA by remember { mutableStateOf("") }
    var questionB by remember { mutableStateOf("") }
    var questionC by remember { mutableStateOf("") }
    var questionD by remember { mutableStateOf("") }
    var questionCorrect by remember { mutableStateOf("1") }
    var questionExplanation by remember { mutableStateOf("") }
    var questionMessage by remember { mutableStateOf("") }
    val speechRecognitionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                languageInput = spoken
                voiceMessage = "تم استلام النص من خدمة التعرف على الكلام على الجهاز."
            } else voiceMessage = "لم يتم التعرف على كلام واضح."
        } else voiceMessage = "لم تكتمل عملية الإدخال الصوتي."
    }
    val microphonePermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-YE")
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث الآن")
            }
            runCatching { speechRecognitionLauncher.launch(intent) }
                .onFailure { voiceMessage = "خدمة التعرف الصوتي غير متاحة على هذا الجهاز." }
        } else voiceMessage = "يلزم السماح بالميكروفون لاستخدام الإدخال الصوتي."
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("أدوات تعلم تعمل دون إنترنت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text("هذه أدوات محلية محددة النطاق؛ لا تدّعي فهم الصور أو توليد إجابات بالذكاء الاصطناعي.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("حل عملية من الواجب", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    "بعد معاينة الصورة، اكتب العملية الحسابية الظاهرة فيها. هذه الأداة تحل العمليات الحسابية المدعومة فقط؛ لا تستخرج النص من الصورة ولا تحل الأسئلة المقالية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = homeworkText,
                    onValueChange = { homeworkText = it; homeworkAnswer = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("اكتب العملية الحسابية") },
                    placeholder = { Text("مثال: 12 × 3 + 4") },
                    minLines = 2,
                    maxLines = 4
                )
                Button(
                    onClick = {
                        homeworkAnswer = runCatching { HomeworkExpressionParser.solve(homeworkText.trim()) }
                            .getOrElse { it.message ?: "تعذر حل العملية. راجع صياغة السؤال." }
                    },
                    enabled = homeworkText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Functions, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("احسب الناتج")
                }
                if (homeworkAnswer.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("نتيجة العملية", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text(homeworkAnswer, color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مساعد الرياضيات خطوة بخطوة", fontWeight = FontWeight.Bold)
                OutlinedTextField(left, { left = it }, label = { Text("العدد الأول") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("+", "−", "×", "÷").forEach { op ->
                        OutlinedButton(onClick = { operator = if (op == "−") "-" else op }) { Text(op) }
                    }
                }
                OutlinedTextField(right, { right = it }, label = { Text("العدد الثاني") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    mathAnswer = runCatching {
                        val solution = StepByStepMathSolver.solve(left, operator, right)
                        solution.steps.joinToString("\n") { it.title + ": " + it.explanation } +
                            "\nالناتج: " + solution.result
                    }.getOrElse { it.message ?: "تعذر الحل." }
                }, modifier = Modifier.fillMaxWidth()) { Text("اشرح الحل") }
                if (mathAnswer.isNotBlank()) Text(mathAnswer, color = MaterialTheme.colorScheme.primary)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مساعد العلوم", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("density" to "الكثافة", "speed" to "السرعة", "force" to "القوة", "work" to "الشغل").forEach { (key, label) ->
                        OutlinedButton(onClick = { scienceType = key }) { Text(label) }
                    }
                }
                OutlinedTextField(scienceA, { scienceA = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (scienceType == "density") "الكتلة بالكيلوجرام" else if (scienceType == "speed") "المسافة بالمتر" else if (scienceType == "force") "الكتلة بالكيلوجرام" else "القوة بالنيوتن") })
                OutlinedTextField(scienceB, { scienceB = it }, modifier = Modifier.fillMaxWidth(), label = { Text(if (scienceType == "density") "الحجم بالمتر المكعب" else if (scienceType == "speed") "الزمن بالثانية" else if (scienceType == "force") "التسارع بالمتر/ثانية²" else "الإزاحة بالمتر") })
                Button(onClick = {
                    scienceAnswer = runCatching {
                        val answer = OfflineScienceAssistant.calculate(scienceType, scienceA.toDouble(), scienceB.toDouble())
                        answer.explanation + "\nالناتج: " + answer.result + " " + answer.unit
                    }.getOrElse { it.message ?: "تحقق من القيم." }
                }, modifier = Modifier.fillMaxWidth()) { Text("احسب واشرح") }
                if (scienceAnswer.isNotBlank()) Text(scienceAnswer, color = MaterialTheme.colorScheme.primary)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("تدريب اللغة الإنجليزية", fontWeight = FontWeight.Bold)
                OutlinedTextField(languagePrompt, { languagePrompt = it }, modifier = Modifier.fillMaxWidth(), label = { Text("السؤال") })
                OutlinedTextField(languageExpected, { languageExpected = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الإجابة المقبولة") })
                OutlinedTextField(languageInput, { languageInput = it }, modifier = Modifier.fillMaxWidth(), label = { Text("إجابتك") })
                OutlinedButton(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-YE")
                            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث لإدخال إجابتك")
                        }
                        runCatching { speechRecognitionLauncher.launch(intent) }
                            .onFailure { voiceMessage = "خدمة التعرف الصوتي غير متاحة على هذا الجهاز." }
                    } else microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }, modifier = Modifier.fillMaxWidth()) { Text("إدخال الإجابة بالصوت — يفضّل المعالجة دون اتصال") }
                if (voiceMessage.isNotBlank()) Text(voiceMessage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = {
                    languageResult = runCatching {
                        val exercise = LanguageExercise("local-language-practice", languagePrompt, listOf(languageExpected), "قارن إجابتك بالإجابة المقبولة.")
                        if (OfflineLanguagePractice.grade(exercise, languageInput)) "إجابة صحيحة وفق الإجابة المقبولة." else "ليست مطابقة للإجابة المقبولة. جرّب مرة أخرى."
                    }.getOrElse { it.message ?: "تعذر التصحيح." }
                }, modifier = Modifier.fillMaxWidth()) { Text("تحقق من الإجابة") }
                if (languageResult.isNotBlank()) Text(languageResult, color = MaterialTheme.colorScheme.primary)
                OutlinedButton(onClick = { speech.speakArabic(languagePrompt) }, modifier = Modifier.fillMaxWidth()) { Text("استمع إلى السؤال بالعربية عبر صوت الجهاز") }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("بطاقات المراجعة المحفوظة", fontWeight = FontWeight.Bold)
                Text("البطاقات محفوظة محلياً ومفصولة حسب ملف الطالب والمؤسسة. البطاقات القديمة غير المنسوبة إلى طالب لا تظهر هنا.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(cardPrompt, { cardPrompt = it }, modifier = Modifier.fillMaxWidth(), label = { Text("وجه البطاقة / السؤال") })
                OutlinedTextField(cardAnswer, { cardAnswer = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الإجابة") })
                Button(enabled = policy.isConfigured && cardPrompt.isNotBlank() && cardAnswer.isNotBlank(), onClick = {
                    scope.launch {
                        runCatching {
                            val now = System.currentTimeMillis()
                            reviewRepository.save(
                                ReviewCardEntity(
                                    cardId = UUID.randomUUID().toString(),
                                    institutionId = policy.contentScope.institutionId,
                                    subjectId = "student-review",
                                    prompt = cardPrompt.trim(),
                                    expectedAnswer = cardAnswer.trim(),
                                    dueAtEpochMillis = now,
                                    updatedAtEpochMillis = now,
                                    studentScopeId = policy.studentScopeId
                                ), policy
                            )
                            cardPrompt = ""
                            cardAnswer = ""
                            cardMessage = "حُفظت البطاقة في هذا الملف الدراسي."
                        }.onFailure { cardMessage = it.message ?: "تعذر حفظ البطاقة." }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("حفظ بطاقة مراجعة") }
                if (cardMessage.isNotBlank()) Text(cardMessage, color = MaterialTheme.colorScheme.primary)
                if (dueCards.isEmpty()) Text("لا توجد بطاقات مستحقة للمراجعة الآن.")
                dueCards.forEach { card ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(card.prompt, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            if (card.cardId in revealedCardIds) {
                                Text(card.expectedAnswer, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = {
                                        scope.launch {
                                            runCatching { reviewRepository.grade(card, policy, 1, System.currentTimeMillis()) }
                                                .onSuccess { revealedCardIds = revealedCardIds - card.cardId }
                                                .onFailure { cardMessage = it.message ?: "تعذر تحديث موعد المراجعة." }
                                        }
                                    }) { Text("نسيتها") }
                                    Button(onClick = {
                                        scope.launch {
                                            runCatching { reviewRepository.grade(card, policy, 5, System.currentTimeMillis()) }
                                                .onSuccess { revealedCardIds = revealedCardIds - card.cardId }
                                                .onFailure { cardMessage = it.message ?: "تعذر تحديث موعد المراجعة." }
                                        }
                                    }) { Text("تذكرتها") }
                                }
                            } else {
                                OutlinedButton(onClick = { revealedCardIds = revealedCardIds + card.cardId }) {
                                    Text("إظهار الإجابة")
                                }
                            }
                        }
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("بنك أسئلتك المحلي", fontWeight = FontWeight.Bold)
                Text("يمكنك إنشاء أسئلة تدريبية خاصة بك. ستبقى موسومة بأنها من إنشاء الطالب وليست أسئلة رسمية أو موثقة من وزارة أو جامعة.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(questionPrompt, { questionPrompt = it }, modifier = Modifier.fillMaxWidth(), label = { Text("نص السؤال") })
                OutlinedTextField(questionA, { questionA = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الخيار الأول") })
                OutlinedTextField(questionB, { questionB = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الخيار الثاني") })
                OutlinedTextField(questionC, { questionC = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الخيار الثالث") })
                OutlinedTextField(questionD, { questionD = it }, modifier = Modifier.fillMaxWidth(), label = { Text("الخيار الرابع") })
                OutlinedTextField(questionCorrect, { questionCorrect = it }, modifier = Modifier.fillMaxWidth(), label = { Text("رقم الإجابة الصحيحة من 1 إلى 4") })
                OutlinedTextField(questionExplanation, { questionExplanation = it }, modifier = Modifier.fillMaxWidth(), label = { Text("شرح الإجابة") })
                Button(
                    enabled = policy.isConfigured && questionPrompt.isNotBlank() &&
                        listOf(questionA, questionB, questionC, questionD).all { it.isNotBlank() },
                    onClick = {
                        scope.launch {
                            runCatching {
                                val academic = policy.contentScope
                                val correct = questionCorrect.toInt() - 1
                                val item = StudentQuestionEntity(
                                    questionId = UUID.randomUUID().toString(),
                                    studentScopeId = policy.studentScopeId,
                                    institutionId = academic.institutionId,
                                    subjectId = "math-basics",
                                    gradeOrLevel = academic.grade.ifBlank { academic.level },
                                    semester = academic.semester.ifBlank { "غير محدد" },
                                    academicYear = academic.academicYear.ifBlank { "غير محدد" },
                                    schoolSystem = academic.schoolSystem,
                                    college = academic.college,
                                    department = academic.department,
                                    program = academic.program,
                                    prompt = questionPrompt.trim(),
                                    optionA = questionA.trim(),
                                    optionB = questionB.trim(),
                                    optionC = questionC.trim(),
                                    optionD = questionD.trim(),
                                    correctOptionIndex = correct,
                                    explanation = questionExplanation.trim(),
                                    difficulty = 1,
                                    sourceReference = null,
                                    updatedAtEpochMillis = System.currentTimeMillis()
                                )
                                questionRepository.save(item, policy)
                                questionPrompt = ""
                                questionA = ""
                                questionB = ""
                                questionC = ""
                                questionD = ""
                                questionExplanation = ""
                                questionCorrect = "1"
                                questionMessage = "تم حفظ السؤال في بنكك المحلي ضمن ملفك الدراسي."
                            }.onFailure { questionMessage = it.message ?: "تعذر حفظ السؤال." }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("حفظ السؤال في البنك المحلي") }
                if (questionMessage.isNotBlank()) Text(questionMessage, color = MaterialTheme.colorScheme.primary)
                Text("الأسئلة المحفوظة: " + studentQuestions.size, fontWeight = FontWeight.SemiBold)
                studentQuestions.take(10).forEach { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.prompt, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text("سؤال من إنشاء الطالب • لا يحمل اعتماداً رسمياً", color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelSmall)
                            OutlinedButton(onClick = {
                                scope.launch { questionRepository.delete(item.questionId, policy) }
                            }) { Text("حذف السؤال") }
                        }
                    }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("الجدول الأسبوعي — فحص التعارض", fontWeight = FontWeight.Bold)
                OutlinedTextField(scheduleDay, { scheduleDay = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اليوم من 1 إلى 7") })
                OutlinedTextField(scheduleStart, { scheduleStart = it }, modifier = Modifier.fillMaxWidth(), label = { Text("بداية الفترة بالدقائق من منتصف الليل") })
                OutlinedTextField(scheduleDuration, { scheduleDuration = it }, modifier = Modifier.fillMaxWidth(), label = { Text("مدة الفترة الأولى بالدقائق") })
                OutlinedTextField(scheduleSecondStart, { scheduleSecondStart = it }, modifier = Modifier.fillMaxWidth(), label = { Text("بداية الفترة الثانية بالدقائق") })
                OutlinedTextField(scheduleSecondDuration, { scheduleSecondDuration = it }, modifier = Modifier.fillMaxWidth(), label = { Text("مدة الفترة الثانية بالدقائق") })
                Button(onClick = {
                    scheduleMessage = runCatching {
                        val slots = listOf(
                            WeeklyStudySlot(scheduleDay.toInt(), scheduleStart.toInt(), scheduleDuration.toInt(), "local-slot-a"),
                            WeeklyStudySlot(scheduleDay.toInt(), scheduleSecondStart.toInt(), scheduleSecondDuration.toInt(), "local-slot-b")
                        )
                        if (WeeklyStudySchedulePolicy.validate(slots)) "الفترتان صحيحتان ولا تتداخلان في اليوم المحدد." else "يوجد تداخل بين الفترتين أو أن إحدى الفترتين خارج حدود اليوم."
                    }.getOrElse { "أدخل أرقاماً صحيحة." }
                }, modifier = Modifier.fillMaxWidth()) { Text("تحقق من الفترتين") }
                if (scheduleMessage.isNotBlank()) Text(scheduleMessage, color = MaterialTheme.colorScheme.primary)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("حالة الاشتراكات والأمان", fontWeight = FontWeight.Bold)
                Text("لا تُفتح أي ميزة مدفوعة اعتماداً على قيمة محفوظة محلياً فقط. التحقق من الدفع والاستحقاق يحتاج جهة موثوقة، لذلك لا يوجد دفع أو تفعيل اشتراك مزعوم في وضع العمل دون خادم.")
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
internal fun StudyProgressCard(tasks: List<StudyTaskEntity>) {
    val summary = runCatching {
        StudyProgressAnalytics.summarize(tasks.map {
            StudyTask(it.taskId, it.subjectName, it.estimatedMinutes, it.priority, it.dueAtEpochMillis, it.isCompleted)
        })
    }.getOrNull()
    if (summary != null) {
        val progress = (summary.completionPercentage.coerceIn(0, 100) / 100f)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.material3.Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        androidx.compose.material3.Icon(
                            androidx.compose.material.icons.Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(9.dp).size(22.dp)
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("تحليل تقدمك الدراسي", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("تابع إنجاز مهامك خطوة بخطوة", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${summary.completionPercentage.coerceIn(0, 100)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("المهام المكتملة", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        Text("${summary.completedTasks} من ${summary.totalTasks}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("المهام المتبقية", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        Text("${summary.pendingTasks}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("دقائق الإنجاز", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        Text("${summary.completedMinutes} / ${summary.plannedMinutes}", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun WeeklyStudyScheduleCard(
    tasks: List<StudyTaskEntity>,
    policy: StudentExperiencePolicy
) {
    val context = LocalContext.current
    val database = remember(context) { StudyMasterDatabase.getInstance(context) }
    val repository = remember(database) { StudyScheduleRepository(database.studyScheduleBlockDao()) }
    val savedBlocks by remember(policy.studentScopeId) {
        repository.observe(policy)
    }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var day by remember { mutableStateOf("1") }
    var start by remember { mutableStateOf("960") }
    var end by remember { mutableStateOf("1080") }
    var message by remember { mutableStateOf("") }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp).size(22.dp)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("خطة مذاكرة أسبوعية", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("خطة محفوظة خاصة بملفك الدراسي", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                Text(savedBlocks.size.toString(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
            }
            Text("حدد اليوم والفترة المناسبة؛ سيقسم التطبيق المهام غير المكتملة حسب الأولوية والموعد ويحفظ الخطة محلياً لهذا الطالب.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(day, { day = it }, modifier = Modifier.fillMaxWidth(), label = { Text("اليوم: 1 السبت إلى 7 الجمعة") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(start, { start = it }, modifier = Modifier.weight(1f), label = { Text("بداية الوقت بالدقائق") }, singleLine = true)
                OutlinedTextField(end, { end = it }, modifier = Modifier.weight(1f), label = { Text("نهاية الوقت بالدقائق") }, singleLine = true)
            }
            Button(
                enabled = policy.isConfigured,
                onClick = {
                    val generated = runCatching {
                        val window = StudyTimeWindow(day.toInt(), start.toInt(), end.toInt())
                        WeeklyStudyScheduleEngine.create(
                            tasks.map { SchedulableStudyTask(it.taskId, it.title, it.estimatedMinutes, it.priority, it.dueAtEpochMillis, it.isCompleted) },
                            listOf(window)
                        )
                    }
                    generated.onSuccess { blocks ->
                        scope.launch {
                            runCatching {
                                repository.replace(policy, blocks, System.currentTimeMillis().coerceAtLeast(0L))
                            }.onSuccess {
                                message = if (blocks.isEmpty()) "لا توجد مهام ضمن الفترة؛ تم تحديث الخطة المحفوظة." else "تم حفظ " + blocks.size + " فترة مذاكرة لهذا الطالب."
                            }.onFailure {
                                message = it.message ?: "تعذر حفظ الخطة."
                            }
                        }
                    }.onFailure { message = it.message ?: "تعذر إنشاء الخطة." }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) { Text("إنشاء وحفظ الخطة", fontWeight = FontWeight.Bold) }
            if (!policy.isConfigured) Text("أكمل الملف الدراسي لحفظ خطة خاصة بك.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            Text("الفترات المحفوظة", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            if (savedBlocks.isEmpty()) {
                Text("لا توجد خطة محفوظة حالياً.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            } else {
                savedBlocks.forEach { block ->
                    androidx.compose.material3.Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(
                                androidx.compose.material.icons.Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(block.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "اليوم ${block.dayOfWeek} • ${block.startMinute / 60}:${(block.startMinute % 60).toString().padStart(2, '0')} – ${block.endMinute / 60}:${(block.endMinute % 60).toString().padStart(2, '0')}" + if (block.isPartial) " • جزء من المهمة" else "",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
