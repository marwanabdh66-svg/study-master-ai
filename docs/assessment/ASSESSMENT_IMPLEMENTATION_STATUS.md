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
- Submitted attempts now persist a per-question snapshot containing the prompt, four options, selected option (or unanswered state), correct option, correctness, and explanation. The saved-attempt screen can reopen these snapshots for review after navigation or app restart. This is local persistence only; it is not yet a server-authoritative or synchronized assessment history.
- A local draft-question schema and repository/DAO operations snapshot a fixed question set, store selected answers, update remaining time, retrieve a student's latest draft, and discard a draft. The quiz UI is wired to initialize and restore a matching draft, persist answer selections, checkpoint remaining time every five seconds, and submit through a shared routine. This is local persistence only; the latest uncheckpointed timer interval can be lost on abrupt termination.
- There is no reliable weekly study-activity ledger or due-date scheduler yet.
- There is no mandatory weekly assessment lock across all application destinations yet.
- Local in-progress draft creation, answer persistence, periodic timer checkpoints, and matching-question restoration are now wired into the quiz screen. Lifecycle-exact timer accounting, recovery when the source question bank changes, and server-authoritative synchronization remain pending.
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

## Additional source change: saved question-level review

- Added `QuizAttemptQuestionEntity`, keyed by attempt, student scope, and question ID, with a composite student-scoped key.
- Added Room migration 13→14 to create the question-snapshot table and its student-scope indexes.
- Updated `QuizAttemptRepository.save` to validate the supplied questions, answers, and scoring feedback against each other before writing the summary and snapshots in one Room transaction.
- Added scoped DAO/repository observation for saved question details.
- Updated the quiz screen to pass question/answer data on both manual and timer-based submission and to reopen a saved attempt's questions, selected answers, correct answers, and explanations.
- Reset answer state and the timer when the student changes the selected subject.

## Additional source change: draft persistence foundation

- Added `QuizDraftQuestionEntity` to store an immutable ordered question snapshot per attempt and student scope, including options, correct key, explanation, selected option, total/remaining seconds, and timestamps.
- Added Room migration 14→15 and student-scope indexes for draft retrieval.
- Added DAO/repository operations to create a draft snapshot, save an answer, save remaining time, find the latest draft for a subject, observe draft questions, and discard a draft.
- Successful submission now removes the matching draft inside the same repository transaction as the submitted summary and question snapshots when a Room database is supplied.
- `QuizScreen` now initializes a fixed local draft when a valid four-option question set is loaded, restores a matching saved draft for the same student and subject, restores selected answers and the saved remaining time, and uses the restored question snapshot for the resumed attempt.
- Each answer selection triggers a local persistence write. Remaining time is checkpointed every five seconds. Manual submission and timer expiry share one submission routine and reuse the active draft attempt ID; successful repository submission removes the draft in the same Room transaction as the submitted attempt when Room is supplied.
- The UI disables answering until draft initialization succeeds and reports persistence/submission errors.
- Remaining limitation: timer checkpoints are periodic, so the last few seconds since the previous checkpoint may be lost on abrupt process termination. This is local-device persistence only, not server-authoritative or tamper-proof. The current restoration requires the available bank question IDs and order to match the saved snapshot; if they differ, the stale draft is discarded and a new attempt is initialized.



## Quiz submission idempotency (source change)

- Added a student-scope and attempt-ID lookup for an already submitted quiz attempt.
- The repository now checks for an existing submission inside the same Room transaction before inserting the attempt summary and question snapshots. A repeated submission with the same institution, subject, and score/count fields is treated as an idempotent retry; the first committed submission timestamp remains canonical, so a retry may carry a slightly later client timestamp. Reuse of the same attempt ID with a different result is rejected.
- The application constructs `QuizAttemptRepository` with the Room database, so the normal application path performs this check under the database transaction. The optional repository mode without a database does not provide this transaction guarantee.
- Draft answer writes that arrive after successful submission find no matching draft row and cannot recreate the deleted draft. This behavior and the idempotency guard have only been reviewed in source; no concurrency, process-death, or runtime database test was run.
- This is local-device duplicate protection, not a server-authoritative submission ledger. It does not implement the seven-day mandatory assessment gate.

