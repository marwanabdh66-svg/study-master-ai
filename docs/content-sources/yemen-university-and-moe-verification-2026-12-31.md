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


## University of Aden — Pharmacy individual course specifications, extracted 2026-12-31

Five individual PDFs linked from the official Faculty of Pharmacy course-specification directory were read through the Google Drive viewer. Bibliographic entries below are transcribed from the visible Section 7 ("References and learning resources"). The actual PDF binaries were not obtained; page counts are viewer-reported and no byte sizes or SHA-256 hashes are asserted.

### PH0014 — English (7 pages; references on page 6)
- Cooper, C. (2004), *English Course for Pre-medical Students*, described as material compiled from different resources.
- Abdullah, G. M. A. (2017), *A Course of Grammar in Medical Context*, marked "(under publishing)".
- Parish, P. (2008), *Medicine: A Guide for Everybody*, Penguin.
- MacCarter, S. (2009), *Oxford English for Careers: Medicine 1 Student's Book*, Oxford University Press.
- Electronic resources: SlideShare; Khan Academy.

### PH0112 — General Chemistry (6 pages; references on page 6)
- James E. Brady (1990), *General Chemistry: Principles and Structure*, fifth edition, John Wiley & Sons (place printed as Jamaica, New York).
- Darrell D. Ebbing and Steven D. Gammon (2007), *General Chemistry*, ninth edition; publisher printed as "Charles Hartford".
- A supporting reference repeats Brady (1990) with spelling/formatting variants; it is not duplicated as a second catalogue book.
- Electronic learning resources: Flatt, Lopez and Wiley (2017), *Preparatory Chemistry: Introduction to General Chemistry Calculations and Concepts*, stated in the specification to be published by Western Oregon University under CC BY-NC-SA 3.0; and Talaat I. El-Emary (2016), *General Chemistry for First Years of Faculties of Science, Medicine and Pharmacy*, Part 1, with a ResearchGate URL.

### Physical Pharmacy (6 pages)
- Alfred, N. M., Cammarata, A. and Swarbrick, J. (1969), *Physical Pharmacy: Physical Chemical Principles in the Pharmaceutical Sciences*, Lea & Febiger.
- Jain, G., Khar, R. K. and Ahmad, F. J. (2011), *Theory and Practice of Physical Pharmacy*, Elsevier Health Sciences.
- Attwood, D. and Florence, A. T. (2012), *FastTrack Physical Pharmacy*, Pharmaceutical Press.
- Allen, L. and Ansel, H. C. (2013), *Ansel's Pharmaceutical Dosage Forms and Drug Delivery Systems*, Lippincott Williams & Wilkins.
- Also listed: course notes prepared by staff. Electronic resource: International Journal of Pharmaceutical Science.
- The individual source page title does not expose a confirmed course code; no code is invented.

### Clinical Pharmacy & Therapeutics I (6 pages; references on page 6)
- Walker and Edwards (editors), *Clinical Pharmacy and Therapeutics*, third edition (2003).
- Alison Blenkinsopp and Paul Paxton (editors), *Symptoms in the Pharmacy: A Guide to the Management of Common Illness*, printed as "6th Textbooks edition".
- Terry L. Schwinghammer and Julia M. Koehler (2009), *Pharmacotherapy Casebook: A Patient-Focuse Approach*, seventh edition.
- Also listed: lecture and practical notes prepared by the teacher. The electronic resource line ("Websites in international network (internet") appears incomplete.
- The individual source page title does not expose a confirmed course code; no code is invented.

### PH0493 — Biostatistics & Research Methodology (8 pages; references on page 7)
- *Biostatestics for Population Health* (printed spelling), LISA.SULLIVAN (2020).
- *Biostatistical Analysis*, Jerrold H. Zar (1996).
- *SPSS Survival Manual*, printed author name "JULE PALLANT" (2020).
- *The Craft of Research*, fourth edition (2016); author and publisher are not stated in the course specification.
- Electronic resource: PubMed website (no full URL supplied).

### v27 catalogue treatment
- Added University of Aden B.Pharm curriculum record and five subject records/links for the five reviewed individual specifications.
- Added 19 bibliographic book/reference records. Repeated Brady entry is not duplicated; staff course notes are not represented as books.
- All records remain `rightsStatus: "link_only"`; no direct textbook downloads, file sizes, hashes, or local files are claimed.
- The course specification's CC BY-NC-SA statement for the Flatt et al. resource is retained as a note, but the book remains link-only pending verification against the original publisher/licence page.
- Existing catalogue records are version-stamped to v27 for importer validation; Room schema remains 12.
- No Gradle, CI, APK, or runtime tests were run in this metadata update.


