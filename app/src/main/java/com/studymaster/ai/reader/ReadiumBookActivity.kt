package com.studymaster.ai.reader

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commitNow
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow
import org.readium.adapter.pdfium.document.PdfiumDocumentFactory
import org.readium.adapter.pdfium.navigator.PdfiumEngineProvider
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.navigator.pdf.PdfNavigatorFactory
import org.readium.r2.navigator.pdf.PdfNavigatorFragment
import org.readium.r2.shared.ExperimentalReadiumApi
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.publication.Locator
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.util.asset.AssetRetriever
import org.readium.r2.shared.util.http.DefaultHttpClient
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.toUrl
import org.readium.r2.streamer.PublicationOpener
import org.readium.r2.streamer.parser.DefaultPublicationParser
import java.io.File
import org.json.JSONObject
import com.studymaster.ai.data.repository.ReaderRepository

/**
 * Native Readium host for already-downloaded EPUB and PDF files.
 * The activity receives only an app-private local file path.
 */
@OptIn(ExperimentalReadiumApi::class)
class ReadiumBookActivity : FragmentActivity() {
    private val containerId = View.generateViewId()
    private var tableOfContents: List<Link> = emptyList()
    private var navigateToLink: ((Link) -> Boolean)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val path = intent.getStringExtra(EXTRA_FILE_PATH).orEmpty()
        val isPdf = path.endsWith(".pdf", ignoreCase = true)
        val profileId = intent.getStringExtra(EXTRA_PROFILE_ID).orEmpty()
        val bookId = intent.getStringExtra(EXTRA_BOOK_ID).orEmpty()

        // Readium requires a dummy factory BEFORE FragmentActivity restores
        // fragments after process death. In that case this activity exits below.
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

                tableOfContents = publication.tableOfContents
                val readerRepository = ReaderRepository(this@ReadiumBookActivity)
                val initialLocator = if (profileId.isNotBlank() && bookId.isNotBlank()) {
                    readerRepository.getProgress(profileId, bookId)?.locatorJson
                        ?.let { savedJson -> runCatching { Locator.fromJSON(JSONObject(savedJson)) }.getOrNull() }
                } else null

                when {
                    publication.conformsTo(Publication.Profile.EPUB) -> {
                        val factory = EpubNavigatorFactory(publication)
                        supportFragmentManager.fragmentFactory =
                            factory.createFragmentFactory(initialLocator = initialLocator)
                        supportFragmentManager.commitNow {
                            add(containerId, EpubNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
                        }
                        val navigator = supportFragmentManager.findFragmentByTag(NAVIGATOR_TAG) as EpubNavigatorFragment
                        navigateToLink = { link -> navigator.go(link) }
                        observeReadingPosition(navigator.currentLocator, readerRepository, profileId, bookId)
                    }
                    publication.conformsTo(Publication.Profile.PDF) -> {
                        val factory = PdfNavigatorFactory(publication, PdfiumEngineProvider())
                        supportFragmentManager.fragmentFactory =
                            factory.createFragmentFactory(initialLocator = initialLocator)
                        supportFragmentManager.commitNow {
                            add(containerId, PdfNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
                        }
                        val navigator = supportFragmentManager.findFragmentByTag(NAVIGATOR_TAG) as PdfNavigatorFragment
                        navigateToLink = { link -> navigator.go(link) }
                        observeReadingPosition(navigator.currentLocator, readerRepository, profileId, bookId)
                    }
                    else -> showError("هذه الصيغة لا يدعمها قارئ الكتب الحالي.")
                }
                addReaderToolbar(root)
            } catch (_: Exception) {
                showError("حدث خطأ أثناء تجهيز الكتاب للقراءة.")
            }
        }
    }

    private fun addReaderToolbar(root: FrameLayout) {
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(12, 10, 12, 10)
        }
        val tocButton = Button(this).apply {
            text = "فهرس الكتاب"
            isAllCaps = false
            setOnClickListener { showTableOfContents() }
        }
        toolbar.addView(tocButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(
            toolbar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP or android.view.Gravity.END
            )
        )
    }

    private fun showTableOfContents() {
        if (tableOfContents.isEmpty()) {
            android.app.AlertDialog.Builder(this)
                .setTitle("فهرس الكتاب")
                .setMessage("لا يحتوي هذا الملف على فهرس تنقل.")
                .setPositiveButton("حسنًا", null)
                .show()
            return
        }

        val entries = mutableListOf<Pair<Link, String>>()
        fun append(links: List<Link>, depth: Int) {
            links.forEach { link ->
                val label = link.title?.takeIf { it.isNotBlank() } ?: link.href.toString()
                entries += link to ("　".repeat(depth.coerceAtMost(4)) + label)
                append(link.children, depth + 1)
            }
        }
        append(tableOfContents, 0)

        android.app.AlertDialog.Builder(this)
            .setTitle("فهرس الكتاب")
            .setItems(entries.map { it.second }.toTypedArray()) { _, index ->
                entries.getOrNull(index)?.first?.let { link -> navigateToLink?.invoke(link) }
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun observeReadingPosition(
        locatorFlow: StateFlow<Locator>,
        repository: ReaderRepository,
        profileId: String,
        bookId: String
    ) {
        if (profileId.isBlank() || bookId.isBlank()) return
        lifecycleScope.launch {
            locatorFlow.collect { locator ->
                runCatching { repository.saveLocator(profileId, bookId, locator) }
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
        const val EXTRA_PROFILE_ID = "com.studymaster.ai.reader.PROFILE_ID"
        const val EXTRA_BOOK_ID = "com.studymaster.ai.reader.BOOK_ID"
        private const val NAVIGATOR_TAG = "study_master_readium_navigator"
    }
}
