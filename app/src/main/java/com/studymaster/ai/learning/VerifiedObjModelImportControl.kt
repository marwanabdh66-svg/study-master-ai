package com.studymaster.ai.learning

import android.content.Context
import android.net.Uri
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Imports only a file already downloaded into the app's private resource store.
 * Network acquisition and progress remain the responsibility of the in-app
 * resource download flow; this control never opens an external document picker.
 */
@Composable
fun VerifiedObjModelImportControl(
    asset: ThreeDAssetDescriptor,
    downloadedUri: Uri?,
    modifier: Modifier = Modifier,
    alreadyImported: Boolean = false,
    isImporting: Boolean = false,
    onImported: (ThreeDMesh) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember(asset.assetId, downloadedUri) { mutableStateOf("") }
    val previewable = ThreeDAssetPolicy.canPreviewLocally(asset)
    val formatLabel = when (asset.format) {
        ThreeDAssetFormat.STL -> "STL"
        ThreeDAssetFormat.GLB -> "GLB"
        else -> "OBJ"
    }

    Text(asset.title)
    asset.attribution?.takeIf { it.isNotBlank() }?.let { Text("نسبة الأصل: $it") }
    if (alreadyImported) {
        Text("تم تجهيز المجسم ثلاثي الأبعاد تلقائياً.")
    } else if (isImporting) {
        Text("جارٍ تجهيز المجسم التفاعلي...")
    } else {
        Button(
            modifier = modifier,
            enabled = previewable && downloadedUri != null,
            onClick = {
                val localUri = downloadedUri ?: return@Button
                scope.launch {
                    status = "جارٍ التحقق من الملف المحلي..."
                    val result = withContext(Dispatchers.IO) {
                        runCatching { importVerifiedThreeDAsset(context, asset, localUri) }
                    }
                    result.onSuccess { mesh ->
                        onImported(mesh)
                        status = "تم التحقق من مجسم $formatLabel واستيراده."
                    }.onFailure {
                        status = it.message?.take(180) ?: "تعذر استيراد المجسم."
                    }
                }
            }
        ) {
            Text(if (downloadedUri == null) "نزّل المجسم من داخل التطبيق أولاً" else "إعادة محاولة استيراد $formatLabel")
        }
    }
    if (status.isNotBlank()) Text(status)
    if (!previewable) {
        Text("المجسم غير متاح: يلزم مصدر متحقق وحقوق استخدام واضحة وبصمة صحيحة وصيغة OBJ أو STL أو GLB.")
    }
    if (status.isNotBlank()) Text(status)
}

/**
 * Reads and imports an already-downloaded asset from the app-private resource store.
 * The caller is responsible for running this blocking function on Dispatchers.IO.
 */
internal fun importVerifiedThreeDAsset(
    context: Context,
    asset: ThreeDAssetDescriptor,
    localUri: Uri
): ThreeDMesh {
    require(ThreeDAssetPolicy.canPreviewLocally(asset)) { "المصدر أو حقوق الاستخدام غير معتمدة." }
    require(localUri.scheme == "file") { "يجب أن يكون المجسم محفوظاً في مساحة التطبيق الداخلية." }
    val localFile = File(localUri.path ?: error("مسار الملف المحلي غير صالح.")).canonicalFile
    val privateRoots = listOfNotNull(
        context.filesDir.canonicalFile,
        context.getExternalFilesDir(null)?.canonicalFile
    )
    require(privateRoots.any { root ->
        localFile.path.startsWith(root.path + File.separator)
    }) { "لا يمكن فتح مجسم من خارج مساحة التطبيق الخاصة." }
    val bytes = localFile.inputStream().use {
        it.readBounded(ThreeDAssetPolicy.MAX_ASSET_BYTES)
    } ?: error("تعذر قراءة الملف المحلي أو تجاوز حد الحجم.")
    require(bytes.size.toLong() == asset.fileSizeBytes) { "حجم الملف لا يطابق البيان." }
    val digest = ThreeDAssetPolicy.sha256Hex(bytes)
    require(digest.equals(asset.sha256, ignoreCase = true)) { "بصمة الملف لا تطابق المصدر المتحقق." }
    return when (asset.format) {
        ThreeDAssetFormat.OBJ -> ObjMeshImporter.parse(bytes.toString(Charsets.UTF_8))
            ?: error("صيغة OBJ غير صالحة أو تتجاوز الحدود.")
        ThreeDAssetFormat.STL -> StlMeshImporter.parse(bytes)
            ?: error("صيغة STL غير صالحة أو تتجاوز الحدود.")
        ThreeDAssetFormat.GLB -> GlbMeshImporter.parse(bytes)
            ?: error("صيغة GLB غير صالحة أو تحتوي على هندسة غير مدعومة.")
        else -> error("صيغة الملف غير مدعومة في العارض الحالي.")
    }
}

private fun java.io.InputStream.readBounded(maxBytes: Long): ByteArray? {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    var total = 0L
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        if (total > maxBytes) return null
        output.write(buffer, 0, read)
    }
    return output.toByteArray()
}