## University of Aden — wider faculty source follow-up (2026-12-31)

### Pharmacy — complete individual-link inventory
The official Pharmacy study-plan page was reviewed in the browser. It exposes 53 distinct individual Google Drive course-specification PDFs across five levels and ten semesters. Five files were opened and their bibliography sections extracted in v27. The remaining 48 individual links are now registered as separate source records in `yemen-content-sources-v1.json` with exact Drive IDs and level/semester context. They are discovery records only: no book metadata has been inferred from course names, and no bibliography is claimed for the 48 unread files.

### Medicine and Health Sciences
- Official undergraduate study plan: https://adc.aden-univ.net/Studyplans/Faculty_of_Medicine.htm
- Official faculty website: https://fmhs.aden-univ.net/
- The plan lists the Human Medicine programme over levels 1–6 and its course names/hours. The faculty website exposes student services, study plans, quality documents and postgraduate course headings. The inspected public plan and quality-documents page did not expose individual course-specification PDFs, Google Drive links, or course-specific bibliography sections.
- A 2026 university news item reports a faculty workshop to review and improve course specifications, but a workshop report is not itself a course specification and cannot support book records.

### Engineering
- Official undergraduate curriculum: https://adc.aden-univ.net/Studyplans/Faculty_of_Engineering.htm
- The page contains course codes, names, departments and credit hours across engineering specializations. A search of the retrieved page found no PDF or Google Drive course-specification links. No individual bibliography can be extracted from the study-plan table alone.

### University-wide course-document requirements
The Academic Development Center's curriculum regulation states that course plans should include required and enrichment references, with bibliographic details such as author, publication year, title, publisher and place of publication. The university's student regulations also describe course specifications as containing objectives, content, activities and references. These regulations establish the expected evidence fields; they do not supply book lists for individual courses.

### Ministry school PDF retrieval attempt
The first candidate school PDF tested through a live browser session was the second-grade mathematics file:
https://e-learning-moe.edu.ye/adel/android_1/book_2/mathematics_part1_2th.pdf
Both HTTPS and HTTP timed out with `net::ERR_TIMED_OUT`; no HTTP response, PDF bytes, content type, final redirect, byte length or SHA-256 was obtained. A Wayback snapshot dated 2025-01-26 also failed to render. The remaining four candidate files share the same host but have not each been individually tested in this pass; all five remain unverified and must not be treated as downloadable files.

### Current remaining work
- Read the 48 registered Pharmacy course PDFs and extract their individual Section 7 bibliographies.
- Find accessible individual course-specification attachments for Aden Engineering, Medicine, Dentistry, Education, Computer & IT, Oil & Minerals and other faculties; the inspected public study-plan pages alone do not provide course-level bibliographies.
- Retry the five Ministry school PDF downloads only through a functioning endpoint or a supplied original file; do not infer sizes or hashes.


## University of Aden — additional faculty study-plan checks (2026-12-31)

The Academic Development Center's official study-plan index links to separate faculty plans. The following pages were opened and checked for PDF and Google Drive links. They provide programme/course tables, not individual course specifications or course bibliography sections:

| Faculty | Official study-plan page | Result |
|---|---|---|
| Education | https://adc.aden-univ.net/Studyplans/Faculty_of_Education.htm | Course/major plans found; no individual PDF or Drive specification links found. |
| Nasser Faculty of Agricultural Sciences | https://adc.aden-univ.net/Studyplans/Faculty_of_Agticulture.htm | Study-plan tables found; no individual PDF or Drive specification links found. |
| Administrative Sciences | https://adc.aden-univ.net/Studyplans/Faculty_of_BusinessAdministration.htm | Study-plan tables found; no individual PDF or Drive specification links found. |
| Economics | https://adc.aden-univ.net/Studyplans/Faculty_of_Economics.htm | Link appears in the official index, but the page was inaccessible during this check. No content is inferred. |
| Law | https://adc.aden-univ.net/Studyplans/Faculty_of_Law.htm | Study-plan tables found; no individual PDF or Drive specification links found. |
| Arts | https://adc.aden-univ.net/Studyplans/Faculty_of_Arts.htm | Study-plan tables found; no individual PDF or Drive specification links found. |
| Dentistry | https://adc.aden-univ.net/Studyplans/Faculty_of_Dentistry.htm | Study-plan tables found; no individual PDF or Drive specification links found. |

