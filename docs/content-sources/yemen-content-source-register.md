# Yemen learning-content source register

**Review date:** 2026-12-31  
**Target branch:** `work/local-first-data-architecture`  
**Scope:** source discovery and provenance for the Books Library. This register does not claim that book files have been imported, licensed for redistribution, or connected to the app's download queue.

## Source classes

- **Primary textbook source:** publishes or announces the actual school textbook files.
- **Curriculum metadata source:** establishes grades, courses, study plans, or program structure; it is not itself a textbook download source.
- **Discovery/announcement source:** points students to an official source or announces availability; do not treat it as the canonical file host.
- **Institution directory:** identifies institutions; it does not establish their current licensing, accreditation, or course content.

## Verified source register

| ID | Authority / source | URL | Source class | What it can support | Rights / ingestion status |
|---|---|---|---|---|---|
| YE-MOE-EL-BOOKS | Yemen Ministry of Education, General Administration of E-Learning | https://e-learning-moe.edu.ye/book.php | Primary textbook source | Officially announced PDF textbooks for basic grades 1–9 and secondary grades 10–12 | Public access is evidenced by Ministry announcements. No explicit open licence or redistribution permission was verified. Keep as external source link until permission/terms are confirmed. |
| YE-MOE-EL-HOME | Yemen Ministry of Education, General Administration of E-Learning | https://e-learning-moe.edu.ye/index.php | Primary source landing page | Official e-learning content, school materials and navigation to resources | Landing page only; do not infer file-level permission. |
| YE-MOE-BOOKS-TELEGRAM | Yemen Ministry of Education educational-books channel | https://t.me/Books_Yemen_new | Discovery/announcement source | Ministry-channel announcements linking to grade-specific book posts | Telegram post links are provenance/discovery references, not stable direct PDF URLs. Do not scrape private files or assume rehosting permission. |
| YE-SU-STUDY-PLANS-2024 | Sana'a University, Rector's Office | https://su.edu.ye/wp-content/uploads/2024/01/Study-plans-for-Sanaa-University-academic-programs-with-cover.pdf | Curriculum metadata source | Published study plans for academic programs and course distribution | Metadata/reference only. Not a general textbook collection; retain original source attribution and verify current plan version with the faculty. |
| YE-SU-MEDICINE-COURSES | Sana'a University, Faculty of Medicine and Health Sciences | https://su.edu.ye/chm/توصيف-المقررات-لبرنامج-الطب-والجراحة-4/ | Curriculum metadata source | Course descriptions by level for Medicine and Surgery | Metadata/reference only. Check the faculty's current cohort/year before matching a student's plan. |
| YE-SU-MEDICINE-1448 | Sana'a University, Faculty of Medicine and Health Sciences | https://su.edu.ye/chm/30200/ | Current-plan announcement | Confirms review and approval discussions for Medicine course plans for academic year 1448 AH | Announcement is not the plan document itself. Do not treat it as a complete course list. |
| YE-ADEN-PLANS-INDEX | Aden University, Academic Development Center | https://adc.aden-univ.net/studyplans_main.htm | Curriculum metadata source | Faculty-level study-plan directory | Directory is a source index; store each faculty plan as a distinct source record after review. |
| YE-ADEN-MEDICINE-PLAN | Aden University, Academic Development Center | https://adc.aden-univ.net/Studyplans/Faculty_of_Medicine.htm | Curriculum metadata source | Medicine and Health Sciences undergraduate plan, including course names and semester/level grouping | Publicly readable plan; no redistribution licence verified. Metadata/reference only pending current-version confirmation. |
| YE-ADEN-ENGINEERING-PLAN | Aden University, Academic Development Center | https://adc.aden-univ.net/Studyplans/Faculty_of_Engineering.htm | Curriculum metadata source | Engineering faculty plan, departments, course codes, course names and credit hours | Publicly readable plan; no redistribution licence verified. Metadata/reference only pending current-version confirmation. |
| YE-SU-PNR-ENV-MSC-SPECS-2024 | Sana'a University, Faculty of Petroleum and Natural Resources | https://su.edu.ye/wp-content/uploads/sites/26/2024/03/وثيقة-مواصفات-برنامج-ماجستير-العلوم-البيئية-1.pdf | Official programme and course specifications | M.Sc. Environmental Sciences course specifications MEN101–MEN206, including bibliographic references for several courses | Reference metadata only; programme activity, book files, direct URLs and redistribution rights are not verified. See `sanaa-pnr-environmental-msc-reference-extraction-2026-12-31.md`. |
| YE-ADEN-CURRICULUM-REGULATIONS | Aden University, Academic Development Center | https://adc.aden-univ.net/regulations/curriculum_regulations.htm | Curriculum governance source | Explains that university curricula comprise study plans, course plans and unit plans, and describes approval authority | Policy context only; not student book content. |

