# STUDY MASTER AI — Open-source integration plan

## Rules
- Work only on `work/books-download-reader-3d-engineering`.
- Never merge into `main` without explicit approval.
- Do not run Gradle, CI, or APK builds unless explicitly requested.
- Verify each upstream repository, version, Android requirements, license and attribution before reuse.
- Core study features must work offline; synchronization is a later layer.

## Integration map

| Capability | Upstream | Planned use | Status |
|---|---|---|---|
| Local data / sync | [UstadMobile Door](https://github.com/UstadMobile/door) | Offline-first repository and later sync patterns | Room foundation added; Door itself not yet integrated |
| Resumable downloads | Native WorkManager + HTTPS Range worker (XDM used as a behavior reference only) | Durable queue, validated byte-range resume, retry and partial-file recovery | Worker/manager and profile-scoped queue UI added; no approved curriculum URLs wired yet; not build-tested; XDM code not copied |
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

## Local persistence foundation

Room entities, DAOs and repositories now cover:
- Student-profile-scoped book catalog entries; the current Books screen observes this Room catalog, seeded with demo metadata under a temporary profile ID.
- Durable download task records with byte counts, ETag and Last-Modified fields.
- Reader page position and Readium Locator JSON, restored before the navigator is displayed and updated from the navigator's current-location flow.
- Notes attached to a student profile, book and page, saved locally after a short debounce.

A WorkManager download queue and HTTPS worker have also been added. The worker handles HTTP 206 Range responses, If-Range validators, a full-response restart when a server ignores Range, retryable network/server failures, app-private destination checks and durable task progress. Resume is attempted only when an ETag or Last-Modified validator is available. The queue UI now observes persisted tasks and exposes pause, resume and cancel/delete-partial actions. No real curriculum source URL is wired into the book catalog yet, so the screen remains empty until approved sources are supplied. The code has not been build-tested. Checksum/signature verification is not implemented.

This remains local persistence only: no sync service or real curriculum feed is connected. A native Readium host opens EPUB and PDF files already stored under the app-private books directory. Its toolbar exposes the publication table of contents, searches text through Readium SearchService when the publication has a compatible text extractor, and saves bookmarks as serialized Readium Locators in Room, scoped by student profile and book. Notes are attached to the current Readium Locator, listed per profile/book, editable and deletable from the reader. Legacy page-only notes remain readable; new notes save locator JSON. Selecting a search result, bookmark, or locator-backed note navigates to its Locator. Search availability depends on the file format and extractor; scanned image-only pages still need OCR. The catalog passes the local path, active profile ID and book ID to the reader. The reader loads the saved Readium Locator JSON as the navigator's initial location, then observes `currentLocator` and persists each update with total progression. A dummy fragment factory is installed before `super.onCreate()` for safe process-restoration handling; the activity exits if Android is restoring a previous navigator instance without its Publication. No actual curriculum file has yet been supplied, and this integration has not been built or runtime-tested.

## EPUB text selection and highlights

The Readium 3.1.2 EPUB navigator exposes text selection through `SelectableNavigator` and persistent visual marks through `DecorableNavigator`. The reader customizes the selection action menu with yellow, green and blue highlight actions. Each selected Locator, selected text and color is stored in Room, scoped by student profile and book; saved highlights are reapplied when the EPUB reader opens. The reader's highlights list supports navigation, recoloring and deletion. This selection/highlight implementation currently targets reflowable EPUB: Readium 3.1.2's EPUB selection API reads from its reflowable page fragment, and the PDF navigator does not implement the same selectable/decorable APIs. Selection locators currently use Readium's text context; the toolkit selection API does not expose a CSS selector or exact text offsets, so repeated identical passages may need stronger anchoring in a future enhancement. Not build-tested or runtime-verified.

## Upstream cautions

- Door is a Kotlin Multiplatform offline-first data layer built around Room and generated repositories. Direct adoption needs a compatibility spike against this app's Android/Kotlin toolchain.
- XDM Android is GPL-3.0-or-later with additional terms; its name and branding are separately protected. Do not reuse its logo or imply endorsement.
- OpenLyceum and BN Lab are browser-based simulation projects. Select and package individual simulations only after reviewing their license, attribution, offline assets and educational suitability.
- Do not guess which repository is meant by ambiguous names such as QuizBase, translate-kit, Calco Scan, E-Ink or MPAndroidChart.

## Next sequence

1. Connect real curriculum metadata and approved HTTPS file URLs to the Room catalog and enqueue flow; validate downloaded file integrity and map task book IDs to student-facing titles.
2. Validate table-of-contents navigation, text search, bookmark persistence, locator-linked note create/edit/delete, locator restoration and EPUB/PDF behavior using licensed sample files; add bookmark deletion UI.
3. Add real local 3D lesson models and part-specific explanations inside the relevant book pages.
4. Add file integrity checks and robust recovery tests for downloads.
5. Add OCR, question extraction, speech and translation as isolated modules.
6. Add spaced repetition, charts and optional synchronization.