The official Medicine and Engineering plans were also checked in this pass and contain curriculum/course tables but no exposed individual course-specification PDF or Drive links. The Faculty of Medicine's public quality-documents page did not expose individual course specifications. The university-wide curriculum regulations require detailed course plans to list prescribed and supplementary references, but those regulations are requirements, not actual course bibliographies.

Decision: these pages are registered as discovery sources only. No book records are created from course titles or plan tables. Further progress requires individual course-description files or faculty-provided course folders/attachments.


## Ministry school books — Telegram fallback discovery and download check (2026-12-31)

The Ministry e-learning host timed out on a direct request for the second-grade mathematics PDF. A public Telegram channel that republishes material forwarded from the Ministry textbook channel exposes file cards for some of the same candidate files:
- `mathematics_part1_2th.pdf`: displayed as 16.6 MB.
- `reading_part1_2th.pdf`: displayed as 18.2 MB.
- `islamic_2nd.pdf`: displayed as 43.9 MB.
- `mathematics_part1_3th.pdf`: displayed as 35 MB.
- A separate indexed grade-four post displays `arabic_part1_4th.pdf` as 17.3 MB.

The displayed Telegram sizes are discovery metadata only. A live browser inspection of the second-grade mathematics file card found that the public Telegram web interface exposes no direct file download action or CDN URL; it loops back to the message view. The only visible Download button downloads Telegram itself, not the PDF. Therefore none of these five binaries was obtained, no PDF signature was checked, and no byte-accurate size or SHA-256 can be recorded. The 16.6/18.2/43.9/35/17.3 MB values must not be stored as verified byte sizes.

Sources:
- Public Telegram post with second- and third-grade file cards: https://t.me/s/joinchatHEiNaFRalsabayn70/14962
- Grade-four file-card search result: https://t.me/s/joinchatHEiNaFRalsabayn70?before=14925

Decision: register the Telegram posts as link-only discovery evidence; do not add verified download metadata or activate textbook download URLs until the raw PDF files are obtained from the Telegram app or another functioning endpoint.


## First follow-up batch — PH0015 Computer Skills (Google Drive viewer, 2027-01-01)

- Official source: https://drive.google.com/file/d/1W3c3XHVPQKdFpexLEXP4x9_CKi7i4OaH/view
- The full six-page specification was read in the Google Drive viewer. Course code PH0015; Level 1, Semester 1; preparation date 30 June 2025.
- Section 7 lists no printed books and no bibliographic book references. It lists only electronic resources:
  - Microsoft Official Support and Training: https://support.microsoft.com/
  - GCF Global: https://edu.gcfglobal.org/en/
  - LinkedIn Learning: https://www.linkedin.com/learning/
  - Microsoft Word support: https://support.microsoft.com/en-us/word
  - Microsoft Excel support: https://support.microsoft.com/en-us/excel
  - Microsoft PowerPoint support: https://support.microsoft.com/en-us/powerpoint
- No lecturer notes are mentioned. The "Electronic Learning Resources" heading is present but its section is empty.
- Catalogue decision: update the source record with PH0015 and the exact resource list; add zero book records because the specification cites no books.
- The PDF was read in the browser viewer, not downloaded as a raw binary; no byte size or SHA-256 is asserted.


## Second follow-up batch — PH0016 Anatomy and Histology (2027-01-01)

- Official source: https://drive.google.com/file/d/1gn-FCCeYuGpwT_ooLL4MCBnkgb__-For/view
- Full nine-page specification read in Google Drive viewer. Course code PH0016; Level 1, Semester 1; preparation date 30 June 2025.
- Six book references extracted from Section 7:
  1. Richard S. Snell, *Clinical Anatomy by Regions*, 9th edition, 2009, Lippincott Williams & Wilkins.
  2. Luiz Junqueira and Jose Carneiro, *Junqueira's Basic Histology, Text and Atlas*, 12th edition, 2009, McGraw-Hill Medical.
  3. Thomas W. Sadler, *Langman's Medical Embryology*, 11th edition, 2009, Lippincott Williams & Wilkins.
  4. Anne M. R. Agur and Arthur F. Dalley, *Grant's Atlas of Anatomy*, 12th edition, 2008, Lippincott Williams & Wilkins.
  5. Alan R. Crossman and David Neary, *Neuroanatomy: An Illustrated Colour Text*, 4th edition, 2010, Churchill Livingstone.
  6. Richard L. Drake, A. Wayne Vogl and Adam W. M. Mitchell, *Gray's Anatomy for Students*, 2nd edition, 2009, Churchill Livingstone.
