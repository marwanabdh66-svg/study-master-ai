package com.studymaster.ai.reader

import android.os.Bundle
import android.graphics.Color
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.FrameLayout
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commitNow
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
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
import org.readium.r2.shared.publication.epub.EpubLayout
import org.readium.r2.shared.publication.Publication.ServicesBuilder.searchServiceFactory
import org.readium.r2.shared.publication.services.search.StringSearchService
import org.readium.r2.shared.publication.services.search.search
import org.readium.r2.shared.util.asset.AssetRetriever
import org.readium.r2.shared.util.http.DefaultHttpClient
import org.readium.r2.shared.util.getOrElse
import org.readium.r2.shared.util.toUrl
import org.readium.r2.streamer.PublicationOpener
import org.readium.r2.streamer.parser.DefaultPublicationParser
import java.io.File
import org.json.JSONObject
import com.studymaster.ai.data.repository.ReaderRepository
import com.studymaster.ai.data.local.BookNoteEntity
import com.studymaster.ai.data.local.ReaderHighlightEntity
import org.readium.r2.navigator.Decoration
import org.readium.r2.navigator.html.HtmlDecorationTemplate

/**
 * Native Readium host for already-downloaded EPUB and PDF files.
 * The activity receives only an app-private local file path.
 */
@OptIn(ExperimentalReadiumApi::class)
class ReadiumBookActivity : FragmentActivity() {
    private val containerId = View.generateViewId()
    private var tableOfContents: List<Link> = emptyList()
    private var navigateToLink: ((Link) -> Boolean)? = null
    private var navigateToLocator: ((Locator) -> Boolean)? = null
    private var currentLocator: Locator? = null
    private var searchPublication: Publication? = null
    private var epubNavigator: EpubNavigatorFragment? = null
    private var supportsTextSelection: Boolean = false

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

