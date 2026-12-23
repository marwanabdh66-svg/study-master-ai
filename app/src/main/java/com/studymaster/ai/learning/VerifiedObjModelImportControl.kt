package com.studymaster.ai.learning

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

/** Imports a user-selected OBJ only when the manifest's rights and SHA-256 match. */
@Composable
fun VerifiedObjModelImportControl(
    asset: ThreeDAssetDescriptor,
    modifier: Modifier = Modifier,
    onImported: (ThreeDMesh) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember(asset.assetId) { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) {
            status = "لم يتم اختيار ملف."
        } else {
            scope.launch {
                status = "جارٍ التحقق من الملف..."
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        require(ThreeDAssetPolicy.canPreviewLocally(asset))
                        val bytes = context.contentResolver.openInputStream(uri)?.use {
                            it.readBounded(ThreeDAssetPolicy.MAX_ASSET_BYTES)
                        } ?: error("تعذر قراءة الملف.")
                        require(bytes.size.toLong() == asset.fileSizeBytes) { "حجم الملف لا يطابق البيان." }
                        val digest = ThreeDAssetPolicy.sha256Hex(bytes)
                        require(digest.equals(asset.sha256, ignoreCase = true)) { "بصمة الملف لا تطابق المصدر المتحقق." }
                        val source = bytes.toString(Charsets.UTF_8)
                        ObjMeshImporter.parse(source) ?: error("صيغة OBJ غير صالحة أو تتجاوز الحدود.")
                    }
                }
                result.onSuccess { mesh ->
                    onImported(mesh)
                    status = "تم التحقق من المجسم واستيراده."
                }.onFailure {
                    status = it.message?.take(180) ?: "تعذر استيراد المجسم."
                }
            }
        }
    }

    Text(asset.title)
    asset.attribution?.takeIf { it.isNotBlank() }?.let { Text("نسبة الأصل: $it") }
    Button(
        modifier = modifier,
        enabled = ThreeDAssetPolicy.canPreviewLocally(asset),
        onClick = { picker.launch(arrayOf("*/*")) }
    ) {
        Text("استيراد مجسم OBJ موثق")
    }
    if (!ThreeDAssetPolicy.canPreviewLocally(asset)) {
        Text("المجسم غير متاح: يلزم مصدر متحقق وحقوق استخدام واضحة وبصمة صحيحة وملف OBJ.")
    }
    if (status.isNotBlank()) Text(status)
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
