# Yemen university course-source follow-up — 2026-12-31

## Sana'a University — Faculty of Petroleum and Natural Resources

### Environmental Sciences MSc

- Programme: M.Sc. in Environmental Sciences.
- Faculty: Petroleum and Natural Resources; implementing department: Environmental Sciences.
- Official programme document: https://su.edu.ye/wp-content/uploads/sites/26/2024/03/وثيقة-مواصفات-برنامج-ماجستير-العلوم-البيئية-1.pdf
- Official faculty directory: https://su.edu.ye/cop/
- Catalogue curriculum ID: `sanaa-msc-environmental-sciences`
- Source ID: `YE-SU-PNR-ENV-MSC-SPECS-2024`

The programme specification identifies the MSc programme, the faculty and department, the start year (2021), English as the teaching language, a minimum two-year/four-semester structure, and coursework plus thesis. The faculty's official site also lists the Environmental Sciences MSc among the faculty's postgraduate programmes.

### Course-to-subject mapping included in v26

| Course code | Subject ID | Course |
|---|---|---|
| MEN101 | `sanaa-env-applied-environmental-science` | Applied Environmental Science |
| MEN102 | `sanaa-env-environmental-biology` | Environmental Biology |
| MEN104 | `sanaa-env-environmental-geology` | Environmental Geology |
| MEN105 | `sanaa-env-energy-climate-change` | Energy and Climate Change |
| MEN106 | `sanaa-env-environmental-statistics` | Environmental Statistics |
| MEN201 | `sanaa-env-pollution-toxicology` | Environmental Pollution and Toxicology |
| MEN202 | `sanaa-env-biodiversity` | Biodiversity |
| MEN203 | `sanaa-env-sustainable-development-eia` | Sustainable Development and Environmental Impact Assessment |
| MEN204 | `sanaa-env-solid-waste-management` | Solid Waste Management and Monitoring |
| MEN205 | `sanaa-env-remote-sensing-gis` | Application of Remote Sensing and GIS |
| MEN206 | `sanaa-env-research-seminar` | Research Project and Seminar |

MEN103 appears in the programme course list, but a complete, reliably legible bibliographic entry was not established in the reviewed learning-resources fields. It is deliberately not represented as a subject-book mapping in this release.

### Reference metadata

v26 contains 20 bibliographic records across the 11 course mappings above. The titles, authors, years and publisher details are transcribed from the programme specification. One MEN104 publisher/device field is suspicious as printed ("Clicker - QT Device Turning Technologies"); it is retained verbatim with a verification caveat rather than silently corrected.

All 20 records use `rightsStatus: "link_only"`, have no direct download URL, no expected file size, no SHA-256 and no local file. The programme specification proves that these references are cited by course descriptions; it does not prove the textbooks are hosted or redistributable.

### Activity-status interpretation

The official faculty site lists the Environmental Sciences MSc under its programmes, and the 2024 programme specification identifies its programme start year as 2021. The catalogue therefore records the programme as listed by the faculty (`isActive: true`) while retaining the dated evidence and not claiming that admissions are open in a particular current semester.

## University of Aden — additional official source review

### Pharmacy

Reviewed:
- Course specification directory: https://pharm.adenuniv.com/bsc/study-plan/
- Course list: https://pharm.adenuniv.com/academics-affairs/المقررات-الدراسيـة/
- Study plans page: https://pharm.adenuniv.com/bsc/strategic-plan/
- University study-system regulation: https://adc.aden-univ.net/regulations/study_system.htm

The Pharmacy Faculty pages expose the five-year course structure, semester/course names, and multiple plan years. The course-description page exposes individual Google Drive PDF links for many named courses. Five individual specification links were captured and registered (English PH0014, General Chemistry PH0112, Physical Pharmacy, Clinical Pharmacy & Therapeutics I, and Biostatistics & Research Methodology). The public Google Drive viewer returned only a loading/sign-in shell in this inspection, so their bibliography pages could not yet be read. The study-system regulation states that detailed course documents include basic references, confirming that these individual PDFs are the right next evidence target.

Decision: register these official sources for discovery, but do not create book records from course names or generic programme pages. Obtain individual course specification documents with their bibliography fields before adding references.

### Other Aden faculties

The official university pages reviewed for Medicine and Health Sciences, Engineering and Oil & Minerals expose plans, regulations, or programme-evaluation material, but the inspected public text did not yield course-specific bibliographies adequate for safe book-record creation. Workshops about preparing course files are not course specifications and are not bibliographic evidence.

## Yemen Ministry of Education textbook portal — file verification

Portal: https://e-learning-moe.edu.ye/book.php

Previously discovered candidate paths include:
- https://e-learning-moe.edu.ye/adel/android_1/book_2/mathematics_part1_2th.pdf
- https://e-learning-moe.edu.ye/adel/android_1/book_2/reading_part1_2th.pdf
- https://e-learning-moe.edu.ye/adel/android_1/book_2/islamic_2nd.pdf
- https://e-learning-moe.edu.ye/adel/android_1/book_3/mathematics_part1_3th.pdf
- https://e-learning-moe.edu.ye/adel/android_1/book_4/arabic_part1_4th.pdf

In this pass the public web retrieval returned the portal and candidate paths as discovery references, but did not provide the binary PDF response or verified HTTP metadata for these candidate files. Consequently:
- no file is marked downloaded;
- no `expectedSizeBytes` or `sourceReportedSize` is populated from a presumed response;
- no SHA-256 is recorded;
- no direct `downloadUrl` is activated in the app catalogue;
- no textbook file is bundled.

To close verification, a download-capable HTTP client must receive the PDF bytes and verify the PDF signature, final response URL, content type, byte length and SHA-256. A HEAD response alone is insufficient if the host does not support it or returns metadata for a redirect/error page.

## Release v26 validation notes

- Dataset version: 26.
- Room schema compatibility: 12–12; no schema migration required.
- New curriculum: 1.
- New university subjects: 11.
- New bibliographic records: 20.
- MEN103 intentionally omitted pending a complete reference entry.
- All added reference records remain link-only.
- Importer asset target updated to `catalog/yemen-initial-v26.json`.
- No Gradle, CI, APK or runtime tests were run as part of this metadata update.


### Newly discovered individual Aden Pharmacy course-specification links

The official course-description page links to individual Google Drive PDFs. Five sample files were opened from the official page, but the public viewer returned only a loading/sign-in shell:
- PH0014 English: https://drive.google.com/file/d/1SgGlW69SFWbCl_X94H16XuTMMvszHBKf/view
- PH0112 General Chemistry: https://drive.google.com/file/d/16487XmWncwZmr9-Y6fR2Y6Mm646z3uXA/view
- Physical Pharmacy: https://drive.google.com/file/d/16g-CDDGqvBerV_JxA_OdEX_pZdR0ChdP/view
- Clinical Pharmacy & Therapeutics I: https://drive.google.com/file/d/1NZpfhgC4CmE2_Oz2kQM9j6bLbEPcEQKc/view
- PH0493 Biostatistics & Research Methodology: https://drive.google.com/file/d/185pKFW7ORuLuu9wnTr7TRP0dDjrGrG2r/view

These are now registered as individual source records. No books were added from them because the PDF contents and bibliography sections were not accessible in this pass.