## Quiz draft institution scoping (source change)

- Draft lookup, observation, answer updates, remaining-time updates, and deletion now include the institution ID in addition to the student scope and attempt/subject identifiers.
- Repository calls pass the institution from the active `StudentExperiencePolicy` after validating ownership of that scope. This narrows accidental cross-institution access if a student scope is reused or inconsistent data exists.
- The draft restore path still validates the complete saved question ID/order list against the current bank before resuming; mismatched drafts are discarded for that same student/institution attempt.
- This is local Room query scoping, not server-side authorization. Switching profiles, concurrent UI effects, and Room behavior have not been runtime-tested. The schema is unchanged; no migration was added.

## Quiz history institution scoping (source change)

- Attempt history by subject, attempt-question review, and attempt counts now include the active institution ID in their Room queries, in addition to student scope and the relevant subject/attempt identifier.
- The repository passes the institution from the validated `StudentExperiencePolicy` for those reads.
- Quiz screen state and its draft-preparation effect now include institution ID in their Compose keys. Changing institution therefore resets the selected subject, answer map, active draft state, and restoration flow rather than retaining state keyed only by student scope.
- This remains local database/UI scoping, not server authorization. No runtime profile-switch, Room query, or recomposition test was run; the schema is unchanged.

## Quiz answer-save and submission serialization (source change)

- The quiz screen now owns a `Mutex` keyed by student scope and institution.
- Individual answer persistence enters that mutex and skips a queued draft write once submission has started or completed.
- Submission enters the same mutex before snapshotting the current in-memory answer map, scoring it, and saving the attempt. A draft answer write already in progress completes first; a queued write after submission is skipped. The final attempt save and draft deletion remain in the repository transaction when the database-backed repository is used.
- Five-second remaining-time checkpoints now use the same screen mutex as answer saves and submission. A queued checkpoint skips its write if submission has started/completed; a checkpoint already holding the mutex finishes before submission snapshots and saves the attempt.
- The attempt-review flow is now keyed by student scope, institution ID, and selected attempt ID so it is recreated when the institution changes.
- This reduces the UI coroutine race between answer persistence and submission. It does not establish server authority, protect against process termination during submission, or replace runtime concurrency testing. No build, test, lint, or runtime check was run.

## Verification boundary

The current change was reviewed by fetching the committed source and checking the relevant text paths. No Gradle, build, CI, unit test, instrumented test, lint, or APK operation was run. The change has only received a textual source review; runtime behavior, Room migration execution, process-death restoration, and concurrent submission behavior remain unverified. The source review is not runtime verification.


## Additional source change: provisional local study-activity ledger

- Added `StudyActivitySessionEntity` with student scope, institution, subject, source type/reference, start/update/end timestamps, accumulated active duration, lifecycle status, and last checkpoint identifier.
- Added scoped DAO operations and `StudyActivitySessionRepository` APIs to explicitly begin, checkpoint, pause, resume, complete, or abandon a session. A checkpoint is bounded to two minutes; the database rejects a retry using the most recently stored checkpoint identifier. Callers must generate a fresh unique identifier for each new segment.
- Added Room migration 15→16 and indexes for student-scoped chronological, status, and subject queries.
- The ledger does not create sessions from opening a book, app launch, task completion, or Compose recomposition. A future UI integration must explicitly define a meaningful study activity and checkpoint only while the student is engaged.
- This is provisional local-device accounting. Device wall-clock timestamps and caller-reported active durations can be manipulated; the ledger is not a trusted seven-day clock, cannot establish an authoritative weekly due date, and must not activate the mandatory assessment gate.
- Existing reading progress remains only a saved page/zoom position; it does not measure study duration. Study tasks remain planning/completion records, not proof of learning activity.


