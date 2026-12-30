# Local data migration and file-protection test plan

## Scope and safety

These tests cover the Room database migrations (schema 1 through 8), backup/restore integrity, and student-file isolation. They must run only against disposable test contexts and temporary directories. Never point a test at a real student's live app data.

The earlier implementation pass did not execute Gradle, CI, or Android tests. A dedicated Android emulator workflow and instrumentation suite have since been added; the run result is recorded below after GitHub Actions completes.

## Room migration matrix

For every supported starting schema, open a database using the complete migration chain and verify the final schema is version 8:

- 1 → 2: `study_books.isCore` exists, is NOT NULL, and defaults to 1.
- 2 → 3: `reader_bookmarks` and its profile/book indexes exist.
- 3 → 4: `book_notes.locatorJson` exists and existing notes remain.
- 4 → 5: `reader_highlights` and its profile/book indexes exist.
- 5 → 6: `pdf_highlights` and profile/book/page indexes exist.
- 6 → 7: `student_profiles` and `student_preferences` exist; pre-existing study data remains.
- 7 → 8: all six education-catalog tables and their declared indexes exist; student profiles and reader data remain unchanged.

For each transition, seed representative rows in all tables available at the starting version, migrate, then assert:
1. `PRAGMA integrity_check` returns `ok`.
2. Existing primary keys and row values are unchanged.
3. New columns have the expected defaults/nullability.
4. No table is dropped or recreated in a way that loses student data.
5. Room's exported schema matches the version-8 entity definitions.

## Backup and restore cases

1. Export an empty-but-created database and restore it into a disposable context.
2. Export multiple student profiles, notes, bookmarks, highlights, and downloaded book files; restore and compare row counts, identifiers, file lengths, and SHA-256 values.
3. Restore a backup with a mismatched checksum; expect rejection and verify the current database/files are unchanged.
4. Restore a backup with a missing manifest, duplicate ZIP entry, duplicate manifest path, unsupported format, future schema, or inconsistent declared database version; expect rejection.
5. Restore an archive containing absolute paths, `..`, dot segments, empty path segments, backslashes, or an unapproved root; expect rejection.
6. Force a copy failure during replacement; verify rollback restores the prior database and both managed file roots.
7. Verify ZIP entry count and expanded byte limits are enforced.
8. Verify a successful restore reopens Room cleanly and all student profiles and downloaded files remain readable.

## Student-file isolation cases

- Create two student IDs with distinct files and verify resolving a file for one ID cannot read, overwrite, or delete the other's file.
- Reject absolute paths, traversal segments, encoded traversal after URI decoding, and symlink escapes at every file-import boundary.
- Verify backup includes only the app-managed `student-data/` and `books/` roots.
- Verify deleting one student's managed directory does not affect another student's directory or shared catalog data.
- Verify failed imports leave no partial file and clean temporary files.

## Current automated coverage

`BackupArchivePathPolicyTest` adds JVM tests for allowed archive roots, traversal rejection, canonical child resolution, and canonical path escape rejection.

## Remaining before declaring verified

- Add/run Room migration instrumentation tests for every starting schema from 1 through 7.
- Add/run end-to-end backup/restore instrumentation tests, including rollback and corrupt archive cases.
- Add/run student-file repository isolation tests against temporary app storage.
- Run the tests on an Android test environment and record the exact command, environment, and result. Do not report success until those tests actually run.



## Android instrumentation implementation

- `LocalDataIntegrityInstrumentedTest` creates disposable historical SQLite fixtures for starting schema versions 1 through 7, opens each through the production Room migration chain, and checks schema version 8, SQLite integrity, and preservation of existing student/reader rows.
- The student isolation test uses two independent profile IDs, identical book IDs, separate notes, and separate app-private file roots. It verifies profile-scoped DAO reads and deletion of one profile's files without affecting the other.
- The full backup/restore test exports the database and managed student files, changes the live data, restores the archive, and verifies the saved profile, note, and file bytes.
- `android-local-data-instrumentation.yml` runs ` :app:connectedDebugAndroidTest ` on a disposable API 35 Android emulator. It does not publish an APK or upload the app to Appetize.
- Tests that reset the app's default database and managed file directories must run only in the isolated CI emulator, never against a student's daily-use installation.

## Education catalog and onboarding integration cases

- Install catalog version 5 into a fresh Room database and verify 72 institutions (including 44 sourced schools), 12 national grade records, and 21 Sana'a University undergraduate program-directory records are observable offline.
- Reinstall version 5 and verify idempotency; then install a lower version and verify it is rejected without changing catalog or student rows.
- Select each basic/secondary grade and verify the selected curriculum ID resolves to the matching national record.
- Select Sana'a University and verify only its 21 sourced program records appear for the undergraduate level.
- Select another listed university and verify the UI reports that no academic program records are present rather than borrowing Sana'a University programs.
- Verify a school name typed manually is labelled as unverified and is never inserted into the verified institution directory.
- Verify changing governorate clears or invalidates a previously selected university that is not in the new governorate.
- Verify a selected university can still see national school curricula only when the selected stage/grade matches; university program rows must not be mixed with basic/secondary choices.


## Yemen school catalog v3 checks

- The v3 asset contains a starter set of 17 named schools: four in Sana'a Governorate (Sana'a Al-Jadidah), seven in Amanat Al-Asimah, and six in Aden.
- Each school has a stable ID, governorate, district, and a direct source URL; the source URL must also appear in the manifest source list.
- The Android instrumentation test `YemenSchoolCatalogInstrumentedTest` checks the school count, governorate split, unique IDs, country/version fields, HTTPS provenance, source-manifest membership, and payload CRC-32.
- These checks validate data integrity and provenance metadata. They do not independently certify current licensing, operation, or completeness of the school directory.
