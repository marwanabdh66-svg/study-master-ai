# Yemen education catalog bundles

The app installs `yemen-initial-v2.json` by default. Version 1 is retained as a historical release.

## Version 2 contents

- 28 institution directory records: public universities and a starter selection of private universities/colleges listed on the Ministry of Higher Education directory pages, plus Sana'a University from its official website.
- 12 general-education grade records for basic and secondary education (grades 1–12), referenced to the 1448 AH / 2026–2027 school year.
- 21 undergraduate program directory records for Sana'a University, linked to the university's official Academic Development and Quality Assurance Center PDF.
- No individual school directory, subject mappings, detailed university course plans, or textbook files are included yet.

## Sources

Institution directory:
- https://www.moheye.net/public-universities/
- https://www.moheye.net/private-universities/
- https://su.edu.ye/

General education:
- https://e-learning-moe.edu.ye/index.php
- https://t.me/Books_Yemen_new/1316

Sana'a University undergraduate program directory:
- https://su.edu.ye/wp-content/uploads/sites/4/2024/02/%D8%AD%D8%B5%D8%B1-%D8%A8%D8%B1%D8%A7%D9%85%D8%AC-%D8%AC%D8%A7%D9%85%D8%B9%D8%A9-%D8%B5%D9%86%D8%B9%D8%A7%D8%A1-%D8%A7%D9%86%D8%AC%D9%84%D9%8A%D8%B2%D9%8A-1-1.pdf

The 21 university records are program-directory labels only. They do not contain the detailed semester plans, course lists, current admission availability, or evidence that every listed program is open for the current academic year. The university PDF is an official source but was published in 2024; confirm current status before treating any program as open for admission.

No comprehensive, current authoritative school directory was verified, so no school names have been invented or added. Student-entered school names are explicitly labelled as not verified by the local catalog.

The Ministry institution directory is useful source material but does not independently certify current operation, licensing, or accreditation of every listed institution. Each record retains its source URL.

## Adding a future release

1. Keep `catalogId` equal to `yemen-initial`.
2. Increase `datasetVersion`; never publish different content under an already-used version.
3. Keep stable IDs for existing institutions, curricula, subjects, and books. Use new IDs for genuinely new records.
4. Set `catalogVersion` on every row to the release's `datasetVersion`.
5. Add source URLs and provenance to the manifest and each institution/curriculum/book record as applicable.
6. Set `minSchemaVersion` and `maxSchemaVersion` to supported Room database versions.
7. Compute `payloadChecksum` as `crc32:` plus the 8-character lowercase CRC-32/ISO-HDLC checksum of the compact UTF-8 JSON representation of the `payload` object.
8. Publish a new versioned asset filename and update the importer's bundled asset constant.

The importer validates format, schema compatibility, checksum, duplicate IDs, source provenance, and internal references before installation. Installation uses transactional upserts only. It does not delete older catalog rows or student data. Older releases and same-version/different-checksum releases are rejected.

CRC-32 detects accidental corruption; it is not a digital signature and does not authenticate who published a bundle. Future externally supplied bundles should be digitally signed before the app accepts administrative releases.