## PDF reader study-session integration (source change)

- The in-app PDF reader now observes pointer interaction events in its reader surface and passes them to a session tracker scoped to the active student, institution, subject, and book.
- The tracker listens to the hosting Activity foreground lifecycle. It begins a local session only after a learner interaction, checkpoints approximately every 15 seconds while a recent interaction has occurred, and pauses after 60 seconds without interaction or when the Activity leaves the foreground / the reader is disposed.
- Segment durations use Android monotonic `SystemClock.elapsedRealtime()`; wall-clock timestamps are stored only as metadata. Repeated pointer movement is throttled before updating Compose state.
- The integration is active in the PDF reader path opened from the Courses screen. `PersistedInteractiveBookReader` now accepts optional student policy/repository/subject inputs and observes pointer interaction when those inputs are supplied, but repository search found no application callsite for that wrapper; therefore non-PDF tracking is not yet active in a student-facing flow. Practice/lab sessions and other lesson surfaces are also not covered.
- This is an interaction-proximity estimate, not proof of continuous attention. The idle window can include some inactive time, the most recent uncheckpointed segment may be lost on abrupt termination, and an interrupted process can leave a session marked ACTIVE. No authoritative weekly deadline or assessment lock is enabled.

## Interrupted PDF study-session recovery (source change)

- The book tracker now unwraps nested Android ContextWrapper instances to locate its hosting Activity; a plain context cast could otherwise miss valid Activity contexts.
- The local session DAO/repository now expose pauseInterruptedForSource, scoped by exact student scope, institution, source type, and source ID. It changes matching ACTIVE rows to PAUSED and does not add elapsed time; accumulated duration remains the last committed checkpoint.
- Recovery is an explicit cold-start API only. It is not called automatically by the PDF composable: callers must invoke it once during process initialization, before opening that exact source and before any live tracker starts. Calling it from a screen effect or during concurrent use could pause a valid session, so no automatic invocation was added.
- This does not recover the uncheckpointed tail after process death, prove attention, establish a trusted weekly interval, or enable the mandatory assessment gate. Recovery ordering and concurrent-process behavior remain unverified.

## Foreground transition safeguard

- The PDF study tracker now clears its last-interaction monotonic marker when the hosting Activity pauses and when the lifecycle callback observer is disposed. A touch recorded before the app entered the background therefore cannot, by itself, restart a study session on foreground return; a new pointer interaction is required.
- This is a source-level lifecycle safeguard only. It has not been exercised on Android runtime, process recreation, multi-window, or device-specific lifecycle behavior. The tracker still uses a local heuristic and is not an authoritative attendance or weekly-study ledger.

## PDF reader progress restoration gate (source change)

- The PDF reader now keeps the page surface hidden while a valid document is open and the saved page/zoom lookup has not completed.
- It shows a restoration message until the student-scoped progress record is loaded, then exposes the reader with the restored position (or the first page when no valid saved position exists).
- This prevents the student from interacting with the temporary initial page before the saved position is applied. It is a source-level change only; restoration timing and lifecycle behavior have not been exercised on an Android device.

## Reading progress write ordering (source change)

- Added a student/book-scoped DAO lookup and a Room `@Transaction` conditional upsert for reading progress.
- The repository now refuses to replace a stored progress row with an incoming row whose `updatedAtEpochMillis` is older. This narrows the stale-write race when multiple page/zoom save effects overlap.
- The DAO now accepts only strictly newer timestamps. The PDF reader seeds an `AtomicLong` from the restored record and advances each save timestamp monotonically within that reader instance, including when multiple saves occur in the same wall-clock millisecond. The increment now guards `Long.MAX_VALUE` overflow rather than wrapping to a negative timestamp. This reduces same-instance write collisions; separate reader instances still rely on wall-clock ordering and are not protected by a globally allocated revision. No concurrent runtime or process-death test was run, and device time is not a trusted ordering authority.