- The source does not state publication places. Electronic resources: https://www.slideshare.net/ and https://www.khanacademy.org/profile/me/courses. No lecturer notes are listed.
- Catalogue v28 adds the PH0016 subject, its required curriculum link, and six bibliography records. All six remain link_only, with no download URLs, sizes, hashes or local files.
- The PDF was read in the browser viewer, not downloaded as a raw binary.


## Third follow-up batch — PH0132 Biology (2027-01-01)

- Official source: https://drive.google.com/file/d/15NHshdltE1WVDrTnMaQaoUn3EtjEKbrH/view
- Full six-page specification read in Google Drive viewer. Course code PH0132; Biology (أحياء).
- Section 7 lists two books:
  1. Sylvia S. Mader and Michael Windelspecht, *Human biology*, 15th edition, [2018], McGraw-Hill Education, New York, NY.
  2. *Campbell biology*, 12th edition, 2022. The specification does not state authors, publisher or publication place; those fields remain blank.
- The electronic learning resources heading has no listed websites or URLs. No lecturer notes are listed.
- Catalogue v29 adds the Biology subject, required curriculum link and two book rows. Both remain link_only; no download URL, file size, hash or local binary is claimed.
- The PDF was read through Google Drive viewer; raw binary was not downloaded.


## Pharmacy bibliography progress — v29 (2027-01-01)

PH0132 Biology was the third newly reviewed specification in this follow-up tranche. Its six-page PDF lists *Human biology* (Sylvia S. Mader and Michael Windelspecht, 15th ed., [2018], McGraw-Hill Education, New York, NY) and *Campbell biology* (12th ed., 2022; authors/publisher/place omitted by the specification). No websites or lecturer notes are listed. Two book records were added to v29 and linked to the new Biology subject. Both remain link_only. Eight of the 53 Pharmacy specifications have now been reviewed; 45 remain unread. v29 has 204 books, 57 subjects and 105 curriculum-subject links; checksum crc32:b4ac0d76. No Gradle/CI/APK/runtime test was run and main remains untouched.


## Fourth follow-up batch — PH0313 Botany (2027-01-01)

- Official source: https://drive.google.com/file/d/1ikA_uR2QkdRzgdqhsEMv1rIO0OfUK0fW/view
- Full eight-page specification read in Google Drive viewer. Course code PH0313; Botany; Level 1, Semester 1; preparation date 7 December 2024.
- Section 7 lists three books:
  1. S. N. Pandey and P. S. Trivedi, *A Textbook of Botany*, Vol. I, 12th edition, 2015, VIKAS Publishing.
  2. C. K. Kokate and S. B. Gokhale, *Practical Pharmacognosy*, Nirali Prakashan, Pune; year and edition not printed.
  3. Arther J. Eames (spelling as printed) and Laurence H. MacDaniels, *An Introduction to Plant Anatomy*, 1985, Tata McGraw-Hill Publishing Company Ltd., India.
- Electronic resources as printed: http//pages.intnet.mu/webpam/pharmacognosy.htm (malformed URL retained as printed) and http://www.botanical.com/. No lecturer notes.
- Catalogue v30 adds the Botany subject, required curriculum link and three book rows. All remain link_only; no download URLs, sizes or hashes are asserted.
- The PDF was read in the Google Drive viewer; the raw binary was not downloaded.


## Fifth follow-up batch — PH0122 Physical Chemistry (2027-01-01)

- Official source: https://drive.google.com/file/d/19jj7FnP9cZCzThFaqjE2r7awh-eFgi4T/view
- Full seven-page specification read in Google Drive viewer. Course code PH0122; document says Level 2, Semester 2; preparation date 12 December 2024. Note: the earlier study-plan link inventory tagged this file under L1S2; the course specification's own course-details section is treated as authoritative for the level/semester, and the discrepancy is retained in the source note.
- Section 7 lists five books: *Essential of Physical Chemistry* (Arun Bahl, B. S. Bahl, G. D. Tuli); *Physical Chemistry* (Robert J. Silbey, Robert A. Alberty, Moungi G. Bawendi); *Physical Chemistry (Topics in Physical Chemistry)* (R. Stephen Berry, Stuart A. Rice, John Ross); *Principles of Physical Chemistry* (David H. Waldeck, Hans Kuhn, Horst-Dieter Försterling); and *Basic Physical Chemistry: The Route To Understanding* (E. Brian Smith). No editions, years, publishers or publication places are printed for these books.
- The document separately lists "Lecture notes prepared by teacher" (not added as a book), and two websites: https://www.slideshare.net/ and https://www.khanacademy.org/profile/me/courses.
- Catalogue v31 adds the Physical Chemistry subject, required curriculum link and five book records. All remain link_only. Printing is disabled in the source PDF and no raw binary was downloaded; no file size or SHA-256 is asserted.


