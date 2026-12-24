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

Implemented source areas include GLB validation, OBJ face triangulation with rejection of self-intersecting polygon faces, touch rotation/pinch zoom/reset in the mesh viewer, and a registry that covers the current universal lab catalog. Circuit lesson interactions include connecting and disconnecting components. A focused OBJ regression test was added for a self-intersecting star polygon; it passed in the Android Quality Gate on commit `d5d0532d4c6ce1a8153c10eda6af9c521dd0e434`.

Required verification still includes:
- Gradle unit tests for GLB/OBJ parsing and projection/gesture behavior.
- Instrumented/UI verification of the 3D book experience and supported PDF/GLB/OBJ flows.
- Confirming lesson-to-model/lab bindings across subjects, with safe subject-specific simulation behavior.
- Verifying page-level 3D book rendering, navigation, persistence, and offline use.

## CI/build status

On commit `d5d0532d4c6ce1a8153c10eda6af9c521dd0e434`, the Android Quality Gate completed successfully: unit tests, Android lint, debug APK assembly, and debug APK artifact upload all passed. CodeQL also completed successfully, including the Android build and analysis steps. The same results were observed for both push and pull-request workflow events.

These results verify the tested source revision only. They do not establish installation or operation on a physical Android device, complete download lifecycle behavior, full PDF/GLB/OBJ user flows, or completion of either phase. The workflow artifact is a debug build artifact, not a signed production release APK.

Do not report the phases as complete until the remaining functional, data/source, rights, student-isolation, and device verification requirements above pass.