## Quiz attempt lookup institution scope (source change)

- The idempotent submitted-attempt lookup now filters by attempt ID, student scope, and institution ID before the repository compares the stored result. This prevents a lookup from returning an attempt row belonging to another institution when the same student scope is encountered across institution contexts.
- The attempt-count flow now validates ownership of both the student scope and the active institution scope before observing institution-filtered counts.
- These are local Room/repository scope checks, not server-side authorization. The existing attempt table primary key remains attempt ID plus student scope; this change does not redesign that key or provide a central multi-institution ledger. No runtime or database test was run.

## Duplicate quiz submission payload verification (source change)

- The repository now loads the existing submitted question snapshots under the same student and institution scope when an attempt ID is retried.
- An idempotent retry is accepted only when the stored question-level snapshot set exactly matches the newly supplied snapshots, including prompts, options, selected/correct answers, explanations, and correctness flags. Matching score totals alone are no longer sufficient.
- A retry that reuses the attempt ID with altered question or answer details is rejected. The lookup uses the existing attempt-to-question join and adds no schema migration.
- This remains a local Room transaction safeguard. It has not been exercised with runtime database/concurrency tests and does not create server-authoritative protection.

## Submitted quiz review order (source change)

- Submitted question snapshots now store their original question position as `questionOrder`, and both review reads and duplicate-submission snapshot reads sort by that position.
- Room database version advances from 16 to 17. Migration 16→17 rebuilds the submitted-question snapshot table, copies existing rows with order 0, and recreates its indexes. Older submissions therefore remain readable, but their original order cannot be reconstructed and ties fall back to question ID.
- New submissions retain the exact order in which questions were presented. This is a source-level change only; the migration and review rendering have not been executed or runtime-tested.

## Study-session institution scoping (source change)

- Study-session observation, lookup, checkpoint, and lifecycle transitions now require both the active student scope and institution ID in their Room predicates.
- The repository validates ownership of the active institution scope before exposing session history or mutating an existing session. Abandon and transition operations resolve the session using the same student/institution pair.
- This narrows accidental cross-institution access in local storage; it is not server-side authorization and does not make the device-local study ledger trustworthy for weekly gating.
- No table shape changed, so no Room migration was added. Call sites, query signatures, and repository argument forwarding were reviewed in source only; no build, Room query execution, or runtime profile-switch test was run.

## Study-session repository scope validation hardening (source change)

- The repository now requires the supplied institution ID for session creation to match the institution owned by the active student policy; it no longer accepts an arbitrary non-empty institution ID.
- Checkpoint writes now validate ownership of the active student/institution pair before reaching the institution-scoped DAO update.
- Pause/resume/complete transitions now fail closed unless the policy owns both the student and institution scope. Abandon continues to look up and transition only the same pair.
- This closes a repository-level validation gap found during source review. It remains local client-side scope enforcement, not backend authorization. No runtime tests or database operations were run.

## Study-session institution-scoped indexes (source change)

- Study-session indexes now include `institutionId` alongside `studentScopeId` for chronological history, status lookups, and subject history, matching the institution-scoped DAO predicates.
- Room database version advances from 17 to 18. Migration 17→18 drops the prior student-only indexes and creates the three composite student/institution indexes. No table rows or session durations are rewritten.
- This is a local query-performance/schema alignment change. Migration execution and query plans have not been tested; no runtime database validation was performed.

## Local sync delivery transition compare-and-set (source change)

- The sync outbox delivery-state update now includes the previously observed state in its SQL predicate. A concurrent or stale update can no longer overwrite a row after another operation has already moved it to a different state.
- The repository-facing DAO method still validates the allowed transition before attempting the conditional update; callers receive the affected-row count and must treat zero as a lost race/no-op.
- This is local Room concurrency hardening only. It does not implement a cloud sync service, authenticate a remote server, or prove remote delivery.

