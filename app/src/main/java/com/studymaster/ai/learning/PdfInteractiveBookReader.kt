package com.studymaster.ai.learning

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.studymaster.ai.data.local.BookReadingProgressEntity
import com.studymaster.ai.data.local.BookReadingProgressRepository

/** Pure swipe-to-page mapping, separated so edge cases can be unit tested. */
object BookPageSwipe {
    fun targetPage(
        currentPage: Int,
        pageCount: Int,
        horizontalTravelPx: Float,
        thresholdPx: Float = 72f,
        isRightToLeft: Boolean = false
    ): Int? {
        if (pageCount <= 0 || currentPage !in 0 until pageCount ||
            !horizontalTravelPx.isFinite() || !thresholdPx.isFinite() || thresholdPx <= 0f
        ) return null
        val advances = if (isRightToLeft) horizontalTravelPx >= thresholdPx
            else horizontalTravelPx <= -thresholdPx
        val goesBack = if (isRightToLeft) horizontalTravelPx <= -thresholdPx
            else horizontalTravelPx >= thresholdPx
        return when {
            advances && currentPage < pageCount - 1 -> currentPage + 1
            goesBack && currentPage > 0 -> currentPage - 1
            else -> null
        }
    }
}



data class PdfPageTextTranslation(
    val sourceText: String,
    val translatedText: String,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
) {
    fun isValid(): Boolean = sourceText.isNotBlank() && translatedText.isNotBlank() &&
        sourceText.length <= 2_000 && translatedText.length <= 4_000 &&
        listOf(left, top, width, height).all(Float::isFinite) &&
        left >= 0f && top >= 0f && width > 0f && height > 0f &&
        left + width <= 1f && top + height <= 1f
}

/**
 * Offline PDF page reader for a permitted local book file. Page-specific learning
 * objects are supplied from a verified manifest and rendered below their PDF page.
 */
