# STUDY MASTER AI — Main Database Design

Status: Initial approved-design draft  
Target repository: `marwanabdh66-svg/study-master-ai`  
Target branch: `work/books-download-reader-3d-engineering`  
Design date: 2026-12-29

## 1. Architecture

The product uses two coordinated data layers:

1. **Central online database** — the authoritative source for schools, staff accounts, school membership, classes, teaching assignments, curriculum catalogues, published books and versions, teacher materials, assignments, submissions, groups, messaging, attendance, schedules and notifications.
2. **Android local database (Room)** — the offline working copy for student profiles on the device, downloaded book catalogue and files, download queue, reader progress, bookmarks, notes and highlights.

The central database is not a replacement for Room. The app must continue to open downloaded books and retain reader data without a network connection. Synchronization is added through repositories and a future API layer; UI code must not connect directly to database tables.

No hosted database provider or server is selected or deployed in this design draft. PostgreSQL is the target relational model because it supports constraints, transactions, indexing and row-level tenant isolation. Provider-specific SQL and authentication integration are deferred until a hosting choice is approved.

## 2. Core rules

- Yemen-first catalogue, initially supporting Sana'a curricula and allowing Aden and other regions to be added without schema changes.
- Multiple independent schools; every school-owned record is scoped by `school_id`.
- A student may be associated with at most one active school at a time.
- Each student device may contain multiple independent student profiles. Device-local profile IDs must not be treated as central account IDs.
- A student's school, class and curriculum associations are explicit records, not inferred from display names.
- School administrators create and manage teacher/student accounts and assign school roles. Users cannot grant themselves administrator privileges.
- A teacher can teach multiple subjects/classes only through explicit teaching assignments.
- A teacher's summaries and teaching materials belong to the teacher and school, and are published to assigned classes or groups.
- A student can request to join a school; school administration reviews and approves or rejects the request.
- Book content is versioned. A book's identity is stable while each released file has a distinct version and checksum.
- No exam, quiz, grade, score, ranking, weekly evaluation or school/teacher rating tables are included.
- Interactive activities and 3D assets are attached to lessons/pages within books, not standalone laboratory modules.
- No parent accounts, live video/audio classes, tuition payments, school advertising, book audio-reading or in-book glossary are included.

## 3. Main entities and relationships

### Identity and access
- `users`: central login identity and basic account state.
- `user_roles`: system-level roles granted by the application team; never user-self-assigned.
- `schools`: independent school tenant and public profile.
- `school_memberships`: user-to-school membership, status and school role (student, teacher, school administrator).
- `student_records`: central student identity and school-specific details.
- `teacher_records`: teacher profile linked to a user and school.
- `school_join_requests`: student request, requested school and review decision.

### Academic structure
- `academic_years`: school year per school.
- `school_classes`: class/section within a school and academic year.
- `subjects`: canonical subject catalogue.
- `class_subjects`: subjects offered to a class.
- `teacher_assignments`: teacher, class and subject assignment with effective dates.
- `student_class_enrollments`: student enrollment in a class, with history and one active class per school/year where applicable.
- `curriculum_regions`, `curricula`, `education_stages`, `grade_levels`, `curriculum_subjects`: normalized curriculum catalogue for Yemen and future regions.

### Books and school library
- `books`: stable book identity, title, subject, stage and curriculum.
- `book_versions`: immutable published versions, file location, size, checksum, format and publication state.
- `book_lessons`: lesson/chapter structure and page/locator boundaries.
- `lesson_assets`: 3D models and interactive resources attached to a book lesson or page.
- `school_library_items`: school-approved materials and books available in a school's shared library.
- `teacher_materials`: teacher-authored summaries, explanations, images and learning resources.
- `material_publications`: controlled publication targets (class, subject, group or selected students).

### Assignments and collaboration
- `assignments`: teacher-created homework/activity linked to a class, group, subject and optionally a book lesson.
- `assignment_submissions`: student's submitted text or file reference and revision history.
- `study_groups`, `study_group_members`: teacher/school-created groups and membership.
- `conversations`, `conversation_members`, `messages`, `message_attachments`: text, voice-note and image messaging between permitted school users.
- `lesson_view_events`: minimal event records allowing an assigned teacher to see whether a student opened a published lesson. This is an access/engagement event, not a grade or evaluation.
- `class_schedules`: timetable entries by class, subject, teacher, room and time.
- `attendance_records`: attendance entries created by authorized teachers or administrators.
- `notifications`: in-app/device notification records for school communications, assignment updates, book updates and download events. No study-time reminders.

