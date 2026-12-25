# Phase 03–04 Verification Status

This document records the verification boundary for the current implementation. It does not mark either phase complete.

## Phase 03 — curriculum, library, and downloads

Implemented source areas include student-scoped resource records, source/rights metadata checks, offline download storage, and durable WorkManager download scheduling with retry and partial-file resume.

Required verification still includes:
- Gradle unit tests, lint, and debug APK assembly.
- Download success, cancellation, transient HTTP retry, valid/invalid Range responses, and process-restart recovery.
- A pure retry-policy boundary has now been extracted from the worker, and `ResourceDownloadRetryPolicyTest` covers the configured retry limit and invalid negative inputs. These tests are authored but have not yet been executed.
- Student-profile/scope switching and ensuring one student's downloads are not exposed to another.
- Curriculum coverage and source verification for both Sana'a and Aden tracks, including verified current-year book catalogs.

## Phase 04 — 3D books, models, and embedded labs

Implemented source areas include GLB validation, OBJ face triangulation, touch rotation/pinch zoom/reset in the mesh viewer, and a registry that covers the current universal lab catalog. Circuit lesson interactions include connecting and disconnecting components.

Required verification still includes:
- Gradle unit tests for GLB/OBJ parsing and projection/gesture behavior.
- Instrumented/UI verification of the 3D book experience and supported PDF/GLB/OBJ flows.
- Confirming lesson-to-model/lab bindings across subjects, with safe subject-specific simulation behavior.
- Verifying page-level 3D book rendering, navigation, persistence, and offline use.

## CI/build status

Historical Android Quality Gate and CodeQL successes on other commits do not verify the current work branch. The latest checked workflow runs for commit `cde494e` were still queued. The retry-policy implementation and its tests were then committed as `7464c89` and `7da2864`; no workflow runs for the latter commit were returned at the time of this update.

Therefore no successful Gradle test/lint/build result or verified APK artifact is recorded for the current work-branch head. The new retry-policy tests are source additions only until CI executes them. Do not report either phase complete until those checks and the remaining functional verification pass.