@Composable
fun PdfInteractiveBookReader(
    studentScopeId: String,
    bookId: String,
    documentUri: Uri,
    repository: BookReadingProgressRepository,
    pageObjects: Map<Int, List<BookLearningObject>> = emptyMap(),
    pageLabBindings: Map<Int, Map<String, BookLabBinding>> = emptyMap(),
    pageModels: Map<Int, Map<String, ThreeDMesh>> = emptyMap(),
    pageAssets: Map<Int, List<ThreeDAssetDescriptor>> = emptyMap(),
    pageAssetUris: Map<Int, Map<String, Uri>> = emptyMap(),
    pageTranslations: Map<Int, List<PdfPageTextTranslation>> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isRightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    if (pageTranslations.size > 20_000 || pageTranslations.values.any { it.size > 1_000 }) {
        Text("تعذر فتح الترجمة: عدد مناطق النص يتجاوز الحد المسموح.", modifier = modifier)
        return
    }
    val speechController = remember(bookId, documentUri) { BilingualSpeechController(context) }
    DisposableEffect(speechController) {
        onDispose { speechController.shutdown() }
    }
    var speechMessage by remember(bookId, documentUri) { mutableStateOf("") }
    if (pageTranslations.any { (index, regions) -> index < 0 || regions.any { !it.isValid() } }) {
        Text("تعذر عرض الترجمة: بيانات مواضع النص غير صالحة.", modifier = modifier)
        return
    }
    if (pageModels.values.any { models -> models.keys.any(String::isBlank) || models.values.any { !it.isValid() } }) {
        Text("تعذر فتح المجسم: بيانات النموذج غير صالحة.", modifier = modifier)
        return
    }
    if (studentScopeId.isBlank() || bookId.isBlank()) {
        Text("تعذر فتح الكتاب: نطاق الطالب أو معرف الكتاب غير صالح.", modifier = modifier)
        return
    }
    var descriptor by remember(documentUri) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var renderer by remember(documentUri) { mutableStateOf<PdfRenderer?>(null) }
    var openError by remember(documentUri) { mutableStateOf("") }

    DisposableEffect(documentUri) {
        val opened = runCatching { context.contentResolver.openFileDescriptor(documentUri, "r") }.getOrNull()
        val pdf = runCatching { opened?.let { PdfRenderer(it) } }.getOrNull()
        descriptor = opened
        renderer = pdf
        openError = if (pdf == null) "تعذر فتح ملف PDF المحلي." else ""
        onDispose {
            runCatching { renderer?.close() }
            runCatching { descriptor?.close() }
            renderer = null
            descriptor = null
        }
    }

    val pageCount = renderer?.pageCount ?: 0
    val autoInteractiveContent = remember(bookId, pageCount, pageObjects, pageModels) {
        AutoInteractiveBookBuilder.build(
            bookId = bookId,
            pageCount = pageCount,
            existingObjects = pageObjects,
            existingModels = pageModels
        )
    }
    val effectivePageObjects = autoInteractiveContent.pageObjects
    val effectivePageModels = autoInteractiveContent.pageModels
    if (pageCount > 0 && !BookPageManifestPolicy.isValid(
            bookId = bookId,
            pageCount = pageCount,
            pageObjects = effectivePageObjects,
            pageModels = effectivePageModels,
            pageAssets = pageAssets
        )
    ) {
        Text("تعذر فتح محتوى الكتاب التفاعلي: بيان الصفحات أو المجسمات غير صالح.", modifier = modifier)
        return
    }
    if (pageCount > 0 && pageAssetUris.any { (index, uris) ->
            index !in 0 until pageCount || uris.keys.any { assetId ->
                pageAssets[index].orEmpty().none { it.assetId == assetId }
            }
        }
    ) {
        Text("تعذر فتح المجسمات: يوجد ملف محلي غير مرتبط بأصل موثق في صفحة الكتاب.", modifier = modifier)
        return
    }
    if (pageCount > 0 && pageLabBindings.any { (index, bindings) ->
            index !in 0 until pageCount || bindings.any { (objectId, binding) ->
                objectId != binding.objectId || !binding.isValid() ||
                    effectivePageObjects[index].orEmpty().none { it.objectId == objectId && it.bookId == bookId }
            }
        }
    ) {
        Text("تعذر فتح التجارب: ربط أحد العناصر التعليمية غير صالح أو لا يطابق صفحة الكتاب.", modifier = modifier)
        return
    }
    if (pageCount > 0 && pageTranslations.keys.any { it !in 0 until pageCount }) {
        Text("تعذر فتح الترجمة: توجد صفحة خارج نطاق ملف PDF.", modifier = modifier)
        return
    }
    var pageIndex by remember(bookId, documentUri) { mutableIntStateOf(0) }
    var seekPage by remember(bookId, documentUri) { mutableFloatStateOf(0f) }
    LaunchedEffect(pageIndex) { seekPage = pageIndex.toFloat() }
    var zoom by remember(bookId, documentUri) { mutableFloatStateOf(1f) }
    var showArabic by remember(bookId, documentUri) { mutableStateOf(false) }
    var singleLineMode by remember(bookId, documentUri, pageTranslations.keys) { mutableStateOf(pageTranslations.isNotEmpty()) }
    var selectedTranslationIndex by remember(bookId, documentUri) { mutableIntStateOf(-1) }
    var bitmap by remember(documentUri) { mutableStateOf<Bitmap?>(null) }
    var isRestored by remember(bookId, documentUri) { mutableStateOf(false) }
    var loading by remember(documentUri) { mutableStateOf(false) }
    var importedModels by remember(studentScopeId, bookId, documentUri) { mutableStateOf<Map<Int, Map<String, ThreeDMesh>>>(emptyMap()) }
    var autoImportingAssetIds by remember(studentScopeId, bookId, documentUri) { mutableStateOf<Set<String>>(emptySet()) }
    // 3D files are imported only after the learner opens an object on this page.
    var selectedObjectId by remember(studentScopeId, bookId, documentUri) { mutableStateOf<String?>(null) }
    LaunchedEffect(pageIndex) {
        selectedObjectId = null
        selectedTranslationIndex = -1
        importedModels = emptyMap()
        autoImportingAssetIds = emptySet()
    }
    LaunchedEffect(studentScopeId, bookId, pageIndex, selectedObjectId) {
        val selected = effectivePageObjects[pageIndex].orEmpty().firstOrNull {
            it.bookId == bookId && it.objectId == selectedObjectId
        } ?: return@LaunchedEffect
        val assetId = selected.modelId ?: return@LaunchedEffect
        if (importedModels[pageIndex]?.containsKey(assetId) == true) return@LaunchedEffect
        val asset = pageAssets[pageIndex].orEmpty().firstOrNull { it.assetId == assetId }
            ?: return@LaunchedEffect
        val localUri = pageAssetUris[pageIndex]?.get(assetId) ?: return@LaunchedEffect
        autoImportingAssetIds = setOf(assetId)
        try {
            val mesh = withContext(Dispatchers.IO) {
                runCatching { importVerifiedThreeDAsset(context, asset, localUri) }.getOrNull()
            }
            if (mesh != null) {
                importedModels = mapOf(
                    pageIndex to (importedModels[pageIndex].orEmpty() + (assetId to mesh))
                )
            }
        } finally {
            autoImportingAssetIds = emptySet()
        }
    }
    val flipAngle = remember(documentUri) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    fun turnPage(forward: Boolean) {
        if (pageCount <= 0 || (forward && pageIndex >= pageCount - 1) ||
            (!forward && pageIndex <= 0)) return
        scope.launch {
            if (flipAngle.isRunning) return@launch
            flipAngle.animateTo(
                if (forward) BookPageFlipGeometry.TURN_ANGLE_DEGREES
                else -BookPageFlipGeometry.TURN_ANGLE_DEGREES,
                tween(320)
            )
            pageIndex = if (forward) (pageIndex + 1).coerceAtMost(pageCount - 1)
                else (pageIndex - 1).coerceAtLeast(0)
            flipAngle.snapTo(0f)
        }
    }

    LaunchedEffect(studentScopeId, bookId, pageCount) {
        if (pageCount > 0 && !isRestored) {
            val saved = repository.observe(studentScopeId, bookId).first()
            pageIndex = saved?.currentPageIndex?.takeIf { it in 0 until pageCount } ?: 0
            zoom = saved?.zoom?.takeIf { it.isFinite() }?.coerceIn(1f, 3f) ?: 1f
            isRestored = true
        }
    }

    LaunchedEffect(renderer, pageIndex, zoom) {
        val pdf = renderer ?: return@LaunchedEffect
        if (pageIndex !in 0 until pdf.pageCount) return@LaunchedEffect
        loading = true
        val rendered = withContext(Dispatchers.IO) {
            runCatching {
                val page = pdf.openPage(pageIndex)
                try {
                    val scale = minOf(960f / page.width, 1_400f / page.height, 2f)
                    val width = (page.width * scale).toInt().coerceAtLeast(1)
                    val height = (page.height * scale).toInt().coerceAtLeast(1)
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { target ->
                        page.render(target, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                } finally {
                    page.close()
                }
            }.getOrNull()
        }
        bitmap = rendered
        loading = false
    }

    DisposableEffect(bitmap) {
        onDispose { bitmap?.recycle() }
    }

    LaunchedEffect(pageIndex, zoom, isRestored, pageCount) {
        if (isRestored && pageCount > 0 && pageIndex in 0 until pageCount) {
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

    if (renderer == null) {
        if (openError.isBlank()) {
            StudyMasterLoadingCard(
                message = "جارٍ فتح كتابك...",
                detail = "نحمّل بنية ملف PDF ونجهّز صفحات القراءة.",
                modifier = modifier
            )
        } else {
            Text(
                text = openError + " تأكد من أن الملف متاح ويمكن قراءته، ثم أعد المحاولة.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = modifier.padding(16.dp)
            )
        }
        return
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFF4F9FF)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFD8C58C).copy(alpha = 0.75f)
            ),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("قارئ الكتاب التفاعلي", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (pageCount > 0) "${((pageIndex + 1) * 100 / pageCount).coerceIn(0, 100)}٪" else "—",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                LinearProgressIndicator(
                    progress = { if (pageCount > 0) (pageIndex + 1).toFloat() / pageCount else 0f },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 7.dp),
                    color = androidx.compose.ui.graphics.Color(0xFF2B91CF),
                    trackColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA)
                )
                Text(
                    "تقدم القراءة • صفحة ${pageIndex + 1} من $pageCount",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                if (pageCount > 1) {
                    Slider(
                        value = seekPage,
                        onValueChange = { selected ->
                            seekPage = selected.coerceIn(0f, (pageCount - 1).coerceAtLeast(0).toFloat())
                        },
                        onValueChangeFinished = {
                            pageIndex = seekPage.toInt().coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                        },
                        valueRange = 0f..(pageCount - 1).toFloat(),
                        enabled = !loading && !flipAngle.isRunning
                    )
                    Text(
                        "اسحب المؤشر للانتقال مباشرة إلى صفحة أخرى",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, androidx.compose.ui.graphics.Color(0xFFB9DDF1)
            ),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loading) {
                    StudyMasterLoadingCard(
                        message = "جارٍ تجهيز معاينة الصفحة...",
                        detail = "نجهز الصفحة التالية مع الحفاظ على وضوح الكتاب.",
                        modifier = Modifier.padding(14.dp)
                    )
                } else if (bitmap != null) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                            .aspectRatio(bitmap!!.width.toFloat() / bitmap!!.height.toFloat())
                            .heightIn(max = 620.dp)
                            .shadow(8.dp, RoundedCornerShape(4.dp))
                            .pointerInput(pageIndex, pageCount, isRightToLeft) {
                                var horizontalTravel = 0f
                                detectHorizontalDragGestures(
                                    onHorizontalDrag = { _, delta -> horizontalTravel += delta },
                                    onDragEnd = {
                                        val targetPage = BookPageSwipe.targetPage(
                                            currentPage = pageIndex,
                                            pageCount = pageCount,
                                            horizontalTravelPx = horizontalTravel,
                                            isRightToLeft = isRightToLeft
                                        )
                                        targetPage?.let { target -> turnPage(target > pageIndex) }
                                        horizontalTravel = 0f
                                    }
                                )
                            }
                            .graphicsLayer {
                                rotationY = flipAngle.value
                                transformOrigin = TransformOrigin(
                                    pivotFractionX = when {
                                        flipAngle.value >= 0f && isRightToLeft -> 1f
                                        flipAngle.value >= 0f -> 0f
                                        isRightToLeft -> 0f
                                        else -> 1f
                                    },
                                    pivotFractionY = 0.5f
                                )
                                cameraDistance = 24f * density
                                scaleX = zoom * BookPageFlipGeometry.horizontalScale(flipAngle.value)
                                scaleY = zoom
                            }
                    ) {
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = "صفحة من الكتاب",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp),
                            contentScale = ContentScale.FillBounds
                        )
                        pageTranslations[pageIndex].orEmpty().forEachIndexed { translationIndex, region ->
                            val isTranslated = showArabic || (singleLineMode && selectedTranslationIndex == translationIndex)
                            if (isTranslated || singleLineMode) {
                                Text(
                                    text = if (isTranslated) region.translatedText else region.sourceText,
                                    modifier = Modifier
                                        .offset(x = maxWidth * region.left, y = maxHeight * region.top)
                                        .width(maxWidth * region.width)
                                        .height(maxHeight * region.height)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            when {
                                                isTranslated && singleLineMode && !showArabic -> Color(0xFFF0F7FF)
                                                isTranslated -> Color.White.copy(alpha = 0.97f)
                                                else -> Color.Transparent
                                            },
                                            RoundedCornerShape(3.dp)
                                        )
                                        .clickable(enabled = singleLineMode && !showArabic) {
                                            selectedTranslationIndex =
                                                if (selectedTranslationIndex == translationIndex) -1 else translationIndex
                                        }
                                        .padding(horizontal = 2.dp, vertical = 1.dp),
                                    color = if (isTranslated) Color(0xFF173F78) else Color.Transparent,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                        effectivePageObjects[pageIndex].orEmpty().filter { it.hasTapRegion }.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .offset(
                                        x = maxWidth * item.hotspotLeft!!,
                                        y = maxHeight * item.hotspotTop!!
                                    )
                                    .width(maxWidth * item.hotspotWidth!!)
                                    .height(maxHeight * item.hotspotHeight!!)
                                    .background(Color(0xE6EAF5FF), RoundedCornerShape(9.dp))
                                    .clickable { selectedObjectId = item.objectId }
                                    .padding(3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    item.displayName,
                                    color = Color(0xFF0754B8),
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        "تعذر عرض هذه الصفحة. تحقق من سلامة ملف PDF ثم أعد فتح الكتاب.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                    )
                }
                Text(
                    "صفحة ${pageIndex + 1} من $pageCount • اسحب الصفحة يميناً أو يساراً للتقليب",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F).copy(alpha = 0.65f)),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0754B8),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFEAF5FF),
                            disabledContentColor = Color(0xFF7894B2)
                        ),
                        enabled = pageTranslations[pageIndex].orEmpty().isNotEmpty(),
                        onClick = {
                            showArabic = !showArabic
                            if (showArabic) {
                                singleLineMode = false
                                selectedTranslationIndex = -1
                            }
                        }
                    ) {
                        Text(if (showArabic) "الأصل EN" else "ترجم", maxLines = 1)
                    }
                    androidx.compose.material3.OutlinedButton(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        enabled = pageTranslations[pageIndex].orEmpty().isNotEmpty() && !showArabic,
                        onClick = {
                            singleLineMode = !singleLineMode
                            selectedTranslationIndex = -1
                        },
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, if (singleLineMode) Color(0xFF1688E8) else Color(0xFFD7B95F)
                        )
                    ) {
                        Text(if (singleLineMode) "إيقاف السطر" else "سطر واحد", color = Color(0xFF0754B8), maxLines = 1)
                    }
                    androidx.compose.material3.OutlinedButton(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        enabled = effectivePageObjects[pageIndex].orEmpty().any { it.bookId == bookId },
                        onClick = {
                            selectedObjectId = effectivePageObjects[pageIndex].orEmpty()
                                .firstOrNull { it.bookId == bookId }?.objectId
                        },
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD7B95F))
                    ) {
                        Text("عرض 3D", color = Color(0xFF0754B8), maxLines = 1)
                    }
                    androidx.compose.material3.IconButton(
                        enabled = zoom < 3f,
                        onClick = { zoom = (zoom + 0.25f).coerceAtMost(3f) }
                    ) {
                        Text("+", color = Color(0xFF0754B8), style = MaterialTheme.typography.titleLarge)
                    }
                }
                Text(
                    "صفحة " + (pageIndex + 1) + " / " + pageCount,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF173F78),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        if (pageTranslations[pageIndex].isNullOrEmpty()) {
            Text("لا تتوفر ترجمة عربية لهذه الصفحة حالياً.")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    disabledContainerColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA),
                    disabledContentColor = androidx.compose.ui.graphics.Color(0xFF7894B2)
                ),
                onClick = {
                val text = pageTranslations[pageIndex].orEmpty().joinToString("\n") { it.sourceText }
                val spoken = speechController.speak(text, "en")
                speechMessage = if (spoken) "أُرسل النص الإنجليزي إلى محرك الصوت." else "الصوت الإنجليزي غير جاهز أو لا يوجد نص مستخرج."
            }, enabled = pageTranslations[pageIndex].orEmpty().isNotEmpty()) {
                Text("استمع بالإنجليزية")
            }
            Button(
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    disabledContainerColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA),
                    disabledContentColor = androidx.compose.ui.graphics.Color(0xFF7894B2)
                ),
                enabled = pageTranslations[pageIndex].orEmpty().isNotEmpty(),
                onClick = {
                    val text = pageTranslations[pageIndex].orEmpty().joinToString("\n") { it.translatedText }
                    val spoken = speechController.speak(text, "ar")
                    speechMessage = if (spoken) "أُرسل النص العربي إلى محرك الصوت." else "الصوت العربي غير جاهز على هذا الجهاز."
                }
            ) { Text("استمع بالعربية") }
        }
        if (speechMessage.isNotBlank()) Text(speechMessage)
        pageAssets[pageIndex].orEmpty().forEach { asset ->
            VerifiedObjModelImportControl(
                asset = asset,
                downloadedUri = pageAssetUris[pageIndex]?.get(asset.assetId),
                modifier = Modifier.fillMaxWidth(),
                alreadyImported = importedModels[pageIndex]?.containsKey(asset.assetId) == true,
                isImporting = asset.assetId in autoImportingAssetIds
            ) { mesh ->
                importedModels = mapOf(pageIndex to (importedModels[pageIndex].orEmpty() + (asset.assetId to mesh)))
            }
        }
        val currentPageObjects = effectivePageObjects[pageIndex].orEmpty().filter { it.bookId == bookId }
        if (currentPageObjects.isNotEmpty()) {
            Text("العناصر التفاعلية في هذه الصفحة", style = MaterialTheme.typography.titleMedium)
            currentPageObjects.filterNot { it.hasTapRegion }.forEach { item ->
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { selectedObjectId = item.objectId }
                ) { Text("فحص ${item.displayName}") }
            }
        }
        currentPageObjects.forEach { item ->
            BookObjectLabExperience(
                    item = item,
                    binding = pageLabBindings[pageIndex]?.get(item.objectId),
                    mesh = item.modelId?.let { modelId ->
                        importedModels[pageIndex]?.get(modelId) ?: effectivePageModels[pageIndex]?.get(modelId)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("انتقل إلى صفحة", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = seekPage,
                    onValueChange = { selected ->
                        seekPage = selected.coerceIn(0f, (pageCount - 1).coerceAtLeast(0).toFloat())
                    },
                    onValueChangeFinished = {
                        pageIndex = seekPage.toInt().coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                    },
                    valueRange = 0f..(pageCount - 1).coerceAtLeast(1).toFloat(),
                    enabled = pageCount > 1 && !loading && !flipAngle.isRunning,
                    steps = (pageCount - 2).coerceAtLeast(0),
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                        activeTrackColor = androidx.compose.ui.graphics.Color(0xFF36A9D6),
                        inactiveTrackColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA),
                        activeTickColor = androidx.compose.ui.graphics.Color.White,
                        inactiveTickColor = androidx.compose.ui.graphics.Color(0xFF9DBBD8),
                        disabledThumbColor = androidx.compose.ui.graphics.Color(0xFF9DBBD8),
                        disabledActiveTrackColor = androidx.compose.ui.graphics.Color(0xFFB9D9EE),
                        disabledInactiveTrackColor = androidx.compose.ui.graphics.Color(0xFFEAF2FA)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("البداية", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    Text("صفحة ${pageIndex + 1}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                    Text("النهاية", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    disabledContainerColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA),
                    disabledContentColor = androidx.compose.ui.graphics.Color(0xFF7894B2)
                ),
                        enabled = pageIndex > 0 && !flipAngle.isRunning && !loading,
                        onClick = { turnPage(false) },
                        modifier = Modifier.weight(1f)
                    ) { Text("السابق") }
                    Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFF286FC1),
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    disabledContainerColor = androidx.compose.ui.graphics.Color(0xFFDCEBFA),
                    disabledContentColor = androidx.compose.ui.graphics.Color(0xFF7894B2)
                ),
                        enabled = pageIndex < pageCount - 1 && !flipAngle.isRunning && !loading,
                        onClick = { turnPage(true) },
                        modifier = Modifier.weight(1f)
                    ) { Text("التالي") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("تكبير الصفحة", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "${(zoom * 100).toInt()}٪",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Button(
                        enabled = zoom > 1f,
                        onClick = { zoom = (zoom - 0.25f).coerceAtLeast(1f) }
                    ) { Text("−") }
                    Button(
                        enabled = zoom < 3f,
                        onClick = { zoom = (zoom + 0.25f).coerceAtMost(3f) }
                    ) { Text("+") }
                    Button(
                        enabled = zoom != 1f,
                        onClick = { zoom = 1f }
                    ) { Text("إعادة") }
                }
            }
        }
    val selectedObject = effectivePageObjects[pageIndex].orEmpty().firstOrNull {
        it.bookId == bookId && it.objectId == selectedObjectId
    }
    if (selectedObject != null) {
        val selectedMesh = selectedObject.modelId?.let { modelId ->
            effectivePageModels[pageIndex]?.get(modelId) ?: importedModels[pageIndex]?.get(modelId)
        }
        BookObject3DOverlay(
            item = selectedObject,
            mesh = selectedMesh,
            onDismiss = {
                val modelId = selectedObject.modelId
                selectedObjectId = null
                if (modelId != null) {
                    val remaining = importedModels[pageIndex].orEmpty() - modelId
                    importedModels = if (remaining.isEmpty()) emptyMap() else mapOf(pageIndex to remaining)
                }
            }
        )
    }
}