## 4. Key relationship map

- One `school` has many `school_memberships`, `school_classes`, `academic_years`, `school_library_items` and `study_groups`.
- One `user` may have different memberships over time, but a student has at most one active school membership.
- One `student_record` belongs to one user and one school membership; it may have enrollment history in classes.
- One `teacher_record` belongs to one user and one school.
- One `teacher_assignment` connects exactly one teacher, class and subject.
- One `book` has many immutable `book_versions` and `book_lessons`.
- One `lesson_asset` belongs to a lesson/page in a book; no global standalone lab entity.
- One `assignment` is created by a teacher and targets a class or study group; submissions belong to students.
- One conversation has authorized members only; every message records its sender and conversation.
- Attendance and schedule records are scoped to a school and class.

## 5. Tenant isolation and authorization

- Every school-owned table includes `school_id` directly or is reachable through a constrained parent relation.
- Database authorization must enforce tenant isolation (for PostgreSQL, row-level security policies are expected).
- A school administrator may manage only their own school's records and memberships.
- Teachers may read class/student data only for their active teaching assignments and may publish materials or assignments only to authorized targets.
- Students may read only their own profile, approved school/library content, assigned class/group content and conversations in which they are members.
- Students cannot create school administrator or teacher privileges.
- Application-team system administration is separate from school administration and is granted outside student-facing flows.
- File storage access must use short-lived authorized access or equivalent policy checks; a database row alone does not make a private file public.

## 6. Data integrity requirements

- Use UUID primary keys for central entities.
- Use foreign keys with deliberate delete behavior; prefer soft-deactivation for schools, users and published academic records.
- Add unique constraints for school membership, class code within school/year, teacher assignment and book version number.
- Store timestamps in UTC; convert to local display time in the app.
- Store book file size, SHA-256 checksum, MIME/format, language and version metadata.
- Keep published book versions immutable. A correction creates a new version.
- Store message attachment metadata separately from binary files.
- Use status fields with constrained values and explicit transition rules for join requests, submissions and publications.
- Keep audit records for sensitive school administration actions.

## 7. Offline synchronization contract

- Room remains the offline source for downloaded books and reader state.
- Central IDs and local IDs are distinct; local records carry optional `remote_id`, `sync_state`, `updated_at` and `last_synced_at` where synchronization applies.
- Use an outbox queue for local changes that must be sent when connectivity returns.
- Use server timestamps/revisions for conflict detection; do not silently overwrite a newer server record.
- Downloaded book files are verified by checksum before being marked available offline.
- A new book version does not overwrite the currently readable local version until the new file is completely downloaded and verified.
- Offline reading progress, notes, bookmarks and highlights remain available locally. Their later sync policy must preserve profile ownership and avoid cross-student leakage.
- Do not sync device-local profile data to the central service unless the student has completed the relevant account/school linking flow and the user has been informed.

## 8. Existing Android database

The repository currently has a Room database at `app/src/main/java/com/studymaster/ai/data/local/StudyDatabase.kt`, version 7, containing student profiles/preferences, book/download records and reader progress/annotations. This is the device database and should be evolved with non-destructive Room migrations. It must not be renamed or replaced by a central server schema.

The existing local student profile stores school name as text. The future central integration should add a nullable school reference/remote mapping through a safe migration rather than assuming that a typed school name is a verified school account.

## 9. Implementation sequence

1. Approve this logical data model and confirm the central hosting/provider decision.
2. Create versioned PostgreSQL DDL and indexes.
3. Add tenant isolation policies and role/permission checks.
4. Define API contracts and authentication flows.
5. Add local-to-remote ID mapping and sync/outbox tables in Room.
6. Connect school join requests, school membership, classes and teacher assignments.
7. Connect curriculum catalogue, books, versions and school library.
8. Connect teacher materials, assignments, groups, messaging, schedules, attendance and notifications.
9. Test tenant isolation, membership limits, offline behavior, conflict handling and migrations before claiming completion.

## 10. Explicitly out of scope

Do not create tables or activate flows for exams, quizzes, grades, score reports, rankings, weekly evaluation, parent accounts, tuition/payment collection, school/teacher ratings, school advertisements, live classes, study reminders, standalone labs, book audio-reading, glossary terms or external book imports.
