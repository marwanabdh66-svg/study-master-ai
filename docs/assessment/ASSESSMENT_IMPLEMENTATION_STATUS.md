# Assessment Implementation Status

This document separates source changes already present from assessment requirements that are still pending. It does not mark the weekly mandatory assessment system complete.

## Implemented in the current source change

- The assessment navigation tab is available to every configured student profile, including school, university, and institute profiles. It is no longer restricted to primary-school grades.
- The assessment screen no longer substitutes three generic arithmetic questions when the student's scoped question bank is empty.
- If no student-scoped questions are available, the screen reports that no verified model is currently available and prevents starting/submitting an empty attempt.
- The screen explicitly distinguishes student-scoped question-bank content from official or previous examinations. Official/previous papers must have a verified source before being presented as such.
- Existing quiz attempts are stored in the local Room database with the student's scope and institution scope. This is local persistence, not yet a centrally synchronized assessment service.

## Additional source change: scoped subject selection

- `StudentQuestionDao` exposes distinct subject identifiers only from rows matching the student's exact academic scope and the `STUDENT_AUTHORED` state.
- `StudentQuestionBankRepository` normalizes and filters the discovered identifiers before exposing them to the screen.
- `QuizScreen` offers a selector for those identifiers, reloads questions and attempt history for the selected subject, and resets the local attempt timer/result state when the selection changes.
- The selector displays the stored subject identifier as-is; a trusted Arabic subject-name catalog and curriculum validation are still needed.

## Current limitations — not implemented

- The assessment screen now discovers subject identifiers from the student's existing question rows, scoped to the exact student, institution, grade/level, semester, academic year, school system, college, department, and program. The student can select among those discovered identifiers, and attempts are saved/read under the selected identifier. This is a selector over existing student-authored question-bank rows, not yet a verified curriculum catalog or centrally curated subject-name directory.
- The existing attempt record stores aggregate scoring fields, not the full question/answer review payload needed for durable detailed review across sessions.
- There is no reliable weekly study-activity ledger or due-date scheduler yet.
- There is no mandatory weekly assessment lock across all application destinations yet.
- There is no durable in-progress weekly attempt/resume flow yet.
- There is no administrative exception workflow for outages or emergencies yet.
- The local attempt store is not a central authoritative service and cannot by itself prevent tampering with device time or data.
- Subscription entitlements, wallet payment verification, and activation-code validation are not yet integrated with assessment access.

## Required implementation sequence for weekly mandatory assessments

1. Build a curriculum-scoped subject and question catalog. Do not generate or display a curriculum exam when the verified content for that student's scope is unavailable.
2. Record meaningful study activity per student scope, rather than treating a simple app launch as a completed study week.
3. Define the weekly interval and its time-zone behavior. Prefer a server-authoritative clock and durable due state; use a clearly limited offline fallback when the server is unavailable.
4. Persist an assessment instance, selected questions, answer progress, submission state, and result per student scope.
5. Gate all normal application destinations when a valid mandatory assessment is due. Keep the assessment itself, account/payment support, and documented emergency recovery accessible.
6. On submission, score only objectively keyed questions automatically. Mark manually assessed questions as pending rather than fabricating a final score.
7. Persist the detailed result and show score, percentage, incorrect answers, correct answers, and progress history.
8. Apply subscription restrictions only after the mandatory assessment can be completed, so an expired subscription cannot trap the student behind an inaccessible exam.
9. Add an auditable administrator exception path for technical failures and exceptional circumstances.
10. Verify student isolation, offline recovery, clock manipulation handling, duplicate submissions, and lock/unlock transitions when testing/building is explicitly permitted.

## Verification boundary

The current change was reviewed by fetching the committed source and checking the relevant text paths. No Gradle, build, CI, unit test, instrumented test, lint, or APK operation was run. The source review is not runtime verification.
