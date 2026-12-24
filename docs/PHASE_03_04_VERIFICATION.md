# Phase 03–04 Verification Status

This document records the verification boundary for the current implementation. It does not mark either phase complete.

## Phase 03 — curriculum, library, and downloads

Implemented source areas include student-scoped resource records, source/rights metadata checks, offline download storage, and durable WorkManager download scheduling with retry and partial-file resume.

Required verification still includes:
- Gradle unit tests, lint, and debug APK assembly.
- Download success, cancellation, transient HTTP retry, valid/invalid Range responses, and process-restart recovery.
- Student-profile/scope switching and ensuring one student's downloads are not exposed to another.
- Curriculum coverage and source verification for both Sana'a and Aden tracks, including verified current-year book catalogs.

## Phase 04 — 3D books, models, and embedded labs

Implemented source areas include GLB validation, OBJ face triangulation with rejection of self-intersecting polygon faces, touch rotation/pinch zoom/reset in the mesh viewer, and a registry that covers the current universal lab catalog. Circuit lesson interactions include connecting and disconnecting components. A focused OBJ regression test was added for a self-intersecting star polygon; its execution remains pending CI.

Required verification still includes:
- Gradle unit tests for GLB/OBJ parsing and projection/gesture behavior.
- Instrumented/UI verification of the 3D book experience and supported PDF/GLB/OBJ flows.
- Confirming lesson-to-model/lab bindings across subjects, with safe subject-specific simulation behavior.
- Verifying page-level 3D book rendering, navigation, persistence, and offline use.

## CI/build status

The latest Android Quality Gate and CodeQL workflow runs for the current branch completed as failures, but the jobs exposed no steps and no downloadable logs. Therefore these runs do not establish a source-code test failure, and they do not establish a successful build either.

No successful Gradle test/lint/build result or verified APK artifact is currently recorded. Do not report the phases as complete until those checks and the remaining functional verification pass.
