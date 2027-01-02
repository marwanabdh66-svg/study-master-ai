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