## Confirmed coverage and limits

1. The Ministry's own educational-media channels state that PDF curricula are available for grades 1–12 through the E-Learning portal. The portal itself could not be fetched by the current web reader during this review, so individual grade files, direct PDF URLs, checksums, sizes, editions and availability were **not** verified.
2. The Ministry's Telegram channel provides grade-specific announcements, including secondary-school book posts. These announcements are useful for discovery, but must not be stored as if they were direct downloadable book files.
3. Sana'a University's official published study-plan PDF and Faculty of Medicine pages provide curriculum/course metadata. They do not supply a complete library of textbooks.
4. Aden University's Academic Development Center exposes faculty study-plan pages. Medicine and Engineering pages were readable during this review. They are curriculum metadata, not proof of textbook file availability.
5. A public webpage or downloadable PDF is not automatically an open licence. No source in this register is marked as permitting redistribution or bundling unless an explicit licence or written permission is separately recorded.

## Required record for every book before it becomes downloadable

- Stable internal `bookId` and exact title.
- Country, curriculum authority/version, institution (when applicable), stage, grade/level, semester and subject.
- Edition/publication year and language.
- Canonical source ID and original source page URL.
- Direct HTTPS file URL only after it is verified from the canonical source.
- File format, expected byte size and SHA-256 after a real file is obtained.
- Rights status: `explicit_open_license`, `written_permission`, `source_download_only`, `link_only`, or `blocked`.
- Rights evidence URL/text and review date.
- Download eligibility. Only `explicit_open_license` or `written_permission` may be bundled or redistributed by the app. `source_download_only` requires a confirmed right to download for personal/offline use and must not be re-hosted. `link_only` opens the original source; `blocked` is not shown as downloadable.

## App integration sequence

1. Preserve source provenance as first-class local data; do not overload an institution's `sourceReference` with a book's direct file URL.
2. Add source records and source-to-book relationships to the Room catalog through a versioned migration. Keep the database local-first; no server is required.
3. Add a reviewed content manifest for the Ministry school catalogue, initially grades 1–12. Keep Sana'a and Aden curriculum tracks separate where their editions or curricula differ.
4. Add university curriculum metadata separately by institution, faculty, specialization, level and academic year. Do not infer textbooks from a course title.
5. Only populate the download queue when a verified direct HTTPS file URL, rights status, format and integrity metadata are present.
6. Keep all source links visible for attribution. Never silently replace the original source with an unverified mirror.
7. Test source matching, rights gating, URL redirect policy, checksum verification, interrupted downloads and offline opening before declaring the integration complete.

## Evidence reviewed

