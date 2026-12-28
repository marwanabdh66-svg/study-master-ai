package com.studymaster.ai.learning

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

/** Full-screen 3D inspection for the exact object touched on the current PDF page. */
@Composable
fun BookObject3DOverlay(
    item: BookLearningObject,
    mesh: ThreeDMesh?,
    onDismiss: () -> Unit
) {
    var selectedPartId by remember(item.objectId, mesh) { mutableStateOf<String?>(null) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(dialogWindow) {
            dialogWindow?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            dialogWindow?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
            onDispose { dialogWindow?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN) }
        }
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF4F9FF), shape = RoundedCornerShape(0.dp)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0754B8), Color(0xFF1688E8))))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "العودة إلى الكتاب", tint = Color.White)
                    }
                    Text(
                        item.displayName,
                        modifier = Modifier.weight(1f),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("360°", color = Color(0xFFFFE39A), style = MaterialTheme.typography.labelLarge)
                }
                if (mesh == null) {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("العنصر محدد داخل صفحة الكتاب", style = MaterialTheme.typography.titleLarge)
                        if (item.descriptionAr.isNotBlank()) {
                            Text(item.descriptionAr, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "لا يتوفر ملف مجسم موثّق لهذا العنصر حالياً. ستبقى الصفحة والقراءة متاحتين دون تعطيل.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onDismiss) { Text("العودة إلى الصفحة") }
                    }
                } else {
                    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (item.descriptionAr.isNotBlank()) {
                            Text(item.descriptionAr, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("اسحب بإصبعك للتدوير، واستخدم إصبعين للتكبير والتصغير.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ThreeDMeshViewer(
                            mesh = mesh,
                            modifier = Modifier.fillMaxWidth().weight(1f).height(300.dp),
                            initialRotationX = item.initialRotationX,
                            initialRotationY = item.initialRotationY,
                            initialRotationZ = item.initialRotationZ,
                            initialZoom = item.initialZoom,
                            highlightedTriangleIndices = mesh.parts.firstOrNull { it.partId == selectedPartId }?.triangleIndices?.toSet().orEmpty(),
                            onTriangleTap = { triangleIndex ->
                                val matches = mesh.parts.filter { triangleIndex in it.triangleIndices }
                                if (matches.isNotEmpty()) {
                                    val current = matches.indexOfFirst { it.partId == selectedPartId }
                                    selectedPartId = matches[(current + 1) % matches.size].partId
                                }
                            }
                        )
                        if (mesh.parts.isNotEmpty()) {
                            Text("فحص المكونات", style = MaterialTheme.typography.titleMedium)
                            Column(
                                Modifier.fillMaxWidth().weight(0.35f, fill = false).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                mesh.parts.forEach { part ->
                                    Button(
                                        modifier = Modifier.fillMaxWidth(),
                                        onClick = { selectedPartId = if (selectedPartId == part.partId) null else part.partId }
                                    ) { Text(if (selectedPartId == part.partId) "✓ ${part.displayName}" else part.displayName) }
                                    if (selectedPartId == part.partId) {
                                        Text(part.explanation, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        } else {
                            Text("لم تُرفق أسماء موثقة لأجزاء هذا المجسم بعد.")
                        }
                        Button(modifier = Modifier.fillMaxWidth(), onClick = onDismiss) { Text("العودة إلى الكتاب") }
                    }
                }
            }
        }
    }
}