                if (isPdf) {
                    startActivity(android.content.Intent(this@ReadiumBookActivity, PdfAnnotationReaderActivity::class.java).apply {
                        putExtra(EXTRA_FILE_PATH, file.path)
                        putExtra(EXTRA_PROFILE_ID, profileId)
                        putExtra(EXTRA_BOOK_ID, bookId)
                    })
                    finish()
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
                    ),
                    onCreatePublication = {
                        servicesBuilder.searchServiceFactory = StringSearchService.createDefaultFactory()
                    }
                )
                val publication = opener.open(asset, allowUserInteraction = false).getOrElse {
                    showError("تعذر فتح الكتاب. قد يكون الملف تالفًا أو غير مدعوم.")
                    return@launch
                }

                tableOfContents = publication.tableOfContents
                searchPublication = publication
                val readerRepository = ReaderRepository(this@ReadiumBookActivity)
                val initialLocator = if (profileId.isNotBlank() && bookId.isNotBlank()) {
                    readerRepository.getProgress(profileId, bookId)?.locatorJson
                        ?.let { savedJson -> runCatching { Locator.fromJSON(JSONObject(savedJson)) }.getOrNull() }
                } else null

                when {
                    publication.conformsTo(Publication.Profile.EPUB) -> {
                        val factory = EpubNavigatorFactory(publication)
                        supportsTextSelection = publication.metadata.presentation.layout != EpubLayout.FIXED
                        val selectionConfiguration = EpubNavigatorFragment.Configuration {
                            if (supportsTextSelection) {
                                selectionActionModeCallback = createSelectionActionModeCallback(
                                    readerRepository,
                                    profileId,
                                    bookId
                                )
                            }
                            decorationTemplates[Decoration.Style.Highlight::class] =
                                HtmlDecorationTemplate.highlight(
                                    defaultTint = Color.YELLOW,
                                    lineWeight = 2,
                                    cornerRadius = 3,
                                    alpha = 0.30
                                )
                        }
                        supportFragmentManager.fragmentFactory =
                            factory.createFragmentFactory(
                                initialLocator = initialLocator,
                                configuration = selectionConfiguration
                            )
                        supportFragmentManager.commitNow {
                            add(containerId, EpubNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
                        }
                        val navigator = supportFragmentManager.findFragmentByTag(NAVIGATOR_TAG) as EpubNavigatorFragment
                        epubNavigator = navigator
                        navigateToLink = { link -> navigator.go(link) }
                        navigateToLocator = { locator -> navigator.go(locator) }
                        observeReadingPosition(navigator.currentLocator, readerRepository, profileId, bookId)
                        renderSavedHighlights(readerRepository, profileId, bookId)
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
                        navigateToLocator = { locator -> navigator.go(locator) }
                        observeReadingPosition(navigator.currentLocator, readerRepository, profileId, bookId)
                    }
                    else -> showError("هذه الصيغة لا يدعمها قارئ الكتب الحالي.")
                }
                addReaderToolbar(root, readerRepository, profileId, bookId)
            } catch (_: Exception) {
                showError("حدث خطأ أثناء تجهيز الكتاب للقراءة.")
            }
        }
    }

    private fun addReaderToolbar(root: FrameLayout, repository: ReaderRepository, profileId: String, bookId: String) {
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
        val searchButton = Button(this).apply {
            text = "بحث"
            isAllCaps = false
            setOnClickListener { showSearchDialog() }
        }
        toolbar.addView(searchButton)
        val bookmarkButton = Button(this).apply {
            text = "حفظ علامة"
            isAllCaps = false
            setOnClickListener { saveCurrentBookmark(repository, profileId, bookId) }
        }
        toolbar.addView(bookmarkButton)
        val bookmarksButton = Button(this).apply {
            text = "علاماتي"
            isAllCaps = false
            setOnClickListener { showBookmarks(repository, profileId, bookId) }
        }
        toolbar.addView(bookmarksButton)
        val addNoteButton = Button(this).apply {
            text = "ملاحظة"
            isAllCaps = false
            setOnClickListener { createNote(repository, profileId, bookId) }
        }
        toolbar.addView(addNoteButton)
        val notesButton = Button(this).apply {
            text = "ملاحظاتي"
            isAllCaps = false
            setOnClickListener { showNotes(repository, profileId, bookId) }
        }
        toolbar.addView(notesButton)
        val highlightsButton = Button(this).apply {
            text = "تظليلاتي"
            isAllCaps = false
            setOnClickListener { showHighlights(repository, profileId, bookId) }
        }
        toolbar.addView(highlightsButton)
        root.addView(
            toolbar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP or android.view.Gravity.END
            )
        )
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "اكتب كلمة أو عبارة من الكتاب"
            setSingleLine(true)
            setPadding(24, 16, 24, 16)
        }
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("البحث داخل الكتاب")
            .setView(input)
            .setPositiveButton("بحث", null)
            .setNegativeButton("إلغاء", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val query = input.text.toString().trim()
                if (query.isBlank()) {
                    input.error = "اكتب كلمة للبحث"
                    return@setOnClickListener
                }
                dialog.dismiss()
                runBookSearch(query)
            }
        }
        dialog.show()
    }

    private fun runBookSearch(query: String) {
        lifecycleScope.launch {
            val publication = searchPublication
            if (publication == null) {
                android.widget.Toast.makeText(this@ReadiumBookActivity, "الكتاب غير جاهز للبحث.", android.widget.Toast.LENGTH_SHORT).show()
                return@launch
            }
            try {
                val iterator = publication.search(query)
                if (iterator == null) {
                    android.widget.Toast.makeText(this@ReadiumBookActivity, "البحث غير متاح لهذا الملف.", android.widget.Toast.LENGTH_LONG).show()
                    return@launch
                }
                val results = mutableListOf<Locator>()
                try {
                    while (true) {
                        val collection = iterator.next().getOrElse {
                            throw IllegalStateException(it.message)
                        } ?: break
                        results.addAll(collection.locators)
                        if (results.size >= 100) break
                    }
                } finally {
                    iterator.close()
                }
                if (results.isEmpty()) {
                    android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                        .setTitle("نتائج البحث")
                        .setMessage("لم نعثر على «$query» داخل النص القابل للبحث.")
                        .setPositiveButton("حسنًا", null)
                        .show()
                    return@launch
                }
                val labels = results.mapIndexed { index, locator ->
                    val snippet = locator.text?.let { text ->
                        listOfNotNull(text.before, text.highlight, text.after)
                            .joinToString("")
                            .replace("\\s+".toRegex(), " ")
                            .trim()
                    }.orEmpty()
                    "${index + 1}. ${locator.title.orEmpty()}${if (snippet.isNotBlank()) "\n$snippet" else ""}"
                }
                android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                    .setTitle("نتائج البحث (${results.size})")
                    .setItems(labels.toTypedArray()) { _, index ->
                        results.getOrNull(index)?.let { navigateToLocator?.invoke(it) }
                    }
                    .setNegativeButton("إغلاق", null)
                    .show()
            } catch (_: Exception) {
                android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر إكمال البحث في هذا الملف.", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun saveCurrentBookmark(repository: ReaderRepository, profileId: String, bookId: String) {
        val locator = currentLocator
        if (profileId.isBlank() || bookId.isBlank() || locator == null) {
            android.widget.Toast.makeText(this, "موضع القراءة غير جاهز بعد.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            runCatching { repository.saveBookmark(profileId, bookId, locator) }
                .onSuccess {
                    android.widget.Toast.makeText(this@ReadiumBookActivity, "تم حفظ العلامة المرجعية.", android.widget.Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر حفظ العلامة المرجعية.", android.widget.Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showBookmarks(repository: ReaderRepository, profileId: String, bookId: String) {
        if (profileId.isBlank() || bookId.isBlank()) return
        lifecycleScope.launch {
            val bookmarks = repository.observeBookmarks(profileId, bookId).first()
            if (bookmarks.isEmpty()) {
                android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                    .setTitle("علاماتي المرجعية")
                    .setMessage("لم تحفظ علامات لهذا الكتاب بعد.")
                    .setPositiveButton("حسنًا", null)
                    .show()
                return@launch
            }
            val labels = bookmarks.mapIndexed { index, bookmark -> "${index + 1}. ${bookmark.label}" }
            android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                .setTitle("علاماتي المرجعية")
                .setItems(labels.toTypedArray()) { _, index ->
                    val selected = bookmarks.getOrNull(index) ?: return@setItems
                    val locator = runCatching {
                        Locator.fromJSON(JSONObject(selected.locatorJson))
                    }.getOrNull()
                    if (locator != null) {
                        navigateToLocator?.invoke(locator)
                    } else {
                        android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر فتح هذه العلامة.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("إغلاق", null)
                .show()
        }
    }


    private fun createNote(repository: ReaderRepository, profileId: String, bookId: String) {
        val locator = currentLocator
        if (profileId.isBlank() || bookId.isBlank() || locator == null) {
            android.widget.Toast.makeText(this, "موضع القراءة غير جاهز بعد.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        showNoteEditor(repository, profileId, bookId, locator, null)
    }

    private fun showNoteEditor(
        repository: ReaderRepository,
        profileId: String,
        bookId: String,
        locator: Locator,
        existing: BookNoteEntity?
    ) {
        val input = EditText(this).apply {
            hint = "اكتب ملاحظتك حول هذا الموضع"
            minLines = 3
            setText(existing?.noteText.orEmpty())
            setPadding(24, 16, 24, 16)
        }
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle(if (existing == null) "إضافة ملاحظة" else "تعديل الملاحظة")
            .setView(input)
            .setPositiveButton("حفظ", null)
            .setNegativeButton("إلغاء", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val value = input.text.toString().trim()
                if (value.isBlank()) {
                    input.error = "اكتب نص الملاحظة"
                    return@setOnClickListener
                }
                lifecycleScope.launch {
                    val result = runCatching {
                        if (existing == null) {
                            repository.saveLocatorNote(profileId, bookId, locator, value)
                        } else {
                            repository.updateNote(existing.noteId, profileId, bookId, value)
                        }
                    }
                    result.onSuccess {
                        dialog.dismiss()
                        android.widget.Toast.makeText(this@ReadiumBookActivity, "تم حفظ الملاحظة.", android.widget.Toast.LENGTH_SHORT).show()
                    }.onFailure {
                        android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر حفظ الملاحظة.", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        dialog.show()
    }

    private fun showNotes(repository: ReaderRepository, profileId: String, bookId: String) {
        if (profileId.isBlank() || bookId.isBlank()) return
        lifecycleScope.launch {
            val notes = repository.observeNotes(profileId, bookId).first()
            if (notes.isEmpty()) {
                android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                    .setTitle("ملاحظاتي")
                    .setMessage("لا توجد ملاحظات محفوظة لهذا الكتاب.")
                    .setPositiveButton("حسنًا", null)
                    .show()
                return@launch
            }
            val labels = notes.mapIndexed { index, note ->
                val excerpt = note.noteText.replace("\\s+".toRegex(), " ").take(90)
                "${index + 1}. $excerpt"
            }
            android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                .setTitle("ملاحظاتي")
                .setItems(labels.toTypedArray()) { _, index ->
                    val note = notes.getOrNull(index) ?: return@setItems
                    showNoteActions(repository, profileId, bookId, note)
                }
                .setNegativeButton("إغلاق", null)
                .show()
        }
    }

    private fun showNoteActions(
        repository: ReaderRepository,
        profileId: String,
        bookId: String,
        note: BookNoteEntity
    ) {
        val actions = arrayOf("الانتقال إلى موضع الملاحظة", "تعديل الملاحظة", "حذف الملاحظة")
        android.app.AlertDialog.Builder(this)
            .setTitle("إدارة الملاحظة")
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> {
                        val locator = note.locatorJson?.let { json ->
                            runCatching { Locator.fromJSON(JSONObject(json)) }.getOrNull()
                        }
                        if (locator != null) {
                            navigateToLocator?.invoke(locator)
                        } else {
                            android.widget.Toast.makeText(this, "هذه ملاحظة قديمة محفوظة برقم الصفحة فقط.", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                    1 -> {
                        val locator = note.locatorJson?.let { json ->
                            runCatching { Locator.fromJSON(JSONObject(json)) }.getOrNull()
                        } ?: currentLocator
                        if (locator != null) showNoteEditor(repository, profileId, bookId, locator, note)
                    }
                    2 -> android.app.AlertDialog.Builder(this)
                        .setTitle("حذف الملاحظة")
                        .setMessage("هل تريد حذف هذه الملاحظة؟")
                        .setPositiveButton("حذف") { _, _ ->
                            lifecycleScope.launch {
                                runCatching { repository.deleteNote(note.noteId, profileId, bookId) }
                                    .onSuccess {
                                        android.widget.Toast.makeText(this@ReadiumBookActivity, "تم حذف الملاحظة.", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                    .onFailure {
                                        android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر حذف الملاحظة.", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                        .setNegativeButton("إلغاء", null)
                        .show()
                }
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }


    private fun createSelectionActionModeCallback(
        repository: ReaderRepository,
        profileId: String,
        bookId: String
    ): ActionMode.Callback = object : ActionMode.Callback {
        override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
            menu.add(Menu.NONE, HIGHLIGHT_YELLOW, 1, "تمييز أصفر")
            menu.add(Menu.NONE, HIGHLIGHT_GREEN, 2, "تمييز أخضر")
            menu.add(Menu.NONE, HIGHLIGHT_BLUE, 3, "تمييز أزرق")
            return true
        }

        override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

        override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
            val color = when (item.itemId) {
                HIGHLIGHT_YELLOW -> Color.YELLOW
                HIGHLIGHT_GREEN -> Color.GREEN
                HIGHLIGHT_BLUE -> Color.CYAN
                else -> return false
            }
            saveCurrentSelectionHighlight(repository, profileId, bookId, color, mode)
            return true
        }

        override fun onDestroyActionMode(mode: ActionMode) = Unit
    }

    private fun saveCurrentSelectionHighlight(
        repository: ReaderRepository,
        profileId: String,
        bookId: String,
        colorInt: Int,
        mode: ActionMode
    ) {
        val navigator = epubNavigator ?: run {
            mode.finish()
            return
        }
        if (profileId.isBlank() || bookId.isBlank()) {
            mode.finish()
            return
        }
        lifecycleScope.launch {
            val selection = runCatching { navigator.currentSelection() }.getOrNull()
            val selectedText = selection?.locator?.text?.highlight.orEmpty()
            if (selection == null || selectedText.isBlank()) {
                android.widget.Toast.makeText(this@ReadiumBookActivity, "لم يتم التقاط النص المحدد.", android.widget.Toast.LENGTH_SHORT).show()
                mode.finish()
                return@launch
            }
            val result = runCatching {
                repository.saveHighlight(profileId, bookId, selection.locator, selectedText, colorInt)
            }
            result.onSuccess {
                navigator.clearSelection()
                renderSavedHighlights(repository, profileId, bookId)
                android.widget.Toast.makeText(this@ReadiumBookActivity, "تم حفظ التظليل.", android.widget.Toast.LENGTH_SHORT).show()
            }.onFailure {
                android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر حفظ التظليل.", android.widget.Toast.LENGTH_SHORT).show()
            }
            mode.finish()
        }
    }

    private fun renderSavedHighlights(repository: ReaderRepository, profileId: String, bookId: String) {
        val navigator = epubNavigator ?: return
        if (profileId.isBlank() || bookId.isBlank()) return
        if (!navigator.supportsDecorationStyle(Decoration.Style.Highlight::class)) return
        lifecycleScope.launch {
            val highlights = runCatching { repository.observeHighlights(profileId, bookId).first() }
                .getOrDefault(emptyList())
            val decorations = highlights.mapNotNull { highlight ->
                val locator = runCatching {
                    Locator.fromJSON(JSONObject(highlight.locatorJson))
                }.getOrNull() ?: return@mapNotNull null
                Decoration(
                    id = "study-master-highlight-${highlight.highlightId}",
                    locator = locator,
                    style = Decoration.Style.Highlight(tint = highlight.colorInt)
                )
            }
            runCatching { navigator.applyDecorations(decorations, HIGHLIGHTS_GROUP) }
        }
    }

    private fun showHighlights(repository: ReaderRepository, profileId: String, bookId: String) {
        if (profileId.isBlank() || bookId.isBlank()) return
        if (epubNavigator == null || !supportsTextSelection) {
            android.widget.Toast.makeText(this, "تحديد النص والتظليل متاحان حاليًا لكتب EPUB ذات التخطيط المتدفق.", android.widget.Toast.LENGTH_LONG).show()
            return
        }
        lifecycleScope.launch {
            val highlights = repository.observeHighlights(profileId, bookId).first()
            if (highlights.isEmpty()) {
                android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                    .setTitle("تظليلاتي")
                    .setMessage("لا توجد تظليلات محفوظة لهذا الكتاب.")
                    .setPositiveButton("حسنًا", null)
                    .show()
                return@launch
            }
            val labels = highlights.mapIndexed { index, highlight ->
                "${index + 1}. ${highlight.selectedText.take(100)}"
            }
            android.app.AlertDialog.Builder(this@ReadiumBookActivity)
                .setTitle("تظليلاتي")
                .setItems(labels.toTypedArray()) { _, index ->
                    highlights.getOrNull(index)?.let { showHighlightActions(repository, profileId, bookId, it) }
                }
                .setNegativeButton("إغلاق", null)
                .show()
        }
    }

    private fun showHighlightActions(
        repository: ReaderRepository,
        profileId: String,
        bookId: String,
        highlight: ReaderHighlightEntity
    ) {
        val actions = arrayOf("الانتقال إلى النص", "تغيير اللون", "حذف التظليل")
        android.app.AlertDialog.Builder(this)
            .setTitle("إدارة التظليل")
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> {
                        val locator = runCatching {
                            Locator.fromJSON(JSONObject(highlight.locatorJson))
                        }.getOrNull()
                        if (locator != null) navigateToLocator?.invoke(locator)
                    }
                    1 -> chooseHighlightColor(repository, profileId, bookId, highlight)
                    2 -> android.app.AlertDialog.Builder(this)
                        .setTitle("حذف التظليل")
                        .setMessage("هل تريد إزالة هذا التظليل؟")
                        .setPositiveButton("حذف") { _, _ ->
                            lifecycleScope.launch {
                                runCatching {
                                    repository.deleteHighlight(highlight.highlightId, profileId, bookId)
                                }.onSuccess {
                                    renderSavedHighlights(repository, profileId, bookId)
                                    android.widget.Toast.makeText(this@ReadiumBookActivity, "تم حذف التظليل.", android.widget.Toast.LENGTH_SHORT).show()
                                }.onFailure {
                                    android.widget.Toast.makeText(this@ReadiumBookActivity, "تعذر حذف التظليل.", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        .setNegativeButton("إلغاء", null)
                        .show()
                }
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    private fun chooseHighlightColor(
        repository: ReaderRepository,
        profileId: String,
        bookId: String,
        highlight: ReaderHighlightEntity
    ) {
        val colors = intArrayOf(Color.YELLOW, Color.GREEN, Color.CYAN)
        val names = arrayOf("أصفر", "أخضر", "أزرق")
        android.app.AlertDialog.Builder(this)
            .setTitle("اختر لون التظليل")
            .setItems(names) { _, index ->
                lifecycleScope.launch {
                    runCatching {
                        repository.updateHighlightColor(
                            highlight.highlightId,
                            profileId,
                            bookId,
                            colors[index]
                        )
                    }.onSuccess {
                        renderSavedHighlights(repository, profileId, bookId)
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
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
                currentLocator = locator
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
        private const val HIGHLIGHTS_GROUP = "study_master_highlights"
        private const val HIGHLIGHT_YELLOW = 7101
        private const val HIGHLIGHT_GREEN = 7102
        private const val HIGHLIGHT_BLUE = 7103
    }
}
