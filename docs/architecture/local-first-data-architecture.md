# Local-first data architecture

## Decision

STUDY MASTER AI uses a local-first data model. Student profiles, preferences, reading state, notes, bookmarks, highlights, downloaded book metadata, and download queues are stored on the student's device. The app must remain useful offline. No hosted database, paid service, API quota, or cloud account is required for local persistence.

The current Android persistence foundation is Room over SQLite in `app/src/main/java/com/studymaster/ai/data/local`. The database file is `study_master_local.db`; the schema was at version 7 before the education catalog work; version 8 adds local institution and curriculum catalog tables. Existing migrations 1→2 through 6→7 and the new 7→8 migration are part of the data contract and must never be removed or bypassed.

## On-device education catalog

The institution and curriculum catalog is also stored on the student's device. It is reference data shared by student profiles on that device, separate from private profile records.

Room v8 introduces these tables:

- `educational_institutions` — school, university, and institute directory entries, with country/governorate/district, type, active status, source reference, and catalog version.
- `education_curricula` — curriculum identity and scope, including institution, education type, stage, grade, academic year, language, and source reference.
- `education_subjects` — reusable subject names and identifiers.
- `curriculum_subjects` — ordered subject membership for each curriculum.
- `catalog_books` — book metadata, rights/source fields, expected checksum/size, and managed relative local file path.
- `catalog_state` — installed dataset version and checksum for each catalog release.

`EducationCatalogDao` provides offline observable queries and a transaction boundary for installing catalog metadata. The 7→8 migration is additive and preserves all existing student and reader tables.

Do not confuse catalog metadata with the actual curriculum content. The catalog can be stored locally in a small dataset; complete PDF/EPUB/3D book assets are separate files and must be downloaded or bundled as managed files. The app must clearly distinguish a catalog entry from a book whose full content is actually available offline.

### Catalog release and updates

Ship a small, versioned starter catalog with the app when verified source data is available. Later catalog releases should be packaged as versioned data bundles and imported locally. Each release needs a manifest, dataset version, compatible schema range, source/provenance, and checksum. Validate the entire bundle before an atomic Room transaction; do not leave a partially imported catalog. Updates are optional and never remove a student's downloaded books or private data.

Institution entries must be sourced and verified. A name appearing in a directory or map is not proof that an institution is currently operating or officially recognized. Preserve source references and verification dates in the release data.

## Architecture boundaries

Use these layers and keep dependencies pointing inward:

1. **Presentation** — Compose screens and ViewModels. Screens must not access Room DAOs or filesystem paths directly.
2. **Domain** — stable models, repository interfaces, and use cases. Keep Android and Room types out of this layer.
3. **Data** — repository implementations, Room entities/DAOs, file storage, backup/restore, and future sync adapters.
4. **Platform** — Android-specific implementations such as app-private files and Storage Access Framework import/export.

A feature may own its presentation, domain, and data packages (for example `student`, `library`, `reader`, and `downloads`). Shared database and file primitives remain under `data/local` and `data/files`. Do not split Gradle modules merely for appearance; first establish package boundaries and stable interfaces, then extract modules when compile-time or team boundaries justify it.

## Local data rules

- Every student-owned record carries a non-null `studentId/profileId` and every read, update, and delete is scoped by that ID.
- A profile confirmed by the student is immutable through normal profile-edit APIs. Adding another student creates a separate profile.
- Use stable string IDs for entities that may later be synchronized. Do not use display names as identifiers.
- Store large book, image, and model bytes as files in app-private storage, not SQLite blobs. Store relative managed paths and metadata in Room.
- A database row must not claim a book is available offline until the file has been fully downloaded, validated, and atomically moved into its managed location.
- File deletion must be coordinated with database changes; avoid deleting a shared asset while another profile or book still references it.
- Expose data through repository interfaces and Kotlin Flow for observable state. Use suspend functions for mutations.
- Keep transactions in repositories/use cases when an operation spans multiple DAOs.

## Schema evolution

- Keep Room schema export enabled and commit each generated schema snapshot under the app's schema directory.
- Increase the Room database version for every schema change.
- Add an explicit forward migration for every supported old version. Never use destructive migration in production.
- Migration code must preserve profile IDs, student records, annotations, reader progress, and file references.
- Add migration tests using exported schemas and a database fixture from the previous version before changing the schema.
- Prefer additive changes. Rename or remove columns only with a tested migration and a documented compatibility decision.

## File storage layout

Use an app-private directory with a versioned, deterministic layout, for example:

```text
files/
  student-data/
    <student-id>/
      profile/
      attachments/
      books/
        <book-id>/
          source
          assets/
  books/                 # legacy download location; retained for older tasks
  backups/
  staging/
```

The exact file name and format are metadata in Room. Write downloads to `staging`, validate size/hash/format, then atomically move them into the final location. Never expose raw absolute paths to UI code.

## Backup and restore

Android app-private data is normally removed when the app is uninstalled or its data is cleared. The app therefore needs an explicit user-controlled backup/export and restore/import flow.

