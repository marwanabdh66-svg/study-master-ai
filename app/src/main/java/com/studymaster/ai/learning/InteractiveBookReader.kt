package com.studymaster.ai.learning

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Slider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.studymaster.ai.data.local.BookReadingProgressEntity
import com.studymaster.ai.data.local.BookReadingProgressRepository

data class BookLineTranslation(
    val sourceText: String,
    val translatedText: String
) {
    fun isValid(): Boolean = sourceText.isNotBlank() && translatedText.isNotBlank() &&
        sourceText.length <= 2_000 && translatedText.length <= 4_000 &&
        '\n' !in sourceText && '\n' !in translatedText
}

object BookTranslationEngine {
    fun translateLines(text: String, translations: List<BookLineTranslation>): String {
        require(translations.all { it.isValid() })
        require(translations.map { it.sourceText }.distinct().size == translations.size)
        val bySource = translations.associate { it.sourceText to it.translatedText }
        return text.split('\n').joinToString("\n") { line -> bySource[line] ?: line }
    }
}

data class InteractiveBookPage(
    val pageId: String,
    val title: String,
    val body: String,
    val modelId: String? = null,
    val learningObjects: List<BookLearningObject> = emptyList(),
    val labBindings: Map<String, BookLabBinding> = emptyMap(),
    val lineTranslations: List<BookLineTranslation> = emptyList()
) {
    fun isValid(): Boolean = pageId.isNotBlank() && title.isNotBlank() &&
        title.length <= 200 && body.length <= 30_000 && lineTranslations.size <= 500 &&
        learningObjects.all { it.isValid() && it.pageId == pageId } &&
        learningObjects.map { it.objectId }.distinct().size == learningObjects.size &&
        labBindings.all { (objectId, binding) -> objectId == binding.objectId && learningObjects.any { it.objectId == objectId } } &&
        lineTranslations.all { it.isValid() && it.sourceText in (listOf(title) + body.split('\n')) } &&
        lineTranslations.map { it.sourceText }.distinct().size == lineTranslations.size
}


object InteractiveBookPackagePolicy {
    fun isValid(
        bookId: String,
        pages: List<InteractiveBookPage>,
        models: Map<String, ThreeDMesh>
    ): Boolean =
        bookId.isNotBlank() && pages.isNotEmpty() && pages.size <= 20_000 &&
            pages.all(InteractiveBookPage::isValid) &&
            pages.map { it.pageId }.distinct().size == pages.size &&
            models.keys.none(String::isBlank) &&
            models.values.all(ThreeDMesh::isValid) &&
            pages.all { page ->
                (page.modelId == null || page.modelId in models) &&
                    page.learningObjects.all { item ->
                        item.bookId == bookId &&
                            (item.modelId == null || item.modelId in models)
                    }
            } &&
            pages.flatMap { it.learningObjects }.map { it.objectId }.distinct().size ==
                pages.sumOf { it.learningObjects.size }
}

/**
 * Lightweight in-app book reader. Page content is supplied by the caller from a
 * permitted local book package; optional OBJ-imported meshes can be shown inline.
 */
