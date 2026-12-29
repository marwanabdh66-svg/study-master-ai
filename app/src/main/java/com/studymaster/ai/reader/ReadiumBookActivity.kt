package com.studymaster.ai.reader

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commitNow
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.readium.adapter.pdfium.document.PdfiumDocumentFactory
import org.readium.adapter.pdfium.navigator.PdfiumEngineProvider
import org.readium.adapter.pdfium.navigator.PdfiumNavigatorFragment
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.navigator.pdf.PdfNavigatorFactory
import org.readium.r2.navigator.pdf.PdfNavigatorFragment
import org.readium.r2.shared.ExperimentalReadiumApi
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.util.asset.AssetRetriever
import org.readium.r2.shared.util.http.DefaultHttpClient
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.toUrl
import org.readium.r2.streamer.PublicationOpener
import org.readium.r2.streamer.parser.DefaultPublicationParser
import java.io.File

/**
 * Native Readium host for already-downloaded EPUB and PDF files.
 * The activity receives only an app-private local file path.
 */
@OptIn(ExperimentalReadiumApi::class)
class ReadiumBookActivity : FragmentActivity() {
    private val containerId = View.generateViewId()

    override fun onCreate(savedInstanceState: Bundle?) {
        val path = intent.getStringExtra(EXTRA_FILE_PATH).orEmpty()
        val isPdf = path.endsWith(".pdf", ignoreCase = true)

        // Readium needs a FragmentFactory even when Android restores a previous process.
        supportFragmentManager.fragmentFactory = if (isPdf) {
            PdfNavigatorFragment.createDummyFactory(PdfiumEngineProvider())
        } else {
            EpubNavigatorFragment.createDummyFactory()
        }
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            finish()
            return
        }

        val root = FrameLayout(this).apply { id = containerId }
        setContentView(root)

        if (path.isBlank()) {
            showError("لم يتم ربط ملف كتاب محلي بهذا العنوان بعد.")
            return
        }

        lifecycleScope.launch {
            try {
                val booksRoot = File(filesDir, "books").canonicalFile
                val file = File(path).canonicalFile
                if (!file.path.startsWith(booksRoot.path + File.separator) || !file.isFile || !file.canRead()) {
                    showError("ملف الكتاب غير موجود أو لا يمكن قراءته.")
                    return@launch
                }

                val httpClient = DefaultHttpClient()
                val assetRetriever = AssetRetriever(contentResolver, httpClient)
                val asset = assetRetriever.retrieve(file.toUrl()).getOrElse {
                    showError("تعذر التعرف على صيغة الكتاب.")
                    return@launch
                }
                val opener = PublicationOpener(
                    publicationParser = DefaultPublicationParser(
                        this@ReadiumBookActivity,
                        httpClient = httpClient,
                        assetRetriever = assetRetriever,
                        pdfFactory = PdfiumDocumentFactory(this@ReadiumBookActivity)
                    )
                )
                val publication = opener.open(asset, allowUserInteraction = false).getOrElse {
                    showError("تعذر فتح الكتاب. قد يكون الملف تالفًا أو غير مدعوم.")
                    return@launch
                }

                when {
                    publication.conformsTo(Publication.Profile.EPUB) -> {
                        val factory = EpubNavigatorFactory(publication)
                        supportFragmentManager.fragmentFactory =
                            factory.createFragmentFactory(initialLocator = null)
                        supportFragmentManager.commitNow {
                            add(containerId, EpubNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
                        }
                    }
                    publication.conformsTo(Publication.Profile.PDF) -> {
                        val factory = PdfNavigatorFactory(publication, PdfiumEngineProvider())
                        supportFragmentManager.fragmentFactory =
                            factory.createFragmentFactory(initialLocator = null)
                        supportFragmentManager.commitNow {
                            add(containerId, PdfNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
                        }
                    }
                    else -> showError("هذه الصيغة لا يدعمها قارئ الكتب الحالي.")
                }
            } catch (_: Exception) {
                showError("حدث خطأ أثناء تجهيز الكتاب للقراءة.")
            }
        }
    }

    private fun showError(message: String) {
        setContentView(
            TextView(this).apply {
                text = message
                textSize = 16f
                gravity = android.view.Gravity.CENTER
                setPadding(28, 28, 28, 28)
            }
        )
    }

    companion object {
        const val EXTRA_FILE_PATH = "com.studymaster.ai.reader.FILE_PATH"
        private const val NAVIGATOR_TAG = "study_master_readium_navigator"
    }
}