- Use Android's Storage Access Framework so the student chooses a local destination (for example, phone storage or a memory card); no server is involved.
- A backup archive should contain a consistent SQLite snapshot, managed student files, a manifest with backup format version, database schema version, file sizes, and SHA-256 checksums.
- Create backups from a consistent database snapshot; account for SQLite WAL mode rather than copying only the main database file while it is open.
- Restore must validate archive paths (prevent path traversal), manifest, checksums, available space, and supported versions before changing live data.
- Restore into a staging area first. Keep the current data intact until validation and migration succeed; then replace atomically with a recoverable rollback path.
- Never silently overwrite student data. Show a clear confirmation and explain whether restore replaces or merges data.
- Test backup → clear app data/reinstall → restore, plus corrupted archive and insufficient-space cases.
- Automatic cloud backup remains out of scope unless the owner later approves a specific service and its costs/limits.

## Security and privacy

- Keep the database and managed files in Android app-private storage.
- Do not log student names, profile contents, note text, or file contents.
- Use parameterized Room queries and profile-scoped DAO methods.
- Validate every imported value and archive path.
- Keep backup files user-controlled. If password-protected backup is added, use a reviewed authenticated-encryption design and never invent a home-grown cipher.
- `allowBackup=false` is currently set in the manifest. Do not enable broad Android cloud backup as a shortcut; the explicit local export/restore flow is the intended portability mechanism.

## Future synchronization seam

Local persistence remains the source of truth. If synchronization is approved later, add a separate sync adapter and an outbox/change journal with stable IDs, timestamps, schema versions, and conflict policy. Repositories and UI must not depend on a server. Sync must be optional, resumable, and must not block offline reads or writes.

## Implementation sequence

1. Audit and stabilize the existing Room v7 schema, repository boundaries, and profile isolation.
2. Enable Room schema export and add migration fixtures/tests without deleting existing migrations.
3. Introduce a managed file-storage API and migrate download/reader code away from ad-hoc absolute paths.
4. Implement consistent user-controlled backup/export and validated restore/import.
5. Add tests for profile isolation, migration preservation, file integrity, backup/restore, and app restart persistence.
6. Only after these foundations pass tests, connect all student-profile and library screens to the repositories. Do not claim persistence is complete until the app-level tests prove it.

## Implemented local storage and backup foundation

- `StudentFileStorage` creates profile-specific app-private folders, stages incoming files, validates optional SHA-256 checksums, rejects path traversal, and commits files into managed storage.
- New book downloads are written under `files/student-data/<student-id>/books/<book-id>/`. The previous `files/books/` location remains readable for already-persisted download tasks and is included in backup archives.
- Profile creation provisions its managed folders and default preferences. Profile deletion removes profile-scoped book metadata, download tasks, reading progress, notes, bookmarks, highlights, preferences, and the profile in one Room transaction, then removes that profile's managed files. The shared institution/curriculum catalog is retained.
- `EducationCatalogRepository` is the UI-facing repository boundary for institution, curriculum, subject, and book metadata.
- `LocalBackupManager` exports the database plus managed student files and downloaded books to a user-selected SAF destination. Restore validates archive paths, manifest, sizes, SHA-256 checksums, SQLite schema version, and `PRAGMA integrity_check` before replacing live data; it keeps a rollback copy during replacement.
- Backup archives are local files chosen by the user. They are not uploaded to a cloud service.

The backup/restore code is an implementation foundation, not yet runtime-verified. A successful Android build and device-level tests are still required, including export/import through the system file picker, restore failure rollback, and migration from older database versions. The current app manifest keeps Android automatic cloud backup disabled.

## Yemen education catalog seed

The current offline catalog bundle is `app/src/main/assets/catalog/yemen-initial-v2.json`; version 1 is retained as a historical asset. Version 2 is installed on application startup before student onboarding. It contains 28 sourced institution directory entries, 12 grade-level curriculum index entries for 1448 AH / 2026–2027 (nine basic and three secondary grades), and 21 undergraduate program directory records for Sana'a University. The university program labels are drawn from the university's Academic Development and Quality Assurance Center PDF; they are not full semester plans or current admission confirmations. No comprehensive current school directory or detailed university course plans have been verified and imported.

The initial bundle intentionally does not invent school names, subject lists, university program structures, or book records. No school-level directory was included because a complete current authoritative public list was not verified. Subjects and book rows are empty until individual official sources, editions, files, and usage rights can be checked.

Student onboarding reads institution, stage, grade, and curriculum/program choices from `EducationCatalogRepository` flows. University entries are filtered by governorate and type; national basic/secondary curriculum records remain visible alongside a selected institution. School names can be entered manually but are explicitly marked as not verified by the catalog. `YemenCatalogBundleImporter` validates the format version, Room schema compatibility, payload CRC-32 checksum, duplicate IDs, record versions, provenance, and foreign-key-like references before installation. It installs through one Room transaction using upserts only. New catalog releases must increment the dataset version; older releases and changed payloads reusing the same version are rejected. No catalog release operation deletes student or reading data. CRC-32 is an accidental-corruption check, not a publisher signature.

The importer has both a bundled-asset entry point and an InputStream entry point for future offline file-picker integration. The future file-picker UI is not yet implemented.
