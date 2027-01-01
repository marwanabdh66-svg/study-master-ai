# Yemen school catalog bundles

Version 44 is the active bundled catalog and is intentionally school-only.

## Active release — v44

- 133 sourced school institution records.
- 20 school curricula: 12 grade-level entries for 1448 AH and 8 grade-level entries for the 2025 edition.
- 13 subjects, 53 curriculum-subject links, and 65 school book records.
- No university, college, institute, postgraduate, or professional-program curricula are included in the active bundle.
- The catalog importer targets `yemen-initial-v44.json`; the content-source importer targets `yemen-content-sources-v2.json`.
- University and college research is not deleted: previous bundles and source history remain in Git history for a possible future education expansion, but are not installed by the current app catalog.
- Book records remain `link_only` unless download bytes, integrity metadata, and usage rights are independently verified. No unverified PDF sizes or hashes are supplied.

## Historical releases

Versions 1–43 are retained unchanged in Git history. They may contain university and other post-school research and are not the active school catalog.

## Integrity

The active bundle manifest includes a CRC32 checksum over canonicalized payload JSON. The importer validates this checksum before installation.