- Ministry announcement that PDF textbooks for grades 1–12 are available through the E-Learning portal: https://t.me/s/YemenEducationC/19099
- Ministry channel posts announcing 2025 grade-level textbooks: https://t.me/s/yemeneducation/50696
- Sana'a University study-plan publication: https://su.edu.ye/wp-content/uploads/2024/01/Study-plans-for-Sanaa-University-academic-programs-with-cover.pdf
- Sana'a University Medicine course descriptions: https://su.edu.ye/chm/توصيف-المقررات-لبرنامج-الطب-والجراحة-4/
- Sana'a University Medicine 1448 AH plan-review announcement: https://su.edu.ye/chm/30200/
- Aden University faculty study-plan directory: https://adc.aden-univ.net/studyplans_main.htm
- Aden University Medicine plan: https://adc.aden-univ.net/Studyplans/Faculty_of_Medicine.htm
- Aden University Engineering plan: https://adc.aden-univ.net/Studyplans/Faculty_of_Engineering.htm
- Aden University curriculum regulations: https://adc.aden-univ.net/regulations/curriculum_regulations.htm

### Additional verified Sana'a University PNR reference extraction (2026-12-31)

The official M.Sc. Environmental Sciences programme specification contains individual course descriptions and reference lists for MEN101, MEN102, MEN104, MEN105, MEN106, MEN201, MEN202, MEN203, MEN204, MEN205 and MEN206. Exact transcriptions and source-quality caveats are recorded in [the extraction note](sanaa-pnr-environmental-msc-reference-extraction-2026-12-31.md). These are bibliographic metadata only; no referenced book file, direct download URL, size, SHA-256 or redistribution licence was verified. MEN103 did not yield a reliable complete reference entry in this pass.


## Newly registered sources — 2026-12-31

| Source ID | Institution | Resource | Evidence available | Limitation |
|---|---|---|---|---|
| YE-SU-PNR-ENV-MSC-SPECS-2024 | Sana'a University, Faculty of Petroleum and Natural Resources | Official Environmental Sciences MSc programme/course specifications | Programme identity, course codes MEN101–MEN206 and bibliographic references for 11 mapped courses | Bibliography metadata only; no textbook binaries or redistribution rights |
| YE-SU-PNR-FACULTY-PROGRAMS-2026 | Sana'a University, Faculty of Petroleum and Natural Resources | Faculty programme directory | Lists Environmental Sciences MSc among postgraduate programmes | Does not establish admissions open for a specific term |
| YE-ADEN-PHARMACY-COURSE-PLAN-2025 | Aden University, Faculty of Pharmacy | Course specification directory | Five-year course structure and course descriptions links | Course PDFs need content extraction before books can be added |
| YE-ADEN-PHARMACY-COURSES-2025 | Aden University, Faculty of Pharmacy | Course list | Named courses by year/semester | No per-course bibliography in the visible list |
| YE-ADEN-STUDY-SYSTEM-REGULATIONS | Aden University | Study-system regulation | Article 3 requires detailed course documents to include basic references | Policy evidence, not course bibliography |
| YE-ADEN-PH-PH0014-ENGLISH-SPEC | Aden University, Faculty of Pharmacy | PH0014 English course specification PDF | Individual course file linked by official faculty page | Google Drive viewer did not expose PDF contents |
| YE-ADEN-PH-PH0112-GENERAL-CHEMISTRY-SPEC | Aden University, Faculty of Pharmacy | PH0112 General Chemistry course specification PDF | Individual course file linked by official faculty page | Google Drive viewer did not expose PDF contents |
| YE-ADEN-PH-PHYSICAL-PHARMACY-SPEC | Aden University, Faculty of Pharmacy | Physical Pharmacy course specification PDF | Individual course file linked by official faculty page | Google Drive viewer did not expose PDF contents |
| YE-ADEN-PH-CLINICAL-THERAPEUTICS-I-SPEC | Aden University, Faculty of Pharmacy | Clinical Pharmacy & Therapeutics I course specification PDF | Individual course file linked by official faculty page | Google Drive viewer did not expose PDF contents |
| YE-ADEN-PH-BIOSTATISTICS-RESEARCH-SPEC | Aden University, Faculty of Pharmacy | PH0493 Biostatistics & Research Methodology course specification PDF | Individual course file linked by official faculty page | Google Drive viewer did not expose PDF contents |
