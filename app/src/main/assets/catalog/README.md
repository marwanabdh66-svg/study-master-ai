# Yemen education catalog bundles

The app installs `yemen-initial-v3.json` by default. Versions 1 and 2 are retained unchanged as historical releases.

## Version 3 contents

- 45 educational institution records in total: the 28 institution records from v2 plus 17 school records with direct source references.
- 4 schools in Sana'a Governorate (Sana'a Al-Jadidah district) named in the official education-media report for the 1448 AH school-year launch.
- 7 schools in Amanat Al-Asimah named in education-media reports for the 1448 AH / 2026–2027 school-year launch.
- 6 schools in Aden named in Ministry of Education reports for the 2025–2026 and 2026–2027 school years.
- 12 general-education grade records for basic and secondary education (grades 1–12), referenced to the 1448 AH / 2026–2027 school year.
- 21 undergraduate program directory records for Sana'a University, linked to the university's official Academic Development and Quality Assurance Center PDF.
- School records use the generic `school` institution type unless the cited report explicitly identifies a school as private. No unverified public/private classification is inferred.

## Sources

Institution directory:
- https://www.moheye.net/public-universities/
- https://www.moheye.net/private-universities/
- https://su.edu.ye/

General education:
- https://e-learning-moe.edu.ye/index.php
- https://t.me/Books_Yemen_new/1316

Sana'a Governorate schools:
- https://t.me/yemeneducation2/43832 — education-media report naming Al-Nasr/Bait Bous, Al-Karshami, Sayyida Zainab, and Al-Rowad schools for the 1448 AH school-year launch in Sana'a Al-Jadidah district.

Amanat Al-Asimah schools:
- https://t.me/yemeneducation2/43826 — Al-Furat Girls and 26 September Basic Boys schools in Al-Tahrir district.
- https://t.me/yemeneducation2/43828 — Omar Al-Mukhtar, Qutaiba bin Muslim, and 7 July schools in Shu'ub district.
- https://t.me/yemeneducation2/43830 — Nusaiba and Muadh bin Jabal schools in Ma'een district.

Aden schools:
- https://moe-ye.net/37532 — official Ministry report naming Abdullah Khalifa and Al-Jalaa schools in Khormaksar during the 2026–2027 school-year launch.
- https://moe-ye.net/37442 — official Ministry report identifying Aden Model Girls School in Al-Mansoura.
- https://moe-ye.net/37457 — official Ministry report identifying Al-Tafawuq Private School in Al-Mualla.
- https://moe-ye.net/32760 — official Ministry report naming the late Abdullah Hashem Model School and Abdulbari Qasim Girls Secondary School during the 2025–2026 school-year launch.

Sana'a University undergraduate program directory:
- https://su.edu.ye/wp-content/uploads/sites/4/2024/02/%D8%AD%D8%B5%D8%B1-%D8%A8%D8%B1%D8%A7%D9%85%D8%AC-%D8%AC%D8%A7%D9%85%D8%B9%D8%A9-%D8%B5%D9%86%D8%B9%D8%A7%D8%A1-%D8%A7%D9%86%D8%AC%D9%84%D9%8A%D8%B2%D9%8A-1-1.pdf

The 21 university records are program-directory labels only. They do not contain detailed semester plans, course lists, current admission availability, or evidence that every listed program is open for the current academic year. The university PDF was published in 2024; confirm current status before treating any program as open for admission.

## Limitations and data quality

- This is a starter directory, not a comprehensive list of all schools in Amanat Al-Asimah, Sana'a Governorate, and Aden. It includes only schools explicitly named in the cited official education reports.
- A report confirming a school's participation in a school-year launch or official activity is evidence that the school was named in that report; it is not a current licensing certificate, a complete address, or a guarantee that it remains open when a student uses the app.
- District and governorate are included only where the cited source supports them. The four Sana'a Governorate records refer to Sana'a Al-Jadidah district; seven Amanat Al-Asimah records refer to Al-Tahrir, Shu'ub, and Ma'een districts and must not be confused with Amanat Al-Asimah (Sana'a city).
- The catalog does not include a comprehensive current school registry, school coordinates, telephone numbers, detailed curricula by school, or book files.
- Student-entered school names remain available when a school is absent from the starter directory and must not be presented as verified.
- The Ministry institution directory does not independently certify current operation, licensing, or accreditation of every listed university.

## Adding a future release

1. Keep `catalogId` equal to `yemen-initial`.
2. Increase `datasetVersion`; never publish different content under an already-used version.
3. Keep stable IDs for existing institutions, curricula, subjects, and books. Use new IDs for genuinely new records.
4. Set `catalogVersion` on every row to the release's `datasetVersion`.
5. Add a source URL to each new institution record and provenance details to the manifest.
6. Set `minSchemaVersion` and `maxSchemaVersion` to supported Room database versions.
7. Compute `payloadChecksum` as `crc32:` plus the 8-character lowercase CRC-32/ISO-HDLC checksum of the compact UTF-8 JSON representation of the `payload` object.
8. Publish a new versioned asset filename and update the importer's bundled asset constant.

The importer validates format, schema compatibility, checksum, duplicate IDs, source provenance, and internal references before installation. Installation uses transactional upserts only. It does not delete older catalog rows or student data. Older releases and same-version/different-checksum releases are rejected.

CRC-32 detects accidental corruption; it is not a digital signature and does not authenticate who published a bundle. Future externally supplied bundles should be digitally signed before the app accepts administrative releases.