## Sixth follow-up batch — PH0125 Analytical Chemistry 1 (2027-01-01)

- Official source: https://drive.google.com/file/d/1HGRHig-BrH7zcu6xZ53HXVbM6nfAzZmu/view
- Eight-page specification read in the Google Drive viewer; filename shown: `PH0125-Analytical chemistry -I-.pdf`.
- Course code PH0125. Arabic course-name field: `كيمياء تحليلية I`; English field: `Analytical Chemistry II`. The plan page lists the link under Level 1 / Semester 2, while the PDF prints Level 2 / Semester 2 and prerequisite `Analytical Chemistry-I`. Conflicts are retained verbatim.
- Main references (3): James S. Fritz and George H. Schenk Jr, *Quantitative analytical chemistry*, Second edition, Allyn and Bacon, Inc., Boston; R. A. Day Jr. and A. L. Underwood, *Quantitative analysis*, Fifth edition, Prentice-Hall of India Private Limited; Douglas A. Skoog, Donald M. West, F. James Holler and Stanley R. Crouch, *Fundamentals of Analytical Chemistry*, 9th edition, 2014, Cengage Learning, Singapore.
- Supporting book references (4): Darrel D. Ebbing and Steven D. Gammon, *General Chemistry*, Houghton Mifflin Company; David Harvey, *Modern analytical chemistry*, McGraw-Hill Company; John Kenkel, *Analytical Chemistry for Technicians*, CRC Press LLC; Francis Rouessac and Annick Rouessac, *Chemical analysis*, Willey company. One lecturer note is listed separately as `Lecture note prepared by teacher.`
- Electronic resources: https://www.slideshare.net/ and https://www.khanacademy.org/profile/me/courses.
- Catalogue v32 adds seven book metadata rows and the PH0125 subject/curriculum link. All remain `link_only`. No raw binary was downloaded; file size, MIME, file signature and SHA-256 remain unverified.
- Pharmacy specifications reviewed: 11 of 53; 42 remain unread.


## Seventh follow-up batch — PH0121 Organic Chemistry (2027-01-01)

- Official source: https://drive.google.com/file/d/1YTT15Du9Q232J1e6MJup6SpatBP-obRm/view; viewer filename: `PH0121-Organic chemistry.pdf`.
- Six-page course specification read in Google Drive viewer. Course code PH0121; Arabic `كيمياء عضوية`; English `Organic chemistry`; Level 2, Semester 2; prepared 12 December 2024.
- Main references: (1) R.T Morrison & R.N Boyd, *Morrison and Boyd Organic Chemistry*, 1992, 6th, New Jersey, A Paramount communication company; (2) N.K.VISHNOI, *Advance Practical Organic Chemistry*, 1985, India, Vikas Publishing House.
- Supporting references: (1) Peter Sykf, *Guide book to Mechanism in Organic chemistry*, 1975, 4th, India, Arrangment of longmann group; (2) Michael B. Smith & Jerry March, *March's Advanced Organic Chemistry*, 5th, Canada, John Wiley & Sons, INC. No year is printed for the latter.
- Electronic resources as printed: `www.wikipidia, free encyclopedia.html.` and `www.freebookcenter.com/chemistry/organic-chemistry-books.html`. No lecturer notes are listed.
- Catalogue v33 adds four bibliography rows; all remain `link_only`. Raw PDF binary not downloaded; no size, MIME, signature or SHA-256 verification.
- Pharmacy specifications reviewed: 12 of 53; 41 remain unread.


## Ministry school PDF binary verification attempt — 2027-01-01

The official portal and the five candidate PDF URLs were retried for raw downloads. The portal timed out over HTTPS and HTTP; direct PDF access also failed. No binary was obtained for any of the following, so no byte size, MIME, `%PDF-` signature or SHA-256 is available:

- `mathematics_part1_2th.pdf` — https://e-learning-moe.edu.ye/adel/android_1/book_2/mathematics_part1_2th.pdf
- `reading_part1_2th.pdf` — https://e-learning-moe.edu.ye/adel/android_1/book_2/reading_part1_2th.pdf
- `islamic_2nd.pdf` — https://e-learning-moe.edu.ye/adel/android_1/book_2/islamic_2nd.pdf
- `mathematics_part1_3th.pdf` — https://e-learning-moe.edu.ye/adel/android_1/book_3/mathematics_part1_3th.pdf
- `arabic_part1_4th.pdf` — https://e-learning-moe.edu.ye/adel/android_1/book_4/arabic_part1_4th.pdf

