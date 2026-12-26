package com.studymaster.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.studymaster.ai.learning.StudyMasterLoadingCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun HomeworkImagePreview(uri: Uri) {
    val context = LocalContext.current
    var isLoading by remember(uri) { mutableStateOf(true) }
    val bitmap by produceState<Bitmap?>(initialValue = null, uri) {
        isLoading = true
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                var sample = 1
                while (bounds.outWidth / sample > 1400 || bounds.outHeight / sample > 1400) sample *= 2
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            }.getOrNull()
        }
        isLoading = false
    }
    if (isLoading) {
        StudyMasterLoadingCard(
            message = "جارٍ تجهيز صورة الواجب...",
            detail = "نحمّل الصورة بدقة مناسبة لعرضها بوضوح.",
            modifier = Modifier.fillMaxWidth()
        )
    } else if (bitmap != null) {
        bitmap?.let { image ->
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "صورة الواجب المختارة",
                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                contentScale = ContentScale.Fit
            )
        }
    } else {
        androidx.compose.material3.Text(
            text = "تعذّر عرض الصورة. حاول اختيارها مرة أخرى.",
            color = androidx.compose.material3.MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