@Composable
fun InteractiveBookReader(
    bookId: String,
    pages: List<InteractiveBookPage>,
    models: Map<String, ThreeDMesh> = emptyMap(),
    modifier: Modifier = Modifier,
    initialPageIndex: Int = 0,
    initialZoom: Float = 1f,
    onPageChanged: (Int) -> Unit = {},
    onProgressChanged: (pageIndex: Int, zoom: Float) -> Unit = { _, _ -> }
) {
    val valid = InteractiveBookPackagePolicy.isValid(bookId, pages, models)
    if (!valid) {
        Text("تعذر فتح الكتاب: بيانات الصفحات أو المجسمات غير مكتملة.", modifier = modifier)
        return
    }
    val speechContext = LocalContext.current
    val speechController = remember(bookId) { BilingualSpeechController(speechContext) }
    DisposableEffect(speechController) {
        onDispose { speechController.shutdown() }
    }
    var speechMessage by remember(bookId, pages.size) { mutableStateOf("") }
    var seekPage by remember(bookId, pages.size) {
        mutableFloatStateOf(initialPageIndex.coerceIn(pages.indices).toFloat())
    }
    var modelHidden by remember(bookId, pages.size) { mutableStateOf(false) }
    var showArabic by remember(bookId, pages.size) { mutableStateOf(false) }
    var session by remember(bookId, pages.size, models.keys, initialPageIndex, initialZoom) {
        mutableStateOf(
            InteractiveBookSession(
                bookId = bookId,
                pageCount = pages.size,
                currentPageIndex = initialPageIndex.takeIf { it in pages.indices } ?: 0,
                zoom = initialZoom.takeIf { it.isFinite() }?.coerceIn(
                    InteractiveBookSession.MIN_ZOOM, InteractiveBookSession.MAX_ZOOM
                ) ?: InteractiveBookSession.MIN_ZOOM,
                availableModelIds = models.keys
            )
        )
    }
    LaunchedEffect(session.currentPageIndex) {
        seekPage = session.currentPageIndex.toFloat()
    }
    val page = pages[session.currentPageIndex]
    val flipAngle = remember(bookId) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    fun turnPage(forward: Boolean) {
        scope.launch {
            if (flipAngle.isRunning) return@launch
            flipAngle.animateTo(
                if (forward) BookPageFlipGeometry.TURN_ANGLE_DEGREES
                else -BookPageFlipGeometry.TURN_ANGLE_DEGREES,
                tween(320)
            )
            session = if (forward) session.nextPage() else session.previousPage()
            onPageChanged(session.currentPageIndex)
            onProgressChanged(session.currentPageIndex, session.zoom)
            flipAngle.snapTo(0f)
        }
    }
    val selectedModelId = if (modelHidden) null else session.selectedModelId ?: page.modelId
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            if (showArabic) BookTranslationEngine.translateLines(page.title, page.lineTranslations) else page.title,
            style = MaterialTheme.typography.titleLarge
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تقدم القراءة", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${session.currentPageIndex + 1} / ${pages.size}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                LinearProgressIndicator(
                    progress = { (session.currentPageIndex + 1).toFloat() / pages.size },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                if (pages.size > 1) {
                    Slider(
                        value = seekPage,
                        onValueChange = { selected ->
                            if (!flipAngle.isRunning) seekPage = selected.coerceIn(0f, pages.lastIndex.toFloat())
                        },
                        onValueChangeFinished = {
                            if (!flipAngle.isRunning) {
                                val selectedPage = seekPage.toInt().coerceIn(pages.indices)
                                if (selectedPage != session.currentPageIndex) {
                                    session = session.copy(currentPageIndex = selectedPage)
                                    modelHidden = false
                                    onPageChanged(selectedPage)
                                    onProgressChanged(selectedPage, session.zoom)
                                }
                            }
                        },
                        valueRange = 0f..pages.lastIndex.toFloat(),
                        enabled = !flipAngle.isRunning
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().graphicsLayer {
                rotationY = flipAngle.value
                scaleX = BookPageFlipGeometry.horizontalScale(flipAngle.value)
                cameraDistance = 24f * density
            }
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (showArabic) BookTranslationEngine.translateLines(page.body, page.lineTranslations) else page.body,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = (16f * session.zoom).sp,
                    lineHeight = (25f * session.zoom).sp
                )
                Text("صفحة ${session.currentPageIndex + 1} من ${pages.size}")
            }
        }
        // In the Arabic RTL layout, Start is the visual right edge.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            Button(
                enabled = page.lineTranslations.isNotEmpty(),
                onClick = { showArabic = !showArabic }
            ) {
                Text(if (showArabic) "عرض الإنجليزية" else "ترجمة الصفحة")
            }
        }
        if (showArabic && page.lineTranslations.isEmpty()) {
            Text("لا تتوفر ترجمة موثقة لهذه الصفحة؛ لم يتم إنشاء ترجمة تخمينية.")
        } else if (showArabic) {
            val originalLineCount = (listOf(page.title) + page.body.split('\n')).filter { it.isNotBlank() }.distinct().size
            if (page.lineTranslations.size < originalLineCount) {
                Text("تنبيه: الترجمة جزئية (" + page.lineTranslations.size + " من " + originalLineCount + " سطراً). بقيت الأسطر غير المترجمة بلغتها الأصلية.")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(onClick = {
                val spoken = speechController.speak(page.title + "\n" + page.body, "en")
                speechMessage = if (spoken) "أُرسل النص الإنجليزي إلى محرك الصوت." else "الصوت الإنجليزي غير جاهز على هذا الجهاز."
            }) { Text("استمع بالإنجليزية") }
            Button(
                enabled = page.lineTranslations.isNotEmpty(),
                onClick = {
                    val arabicText = page.lineTranslations.joinToString("\n") { it.translatedText }
                    val spoken = speechController.speak(arabicText, "ar")
                    speechMessage = if (spoken) "أُرسل النص العربي المترجم إلى محرك الصوت." else "الصوت العربي غير جاهز على هذا الجهاز."
                }
            ) { Text("استمع بالعربية") }
        }
        if (speechMessage.isNotBlank()) Text(speechMessage)
        if (page.learningObjects.isEmpty()) {
            Text(
                "لم تُفهرس عناصر هذه الصفحة بعد؛ لا تُعد الصفحة مكتملة المختبرات حتى تُراجع عناصرها.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            val coverage = BookPageLabCoverage.summarize(page)
            Text(
                "مختبرات عناصر الصفحة: ${coverage.readyCount} من ${coverage.totalCount} جاهزة" +
                    if (coverage.pendingCount > 0) " — ${coverage.pendingCount} قيد الإعداد" else "",
                color = if (coverage.isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
        page.learningObjects.forEach { learningObject ->
            BookObjectLabExperience(
                item = learningObject,
                binding = page.labBindings[learningObject.objectId],
                mesh = learningObject.modelId?.let(models::get),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (page.modelId != null && page.learningObjects.none { it.modelId == page.modelId }) {
            Text(
                "هذا المجسم مرتبط بالصفحة العامة وليس بعنصر تعليمي محدد؛ أضف modelId إلى العنصر لربطه بالشرح.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (models.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                models.keys.forEach { modelId ->
                    Button(
                        enabled = selectedModelId != modelId,
                        onClick = { modelHidden = false; session = session.selectModel(modelId) }
                    ) { Text(modelId) }
                }
                Button(
                    enabled = selectedModelId != null,
                    onClick = { modelHidden = true; session = session.selectModel(null) }
                ) { Text("إخفاء المجسم") }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = session.currentPageIndex > 0 && !flipAngle.isRunning,
                        onClick = { turnPage(forward = false) }
                    ) { Text("السابق") }
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = session.currentPageIndex < pages.lastIndex && !flipAngle.isRunning,
                        onClick = { turnPage(forward = true) }
                    ) { Text("التالي") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("حجم عرض الصفحة", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "${(session.zoom * 100).toInt()}٪",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Button(
                        enabled = session.zoom > InteractiveBookSession.MIN_ZOOM,
                        onClick = {
                            session = session.zoomOut()
                            onProgressChanged(session.currentPageIndex, session.zoom)
                        }
                    ) { Text("−") }
                    Button(
                        enabled = session.zoom < InteractiveBookSession.MAX_ZOOM,
                        onClick = {
                            session = session.zoomIn()
                            onProgressChanged(session.currentPageIndex, session.zoom)
                        }
                    ) { Text("+") }
                    Button(
                        enabled = session.zoom != 1f,
                        onClick = {
                            session = session.copy(zoom = 1f)
                            onProgressChanged(session.currentPageIndex, session.zoom)
                        }
                    ) { Text("إعادة") }
                }
            }
        }
    }
}


/** Connects the reader to Room so page and zoom progress persist offline per student and book. */
@Composable
fun PersistedInteractiveBookReader(
    studentScopeId: String,
    bookId: String,
    pages: List<InteractiveBookPage>,
    repository: BookReadingProgressRepository,
    models: Map<String, ThreeDMesh> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val progress by repository.observe(studentScopeId, bookId).collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    InteractiveBookReader(
        bookId = bookId,
        pages = pages,
        models = models,
        modifier = modifier,
        initialPageIndex = progress?.currentPageIndex ?: 0,
        initialZoom = progress?.zoom ?: 1f,
        onProgressChanged = { pageIndex, zoom ->
            scope.launch {
                repository.save(
                    BookReadingProgressEntity(
                        studentScopeId = studentScopeId.trim(),
                        bookId = bookId.trim(),
                        currentPageIndex = pageIndex,
                        zoom = zoom,
                        updatedAtEpochMillis = System.currentTimeMillis().coerceAtLeast(0L)
                    )
                )
            }
        }
    )
}
