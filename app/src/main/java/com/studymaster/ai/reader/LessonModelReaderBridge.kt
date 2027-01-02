package com.studymaster.ai.reader

import android.app.Activity
import androidx.fragment.app.FragmentActivity
import android.app.Dialog
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.setContent
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.studymaster.ai.BookModelViewerPanel
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.data.repository.LessonModelAssetRepository
import kotlinx.coroutines.launch

object LessonModelReaderBridge {
    internal fun matchingAssets(
        assets: List<LessonModelAssetEntity>,
        locatorHref: String?,
        pageIndex: Int?
    ): List<LessonModelAssetEntity> = assets.filter { asset ->
        if (pageIndex != null) asset.pageIndex == pageIndex
        else !locatorHref.isNullOrBlank() && asset.locatorHref == locatorHref
    }

    fun show(activity: FragmentActivity, profileId: String, bookId: String, locatorHref: String?, pageIndex: Int?) {
        val repository = LessonModelAssetRepository(activity)
        activity.lifecycleScope.launch {
            val all = runCatching { repository.getForBook(profileId, bookId) }.getOrElse {
                Toast.makeText(activity, "تعذر قراءة سجل مجسمات الكتاب.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val matching = matchingAssets(all, locatorHref, pageIndex)
            if (matching.isEmpty()) {
                Toast.makeText(activity, "لا يوجد مجسم موثق مرتبط بهذا الموضع حتى الآن.", Toast.LENGTH_LONG).show()
                return@launch
            }
            val labels = matching.map { asset ->
                asset.lessonTitle + " — " + if (pageIndex != null) "صفحة " + (pageIndex + 1) else "درس EPUB"
            }
            android.app.AlertDialog.Builder(activity).setTitle("مجسمات هذا الدرس")
                .setItems(labels.toTypedArray()) { _, index ->
                    val selected = matching[index]
                    val local = repository.resolveVerifiedPath(selected)
                    if (local != null && selected.downloadState == "verified") {
                        showModel(activity, selected, local)
                    } else {
                        android.app.AlertDialog.Builder(activity).setTitle("تنزيل المجسم")
                            .setMessage("سيتم تنزيل المجسم والتحقق من الحجم والبصمة الرقمية قبل عرضه.")
                            .setPositiveButton("تنزيل") { _, _ ->
                                activity.lifecycleScope.launch {
                                    runCatching { repository.download(profileId, bookId, selected.assetId) }
                                        .onSuccess {
                                            val refreshed = repository.getForBook(profileId, bookId)
                                                .firstOrNull { it.assetId == selected.assetId }
                                            val verifiedPath = refreshed?.let(repository::resolveVerifiedPath)
                                            if (refreshed != null && verifiedPath != null) {
                                                showModel(activity, refreshed, verifiedPath)
                                            } else {
                                                Toast.makeText(activity, "تعذر العثور على المجسم بعد التحقق.", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                        .onFailure { Toast.makeText(activity, "فشل التنزيل أو لم يجتز المجسم التحقق.", Toast.LENGTH_LONG).show() }
                                }
                            }.setNegativeButton("لاحقاً", null).show()
                    }
                }.setNegativeButton("إغلاق", null).show()
        }
    }

    private fun showModel(activity: Activity, asset: LessonModelAssetEntity, path: String) {
        val dialog = Dialog(activity)
        val layout = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        layout.addView(Button(activity).apply {
            text = "إغلاق المجسم"
            setOnClickListener { dialog.dismiss() }
        })
        layout.addView(ComposeView(activity).apply {
            setContent {
                BookModelViewerPanel(path, asset.lessonTitle,
                    Modifier.fillMaxWidth().height(560.dp))
            }
        }, LinearLayout.LayoutParams(-1, 0, 1f))
        dialog.setContentView(layout)
        dialog.show()
        dialog.window?.setLayout(-1, -1)
    }
}
