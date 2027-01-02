# First anatomy model candidate — not yet imported into the student catalog

## Candidate model

- Display name: Human heart reference model (male)
- File: `VH_M_Heart.glb`
- Source repository: https://github.com/hubmapconsortium/ccf-releases
- Immutable repository release path: `v1.2/models/VH_M_Heart.glb` at commit `14f750411f15960878b96e1c7d8e5c2402d674d9`
- Direct download: https://raw.githubusercontent.com/hubmapconsortium/ccf-releases/14f750411f15960878b96e1c7d8e5c2402d674d9/v1.2/models/VH_M_Heart.glb
- Source repository file size: 4,071,500 bytes
- Git blob SHA-1 (source identity only; **not** the required SHA-256): `7efc2cf858b4434249a48c6f104842e1662c9043`
- Anatomical mapping: Human heart, UBERON:0000948
- Rights: Creative Commons Attribution 4.0 International (CC BY 4.0)
- Rights evidence: https://humanatlas.io/3d-reference-library
- Required attribution: Human Reference Atlas / HuBMAP CCF 3D Reference Object Library, release v1.2; cite Browne et al., HuBMAP CCF 3D Reference Object Library (2021/2022 release v1.2).
- License text: https://creativecommons.org/licenses/by/4.0/

The Human Reference Atlas states that all HRA 3D reference objects are released under CC BY 4.0. The published anatomical mapping literature identifies `VH_M_Heart.glb` as the male heart reference object and associates it with UBERON:0000948.

## Candidate lesson mapping

The online grade-six science reader lists the first-part lesson **«مكونات الجهاز الدوري»** and shows the lesson pages as textbook pages 8–16. The content covers the heart, its four chambers, valves, and blood vessels. This is an educationally relevant target for the heart model.

- Online reader chapter: https://school.yemen.ai/grade/6/science/science-part-1/chapter-4
- Online book/PDF endpoint: https://school.yemen.ai/api/pdf?book=science-part-1&grade=6
- Existing STUDY MASTER AI catalog record candidate: `ye-moe-2025-g6-attachment-03` (title currently only says «العلوم»).

## Why this candidate is not yet in the production manifest

The repository's grade-six catalog entry is currently a title-only record with no direct book PDF URL, edition identifier, or checksum. The online reader establishes the lesson title and printed page range, but it does not prove that its PDF bytes are identical to the file intended by the existing catalog record. The PDF physical page index is also not yet established against that exact local file.

The upstream GLB file bytes have not yet been downloaded in this development environment, so a SHA-256 digest has **not** been computed. The source repository's Git blob SHA-1 above is not a substitute for SHA-256. A repeatable verifier is now available at `scripts/verify_hubmap_heart_asset.py`; it downloads the pinned source, checks its expected size and GLB v2 container, and prints the SHA-256 without automatically registering the asset.

Therefore this document is provenance research only. Do not add this candidate to the student manifest, do not create a database row, and do not claim the model has been downloaded or tested until:
1. the exact grade-six part-one PDF is registered as the same catalog book (or a distinct verified book record);
2. its actual PDF page index for the lesson is confirmed;
3. the GLB bytes are obtained and independently checked for size, GLB v2 structure, and SHA-256;
4. the app's real download and in-reader offline display tests pass.

This separation is intentional: a researched candidate is not a verified downloadable asset.


## Follow-up verification findings (2027-01-02)

### Official model landing page

- NIH 3D entry: https://3d.nih.gov/entries/3DPX-021000?version=2
- NIH 3D download page: https://3d.nih.gov/entries/download/21000/2
- The NIH download page identifies the input mesh as `VH_M_Heart.glb`; the entry identifies the model as `Heart, Male`, created by HRA, and associates it with the Human Reference Atlas collection.
- The authoritative HRA library page states that all HRA 3D reference objects are released under CC BY 4.0 and provides the v1.2 citation instructions.

### Book size discrepancy — do not treat the current catalog metadata as verified

- STUDY MASTER AI catalog currently records `sourceReportedSize: "216.1 MB"` for `ye-moe-2025-g6-attachment-03` and has no direct download URL, expected byte count, or SHA-256.
- The Telegram channel's grade-six 1447/2025 book post lists `Alom 6 g1-1447.pdf` as **266.6 MB**, not 216.1 MB: https://t.me/Dhamareducatio/47577?single= and the referenced books post https://t.me/Books_Yemen_new/1132?single.
- This is a material metadata conflict. Do not silently change the catalog size based only on a channel listing; the original PDF bytes and their HTTP/file metadata must be obtained and checked first.
- The online reader chapter confirms printed textbook pages 8–16 for «الدرس الأول: مكونات الجهاز الدوري»: https://school.yemen.ai/grade/6/science/science-part-1/chapter-4. This is a lesson-content match, but it does not prove that the online reader's PDF is byte-identical to the 1447 Telegram PDF or to the app catalog record.

### Current gate status

1. Model identity and CC BY 4.0 provenance are supported by NIH 3D and HRA public pages.
2. The pinned source bytes have still not been obtained in this environment; SHA-256 remains unknown.
3. The app book record's reported size conflicts with the Telegram listing (216.1 MB vs 266.6 MB); exact PDF identity and physical PDF page index remain unverified.
4. No model has been added to the student manifest, no Room asset row has been created, and no real download/render/offline device test has been run.

Do not approve or register the candidate until the GLB SHA-256, exact PDF edition/bytes, physical PDF page index, and on-device offline rendering are verified.
