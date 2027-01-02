package com.studymaster.ai.reader

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.infomaniak.lib.pdfview.PDFView
import com.studymaster.ai.data.local.PdfHighlightEntity
import com.studymaster.ai.data.repository.ReaderRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.lang.reflect.Field
import java.lang.reflect.Method

/**
 * PDF-only reader surface. EPUB remains on Readium.
 *
 * The upstream PDFView currently exposes selected text but not its selection
 * character range. This adapter reads the viewer's existing selection state
 * and PdfFile character boxes so annotations are stored in page-normalized
 * coordinates instead of screen pixels. Keep this bridge isolated: it is the
 * only place coupled to the viewer's internal field names.
 */
class PdfAnnotationReaderActivity : FragmentActivity() {
    private lateinit var pdfView: PDFView
    private lateinit var repository: ReaderRepository
    private lateinit var profileId: String
    private lateinit var bookId: String
    private lateinit var pdfFile: File
    private var currentPage = 0
    private var savedHighlights: List<PdfHighlightEntity> = emptyList()
    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val colors = intArrayOf(0x66FFEB3B, 0x6634C759, 0x6654B7F5, 0x66DDA0DD)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profileId = intent.getStringExtra(ReadiumBookActivity.EXTRA_PROFILE_ID).orEmpty()
        bookId = intent.getStringExtra(ReadiumBookActivity.EXTRA_BOOK_ID).orEmpty()
        val path = intent.getStringExtra(ReadiumBookActivity.EXTRA_FILE_PATH).orEmpty()
        if (profileId.isBlank() || bookId.isBlank() || path.isBlank()) {
            finishWithError("بيانات الكتاب أو الطالب غير مكتملة.")
            return
        }
        val booksRoot = File(filesDir, "books").canonicalFile
        pdfFile = File(path).canonicalFile
        if (!pdfFile.path.startsWith(booksRoot.path + File.separator) || !pdfFile.isFile || !pdfFile.canRead()) {
            finishWithError("ملف PDF غير موجود أو لا يمكن قراءته.")
            return
        }

        repository = ReaderRepository(this)
        val root = FrameLayout(this)
        pdfView = PDFView(this, null)
        root.addView(pdfView, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        addToolbar(root)

        lifecycleScope.launch {
            savedHighlights = repository.observePdfHighlights(profileId, bookId).first()
            val savedPage = (repository.getProgress(profileId, bookId)?.pageIndex ?: 1)
                .minus(1).coerceAtLeast(0)
            pdfView.fromFile(pdfFile)
                .defaultPage(savedPage)
                .enableTextSelection(true)
                .selectionPopupEnabled(true)
                .selectionPopupText("تظليل")
                .onSelectionAction { selectedText ->
                    if (selectedText.isNotBlank()) chooseColorForSelection(selectedText)
                }
                .onDrawAll { canvas, pageWidth, pageHeight, pageIndex ->
                    drawSavedHighlights(canvas, pageWidth, pageHeight, pageIndex)
                }
                .onPageChange { page, _ ->
                    currentPage = page
                    lifecycleScope.launch {
                        runCatching { repository.savePage(profileId, bookId, page + 1) }
                    }
                }
                .load()
        }
    }

