package com.studymaster.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNode
import io.github.sceneview.rememberOnGestureListener

/**
 * مساحة عرض المجسم المرتبط بالدرس.
 * لا يتم إنشاء نموذج وهمي؛ عند عدم ربط ملف حقيقي تظهر حالة واضحة للطالب.
 */
@Composable
fun BookModelViewerPanel(
    modelAssetPath: String?,
    bookTitle: String,
    modifier: Modifier = Modifier
) {
    if (modelAssetPath.isNullOrBlank()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FC))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .height(76.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFD9E7F8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = Color(0xFF315E9B)
                    )
                }
                Text(
                    text = "مجسمات الدرس التفاعلية",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF183B68),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = "سيظهر المجسم المرتبط بكتاب $bookTitle هنا، ويمكنك تدويره واستكشاف أجزائه أثناء التعلّم.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF536A86),
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = "اسحب لاستكشاف المجسم • قرّب إصبعين للتكبير",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF315E9B),
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        }
    } else {
        key(modelAssetPath) {
            val engine = rememberEngine()
            val modelLoader = rememberModelLoader(engine)
            val centerNode = rememberNode(engine)
            val cameraNode = rememberCameraNode(engine) {
                position = Position(y = 0.0f, z = 2.4f)
                lookAt(centerNode)
                centerNode.addChildNode(this)
            }
            val modelNode = rememberNode {
                ModelNode(
                    modelInstance = modelLoader.createModelInstance(
                        assetFileLocation = modelAssetPath
                    ),
                    scaleToUnits = 1.0f
                )
            }

            Scene(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                engine = engine,
                modelLoader = modelLoader,
                cameraNode = cameraNode,
                cameraManipulator = rememberCameraManipulator(
                    orbitHomePosition = cameraNode.worldPosition,
                    targetPosition = centerNode.worldPosition
                ),
                mainLightNode = rememberMainLightNode(engine) {
                    intensity = 100_000.0f
                },
                childNodes = listOf(centerNode, modelNode),
                onGestureListener = rememberOnGestureListener(
                    onDoubleTap = { _, node ->
                        node?.apply { scale *= 1.25f }
                    }
                )
            )
        }
    }
}
