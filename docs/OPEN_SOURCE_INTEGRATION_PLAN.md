# STUDY MASTER AI — Open-source integration plan

## Current product scope (2027-01-01)

The current app release is school-only: basic grades 1–9 and secondary grades 10–12, using Yemeni school curricula and school resources. University, college, institute, vocational, undergraduate, and postgraduate content must not appear in the current student experience or active bundled catalog. Keep the architecture extensible for a separately approved future expansion. The active catalog is v44; university research in historical bundles is retained but not installed. See [school-only product scope](product-scope/school-only-v1.md).

## Rules
- Work only on `work/local-first-data-architecture`.
- Never merge into `main` without explicit approval.
- Do not run Gradle, CI, or APK builds unless explicitly requested.
- Verify each upstream repository, version, Android requirements, license and attribution before reuse.
- Core study features must work offline; synchronization is a later layer.
- Do not add textbook files to the app unless the source URL, file identity, integrity metadata and usage rights have been reviewed.

## Integration map

| Capability | Upstream | Planned use | Status |
|---|---|---|---|
| Local data / sync | [UstadMobile Door](https://github.com/UstadMobile/door) | Offline-first repository and later sync patterns | Room foundation added; Door itself not yet integrated |
| Resumable downloads | Native WorkManager + HTTPS Range worker (XDM used as a behavior reference only) | Durable queue, validated byte-range resume, retry and partial-file recovery | Worker/manager and profile-scoped queue UI added; no verified direct curriculum file URLs wired yet; not build-tested; XDM code not copied |
| EPUB/PDF | [Readium Kotlin Toolkit](https://github.com/readium/kotlin-toolkit) | Open and render local EPUB/PDF publications with native navigators | Host opens local EPUB/PDF; saves/restores per-profile Readium Locator; nested TOC; text search where extractors support the format; profile/book bookmarks; notes persist Readium Locator JSON and support create/edit/delete; unbuilt/unverified |
| Question extraction | QuizBase | Extract question candidates from permitted book files | Exact repository not identified |
| 3D lessons | [SceneView](https://github.com/sceneview/sceneview) | Offline GLB/glTF models inside lessons | Viewer shell present; real model and lesson hotspots remain |
| Interactive lessons | [Oppia Android](https://github.com/oppia/oppia-android) | Offline interactive lesson patterns/content | Compatibility review pending |
| Speech/audio | [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | On-device speech recognition and speech output | Not integrated |
| Translation | translate-kit | On-device translation | Exact repository and minimum Android API need confirmation |
| Scan/OCR | Calco Scan / E-Ink | Page cleanup, perspective correction and OCR | Exact repositories need confirmation |
| Spaced repetition | [AnkiDroid](https://github.com/ankidroid/Anki-Android) | Review scheduling and flashcard learning | License and reuse scope review pending |
| Simulations | [OpenLyceum](https://github.com/OpenLyceum), [BN Lab](https://github.com/4mser/bn-lab-simulations) | Embed selected experiments inside relevant lessons | Browser-oriented; per-simulation license/offline review required |
| Charts | MPAndroidChart | Grades and progress charts | Exact upstream repository/version to verify |

## Content-source registry connected to Room (2026-12-31)

A first-class local provenance layer is now present on the work branch:
- `ContentSourceEntity` stores source ID, title, canonical HTTPS URL, source type, country, access/publication dates, rights status, evidence URL and notes.
- Room schema migration 9→10 creates `content_sources`, adds nullable `sourceId` to `catalog_books`, and indexes the relationship.
- `EducationCatalogDao` exposes source observation/lookups and books-by-source.
- `EducationCatalogRepository` installs source records transactionally and exposes source/book queries.
- `YemenContentSourceImporter` reads `catalog/yemen-content-sources-v1.json`, validates IDs and HTTPS URLs, and installs source provenance.
- `MainActivity` invokes `YemenCatalogBundleImporter.installBundledCatalog()` during app startup; the importer installs the source registry before the book bundle so source references can be validated.
- All seeded sources currently use `link_only`; this is intentional until explicit redistribution/download rights are verified. No book file is copied or queued by this step. A live source check found Sana'a University's central library announced 15,828 bibliographic records entered in 2025, but that announcement does not expose a verified public direct-download feed; the university journal portal is a discovery route, not blanket permission to mirror articles. Aden University's curriculum office describes responsibilities for university-book development and learning-resource databases, but the reviewed page is not a public file repository.

The source registry includes the Ministry's school-book portal and discovery channel, Sana'a University study plans, course descriptions, central-library catalogue and journal directory, and Aden University study-plan and learning-resource pages.

**Catalog release status:** the active importer targets `catalog/yemen-initial-v13.json` and Room schema 11. The v13 payload retains the 161 institutions and adds dated curriculum releases, 11 subject records, 26 curriculum-subject links and 28 book metadata records. The 2025 curriculum release is kept separate from the 1448هـ release to prevent cross-year book assignment. Recheck the importer asset/version/checksum together whenever publishing a new catalog.

## Local persistence foundation

Room entities, DAOs and repositories now cover:
- Student-profile-scoped book catalog entries; the current Books screen observes this Room catalog, seeded with demo metadata under a temporary profile ID.
- Durable download task records with byte counts, ETag and Last-Modified fields.
- Reader page position and Readium Locator JSON, restored before the navigator is displayed and updated from the navigator's current-location flow.
- Notes attached to a student profile, book and page, saved locally after a short debounce.

A WorkManager download queue and HTTPS worker have also been added. The worker handles HTTP 206 Range responses, If-Range validators, a full-response restart when a server ignores Range, retryable network/server failures, app-private destination checks and durable task progress. Resume is attempted only when an ETag or Last-Modified validator is available. The queue UI now observes persisted tasks and exposes pause, resume and cancel/delete-partial actions. The queue is not yet connected to verified curriculum file URLs. Checksum/signature verification is not implemented.

The database includes a local institution/curriculum/subject/book catalog. The v17 bundled Yemen catalog contains 161 institutions, 48 curriculum records, 22 subjects, 39 curriculum-subject links and 53 book metadata records. These are catalog metadata records, not proof that book files are available.

### Yemeni content-source discovery — 2026-12-31

A reviewed source register has been added at [`docs/content-sources/yemen-content-source-register.md`](content-sources/yemen-content-source-register.md). It records:
- Ministry of Education E-Learning portal as the primary announced school textbook source for grades 1–12.
- The Ministry's educational-books Telegram channel as a discovery/announcement source, not a canonical direct-file host.
- Sana'a University official study-plan and Medicine course-description sources.
- Aden University's faculty study-plan directory and reviewed Medicine and Engineering plan pages.

The Ministry portal's individual PDF URLs could not be independently fetched in this review. No explicit open licence or redistribution permission was verified for these materials. Therefore the register classifies them as source/reference links only; no textbook file has been copied, bundled, or marked downloadable. Public visibility must not be mistaken for redistribution permission.

This remains local persistence only: no sync service or real curriculum feed is connected. A native Readium host opens EPUB and PDF files already stored under the app-private books directory. Its toolbar exposes the publication table of contents, searches text through Readium SearchService when the publication has a compatible text extractor, and saves bookmarks as serialized Readium Locators in Room, scoped by student profile and book. Notes are attached to the current Readium Locator, listed per profile/book, editable and deletable from the reader. Legacy page-only notes remain readable; new notes save locator JSON. Selecting a search result, bookmark, or locator-backed note navigates to its Locator. Search availability depends on the file format and extractor; scanned image-only pages still need OCR. The catalog passes the local path, active profile ID and book ID to the reader. The reader loads the saved Readium Locator JSON as the navigator's initial location, then observes `currentLocator` and persists each update with total progression. A dummy fragment factory is installed before `super.onCreate()` for safe process-restoration handling; the activity exits if Android is restoring a previous navigator instance without its Publication. No actual curriculum file has yet been supplied, and this integration has not been built or runtime-tested.

## EPUB text selection and highlights

The Readium 3.1.2 EPUB navigator exposes text selection through `SelectableNavigator` and persistent visual marks through `DecorableNavigator`. The reader customizes the selection action menu with yellow, green and blue highlight actions. Each selected Locator, selected text and color is stored in Room, scoped by student profile and book; saved highlights are reapplied when the EPUB reader opens. The reader's highlights list supports navigation, recoloring and deletion. This selection/highlight implementation currently targets reflowable EPUB: Readium 3.1.2's EPUB selection API reads from its reflowable page fragment, and the PDF navigator does not implement the same selectable/decorable APIs. Selection locators currently use Readium's text context; the toolkit selection API does not expose a CSS selector or exact text offsets, so repeated identical passages may need stronger anchoring in a future enhancement. Not build-tested or runtime-verified.

## Upstream cautions

- Door is a Kotlin Multiplatform offline-first data layer built around Room and generated repositories. Direct adoption needs a compatibility spike against this app's Android/Kotlin toolchain.
- XDM Android is GPL-3.0-or-later with additional terms; its name and branding are separately protected. Do not reuse its logo or imply endorsement.
- OpenLyceum and BN Lab are browser-based simulation projects. Select and package individual simulations only after reviewing their license, attribution, offline assets and educational suitability.
- Do not guess which repository is meant by ambiguous names such as QuizBase, translate-kit, Calco Scan, E-Ink or MPAndroidChart.

## Next sequence

1. Continue extracting the individual filenames and file metadata inside the official grade 2–6 collections; the public announcement preview currently exposes collection links but not the underlying file list.
2. Expand the 2025 and 1448 school catalog by grade and subject, preserving the academic-year boundary and verifying each individual title against the source post/file.
3. Populate university course-plan metadata separately by institution, faculty, specialization, level and academic year. Do not infer textbooks from a course title.
4. Gate downloads by explicit rights status, verified direct HTTPS URL, format, file size and SHA-256. Keep link-only sources openable at their original site.
6. Validate downloaded file integrity, map task book IDs to student-facing titles, and test interrupted downloads and offline opening.
7. Validate table-of-contents navigation, text search, bookmark persistence, locator-linked note create/edit/delete, locator restoration and EPUB/PDF behavior using licensed sample files; add bookmark deletion UI.
8. Add real local 3D lesson models and part-specific explanations inside the relevant book pages.
9. Add OCR, question extraction, speech and translation as isolated modules.
10. Add spaced repetition, charts and optional synchronization.

### Verified school textbook collection announcements — 2026-12-31

The Ministry-affiliated educational media channel published an official 2025 announcement linking grade-level textbook collections for all 12 school grades (grades 1–9 basic and grades 1–3 secondary). The source registry now includes one provenance record per grade announcement:
- IDs: `YE-MOE-GRADE-01-2025` through `YE-MOE-GRADE-12-2025`.
- Each record points to the corresponding grade announcement on the Ministry's educational channel and is imported into Room by the existing content-source importer.
- Rights remain `link_only`. These are collection-announcement links, not verified individual PDF URLs, and must not be treated as downloadable book files.

**Book-index limitation:** the announcement confirms grade-level collections exist, but the reviewed public page does not expose the individual book titles, subject mapping, editions, direct file URLs, file sizes or SHA-256 hashes. Therefore this tranche adds verified grade-level provenance only; it deliberately does not create fake `catalog_books` rows or enable download buttons. The next data tranche must inspect each linked collection post and record each individual book only after its title/subject/grade and actual file endpoint are confirmed. Explicit redistribution rights must be checked separately before bundling or rehosting any file.



## Verified individual school-book metadata — 2026-12-31

A first individual-book tranche has been added from the Ministry's General Directorate of Educational Guidance channel and its Ministry-affiliated educational links. The channel identifies the 1448هـ / 2026–2027 academic-year collection. The current tranche contains 10 distinct book records: grade 1 Arabic; grade 7 Arabic and History; grade 8 History and Islamic Education; grade 9 Arabic, Quranic Studies and Islamic Education (part 1); and grade 10–11 Reading. Each book is linked to its grade curriculum, subject, official source ID and exact Telegram post.

Three file listings include source-reported PDF names and sizes: grade 7 History (34.2 MB), grade 8 Islamic Education (37.2 MB), and grade 9 Islamic Education part 1 (33.4 MB). These are reported metadata from the channel's forwarded listing, not verified byte-level downloads. Therefore direct `downloadUrl`, SHA-256 and exact byte sizes remain null; every record remains `rightsStatus=link_only`. No app download is enabled and no PDF is bundled.

The catalog is now emitted as `catalog/yemen-initial-v12.json`, based on the latest v11 institutional/curriculum dataset (161 institutions and 33 curricula), upgraded to Room schema 11. The bundle now contains subject records, curriculum-subject links and 10 book records. Room schema 10→11 adds explicit download URL/file-name/MIME/verification fields, rights status/evidence, and source-reported size. The importer now installs the source registry before importing book rows so source foreign-reference validation can succeed.

**Remaining:** the official 1448 announcements identify additional school-book collections, but individual titles/files for grades 2–6 and most subjects/grades are not yet enumerated in the reviewed sources. University textbooks and specialization-level reading lists remain unindexed. No redistribution license has been verified. The catalog still is not complete.


## School catalog tranche v13 — 2025 collections and individually named secondary books

The v13 catalog keeps the 1448هـ (2026–2027) curriculum rows separate from a second, explicitly dated 2025 release. It adds inactive historical curriculum identifiers for grades 2–6 and grades 10–12 so records from the 2025 Telegram announcement are not silently attached to the 1448 curriculum. The official education channel's 2025 announcement links the grade collections for grades 1–12; the source registry now records the individual grade 2–6 collection posts as link-only references.

The announcement's accompanying named-book list provides 18 individual secondary entries: literature/texts, fiqh, mathematics, English Course/Workbook, sirah, grammar/morphology, and third-secondary reading/literature. Each is linked to its grade-2025 curriculum, subject, exact announcement post, and source ID. These are metadata records only: Telegram post URLs are source references, not direct PDF URLs. Direct download URL, verified file size, SHA-256 and rights evidence remain empty; rights status remains `link_only`.

**Known gap:** the publicly indexed grade 2–6 collection announcement identifies each collection but the reviewed public preview does not expose the filenames inside those Telegram media groups. No individual primary book title is guessed or synthesized. The official list also does not provide a complete subject roster for every secondary grade, so the 18 entries are a verified partial list, not a complete school catalog.

The university phase is not populated in this tranche: university programme/course names are not converted into textbook titles. University book records will require faculty/programme/level-specific approved reading lists or library catalogue records that actually identify a book. No university textbook is inferred from a course title.


## University bibliography tranche v14 — Sana'a University, Petroleum and Natural Resources

A first university textbook-reference tranche is grounded in the official Sana'a University Faculty of Petroleum and Natural Resources course specification for General Mathematics (PNR 103). The document identifies the course as first year / first semester and lists two required references:
- J. Stewart (2003), *Calculus: Early Transcendentals*, 5th edition, Brooks/Cole Publishing Company.
- G. Thomas and R. Finney (1998), *Calculus and Analytical Geometry*, 5th edition, Addison-Wesley.

The catalog adds a historical, inactive bachelor's-level college-requirement record for Sana'a University's Faculty of Petroleum and Natural Resources (the source identifies the course as a college requirement and carries a 2020 approval context; no more specific degree programme is inferred), a university subject record, and two book-reference records. The book records include authors, publisher, publication place, course code, study level and semester. They are linked to the official course specification source. These records identify prescribed references; they do not claim the actual book files are hosted by Sana'a University or that either title is licensed for redistribution. Both remain `link_only` with no download URL.

Room schema 11→12 adds nullable bibliographic and course-placement fields to `catalog_books`. The importer now targets `yemen-initial-v14.json` and reads these fields. No PDF book file was copied or bundled.


## Additional source-level verification — 2026-12-31

### Primary grades 2–6: direct collection-post references

The Ministry-affiliated educational channel's 2025 announcement links each of grades 2–6 to a corresponding post in the separate Ministry textbook channel. The source registry now preserves those five collection-post URLs as distinct provenance records (YE-MOE-BOOKS-2025-FILES-G02 through G06):
- Grade 2: https://t.me/Books_Yemen_new/1124?single
- Grade 3: https://t.me/Books_Yemen_new/1163?single
- Grade 4: https://t.me/Books_Yemen_new/1157?single
- Grade 5: https://t.me/Books_Yemen_new/1141?single
- Grade 6: https://t.me/Books_Yemen_new/1132?single

The public Telegram embed for these individual posts currently exposes only the Telegram frame, not attachment names, downloadable file endpoints, file sizes or hashes. This is a verified improvement in source tracing, not completion of individual book extraction. No primary-grade catalog_books rows were fabricated. The Ministry-affiliated announcement is the evidence connecting each grade to its corresponding textbook-channel post. All five remain link_only.

### Sana'a University — Faculty of Engineering, Electrical Engineering

An additional official course specification was reviewed: PME415, Graduation Project, B.Sc. Electrical Engineering, Faculty of Engineering, level 5 / semesters 1 and 2. Its learning-resources section says the supervisor recommends up to two required textbooks and refers students to related library books, manuals, catalogues and codes; it does not identify any fixed title or author. The source is therefore registered as an official course specification, but no book record is added from it. This preserves the rule that course titles or generic resource guidance cannot be converted into invented textbook references. The PNR 103 two-book bibliography remains the only additional named university-book set in v14.

### University indexing rule reinforced

For each new faculty/programme/level, capture the official specification and its course code, year/semester, and explicit required/recommended bibliography. Add a book only when the document names the title and author (and publisher/edition/year where available). If the specification leaves selection to the instructor/supervisor or only points to a library, retain the course-spec source as discovery evidence and do not create a book row. All university sources and book records remain link_only until redistribution rights and a direct file endpoint are independently verified.


## University bibliography tranche v15 — Sana'a University, Faculty of Pharmacy

The official Faculty of Pharmacy B.Pharm programme/course-specification document and the separate Clinical Pharmacy & Therapeutics I specification were reviewed. Six named books/references were added as metadata records and linked to the existing Sana'a University B.Pharm curriculum:

- **Ph511 — General Pharmaceutical Chemistry**, year 1 / semester 1: J. W. Solomon, *Organic Chemistry*, 9th ed. (2008), John Wiley; and J. D. Brady, *General Chemistry: Principles & Structures*, 7th ed. (2000), John Wiley & Sons.
- **Ph223 — Physical Pharmacy**, year 1 / semester 2: A. T. Florence and D. Attwood, *FASTtrack Physical Pharmacy*, 1st ed. (2008), Pharmaceutical Press; and A. Martin, *Physical Pharmacy: Physical Chemical Principles in the Pharmaceutical Sciences*, 5th ed. (2006), Lippincott Williams & Wilkins.
- **Ph2920 — Clinical Pharmacy & Therapeutics I**, year 5 / semester 1: R. Walker and C. Edwards (editors), *Clinical Pharmacy and Therapeutics*, 3rd ed. (2003); and Terry L. Schwinghammer and Julia M. Koehler, *Pharmacotherapy Casebook: A Patient-Focused Approach*, 7th ed. (2009), listed as an essential reference.

The programme/course-specification PDF is the official source for Ph511 and Ph223; the separate Ph2920 course-specification PDF is the source for the fifth-year course. Bibliographic details not present in the university documents (such as publisher for the Ph2920 references) are left null rather than inferred. These are reference metadata only: no PDF files, direct download URLs, file sizes or redistribution permissions were asserted. All six records remain `link_only`.

### Grade 2–6 Telegram attachment-access result

A live browser inspection of the five linked posts (1124, 1163, 1157, 1141 and 1132) reached the public Telegram post views but each required opening the post in the Telegram app and exposed no document attachment metadata. The names, extensions, sizes and direct file URLs therefore remain unknown. The source registry records this access limitation explicitly. Do not fabricate book rows from the collection-level links. A later extraction requires access to the actual Telegram attachments; the public web preview is insufficient.

The catalog bundle is now v15, still compatible with Room schema 12. The importer points to `yemen-initial-v15.json`. No Gradle, CI, APK build or merge to main was run.


## University bibliography tranche v16 — Sana'a University engineering, physiotherapy and petroleum faculties

This tranche adds 14 named textbook/reference metadata records from official course specifications, with course code, faculty/programme, study level and semester retained. New programme records are marked inactive/historical pending confirmation of current admissions; this does not assert that the programmes have closed.

- **Faculty of Engineering — Mechanical Engineering, ME325 Fluid Power Systems**, year 4 / semester 2: Anthony Esposito, *Fluid Power with Applications* (2014), Prentice Hall; Andrew Parr, *Hydraulics and Pneumatics*, 3rd ed. (1998), Elsevier.
- **Faculty of Engineering — MSc Electrical Power Engineering, PME5313 Energy Efficiency and Conservation**, first semester (the specification does not state the MSc year): Frank Kreith and D. Yogi Goswami, *Energy Management and Conservation Handbook*, 2nd ed. (2017), CRC Press; Ming Yang and Xin Yu, *Energy Efficiency: Benefits for Environment and Society* (2015), Springer.
- **Faculty of Medicine and Health Sciences — Physiotherapy, PHY313 Internal Medicine**, year 3 / semester 1: *Davidson's Textbook of Medicine*, 10th ed. (2019), Lippincott Williams & Wilkins; Victor Adams, *Textbook of Neurology*, 7th ed. (2018). Missing author/publisher details were left blank where the source did not provide them.
- **Physiotherapy, PHY413 Physiotherapy for General Surgery and Burns**, year 4 / semester 1: *Complications in Acute Care Surgery: The Management of Difficult Clinical Scenarios*, 1st ed. (2017), Springer; Mitra, *Textbook of Physiotherapy in Surgical Condition* (2013), Jaypee Brothers Medical Publishers; and Emad A. and Safa A., *Physiotherapy in General Surgery* (2015), Lambert Academic Publishing (essential reference). The course document's cover says “Bachelor of Clinical physiotherapy” while its programme field says “Bachelor of physiotherapy”; the record follows the explicit programme field and documents the discrepancy.
- **Faculty of Petroleum and Natural Resources — Geosciences, GEOS241 Differential Equations**, year 2 / semester 1: D. G. Zill, *A First Course in Differential Equations with Modeling Applications*, 9th ed. (2010), Brooks/Cole; W. E. Boyce and R. C. DiPrima, *Elementary Differential Equations and Boundary Value Problems*, 7th ed. (2000), John Wiley & Sons.
- **Geosciences, GEOS222 Mineralogy and Crystallography**, year 2 / semester 1: William D. Nesse, *Introduction to Optical Mineralogy* (1991), Oxford University Press; Brittani D. McNamee and Mickey E. Gunter, *Mineralogy and Optical Mineralogy: Lab Manual* (publication year/publisher not specified in the reviewed source).
- **Engineering Geology and Geotechnics, EG241 Soil Mechanics**, year 2 / semester 2: G. Ranjan and A. S. Rao, *Basic and Applied Soil Mechanics*, 2nd ed. (2005), New Age International Publishers.

All 14 entries are bibliographic metadata only. No direct download URL, actual file, verified file size, checksum or redistribution licence was established; all remain `link_only`. The Mineral Resources and Rocks programme document also lists additional references across many other courses; those will be extracted in further batches only after matching each reference to its exact course code and programme.

The catalog bundle is now v16 and remains compatible with Room schema 12; no schema migration was required. The importer points to `yemen-initial-v16.json`. No Gradle, CI, APK build or merge to main was run.


### Shared petroleum-faculty course mapping correction — v17

The official Faculty of Petroleum & Natural Resources specifications identify GEOS241 Differential Equations as serving both Geosciences and Mineral Resources & Rocks, and EG241 Soil Mechanics as serving both Engineering Geology & Geotechnics and Mineral Resources & Rocks. To preserve this programme-level distinction, the three matching book-reference rows are now separately associated with the Mineral Resources & Rocks curriculum as well as the other relevant programme. The underlying bibliographic sources are unchanged; these are programme-specific catalog associations, not additional unique titles.


## University bibliography tranche v18 — Sana'a University, Faculty of Petroleum and Natural Resources

The official Faculty course-specification PDF was reviewed for two additional courses. **PNR313 — Geology of Yemen** (Geosciences, level 3 / semester 2) names one required reference, *International Lexicon of Stratigraphy, Asia* (1998), and two essential references: Menzies et al., *Geology of Yemen* (1994), and F. Geukens, *Geology of the Arabian Peninsula: Yemen* (1963). A further Arabic-language reference appears in the extracted PDF text with garbled characters and was intentionally not catalogued until its exact title and author can be verified.

**PNGE 453 — Enhanced Oil Recovery** (Petroleum and Natural Gas Engineering, level 4 / semester 1) names two required books: Don W. Green and G. P. Willhite, *Enhanced Oil Recovery* (1998), and G. Paul Willhite, *Waterflooding* (1986). Its essential references include F. F. Craig, *The Reservoir Engineering Aspects of Waterflooding* (1993), and Larry W. Lake, Russell Johns, Bill Rossen and Gary Pope, *Fundamentals of Enhanced Oil Recovery* (2014).

The catalogue adds seven bibliographic metadata records, two university subjects, one curriculum record for Petroleum and Natural Gas Engineering (inactive pending current-programme confirmation), and the corresponding programme-subject links. All seven book records remain `link_only`; no direct book file, download URL, verified size, checksum, or redistribution licence was established. The source PDF itself is a course-specification document and is not treated as permission to redistribute the cited books.

The source PDF combines both course specifications and is recorded as a single official provenance source. The catalogue bundle is v18 and remains compatible with Room schema 12. No Room migration was required. No Gradle, CI, APK build, or merge to `main` was run.

### University of Aden discovery status

The public material found in this research round confirms the existence of a University of Aden course/programme specification workflow, but does not expose course-level specification documents with identifiable required/recommended book titles and authors. No Aden book records were added. The search remains open for faculty-issued specifications or approved reading lists; journal articles, programme-level news, and generic curriculum descriptions are not substitutes.


### University of Aden source leads reviewed — 2026-12-31

Three official discovery leads are retained in the content-source registry without creating book records:
- The Faculty of Pharmacy's B.Pharm programme-evaluation page states that course specifications exist and describes a 49-course plan, but the accessible page does not provide named book titles/authors per course. Its broad statement about references and curriculum origins is not sufficient to identify individual prescribed books.
- The Faculty of Computer and Information Technology's January 2025 report documents a workshop on course specification and quality assurance; it does not publish a course specification or bibliography.
- The Faculty of Dentistry's October 2026 report documents a workshop on using AI to improve course specifications for the oral and dental surgery programme; it likewise does not publish course-level book lists.

These pages are preserved as research leads only. The next useful evidence is the actual approved course-specification attachments or faculty reading lists, ideally with course code, level/semester, named title and author. No University of Aden books were added from workshop announcements or generic programme-evaluation language.


### University of Aden curriculum-rule and faculty-report review — 2026-12-31

The official University of Aden curriculum regulation was located. It requires the detailed course plan to list prescribed books with author, publication year, title, publisher and publication country, plus supplementary references. This is a specification of what a valid course bibliography must contain; it is not itself a list of prescribed books.

Additional official faculty programme-evaluation pages were reviewed for Education, Petroleum and Minerals, and Administrative Sciences. The Education and Petroleum/Minerals reports provide programme-level context and refer to plans/attachments, but the accessible text does not expose individual course-level bibliographies with named titles and authors. The Administrative Sciences report explicitly notes that detailed course descriptions and basic references were not clearly available in the reviewed study plans. These are recorded as discovery leads only; no Aden textbook rows were added. To complete this branch, obtain the attached detailed course plans or individual approved course specifications from the faculties, then index only titles that meet the University's own bibliography fields.


## University bibliography tranche v19 — additional Petroleum & Natural Resources course specifications

The 418-page official Mineral Resources and Rocks programme/course-specification document was reviewed further. Four additional course specifications were mapped to their explicit codes, programme associations and year/semester:

- **GEOS231 — Geomorphology**, Geosciences and Mineral Resources & Rocks, year 2 / semester 1: *Fundamentals of Geomorphology*, 3rd edition (author appears in the source as “Richard Johnhugett”; publication year/publisher are not specified); and Dr. Zakaria Hamimi, *مبادئ الجيومورفولوجيا*, first edition (1997), Dar Al-Hikma Al-Yemeniya.
- **GEOS224 — Optical Mineralogy**, Geosciences and Mineral Resources & Rocks, year 2 / semester 2: William D. Nesse, *Introduction to Optical Mineralogy* (1991), Oxford University Press; and Brittani D. McNamee and Mickey E. Gunter, *Mineralogy and Optical Mineralogy: Lab Manual* (year/publisher not specified).
- **GEOS321 — Igneous and Metamorphic Rocks**, Geosciences and Mineral Resources & Rocks, year 3 / semester 1: J. D. Winter, *Principles of Igneous and Metamorphic Petrology* (2009), Cambridge University Press; B. R. Frost and C. D. Frost, *Essentials of Igneous and Metamorphic Petrology* (2014), Cambridge University Press; and J. D. Winter, *An Introduction to Igneous and Metamorphic Petrology* (2001), Prentice Hall.
- **GEOS322 — Sedimentary Petrology**, Geosciences and Mineral Resources & Rocks, year 3 / semester 1: M. E. Tucker, *Sedimentary Petrology: An Introduction to the Origin of Sedimentary Rocks*, 3rd ed. (2017), Blackwell Scientific Publications; H. Blatt, G. V. Middleton and R. C. Murray, *Origin of Sedimentary Rocks*, 2nd ed. (1980), Prentice-Hall; S. Boggs Jr., *Petrology of Sedimentary Rocks*, 2nd ed. (2009), Cambridge University Press; and C. Guilford, W. S. MacKenzie and A. E. Adams, *Atlas of Sedimentary Rocks Under the Microscope* (2017), Longman.

The previous GEOS222-associated Nesse and McNamee/Gunter rows have been corrected in place to GEOS224 / Optical Mineralogy, preserving their existing book IDs so local Room upserts can update rather than leave stale duplicate IDs. Programme-specific rows were added for both Geosciences and Mineral Resources & Rocks. The catalogue adds four subjects and programme-subject links. All entries remain `link_only`; no book files, direct download URLs, verified file sizes or redistribution rights were established.

The bundle is now v19 and remains compatible with Room schema 12. No schema migration was required. The importer points to `yemen-initial-v19.json`. No Gradle, CI, APK build, or merge to `main` was run.


## University bibliography tranche v20 — Petroleum Geology (GEOS323)

The official Faculty of Petroleum & Natural Resources specification for **GEOS323 — Petroleum Geology** identifies the course as year 3 / semester 1. It names two required references: M. Saied, A. Al-Matary and M. Gashan, *The Black Gold: Origin, Occurrence and Geochemistry of Petroleum* (2015), AlMajd Publications, Sana'a; and Richard C. Selley, *Elements of Petroleum Geology*, 3rd ed. (2015), Elsevier Academic Press. Its essential references include A. I. Levorsen, *Geology of Petroleum*, 2nd ed. (2006), CBS Publishers; and Caineng Zou et al., *Unconventional Petroleum Geology* (2013), Elsevier. A further Amyx reference is truncated in the extracted document and was not added.

The 2021 course specification lists GEOS323 under BSc Geosciences. The 2024 Mineral Resources and Rocks programme document also includes GEOS323 in its third-year / first-semester plan, so the four named references are linked to both Geosciences and Mineral Resources & Rocks as separate programme associations. A new Petroleum Geology subject and source provenance record were added.

The GEOS231 geomorphology reference author was normalized from the OCR-joined spelling in the course document to **Richard John Huggett**, and the 3rd-edition year (2011), publisher (Routledge) and edition were completed from the book's title page/cataloguing record. The course document itself supplied only the title and edition. All catalogue book rows remain `link_only`; no downloadable book files or redistribution rights are asserted.

The bundle is now v20, still compatible with Room schema 12. No Room migration was required. The importer points to `yemen-initial-v20.json`. No Gradle, CI, APK build or merge to `main` was run.


## Primary-grade Telegram attachment inventory v21 — user screenshots

The user supplied five Telegram screenshots showing the file cards in the Ministry textbook channel's linked grade collections. This enables a screenshot-based inventory of visible attachments, not a byte-level download verification. The visible collection-post links are: grade 2 `https://t.me/Books_Yemen_new/1182?single`; grade 3 `/1163?single`; grade 4 `/1157?single`; grade 5 `/1141?single`; grade 6 `/1132?single`. The screenshots also show Ministry educational-channel post links for grades 4–6 (`/yemeneducation2/42043`, `/42036`, `/42000` respectively), which differ from the earlier group-link announcement posts. The collection posts, rather than the older group announcement URLs, are used as the attachment provenance for the inventory.

The v22 catalogue adds **34 visible non-zero-size PDF attachment metadata rows** across grades 2–6. Each row records the displayed filename, displayed Telegram size string, grade, subject mapping and corresponding Telegram collection-post URL. Repeated Arabic-named files are retained as separate attachment rows where the screenshot shows separate file cards, even when they appear to duplicate an English-named subject file. One partly obscured grade-3 attachment and partly obscured grade-4 cards were not added because their filenames or sizes could not be read reliably. Two grade-6 cards displayed 0 KB and were excluded as zero-size/incomplete placeholders; the later visible copies with non-zero sizes were indexed instead.

**Important limits:** screenshot sizes are transcribed display values only; the underlying files were not downloaded, so exact byte counts, SHA-256 hashes, content integrity, and direct file-download URLs are not established. The Telegram post links are working message-level source references, not direct file endpoints. All 34 rows remain `link_only`, with `downloadUrl`, `expectedSizeBytes` and `expectedSha256` null. The 2025 collection remains separate from the active 1448هـ / 2026–2027 curriculum.

The bundle is v22, still compatible with Room schema 12. The importer points to `yemen-initial-v22.json`. No Gradle, CI, APK build or merge to `main` was run.


### v22 identifier correction

A validation pass found that Arabic filenames normalized to the same slug and caused some screenshot attachment rows to collide. The v22 bundle replaces those IDs with deterministic grade-scoped attachment sequence IDs. The complete 34-row inventory is now preserved without collisions; the original displayed filenames remain in `downloadFileName`.


### Supplemental user screenshot inventory v23 — 2026-12-31

A further user-supplied Telegram screenshot reveals three additional visible attachment filenames not present in the v22 inventory: **Grade 4** `mathematics_part1_4th.pdf` (Mathematics) and `قرآن.pdf` (Quran); **Grade 3** `reading_part1_3th.pdf` (Reading). These are added as attachment records 09 and 10 for grade 4 and 08 for grade 3. The screenshot does not expose a dependable message URL for these particular file cards, so they are attributed to the screenshot evidence source rather than incorrectly reusing the previous Telegram post URLs. File sizes are left null because the displayed values cannot be read confidently at the supplied resolution. No direct download URL, byte count, checksum, file content or redistribution rights are asserted. The existing v22 entries are retained unchanged.

The catalogue bundle is v23 and remains compatible with Room schema 12. The importer points to `yemen-initial-v23.json`. No Gradle, CI, APK build or merge to `main` was run.


### Aden University evidence review — 2026-12-31

Three official Aden University sources were reviewed and registered for provenance: (1) the curriculum development regulation, which explicitly requires course plans to list prescribed and supplementary references with author, year, title, publisher and country; (2) the Faculty of Oil and Minerals study plans, which list course names, levels and hours for Petroleum/Gas and Petroleum Economics/Management but do not provide bibliographies per course; and (3) the Academic Development and Quality Assurance Centre's programme-development page, which exposes blank course-specification and course-plan forms rather than completed course documents. A programme-evaluation report for the Faculty of Oil and Minerals discusses the Engineering Geology and Petroleum Economics/Management programmes and refers to study-plan attachments, but its accessible content does not expose per-course named books. Accordingly, Aden remains a source-discovery lead: no Aden book records were added from course titles, generic programme plans or blank templates.

### Petroleum & Natural Resources course-specification tranche v24

Six further official Sana'a University Faculty of Petroleum & Natural Resources course specifications were reviewed and registered: GEOS325 Field Geology and Survey (year 3 / semester 2; Geosciences and Engineering Geology & Geotechnics), GEOS476 Petroleum Geochemistry (year 4 / semester 2; Geosciences / Petroleum Geology track), GEOS477 Sedimentary Basin Analysis (year 4 / semester 2; Geosciences / Petroleum Geology track), GEOS462 Hydrogeology of Yemen (year 4 / semester 1; Geosciences / Hydrogeology track), GEOS463 Water Wells Technique (year 4 / semester 1; Geosciences / Hydrogeology track), and GEOS465 Integrated Water Resources Management (year 4 / semester 2; Geosciences / Hydrogeology track).

The course-specific bibliography records were added from the learning-resources sections: GEOS325 (Coe et al., 2010; Berkman, 2001); GEOS476 (Dembicki, 2016; Satyanarayana, 2011; Waples, 1985; Hunt, 1996; Tissot & Welte, 1984); GEOS477 (Angevine et al., 1990; Allen & Allen, 2013; Busby & Azor, 2012; Catuneanu, 2006); GEOS462 (WRAY-35, 1995; JICA, 2007; Rofail et al., 2010; WEC, 2001); GEOS463 (Driscoll, 1998; Todd, 2005; Harlan & Kolm, 1989; Fetter, 1990); and GEOS465 (Karanth, 1993; Todd, 2005; Fetter, 1990; Bouwer, 1978; Chow, Maidment & Mays, 1998). GEOS462 includes technical reports/inventory records rather than all conventional books; they are catalogued as learning resources with unknown format, not claimed to be PDFs.

The bundle is v24 and remains compatible with Room schema 12. All book/resource entries remain `link_only`; no downloadable book files or redistribution rights are asserted. No Gradle, CI, APK build or merge to `main` was run.


### Petroleum faculty course specifications — additional PNR foundation courses v25

Two more course-specific bibliographies were extracted from official Sana'a University specifications:

- **PNR112 — General Geology (2)**, first year / second semester: no required textbook is specified; essential references are Gary Nichols, *Sedimentology and Stratigraphy* (2009), and Ziad R. Beydoun et al., *International Lexicon of Stratigraphy, Volume III: Republic of Yemen*, second edition (1998). The catalogue records only the named references, not lecture notes.
- **PNR311 — Structural Geology**, third year / first semester: H. Fossen, *Structural Geology* (2010), Cambridge University Press; H. G. Davis, S. J. Reynolds and C. F. Kluth, *Structural Geology of Rocks and Regions* (2011), John Wiley; D. Allison, *Structural Geology Laboratory Manual*, fourth edition (2015), University of South Alabama; and R. J. Lisle, *Geological Structures and Maps: A Practical Guide*, third edition (2004), Elsevier.

The GEOS231 geomorphology records were re-attributed to the dedicated official GEOS231 course specification rather than the broader 2024 programme document. The course specification names *Fundamentals of Geomorphology* (third edition; author OCR spelling appears as “Richard Johnhuguett”) and Dr. Zakaria Hamimi's *مبادئ الجيومورفولوجيا* (1997). Bibliographic normalization of the English author/title data remains based on the title-page/cataloguing evidence documented in the previous tranche.

The bundle is v25 and remains compatible with Room schema 12. All catalogue references remain `link_only`; no files or redistribution rights are asserted. No Gradle, CI, APK build or merge to `main` was run.


### Telegram direct-download verification status — 2026-12-31

The five official Telegram post URLs for grades 2–6 were rechecked through their public post-preview pages. The public preview returned only the Telegram Download/Context/Embed shell and a widget script; it did not expose the document attachment metadata, Telegram CDN file URL, byte length, or a direct downloadable URL. The screenshots supplied by the user remain the evidence for displayed filenames and on-screen size labels. Those labels are retained as `sourceReportedSize` only; `expectedSizeBytes`, `downloadUrl`, and `downloadVerifiedAt` remain null. No checksum or file-content validation can be claimed until the PDFs are downloaded as actual files. The source registry notes this access limitation per grade. This work deliberately avoids guessing Telegram CDN URLs.

### Aden University forms and study-plan discovery update

The official Academic Development and Quality Assurance Centre page exposes Word templates for course specifications and course syllabi, plus a course-module page; the available links are blank/template resources, not completed named course descriptions. The Faculty of Oil and Minerals study-plan page lists course names, levels and contact hours for Petroleum/Gas, Engineering Geology and Petroleum Economics/Management, but not per-course book lists. A quality-assurance evaluation report confirms that the faculty's programme attachments include programme information and study plans, but its accessible text does not supply individual course bibliographies. The template files are not used as evidence to add course books. The next valid Aden evidence is a completed course-specification/syllabus set from the faculty or department, not the blank form itself.


## Yemen content catalog follow-up — v26 (2026-12-31)

- Added the Sana'a University Faculty of Petroleum and Natural Resources M.Sc. Environmental Sciences curriculum as `sanaa-msc-environmental-sciences`, mapped to the official faculty and programme specification.
- Added 11 course subjects (MEN101, MEN102, MEN104–MEN106, MEN201–MEN206) and 20 bibliographic reference records. MEN103 remains intentionally unmapped because a complete reference entry was not verified.
- All reference records remain `link_only`; no textbook binaries, direct download URLs, file sizes, hashes, or redistribution permissions are asserted.
- Registered official Aden University Pharmacy course-plan and course-list pages. They identify course structure but the inspected public content does not expose complete course-level bibliography, so no books were inferred from course titles.
- Registered official Yemen Ministry of Education e-learning textbook portal candidate paths. Public retrieval did not yield binary PDF responses in this pass; file sizes and SHA-256 remain unverified.
- Full evidence and limitations: `docs/content-sources/yemen-university-and-moe-verification-2026-12-31.md`.
- Bundle: `app/src/main/assets/catalog/yemen-initial-v26.json`; importer now targets v26. Room schema remains 12.
- This metadata update was not Gradle-built, CI-tested, or APK-tested.


## University of Aden Pharmacy bibliography tranche — v27 (2026-12-31)

- The v27 Yemen catalog adds a University of Aden B.Pharm curriculum, five course subjects and links, and 19 bibliographic records extracted from five official individual course specifications: PH0014 English, PH0112 General Chemistry, Physical Pharmacy, Clinical Pharmacy & Therapeutics I, and PH0493 Biostatistics & Research Methodology.
- The official Pharmacy study-plan page exposes 53 distinct individual specification PDFs across five levels and ten semesters. The five reviewed files are included in that set; the remaining 48 links are registered individually in the source registry for subsequent bibliography extraction.
- All 19 book/reference rows remain link_only. The PDF documents were readable through Google Drive's viewer, but the raw PDF binaries were not obtained; no PDF file sizes, SHA-256 hashes, local files, or textbook download URLs are asserted.
- The Ministry e-learning host timed out when tested for a candidate second-grade mathematics PDF. Telegram posts expose file-card names and displayed MB values, but the public Telegram web interface does not expose a direct PDF download action; displayed sizes are not treated as verified binary sizes.
- Other Aden faculty plan pages reviewed (Medicine, Engineering, Education, Agriculture, Administrative Sciences, Law, Arts, Dentistry) provide course/credit-hour tables but no individual course-specification PDF/Drive links in the inspected pages. The Economics plan link was inaccessible. These are registered as discovery sources only; no books are inferred from course names.
- Room schema remains 12. The importer targets catalog/yemen-initial-v27.json. JSON/relationship/checksum/source-registry checks were performed; no Gradle, CI, APK, or runtime tests were run. No changes were made to main.


## Pharmacy course-specification extraction update — v28 (2027-01-01)

- The first two of the 48 previously unread Pharmacy specifications have now been reviewed individually.
- PH0015 Computer Skills: six pages; Section 7 contains six website/e-learning links and no printed books. No bibliography book rows were added.
- PH0016 Anatomy and Histology: nine pages; Section 7 contains six books (Snell; Junqueira and Carneiro; Sadler; Agur and Dalley; Crossman and Neary; Drake, Vogl and Mitchell), plus SlideShare and Khan Academy. Six book rows were added and linked to the PH0016 subject.
- Version 28 is now the latest catalog bundle, with 202 book records, 56 subjects and 104 curriculum-subject links. Its payload checksum is crc32:a161fddf; the importer targets catalog/yemen-initial-v28.json.
- Seven of the 53 Pharmacy specification files have now been reviewed; 46 remain unread. All six new PH0016 bibliography rows remain link_only; the PDF was read in Google Drive's viewer but the raw binary was not downloaded. No file sizes or SHA-256 hashes are claimed.
- JSON, checksum, identifier uniqueness, source-reference and curriculum/subject relationship checks passed. No Gradle, CI, APK or runtime tests were run; main was not changed.



## Third follow-up batch — PH0132 Biology (2027-01-01)

- Official source: https://drive.google.com/file/d/15NHshdltE1WVDrTnMaQaoUn3EtjEKbrH/view
- Full six-page specification read in Google Drive viewer. Course code PH0132; Biology (أحياء).
- Section 7 lists two books:
  1. Sylvia S. Mader and Michael Windelspecht, *Human biology*, 15th edition, [2018], McGraw-Hill Education, New York, NY.
  2. *Campbell biology*, 12th edition, 2022. The specification does not state authors, publisher or publication place; those fields remain blank.
- The electronic learning resources heading has no listed websites or URLs. No lecturer notes are listed.
- Catalogue v29 adds the Biology subject, required curriculum link and two book rows. Both remain link_only; no download URL, file size, hash or local binary is claimed.
- The PDF was read through Google Drive viewer; raw binary was not downloaded.


## Pharmacy bibliography progress — v29 (2027-01-01)

PH0132 Biology was the third newly reviewed specification in this follow-up tranche. Its six-page PDF lists *Human biology* (Sylvia S. Mader and Michael Windelspecht, 15th ed., [2018], McGraw-Hill Education, New York, NY) and *Campbell biology* (12th ed., 2022; authors/publisher/place omitted by the specification). No websites or lecturer notes are listed. Two book records were added to v29 and linked to the new Biology subject. Both remain link_only. Eight of the 53 Pharmacy specifications have now been reviewed; 45 remain unread. v29 has 204 books, 57 subjects and 105 curriculum-subject links; checksum crc32:b4ac0d76. No Gradle/CI/APK/runtime test was run and main remains untouched.



## Fourth follow-up batch — PH0313 Botany (2027-01-01)

- Official source: https://drive.google.com/file/d/1ikA_uR2QkdRzgdqhsEMv1rIO0OfUK0fW/view
- Full eight-page specification read in Google Drive viewer. Course code PH0313; Botany; Level 1, Semester 1; preparation date 7 December 2024.
- Section 7 lists three books:
  1. S. N. Pandey and P. S. Trivedi, *A Textbook of Botany*, Vol. I, 12th edition, 2015, VIKAS Publishing.
  2. C. K. Kokate and S. B. Gokhale, *Practical Pharmacognosy*, Nirali Prakashan, Pune; year and edition not printed.
  3. Arther J. Eames (spelling as printed) and Laurence H. MacDaniels, *An Introduction to Plant Anatomy*, 1985, Tata McGraw-Hill Publishing Company Ltd., India.
- Electronic resources as printed: http//pages.intnet.mu/webpam/pharmacognosy.htm (malformed URL retained as printed) and http://www.botanical.com/. No lecturer notes.
- Catalogue v30 adds the Botany subject, required curriculum link and three book rows. All remain link_only; no download URLs, sizes or hashes are asserted.
- The PDF was read in the Google Drive viewer; the raw binary was not downloaded.


## Pharmacy source progress — v30 (2027-01-01)

- PH0313 Botany was reviewed (8 pages). Three references were extracted: Pandey & Trivedi (2015, 12th ed.); Kokate & Gokhale (Nirali Prakashan, Pune; no year/edition printed); and Eames & MacDaniels (1985). Two website resources were recorded exactly as printed, including one malformed URL. No lecturer notes were listed.
- v30 now contains 207 books, 58 subjects and 106 curriculum-subject links; payload checksum crc32:c8a78724. The importer targets catalog/yemen-initial-v30.json.
- Nine of the 53 Pharmacy specifications have now been reviewed; 44 remain unread. All three Botany bibliography rows remain link_only.
- Data integrity checks: checksum, unique book/subject/source IDs, catalogue references and source references passed. No Gradle, CI, APK or runtime tests were run; main was not changed.



## Fifth follow-up batch — PH0122 Physical Chemistry (2027-01-01)

- Official source: https://drive.google.com/file/d/19jj7FnP9cZCzThFaqjE2r7awh-eFgi4T/view
- Full seven-page specification read in Google Drive viewer. Course code PH0122; document says Level 2, Semester 2; preparation date 12 December 2024. Note: the earlier study-plan link inventory tagged this file under L1S2; the course specification's own course-details section is treated as authoritative for the level/semester, and the discrepancy is retained in the source note.
- Section 7 lists five books: *Essential of Physical Chemistry* (Arun Bahl, B. S. Bahl, G. D. Tuli); *Physical Chemistry* (Robert J. Silbey, Robert A. Alberty, Moungi G. Bawendi); *Physical Chemistry (Topics in Physical Chemistry)* (R. Stephen Berry, Stuart A. Rice, John Ross); *Principles of Physical Chemistry* (David H. Waldeck, Hans Kuhn, Horst-Dieter Försterling); and *Basic Physical Chemistry: The Route To Understanding* (E. Brian Smith). No editions, years, publishers or publication places are printed for these books.
- The document separately lists "Lecture notes prepared by teacher" (not added as a book), and two websites: https://www.slideshare.net/ and https://www.khanacademy.org/profile/me/courses.
- Catalogue v31 adds the Physical Chemistry subject, required curriculum link and five book records. All remain link_only. Printing is disabled in the source PDF and no raw binary was downloaded; no file size or SHA-256 is asserted.


## Pharmacy bibliography progress — v31 (2027-01-01)

PH0122 Physical Chemistry was reviewed in full (7 pages). Section 7 lists five books, one lecturer-note item and two websites. The five books were added with author/title only because no edition, year, publisher or place is printed. The source itself identifies Level 2, Semester 2; its study-plan inventory row had previously been tagged L1S2, so the discrepancy is documented rather than silently normalized.

Twenty-two of the 53 individual Pharmacy specifications have now been reviewed; 31 remain unread. Version 43 contains 260 book rows, 71 subjects and 119 curriculum-subject links; checksum crc32:67c488ff. The importer targets catalog/yemen-initial-v43.json. Data-integrity checks passed for checksum, unique IDs, catalogue relationships and source links. All newly added Pharmacy bibliography rows remain link_only with no download URLs. No Gradle, CI, APK or runtime tests were run; main remains unchanged.