    private fun addToolbar(root: FrameLayout) {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 8, 8, 8)
            setBackgroundColor(android.graphics.Color.rgb(255, 245, 245))
        }
        bar.addView(toolbarButton("تظليلاتي") { showPdfHighlights() })
        bar.addView(toolbarButton("ألوان") { showColorLegend() }) 
        bar.addView(toolbarButton("مجسمات الدرس") { LessonModelReaderBridge.show(this, profileId, bookId, null, currentPage) })
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(bar, FrameLayout.LayoutParams(-2, -2))
        }
        root.addView(scroll, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
    }

    private fun toolbarButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(android.graphics.Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.rgb(229, 57, 53))
            setPadding(18, 8, 18, 8)
            setOnClickListener { action() }
        }

    private fun chooseColorForSelection(text: String) {
        val labels = arrayOf("أصفر", "أخضر", "أزرق", "بنفسجي")
        android.app.AlertDialog.Builder(this)
            .setTitle("اختر لون التظليل")
            .setItems(labels) { _, index ->
                val geometry = readSelectionGeometry()
                if (geometry == null) {
                    Toast.makeText(this, "تعذر تحديد موضع النص بدقة في هذه الصفحة.", Toast.LENGTH_LONG).show()
                    return@setItems
                }
                lifecycleScope.launch {
                    runCatching {
                        repository.savePdfHighlight(
                            profileId = profileId,
                            bookId = bookId,
                            pageIndex = geometry.first,
                            selectedText = text,
                            rectsJson = geometry.second.toString(),
                            colorInt = colors[index]
                        )
                    }.onSuccess {
                        refreshHighlights()
                        pdfView.clearTextSelection()
                        Toast.makeText(this@PdfAnnotationReaderActivity, "تم حفظ التظليل.", Toast.LENGTH_SHORT).show()
                    }.onFailure {
                        Toast.makeText(this@PdfAnnotationReaderActivity, "تعذر حفظ التظليل.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun readSelectionGeometry(): Pair<Int, JSONArray>? = runCatching {
        val page = privateInt("selectionPage")
        val start = privateInt("selectionStart")
        val end = privateInt("selectionEnd")
        require(page >= 0 && start >= 0 && end >= 0)
        val pdfEngine = privateField("pdfFile")
        val sizeMethod = pdfEngine.javaClass.getMethod("getOriginalPageSize", Int::class.javaPrimitiveType)
            .apply { isAccessible = true }
        val size = sizeMethod.invoke(pdfEngine, page)
        val width = (size.javaClass.getMethod("getWidth").invoke(size) as Number).toInt()
        val height = (size.javaClass.getMethod("getHeight").invoke(size) as Number).toInt()
        require(width > 0 && height > 0)
        val charBox = pdfEngine.javaClass.getMethod("getCharBox", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .apply { isAccessible = true }
        val mapRect = pdfEngine.javaClass.getMethod(
            "mapRectToDevice",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            RectF::class.java
        ).apply { isAccessible = true }
        val rects = JSONArray()
        for (index in minOf(start, end)..maxOf(start, end)) {
            val pageRect = charBox.invoke(pdfEngine, page, index) as? RectF ?: continue
            // Use the same PDFium page-to-device transform as the viewer's own
            // selection renderer, then normalize to the page's base dimensions.
            val mapped = mapRect.invoke(pdfEngine, page, 0, 0, width, height, pageRect) as? RectF ?: continue
            mapped.sort()
            val left = (mapped.left / width.toFloat()).coerceIn(0f, 1f)
            val top = (mapped.top / height.toFloat()).coerceIn(0f, 1f)
            val right = (mapped.right / width.toFloat()).coerceIn(0f, 1f)
            val bottom = (mapped.bottom / height.toFloat()).coerceIn(0f, 1f)
            if (right > left && bottom > top) {
                rects.put(JSONObject().put("l", left).put("t", top).put("r", right).put("b", bottom))
            }
        }
        require(rects.length() > 0)
        page to rects
    }.getOrNull()

    private fun privateInt(name: String): Int = (privateField(name) as Number).toInt()

    private fun privateField(name: String): Any {
        val field: Field = PDFView::class.java.getDeclaredField(name).apply { isAccessible = true }
        return requireNotNull(field.get(pdfView))
    }

    private fun drawSavedHighlights(canvas: Canvas, pageWidth: Float, pageHeight: Float, pageIndex: Int) {
        savedHighlights.asSequence().filter { it.pageIndex == pageIndex }.forEach { highlight ->
            val rects = runCatching { JSONArray(highlight.rectsJson) }.getOrNull() ?: return@forEach
            overlayPaint.color = highlight.colorInt
            for (index in 0 until rects.length()) {
                val rect = rects.optJSONObject(index) ?: continue
                canvas.drawRect(
                    rect.optDouble("l").toFloat() * pageWidth,
                    rect.optDouble("t").toFloat() * pageHeight,
                    rect.optDouble("r").toFloat() * pageWidth,
                    rect.optDouble("b").toFloat() * pageHeight,
                    overlayPaint
                )
            }
        }
    }

    private fun refreshHighlights() {
        lifecycleScope.launch {
            savedHighlights = repository.observePdfHighlights(profileId, bookId).first()
            pdfView.invalidate()
        }
    }

    private fun showPdfHighlights() {
        lifecycleScope.launch {
            val items = repository.observePdfHighlights(profileId, bookId).first()
            if (items.isEmpty()) {
                Toast.makeText(this@PdfAnnotationReaderActivity, "لا توجد تظليلات محفوظة لهذا الكتاب.", Toast.LENGTH_SHORT).show()
                return@launch
            }
            val labels = items.map { "صفحة ${it.pageIndex + 1}: ${it.selectedText.take(70)}" }
            android.app.AlertDialog.Builder(this@PdfAnnotationReaderActivity)
                .setTitle("تظليلات هذا الكتاب")
                .setItems(labels.toTypedArray()) { _, index -> showHighlightActions(items[index]) }
                .setNegativeButton("إغلاق", null)
                .show()
        }
    }

    private fun showHighlightActions(item: PdfHighlightEntity) {
        val actions = arrayOf("الانتقال إلى الصفحة", "تغيير اللون", "حذف التظليل")
        android.app.AlertDialog.Builder(this)
            .setTitle(item.selectedText.take(100))
            .setItems(actions) { _, action ->
                when (action) {
                    0 -> pdfView.jumpTo(item.pageIndex)
                    1 -> android.app.AlertDialog.Builder(this)
                        .setTitle("اختر اللون")
                        .setItems(arrayOf("أصفر", "أخضر", "أزرق", "بنفسجي")) { _, color ->
                            lifecycleScope.launch {
                                repository.updatePdfHighlightColor(item.highlightId, profileId, bookId, colors[color])
                                refreshHighlights()
                            }
                        }.show()
                    2 -> android.app.AlertDialog.Builder(this)
                        .setMessage("هل تريد حذف هذا التظليل؟")
                        .setPositiveButton("حذف") { _, _ ->
                            lifecycleScope.launch {
                                repository.deletePdfHighlight(item.highlightId, profileId, bookId)
                                refreshHighlights()
                            }
                        }.setNegativeButton("إلغاء", null).show()
                }
            }.setNegativeButton("إغلاق", null).show()
    }

    private fun showColorLegend() {
        android.app.AlertDialog.Builder(this)
            .setTitle("ألوان التظليل")
            .setItems(arrayOf("أصفر", "أخضر", "أزرق", "بنفسجي"), null)
            .setPositiveButton("حسنًا", null)
            .show()
    }

    private fun finishWithError(message: String) {
        setContentView(TextView(this).apply {
            text = message
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        })
    }
}
