package com.studymaster.ai.learning

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import android.net.Uri
import com.studymaster.ai.data.local.BookReadingProgressRepository

/**
 * Full-screen, in-app textbook surface. The PDF reader remains the single source
 * of truth for page rendering, progress persistence, verified manifests and 3D assets.
 */
@Composable
fun FullScreenPdfBookViewer(
    title: String,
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
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(dialogWindow) {
            dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            dialogWindow?.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
            )
            onDispose { dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN) }
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF4F9FF),
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0754B8), Color(0xFF1688E8), Color(0xFF75D6F2))
                            )
                        )
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = onClose) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = "العودة", tint = Color.White)
                            }
                            Text(
                                title.ifBlank { "كتاب اللغة الإنجليزية" },
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                Icons.Filled.MenuBook,
                                contentDescription = "كتاب Study Master AI",
                                tint = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                    }
                    Canvas(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(top = 48.dp).height(12.dp)
                    ) {
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.35f)
                            quadraticTo(size.width * 0.24f, size.height * 1.2f, size.width * 0.5f, size.height * 0.42f)
                            quadraticTo(size.width * 0.76f, -size.height * 0.25f, size.width, size.height * 0.55f)
                        }
                        drawPath(wave, Color(0xFFD7B95F), style = Stroke(width = 2.dp.toPx()))
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    PdfInteractiveBookReader(
                        studentScopeId = studentScopeId,
                        bookId = bookId,
                        documentUri = documentUri,
                        repository = repository,
                        pageObjects = pageObjects,
                        pageLabBindings = pageLabBindings,
                        pageModels = pageModels,
                        pageAssets = pageAssets,
                        pageAssetUris = pageAssetUris,
                        pageTranslations = pageTranslations,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
