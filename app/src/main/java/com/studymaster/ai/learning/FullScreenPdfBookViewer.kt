package com.studymaster.ai.learning

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0754B8), Color(0xFF1688E8), Color(0xFF75D6F2))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "إغلاق الكتاب", tint = Color.White)
                    }
                    Text(
                        title.ifBlank { "كتابي التفاعلي" },
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                    Text("3D", color = Color(0xFFFFE39A), style = MaterialTheme.typography.labelLarge)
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