## Sync outbox retry monotonicity and scope-key review (source review)

- Delivery-state updates now reject a retry counter lower than the currently stored counter, preventing stale callers from rolling retry metadata backwards. The SQL compare-and-set still guards the observed delivery state.
- The current sync ledger keys rows by `studentScopeId`. Source review confirms that `StudentContentScope.stableId` includes the institution identifier as well as the student and academic scope, so the existing key is institution-bound for profiles resolved through `StudentExperiencePolicy`.
- This does not provide server authentication or protect against a modified local database. No sync payload is added for study-activity sessions; the existing outbox remains metadata-only and limited to its declared entity types.

## Book study tracker subject-scope reset (source change)

- The Compose tracker now keys its remembered interaction timestamp, active session ID, paused flag, and returned interaction callback by student scope, subject ID, and book ID.
- If the same book is re-entered under a different subject, Compose disposes the prior effect; its cancellation path pauses the previous active session, and the new subject starts without reusing that session ID.
- This prevents continuing to append time to a session recorded under a previous subject when the book identity is reused with changed subject metadata.
- Source-level review only; no lifecycle, rotation, process-death, or runtime tests were run. This remains local provisional activity tracking.

## Process-start recovery for interrupted study sessions (source change)

- Added a DAO operation that changes every ACTIVE study session to PAUSED for one exact student scope and institution. The SQL predicate includes both scope keys and does not modify accumulated duration.
- Added a repository operation that validates the active `StudentExperiencePolicy` before invoking that scoped update.
- MainActivity now performs this recovery once during process startup, before rendering the student application and before any book tracker can start. The startup surface remains gated while recovery and the existing interrupted-download recovery complete.
- If startup recovery fails, the student UI remains gated and an Arabic retry action recreates the Activity so startup recovery can be attempted again. No uncheckpointed time is added during recovery.
- This is local recovery only. It does not restore the uncheckpointed tail, verify actual attention, establish a trusted weekly clock, or enable the mandatory weekly assessment gate. No Room migration was needed.
- Source-level verification only. No build, Android lifecycle, process-death, database runtime, or device test was run.

## Flush final engaged book-study segment before pause (source change)

- The PDF/interactive book tracker now attempts to persist the remaining monotonic segment before pausing a session after the idle timeout or tracker cancellation (including Activity background/disposal).
- The final segment is written only when its measured duration is positive and within the repository's two-minute checkpoint bound. It receives a fresh checkpoint UUID, then the session is transitioned to PAUSED.
- The pause transition is placed in a `finally` block so a failed final checkpoint does not intentionally leave the session active during an ordinary tracker shutdown. The final cleanup runs in a non-cancellable context.
- This narrows the normal-shutdown lost-tail window. Abrupt process death can still lose time since the last committed checkpoint; no duration is inferred during cold-start recovery. This remains a local interaction-proximity estimate, not verified attention or a trusted weekly ledger.
- Source review only; no Android lifecycle or database runtime tests were run.

## Student scope identifier compatibility risk (review finding)

- `StudentContentScope.stableId` currently joins normalized academic identity fields with the literal `|` delimiter. Because the individual fields are not escaped or length-prefixed, distinct field tuples can theoretically serialize to the same string when a field itself contains `|`.
- This identifier is persisted across multiple local tables and is also used by student-scoped repositories. Replacing it in place would make existing rows appear orphaned unless a coordinated migration updates every dependent table, indexes, references, backup/import behavior, and any pending sync metadata.
- No identifier algorithm change is made in this review. A safe future migration must first inventory every `studentScopeId` column and foreign/reference relationship, define a versioned canonical encoding, provide an old-to-new mapping from the saved profile, migrate all related rows atomically (or with a recoverable migration journal), and detect collisions before committing.
- Until that migration is designed and verified, treat the current identifier as a legacy compatibility key, not a globally collision-proof identity token. Local scoping is not server-side authentication.

## Student-scope persistence inventory (source review)

