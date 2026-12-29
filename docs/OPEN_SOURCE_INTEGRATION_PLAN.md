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
| Resumable downloads | [XDM Android](https://github.com/subhra74/xdm) | Pause/resume, retry, network recovery | Planned; GPL and trademark review required |
| EPUB/PDF | [Readium Kotlin Toolkit](https://github.com/readium/kotlin-toolkit) | Real publication parsing and navigation | Dependencies present; navigator integration remains |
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

Room entities and DAOs now cover:
- Student-profile-scoped book catalog entries.
- Durable download task records with byte counts, ETag and Last-Modified fields.
- Reader position and progress.
- Notes attached to a student profile, book and page.

This is local persistence only. It is not yet a functioning download manager, a synchronization service, or a complete Readium reader. Download workers, HTTP Range handling, checksum validation and conflict-safe sync remain future tasks.

## Upstream cautions

- Door is a Kotlin Multiplatform offline-first data layer built around Room and generated repositories. Direct adoption needs a compatibility spike against this app's Android/Kotlin toolchain.
- XDM Android is GPL-3.0-or-later with additional terms; its name and branding are separately protected. Do not reuse its logo or imply endorsement.
- OpenLyceum and BN Lab are browser-based simulation projects. Select and package individual simulations only after reviewing their license, attribution, offline assets and educational suitability.
- Do not guess which repository is meant by ambiguous names such as QuizBase, translate-kit, Calco Scan, E-Ink or MPAndroidChart.

## Next sequence

1. Connect the book catalog and reader UI to the local DAOs.
2. Implement a durable download worker with HTTP Range, validators, retries and partial-file recovery.
3. Integrate Readium EPUB/PDF navigators and persist publication locators.
4. Add real local 3D lesson models and part-specific explanations.
5. Add OCR, question extraction, speech and translation as isolated modules.
6. Add spaced repetition, charts and optional synchronization.
