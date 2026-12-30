# Yemen education catalog bundles

The bundled starter release is `yemen-initial-v1.json`.

## Release contents

- 28 institution directory records: public universities and a starter selection of private universities/colleges listed on the cited ministry directory pages, plus Sana'a University from its own official website.
- 12 general-education grade catalog entries for the basic and secondary stages for 1448 AH / 2026–2027.
- No subject rows or textbook-file rows yet. The Ministry's public e-learning portal is recorded as the curriculum source, but individual titles, current editions, downloadable files, and reuse permissions still need record-by-record verification.
- No school-level directory is included because a complete, current, authoritative public school list was not verified.

Institution directory entries are sourced from:
- https://www.moheye.net/public-universities/
- https://www.moheye.net/private-universities/
- https://su.edu.ye/

Curriculum-year references:
- https://e-learning-moe.edu.ye/index.php
- https://t.me/Books_Yemen_new/1316

The directory pages are useful institutional sources, but this seed does not independently certify current operation, licensing, or accreditation of every listed institution. The source URL is retained on each institution record.

## Adding a future release

1. Keep `catalogId` equal to `yemen-initial`.
2. Increase `datasetVersion`; never publish different content under an already-used version.
3. Keep stable IDs for existing institutions, curricula, subjects, and books. Use new IDs for genuinely new records.
4. Set `catalogVersion` on every row to the release's `datasetVersion`.
5. Add source URLs and provenance to the manifest and each institution/curriculum/book record as applicable.
6. Set `minSchemaVersion` and `maxSchemaVersion` to the Room database versions the bundle supports.
7. Compute `payloadChecksum` as `crc32:` plus the 8-character lowercase CRC-32/ISO-HDLC checksum of the compact UTF-8 JSON representation of the `payload` object.
8. Save the bundle under a new versioned asset filename and update the importer's bundled asset constant when changing the default release.

The importer checks the bundle format, schema compatibility, checksum, duplicate IDs, source provenance, and internal references before installation. Installation uses transactional upserts only. It does not delete old catalog rows, student profiles, preferences, reading progress, notes, bookmarks, highlights, or downloaded files. A release with an older version is rejected; the same version with a different checksum is rejected.

CRC-32 detects accidental corruption; it is not a digital signature and does not authenticate who published a bundle. Future externally supplied bundles should be signed before the app accepts administrative releases.