- The profile-derived `studentScopeId` is a compatibility key used by multiple local persistence surfaces. The current source review confirms it is present in quiz attempts/drafts/question rows, study-activity sessions, book-reading progress, review cards, study tasks, study schedule blocks, sync state/outbox rows, and resource-download ownership metadata. Additional transient learning/offline models also carry the identifier and must be reviewed before any format migration.
- Institution scoping is explicit in several newer paths (including quiz draft/history queries, study-activity sessions, review cards, and student question-bank queries), but it is not a uniform schema invariant across every table. `study_tasks` and `study_schedule_blocks`, for example, use `studentScopeId` as their persisted partition key without a separate `institutionId` column; their isolation therefore depends on the current profile-derived scope key and repository validation.
- `StudyRecord` is a shared academic resource catalog rather than a per-student learning record; student download ownership is represented separately by `downloadStudentScopeId` alongside the resource institution ID. Do not migrate the catalog rows as if they were student-owned records.
- No database schema or identifier change is made by this inventory. Before a versioned scope-key migration, each table must be classified as student-owned, institution-owned/shared, transient, or derived; each primary/foreign key, DAO predicate, sync entity reference, download ownership record, and import/export path must receive an explicit migration decision. Tables without an institution column must either gain one through a backward-compatible migration or be proven safe under the new canonical scope key.
- This review is source inspection only. It does not prove database contents, migration execution, cross-profile isolation at runtime, or server-side authorization.

## Study task and schedule institution ownership guards (source change)

- `StudyTaskRepository` now requires the active policy to own both the student scope and its institution for task observation, creation, completion, and deletion. The task table remains keyed by the legacy profile-derived `studentScopeId`; no institution column or schema migration was added in this change.
- `StudyScheduleRepository` now applies the same student-plus-institution ownership check before observing or replacing schedule blocks. Its table schema and primary key remain unchanged.
- These repository guards reject unconfigured or institution-mismatched policies earlier, but they do not make the underlying tables independently institution-keyed. Their partitioning still relies on the profile-derived scope ID, whose delimiter-collision risk is documented above.
- Existing rows are left untouched. This source change does not establish server-side authorization, and it has not been runtime-tested.

## Book-reading progress policy scoping (source change)

- `BookReadingProgressRepository` now exposes policy-aware observe/save/delete operations that require a configured active student scope and matching institution ownership. Save additionally verifies that the record's student scope equals the active policy scope.
- `PdfInteractiveBookReader`, the application PDF-reader path, now refuses to open its reading-progress workflow unless the supplied `StudentExperiencePolicy` validates the supplied student scope and institution. Restore and checkpoint writes use the policy-aware repository overloads.
- The older raw-string repository overloads remain deprecated for source compatibility and existing tests; they do not themselves establish active-profile ownership and must not be used by new application paths. `PersistedInteractiveBookReader` has no current production call site found in this review and remains a follow-up for conversion to the policy-aware API.
- This remains local Room scoping, not server authorization. No runtime test or build was run.

- The persisted Compose reader wrapper was also switched to the policy-aware progress operations and now fails closed when its active policy does not own the supplied student/institution scope. The application PDF reader and persisted in-memory reader therefore use the guarded API; raw-string overloads remain deprecated only for compatibility.

## Library download ownership checks (source change)

- `StudyLibraryRepository.queryScope` now requires the active policy to own both its student scope and configured institution before catalog reads are exposed.
- `attachDownload` and `markDownloaded` now explicitly require the active student/institution ownership pair to match the resource institution, in addition to the existing academic-scope, source-verification, and usage-rights checks.
- The DAO still stores a single `downloadStudentScopeId` on each shared catalog row. This is not a multi-student download ledger: another student's download of the same catalog record can replace that ownership marker. A separate per-student download table is still needed before claiming simultaneous multi-profile download ownership.
- This is local source-level enforcement only; no server authorization or runtime verification is established by this change.