All five remain unverified link-only candidates. Telegram-reported sizes are not substituted for byte-level measurements. No files were bundled or download-enabled.


## Eighth follow-up batch — PH0223 Pharmaceutical Calculations (2027-01-01)

- Official source: https://drive.google.com/file/d/1ht6-dkn-AW3WrrVtSdClYbzWFbPRCJnk/view; six-page PDF read in Google Drive viewer. Viewer title: `course specification pharmacalculation.pdf`.
- Course code PH0223; Arabic title printed `صيدالنية حسابات`; English `Pharmaceutical calculation`; Level 2, Semester 2; prepared 11 November 2024.
- Main reference: M. Savva (2019), *Pharmaceutical Calculations* (pp. 275–284), Cham, Switzerland: Springer International Publishing.
- Supporting references: Ryan F Donnelly and Johanne Barry (2009), *MCQs in Pharmaceutical Calculations*, 1st edition, London by pharmaceutical press; H.C. Ansel (2012), *Pharmaceutical calculations*, Lippincott Williams & Wilkins. Lecturer note: `Course notes prepared by staff.`
- Electronic Learning Resources also lists M. Ramanathan (2008), *The Pharmacy Calculations Workbook*, New York, Pinnacle, Summit & Zenith Publishing, plus http://pharmcal.tripod.com and http://www.globalrph.com/calculators.htm. The named workbook is retained as a bibliographic record while preserving its section provenance.
- Catalogue v34 adds four book rows; all remain `link_only`. No binary download, byte size or SHA-256 verification.
- Pharmacy specifications reviewed: 13 of 53; 40 remain unread.


## Ninth follow-up batch — PH0424 Physiology I (2027-01-01)

- Official source: https://drive.google.com/file/d/1vUs4WArMzb8TkBvCUJRxCQYIxjql89TG/view; viewer filename: `PH0424-physiology 1.pdf`; six pages read in Google Drive viewer.
- Course code PH0424; Arabic title `علم الوظائف`; English `Physiology I`; Level 2, Semester 2; prepared 29 November 2024. Department printed: Pharmacology. Prerequisite: General Biology.
- Main reference: `1Gyton and Hall. 2006.Text book of medical physiology. 12th edition. Pheladelphia` (author and place spellings retained as printed; no publisher stated). Main reference also includes `Lecture notes (handout)`, recorded separately as lecturer notes.
- Supporting reference: Ganong WF (2009), *Review of medical physiology*, 23nd edition, Boston–New York, (Lange Basic Science) [Kindle Edition], McGraw-Hill.
- Electronic resource: `American Association of Physiological Science website`; no URL is printed.
- Catalogue v35 adds two book rows; both remain `link_only`. No binary download, file size or SHA-256 verification.
- Pharmacy specifications reviewed: 14 of 53; 39 remain unread.


## Tenth follow-up batch — PH0334 Pharmacognosy I (2027-01-01)

- Official source: https://drive.google.com/file/d/1OOtsHqBYEaMkbmsjssnvEjr-wSC9UwKE/view; viewer filename: `PH0334-pharmacognosy I_.pdf`; eight pages read in Google Drive viewer.
- Course code PH0334; Pharmacognosy I; Level/Year 4, Semester 1; prepared 7 December 2024.
- Main references: Trease, G.E. & Evans, W.C. (2002), *Pharmacognosy*, 15th ed., W.B. Saunders Publishers Ltd; C.K. Kokate (1998), *Pharmacognosy*, 10th edition, NirailPrakashan.
- Supporting reference: Tyler V.E., Brady L.R., Robbers J.E. (1988), *Pharmacognosy*, Lea & Febiger, USA.
- Electronic resources: Dr. Duke's Phytochemical and Ethnobotanical Databases (USDA), https://phytochem.nal.usda.gov/phytochem/search; http://www.botanical.com. No lecturer notes are listed.
- Catalogue v36 adds three book rows; all remain `link_only`. No raw binary download, size or SHA-256 verification.
- Pharmacy specifications reviewed: 15 of 53; 38 remain unread.


## Eleventh follow-up batch — PH0136 Analytical Chemistry II (2027-01-01)

