# Takharruji — Pre-build QA checklist

## Scope and current gate
This checklist records source-level review only. No Gradle task, unit test, instrumentation test, APK build, CI workflow, emulator run or physical-device test has been run as part of this review. Items marked **pending runtime** must not be described as passed.

## Source review completed
- [x] Reviewed all 28 Kotlin files under `app/src/main/java/com/studymaster/ai`.
- [x] Checked brace balance in all 28 source files; no imbalance found.
- [x] Confirmed the header brand mark loads the approved `takharruji_logo.png` asset rather than a text approximation.
- [x] Reviewed page palette routing: HOME blue, BOOKS red, TUTOR orange, PROFILE brown, REGISTRATION purple; remaining pages cycle through the approved five-color palette.
- [x] Reviewed the shared page transition and branded loading component source.
- [x] Reader toolbar consistency issue found and corrected: EPUB and PDF reader controls now use the reader page's red palette.
- [x] PDF toolbar now uses a horizontally scrollable full-width container for narrow phone screens, matching the EPUB reader's access pattern.
- [x] Reviewed local backup and restore code against the current Room schema version.
- [x] Corrected backup manifest schema version from 8 to 9 to match `StudyDatabase`.
- [x] Corrected the Yemen catalog instrumentation test: Ma'rib has 13 school records in the v9 asset, not 5.
- [x] Reworked the backup/restore instrumentation test to use an isolated temporary database and file roots rather than deleting the app's real `study_master_local.db`, `student-data`, and `books` directories.
- [x] Confirmed the edited files have balanced braces after source updates.

## Visual QA — pending runtime
- [ ] Splash logo is crisp, uncropped and retains original colors on device.
- [ ] Loading breathing, sparkle, entrance and exit timings feel smooth on device.
- [ ] Page palette and text contrast are readable on every screen.
- [ ] Header logo and profile control fit without clipping.
- [ ] Bottom navigation and drawer remain stable during page transitions.
- [ ] Registration form, dropdowns and buttons remain usable with Arabic RTL and larger font settings.
- [ ] Reader EPUB and PDF toolbars remain reachable and do not obscure important page content.
- [ ] Reader, downloads and backup screens are visually checked on a small phone and a larger display.
- [ ] No keyboard, dialog, system bar or navigation overlap occurs.

## Test source inventory — reviewed, not executed
- [x] Confirmed JVM unit test source exists: `BackupArchivePathPolicyTest.kt` covers managed archive roots, traversal rejection and canonical-path escape rejection.
- [x] Confirmed Android instrumentation source exists: `LocalDataIntegrityInstrumentedTest.kt` covers Room migrations 1–7 to schema 9, student/file isolation and isolated backup/restore.
- [x] Confirmed Android instrumentation source exists: `YemenSchoolCatalogInstrumentedTest.kt` checks catalog v9 records, source provenance, unique IDs, governorate counts and payload checksum.
- [ ] These source files have not been compiled or executed; existence and source inspection are not test results.
- [ ] No checked-in Gradle Wrapper scripts or wrapper JAR are present. The manual workflow currently installs Gradle 8.13 directly; a valid wrapper remains a separate setup task.

## Unit and instrumentation tests — pending runtime
- [ ] Run `testDebugUnitTest`, including archive traversal/path policy tests.
- [ ] Run Room migration instrumentation tests from schema versions 1 through 7 to version 9.
- [ ] Run student-profile and managed-file isolation instrumentation tests.
- [ ] Run the isolated backup/export/restore instrumentation test; verify the app's real data is untouched.
- [ ] Run Yemen catalog v9 validation and verify source provenance, unique IDs, governorate counts and checksum.
- [ ] Investigate and fix every failure before proceeding.

## End-to-end device QA — pending runtime
- [ ] Install and launch on a physical Android device.
- [ ] Create two student profiles and verify their books, progress, notes and files remain isolated.
- [ ] Open a real local EPUB; test TOC, search, bookmarks, notes, highlights and progress restoration.
- [ ] Open a real local PDF; test page restoration, selection, highlight persistence and toolbar reachability.
- [ ] Download a real supported book; verify queue state, byte progress, pause/resume, retry, cancellation and offline opening.
- [ ] Export a backup to user-selected storage, then restore it and verify database and book files.
- [ ] Test malformed, incomplete, unsupported and checksum-mismatched backup archives; verify the current data remains intact.
- [ ] Test no-network, low-storage, interrupted-download and process-restart scenarios.

## Build permission gate
Do not start a build, run CI, create an APK or merge to `main` until the user explicitly authorizes that next step. Source review alone does not establish build success or device readiness.
