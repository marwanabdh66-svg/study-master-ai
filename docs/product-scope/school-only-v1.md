# STUDY MASTER AI — School-only product scope

**Decision date:** 2027-01-01  
**Status:** Active product scope for the current app release.

## Current release

STUDY MASTER AI is a school-learning app only. The current student-facing experience and bundled catalog cover:

- Basic education grades 1–9.
- Secondary education grades 10–12.
- Yemeni Ministry of Education school curricula, subjects, textbooks, and school learning resources.
- Student profiles, grade-scoped content, offline textbook reading, school exercises, revision, and assessments.

The active catalog is intentionally limited to school institutions and school curricula. It must not present universities, colleges, university majors, institutes, vocational programmes, undergraduate or postgraduate courses as current student choices.

## Future extensibility

The architecture should remain extensible so higher education or other learning sectors can be added in a later, separately approved product phase. Future extensibility does not mean those sectors are enabled, visible, or bundled in the current release.

Historical research and earlier catalog bundles are retained in repository history. They are not imported by the current app release.

## Content integrity and rights

A school book is not considered downloadable merely because a title, filename, or Telegram post exists. Keep records link-only until the actual binary is obtained and checked for file type, byte size, SHA-256, identity, and redistribution rights. Never invent integrity metadata or imply that a viewer preview is a downloaded PDF.

## Implementation guardrails

- The active catalog importer must target the school-only v44 bundle.
- The content-source importer must target the school-only v2 registry.
- Keep all changes on `work/local-first-data-architecture`; do not merge into `main` without explicit approval.
- Do not run Gradle, CI, or APK builds unless explicitly requested.