- Official source: https://drive.google.com/file/d/1X_u7QNAtpbWyzTBcQm8mmR4F-FD9tW86/view; viewer filename `PH0136-Analytical chemistry -II -.pdf`; seven pages read in Google Drive viewer.
- Course code PH0136; Arabic title `تحليلية كيمياء II`; English `Analytical Chemistry II`; Level 3, Semester 1; prepared 12 December 2024.
- Main references: James S. Fritz and George H. Schenk Jr, *Quantitative analytical chemistry*, Second edition, Allyn and Bacon, Inc., Boston (no year printed); R.A. Day Jr. and A.L. Underwood, *Quantitative analysis*, Fifth edition, Prentice-Hall of India private limited (no year/place printed); Douglas A. Skoog et al., *Fundamentals of Analytical Chemistry*, 9th ed., 2014, Cengage Learning, Singapore.
- Supporting references: Ebbing & Gammon, *General chemistry*, Houghton Mifflin company; David Harvey, *Modern analytical chemistry*, Mc Graw-Hill company; John Kenkel, *Analytical Chemistry for Technicians*, CRC Press LLC; Francis and Annick Rouessac, *Chemical analysis*, Willey company. Details absent in source remain null.
- Electronic resources: https://www.slideshare.net/ and https://www.khanacademy.org/profile/me/courses. No lecturer notes are listed.
- Catalogue v37 adds seven book rows; all remain `link_only`. No raw binary download, file size or SHA-256 verification.
- Pharmacy specifications reviewed: 16 of 53; 37 remain unread.


## Twelfth follow-up batch — PH0132 Biochemistry I (2027-01-01)

- Official source: https://drive.google.com/file/d/1daclNC1jf_H4kpMkKCpSmFrW0kimrJ6H/view; viewer filename `PH0132-Biochemistry I-.pdf`; six pages read in Google Drive viewer.
- Course code PH0132; Biochemistry I / كيمياء حيوية 1; Level 3, Semester 1; prepared 12 December 2024.
- Main references: Abali E. et al. (2021), *Lippincott's Illustrated Reviews: Biochemistry*, 8th Edition, LWW, USA; Kennelly P. et al. (2022), *Harper's Illustrated Biochemistry*, 32nd Edition, McGraw-Hill Education, USA; Chatterjea M.N. & Shinde, R. (2012), *Textbook of Medical Biochemistry*, 8th Edition, Jaypee Brothers, India.
- Supporting references: Lubert Stryer et al. (2023), *Biochemistry*, 10th Edition, Macmillan, USA; David L. Nelson & Michael M. Cox (2021), *Lehninger Principles of Biochemistry*, 8th Edition, W. H. Freeman, USA.
- Electronic resources: http://www.kumc.edu/biochemistry/resource.htm and http://www.medlib.iupui.edu/ref/biochem.htm. No lecturer notes are listed.
- **Data-quality conflict:** PH0132 is also the code printed on the previously reviewed Biology specification. Both source documents remain distinct in the catalog and the collision is documented; no code is silently changed.
- Catalogue v38 adds five book rows; all remain `link_only`. No binary download, size or SHA-256 verification.
- Pharmacy specifications reviewed: 17 of 53; 36 remain unread.


## Thirteenth follow-up batch — PH0131 Pharmaceutical Organic Chemistry I (2027-01-01)

- Official source: https://drive.google.com/file/d/1o2HnfCmLp1p8zED1-zbLe8cRZ6dkE12F/view; viewer filename `PH0131-Ph. Organic chemistry I -.pdf`; six pages read in Google Drive viewer.
- Course code PH0131; `Pharma. Organic chemistry I` / `كيمياء عضوية صيدلانية 1`; Level 3, Semester 1; prepared 12 December 2024.
- Main references: R.T. Morrison & R.N. Boyd (1992), *Morrison and Boyd Organic Chemistry*, 6th, New Jersey, A Paramount communication company; N.K. Vishnoi (1985), *Advance Practical Organic Chemistry*, India, Vikas Publishing House.
- Supporting references: Peter Sykf (1975), *Guide book to Mechanism in Organic chemistry*, 4th, India, Arrangment of longmann group; Michael B. Smith & Jerry March, *March's Advanced Organic Chemistry*, 5th, Canada, John Wiley & Sons, INC. (no year printed).
- Electronic resources: source prints `www.wikipidia,free encyclopedia.html` and `www.freebookcenter.com/chemistry/organic-chemistry-books.html`; viewer interactive URL for the first appears malformed. No lecturer notes are listed.
- Catalogue v39 adds four book rows; all remain `link_only`. No raw binary download, size or SHA-256 verification.
- Pharmacy specifications reviewed: 18 of 53; 35 remain unread.


## Fourteenth follow-up batch — PH0435 Physiology II (2027-01-01)

- Official source: https://drive.google.com/file/d/1uET5DVCzQGsNFDE_oZWyzPB7IFmmtYl4/view; viewer filename `PH0435-PHYSIOLOGY II.pdf`; eight pages read in Google Drive viewer.
- Course code PH0435; Physiology II; Level 3, First Semester; prepared 28 November 2024.
- Main reference: Gyton and Hall (2006), *Text book of medical physiology*, 12th edition, Pheladelphia (spellings retained; no publisher printed).
- Supporting reference: Ganong WF (2009), *Review of medical physiology*, 23nd edition, Boston–New York, (Lange Basic Science) [Kindle Edition], McGraw-Hill.
- Lecturer note: `Lecture notes (handout)`. Electronic resource: American Association of Physiological Science website (no URL printed).
- Catalogue v40 adds two book rows; both remain `link_only`. No raw binary download, file size or SHA-256 verification.
- Pharmacy specifications reviewed: 19 of 53; 34 remain unread.


## Fifteenth follow-up batch — PH0142 Biochemistry II (2027-01-01)

- Official source: https://drive.google.com/file/d/1JUkorzXUXHnrlBR1dXdKsc0BG9rd6QPg/view; viewer filename `PH0142-Biochemistry II-.pdf`; six pages read in Google Drive viewer.
- Course code PH0142; Biochemistry II / `حيوية كيمياء`; Level 4, Semester 2; prepared 12 December 2024.
- Main references: Abali E. et al. (2021), *Lippincott's Illustrated Reviews: Biochemistry*, 8th Edition, LWW, USA; Kennelly P. et al. (2022), *Harper's Illustrated Biochemistry*, 32nd Edition, McGraw-Hill Education, USA; Chatterjea M.N. & Shinde, R. (2012), *Textbook of Medical Biochemistry*, 8th Edition, Jaypee Brothers, India.
- Supporting references: Lubert Stryer et al. (2023), *Biochemistry*, 10th Edition, Macmillan, USA; David L. Nelson & Michael M. Cox (2021), *Lehninger Principles of Biochemistry*, 8th Edition, W. H. Freeman, USA.
- Electronic resources: http://www.kumc.edu/biochemistry/resource.htm and http://www.medlib.iupui.edu/ref/biochem.htm. No lecturer notes are listed.
- Catalogue v41 adds five book rows; all remain `link_only`. No raw binary download, size or SHA-256 verification.
- Pharmacy specifications reviewed: 20 of 53; 33 remain unread.


## Sixteenth follow-up batch — Pathology (2027-01-01)

- Official source: https://drive.google.com/file/d/1P2Yr-9S18VYY14sc_pCuAEdZvmaWIIpC/view; filename `PH0444-pathology.pdf`; eight pages read in Google Drive viewer only.
- Course body prints PH0424; filename says PH0444. PH0424 is also printed by the separate Physiology I specification. Retained both source facts without resolving the collision.
- Pathology; Level 2nd, Semester Second; prepared 29 November 2024. Department field says `Pharmacology` in the document.
- Main references: Kumar, Cotran & Robbins (2018), *Robbins Basic Pathology*, 10Th edition, Elsevier, USA; Mari's (2014), *Mari's text book Pathology*, 14Th edition, Elsevier, USA.
- Supporting references: Maji Jose (2014), *Manual of oral histology and oral pathology. Color Atlas and Text.*, 14th edition, India (no publisher printed); Harsh Mohan (2018), *Text book of pathology*, 8th edition, Jaypee Brothers, India; Manson's (2010), *Manson's tropical diseases*, 23nd edition, Elsevier, USA.
- Five electronic resources listed. Two URLs are malformed in the source; exact strings retained in the source registry notes. No separate lecturer notes section.
- Catalogue v42 adds five book rows; all remain `link_only`. No raw binary download, file size or SHA-256 verification.
- Pharmacy specifications reviewed: 21 of 53; 32 remain unread.


## Seventeenth follow-up batch — PH0245 Pharmaceutics I (2027-01-01)

- Official source: https://drive.google.com/file/d/1aN2-9IWz75La1NwziGVNCavawoRj42D7/view; viewer filename `course specification pharmaceutics I.pdf`; eight pages read in Google Drive viewer only.
- Course code PH0245; Pharmaceutics I; Level Fourth, Semester Second; prepared 10 December 2024.
- The Arabic name appears as both `صيدلانيات` and `صيدالنيات` in the document.
- No bibliography/reference section was found; no main/supporting books, web resources or lecturer notes were listed. No books were added.
- No raw binary download, file size or SHA-256 verification.
- Pharmacy specifications reviewed: 22 of 53; 31 remain unread.
