-- STUDY MASTER AI — PostgreSQL central database schema
-- Version: 001
-- This file is additive and server-side only. It does NOT alter the Android Room database.
-- PostgreSQL 15+. Review and execute only after a hosting/authentication provider is approved.
BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE SCHEMA IF NOT EXISTS study_master;
SET search_path = study_master, public;

CREATE TYPE account_state AS ENUM ('pending','active','suspended','closed');
CREATE TYPE school_member_role AS ENUM ('student','teacher','school_admin','supervisor');
CREATE TYPE membership_state AS ENUM ('pending','active','rejected','suspended','ended');
CREATE TYPE publication_state AS ENUM ('draft','published','archived');
CREATE TYPE request_state AS ENUM ('pending','approved','rejected','cancelled');
CREATE TYPE submission_state AS ENUM ('submitted','returned','resubmitted','reviewed');
CREATE TYPE notification_state AS ENUM ('unread','read','dismissed');

-- Identity. Authentication credentials are managed by the future auth provider;
-- this table stores only the provider subject and application profile.
CREATE TABLE users (
  user_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  auth_subject text NOT NULL UNIQUE,
  display_name text NOT NULL CHECK (length(trim(display_name)) BETWEEN 1 AND 160),
  email text,
  phone_e164 text,
  preferred_language text NOT NULL DEFAULT 'ar' CHECK (preferred_language IN ('ar','en')),
  state account_state NOT NULL DEFAULT 'pending',
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(email), UNIQUE(phone_e164)
);
CREATE TABLE system_roles (
  role_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  role_key text NOT NULL UNIQUE CHECK (role_key IN ('platform_admin','content_admin','support_admin')),
  title text NOT NULL
);
CREATE TABLE user_system_roles (
  user_id uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
  role_id uuid NOT NULL REFERENCES system_roles(role_id) ON DELETE RESTRICT,
  granted_by uuid REFERENCES users(user_id) ON DELETE SET NULL,
  granted_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY(user_id, role_id)
);

-- Schools / tenant boundary
CREATE TABLE schools (
  school_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  slug text NOT NULL UNIQUE,
  name text NOT NULL,
  school_type text NOT NULL CHECK (school_type IN ('government','private','other')),
  country_code char(2) NOT NULL DEFAULT 'YE',
  governorate text NOT NULL,
  district text,
  address text,
  latitude numeric(9,6),
  longitude numeric(9,6),
  public_description text,
  contact_phone text,
  contact_email text,
  state text NOT NULL DEFAULT 'active' CHECK (state IN ('active','inactive','suspended')),
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CHECK ((latitude IS NULL AND longitude IS NULL) OR
         (latitude BETWEEN -90 AND 90 AND longitude BETWEEN -180 AND 180))
);
CREATE TABLE school_memberships (
  membership_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  user_id uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  role school_member_role NOT NULL,
  state membership_state NOT NULL DEFAULT 'pending',
  joined_at timestamptz,
  ended_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now(),
  CHECK ((state='active' AND joined_at IS NOT NULL AND ended_at IS NULL)
      OR state<>'active'),
  UNIQUE(membership_id,school_id)
);
CREATE UNIQUE INDEX one_active_school_per_student
  ON school_memberships(user_id) WHERE role='student' AND state='active';
CREATE UNIQUE INDEX one_active_school_membership_per_user_role
  ON school_memberships(school_id,user_id,role) WHERE state='active';
CREATE INDEX school_memberships_school_state_idx ON school_memberships(school_id,state,role);
CREATE INDEX school_memberships_user_idx ON school_memberships(user_id,state);

CREATE TABLE student_records (
  student_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  membership_id uuid NOT NULL UNIQUE REFERENCES school_memberships(membership_id) ON DELETE RESTRICT,
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  student_code text,
  date_of_birth date,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(membership_id,student_code),
  UNIQUE(student_id,school_id),
  FOREIGN KEY(membership_id,school_id) REFERENCES school_memberships(membership_id,school_id) ON DELETE RESTRICT
);
CREATE TABLE teacher_records (
  teacher_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  membership_id uuid NOT NULL UNIQUE REFERENCES school_memberships(membership_id) ON DELETE RESTRICT,
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  staff_code text,
  specialization text,
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(membership_id,staff_code),
  UNIQUE(teacher_id,school_id),
  FOREIGN KEY(membership_id,school_id) REFERENCES school_memberships(membership_id,school_id) ON DELETE RESTRICT
);
CREATE TABLE school_join_requests (
  request_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  user_id uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  requested_student_code text,
  requested_class_id uuid,
  state request_state NOT NULL DEFAULT 'pending',
  reviewed_by uuid REFERENCES users(user_id) ON DELETE SET NULL,
  review_note text,
  created_at timestamptz NOT NULL DEFAULT now(),
  reviewed_at timestamptz
);
CREATE UNIQUE INDEX one_pending_join_request_per_school_user
  ON school_join_requests(school_id,user_id) WHERE state='pending';
CREATE INDEX school_join_requests_school_state_idx ON school_join_requests(school_id,state,created_at);

-- Curriculum catalogue (not owned by a school)
CREATE TABLE curriculum_regions (
  region_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  country_code char(2) NOT NULL DEFAULT 'YE',
  region_code text NOT NULL,
  region_name text NOT NULL,
  UNIQUE(country_code,region_code)
);
CREATE TABLE curricula (
  curriculum_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  region_id uuid NOT NULL REFERENCES curriculum_regions(region_id) ON DELETE RESTRICT,
  curriculum_code text NOT NULL,
  name text NOT NULL,
  authority_name text,
  language_code text NOT NULL DEFAULT 'ar',
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(region_id,curriculum_code)
);
CREATE TABLE education_stages (
  stage_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  curriculum_id uuid NOT NULL REFERENCES curricula(curriculum_id) ON DELETE CASCADE,
  stage_code text NOT NULL,
  name text NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  UNIQUE(curriculum_id,stage_code)
);
CREATE TABLE grade_levels (
  grade_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  stage_id uuid NOT NULL REFERENCES education_stages(stage_id) ON DELETE CASCADE,
  grade_code text NOT NULL,
  name text NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  UNIQUE(stage_id,grade_code)
);
CREATE TABLE subjects (
  subject_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  subject_code text NOT NULL UNIQUE,
  name_ar text NOT NULL,
  name_en text,
  active boolean NOT NULL DEFAULT true
);
CREATE TABLE curriculum_subjects (
  curriculum_subject_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  grade_id uuid NOT NULL REFERENCES grade_levels(grade_id) ON DELETE CASCADE,
  subject_id uuid NOT NULL REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  sort_order integer NOT NULL DEFAULT 0,
  UNIQUE(grade_id,subject_id)
);

-- Academic school structure
CREATE TABLE academic_years (
  academic_year_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  label text NOT NULL,
  starts_on date NOT NULL,
  ends_on date NOT NULL,
  state text NOT NULL DEFAULT 'planned' CHECK(state IN ('planned','active','closed')),
  UNIQUE(school_id,label),
  UNIQUE(academic_year_id,school_id),
  CHECK(ends_on > starts_on)
);
CREATE UNIQUE INDEX one_active_academic_year_per_school
  ON academic_years(school_id) WHERE state='active';
CREATE TABLE school_classes (
  class_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  academic_year_id uuid NOT NULL REFERENCES academic_years(academic_year_id) ON DELETE RESTRICT,
  grade_id uuid REFERENCES grade_levels(grade_id) ON DELETE RESTRICT,
  class_code text NOT NULL,
  display_name text NOT NULL,
  capacity integer CHECK(capacity IS NULL OR capacity > 0),
  state text NOT NULL DEFAULT 'active' CHECK(state IN ('active','inactive')),
  UNIQUE(school_id,academic_year_id,class_code),
  UNIQUE(class_id,school_id),
  UNIQUE(class_id,school_id,academic_year_id),
  UNIQUE(academic_year_id,school_id),
  FOREIGN KEY(academic_year_id,school_id) REFERENCES academic_years(academic_year_id,school_id) ON DELETE RESTRICT
);
ALTER TABLE school_join_requests
  ADD CONSTRAINT school_join_requests_requested_class_school_fk
  FOREIGN KEY(requested_class_id,school_id)
  REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT;

CREATE TABLE class_subjects (
  class_subject_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  class_id uuid NOT NULL,
  subject_id uuid NOT NULL REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  UNIQUE(class_id,subject_id),
  UNIQUE(class_subject_id,school_id),
  UNIQUE(class_subject_id,school_id,class_id),
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT
);
CREATE TABLE teacher_assignments (
  assignment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  teacher_id uuid NOT NULL REFERENCES teacher_records(teacher_id) ON DELETE RESTRICT,
  class_subject_id uuid NOT NULL,
  starts_on date NOT NULL,
  ends_on date,
  active boolean NOT NULL DEFAULT true,
  created_at timestamptz NOT NULL DEFAULT now(),
  FOREIGN KEY(class_subject_id,school_id) REFERENCES class_subjects(class_subject_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(teacher_id,school_id) REFERENCES teacher_records(teacher_id,school_id) ON DELETE RESTRICT,
  UNIQUE(assignment_id,school_id,class_subject_id),
  CHECK(ends_on IS NULL OR ends_on >= starts_on)
);
CREATE INDEX teacher_assignments_teacher_idx ON teacher_assignments(teacher_id,active);
CREATE TABLE student_class_enrollments (
  enrollment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  student_id uuid NOT NULL,
  class_id uuid NOT NULL,
  enrolled_at timestamptz NOT NULL DEFAULT now(),
  ended_at timestamptz,
  active boolean NOT NULL DEFAULT true,
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(student_id,school_id) REFERENCES student_records(student_id,school_id) ON DELETE RESTRICT,
  CHECK(ended_at IS NULL OR ended_at >= enrolled_at)
);
CREATE UNIQUE INDEX one_active_class_per_student_school
  ON student_class_enrollments(student_id,school_id) WHERE active;
CREATE INDEX enrollments_class_idx ON student_class_enrollments(class_id,active);

-- Books, versions and lesson-attached interactive assets
CREATE TABLE books (
  book_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  curriculum_id uuid NOT NULL REFERENCES curricula(curriculum_id) ON DELETE RESTRICT,
  grade_id uuid REFERENCES grade_levels(grade_id) ON DELETE RESTRICT,
  subject_id uuid NOT NULL REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  title text NOT NULL,
  language_code text NOT NULL DEFAULT 'ar',
  cover_storage_key text,
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX books_catalogue_idx ON books(curriculum_id,grade_id,subject_id,state);
CREATE TABLE book_versions (
  book_version_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  book_id uuid NOT NULL REFERENCES books(book_id) ON DELETE RESTRICT,
  version_number integer NOT NULL CHECK(version_number > 0),
  file_storage_key text NOT NULL,
  file_format text NOT NULL CHECK(file_format IN ('pdf','epub','other')),
  mime_type text NOT NULL,
  file_size_bytes bigint NOT NULL CHECK(file_size_bytes > 0),
  sha256 char(64) NOT NULL CHECK(sha256 ~ '^[0-9a-f]{64}$'),
  release_notes text,
  state publication_state NOT NULL DEFAULT 'draft',
  published_at timestamptz,
  created_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(book_id,version_number),
  UNIQUE(book_version_id,book_id)
);
CREATE INDEX book_versions_latest_idx ON book_versions(book_id,version_number DESC) WHERE state='published';
CREATE TABLE book_lessons (
  lesson_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  book_id uuid NOT NULL REFERENCES books(book_id) ON DELETE RESTRICT,
  parent_lesson_id uuid REFERENCES book_lessons(lesson_id) ON DELETE RESTRICT,
  lesson_code text,
  title text NOT NULL,
  sort_order integer NOT NULL DEFAULT 0,
  start_page integer,
  end_page integer,
  locator_json jsonb,
  state publication_state NOT NULL DEFAULT 'draft',
  CHECK(start_page IS NULL OR start_page > 0),
  CHECK(end_page IS NULL OR (start_page IS NOT NULL AND end_page >= start_page)),
  UNIQUE(book_id,lesson_code)
);
CREATE INDEX book_lessons_order_idx ON book_lessons(book_id,sort_order);
CREATE TABLE lesson_assets (
  asset_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  lesson_id uuid NOT NULL REFERENCES book_lessons(lesson_id) ON DELETE CASCADE,
  asset_kind text NOT NULL CHECK(asset_kind IN ('model_3d','interactive_activity','illustration','other')),
  title text NOT NULL,
  storage_key text NOT NULL,
  media_type text NOT NULL,
  metadata jsonb NOT NULL DEFAULT '{}'::jsonb,
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX lesson_assets_lesson_idx ON lesson_assets(lesson_id,state);

-- School library and teacher content
CREATE TABLE school_library_items (
  library_item_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  book_id uuid REFERENCES books(book_id) ON DELETE RESTRICT,
  title text NOT NULL,
  description text,
  storage_key text,
  subject_id uuid REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  grade_id uuid REFERENCES grade_levels(grade_id) ON DELETE RESTRICT,
  uploaded_by uuid REFERENCES users(user_id) ON DELETE SET NULL,
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now(),
  CHECK(book_id IS NOT NULL OR storage_key IS NOT NULL)
);
CREATE INDEX school_library_catalogue_idx ON school_library_items(school_id,state,subject_id,grade_id);
CREATE TABLE teacher_materials (
  material_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  teacher_id uuid NOT NULL REFERENCES teacher_records(teacher_id) ON DELETE RESTRICT,
  subject_id uuid NOT NULL REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  book_id uuid REFERENCES books(book_id) ON DELETE RESTRICT,
  lesson_id uuid REFERENCES book_lessons(lesson_id) ON DELETE RESTRICT,
  title text NOT NULL,
  body text,
  storage_key text,
  material_kind text NOT NULL CHECK(material_kind IN ('summary','explanation','image','document','other')),
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now(),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CHECK(body IS NOT NULL OR storage_key IS NOT NULL),
  UNIQUE(material_id,school_id),
  FOREIGN KEY(teacher_id,school_id) REFERENCES teacher_records(teacher_id,school_id) ON DELETE RESTRICT
);
CREATE INDEX teacher_materials_school_subject_idx ON teacher_materials(school_id,subject_id,state);
CREATE TABLE material_publications (
  publication_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  material_id uuid NOT NULL,
  class_id uuid REFERENCES school_classes(class_id) ON DELETE RESTRICT,
  group_id uuid,
  student_id uuid REFERENCES student_records(student_id) ON DELETE RESTRICT,
  published_by uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  state publication_state NOT NULL DEFAULT 'published',
  published_at timestamptz NOT NULL DEFAULT now(),
  CHECK(num_nonnulls(class_id,group_id,student_id)=1),
  FOREIGN KEY(material_id,school_id) REFERENCES teacher_materials(material_id,school_id) ON DELETE CASCADE,
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(student_id,school_id) REFERENCES student_records(student_id,school_id) ON DELETE RESTRICT
);

-- Homework and activities (not exams or grading system)
CREATE TABLE study_groups (
  group_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  name text NOT NULL,
  description text,
  created_by uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  state text NOT NULL DEFAULT 'active' CHECK(state IN ('active','archived')),
  created_at timestamptz NOT NULL DEFAULT now(),
  UNIQUE(group_id,school_id)
);
ALTER TABLE material_publications ADD CONSTRAINT material_publications_group_school_fk
  FOREIGN KEY(group_id,school_id) REFERENCES study_groups(group_id,school_id) ON DELETE RESTRICT;
CREATE TABLE study_group_members (
  group_id uuid NOT NULL,
  school_id uuid NOT NULL,
  student_id uuid NOT NULL,
  added_at timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY(group_id,student_id),
  FOREIGN KEY(group_id,school_id) REFERENCES study_groups(group_id,school_id) ON DELETE CASCADE,
  FOREIGN KEY(student_id,school_id) REFERENCES student_records(student_id,school_id) ON DELETE CASCADE
);
CREATE TABLE assignments (
  assignment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  teacher_id uuid NOT NULL,
  class_id uuid,
  group_id uuid,
  subject_id uuid NOT NULL REFERENCES subjects(subject_id) ON DELETE RESTRICT,
  lesson_id uuid REFERENCES book_lessons(lesson_id) ON DELETE RESTRICT,
  title text NOT NULL,
  instructions text NOT NULL,
  due_at timestamptz,
  state publication_state NOT NULL DEFAULT 'draft',
  created_at timestamptz NOT NULL DEFAULT now(),
  CHECK(num_nonnulls(class_id,group_id)=1),
  UNIQUE(assignment_id,school_id),
  FOREIGN KEY(teacher_id,school_id) REFERENCES teacher_records(teacher_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(group_id,school_id) REFERENCES study_groups(group_id,school_id) ON DELETE RESTRICT
);
CREATE INDEX assignments_target_idx ON assignments(school_id,class_id,group_id,state);
CREATE TABLE assignment_submissions (
  submission_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  assignment_id uuid NOT NULL,
  student_id uuid NOT NULL,
  revision_number integer NOT NULL DEFAULT 1 CHECK(revision_number > 0),
  response_text text,
  storage_key text,
  state submission_state NOT NULL DEFAULT 'submitted',
  teacher_feedback text,
  submitted_at timestamptz NOT NULL DEFAULT now(),
  reviewed_by uuid,
  reviewed_at timestamptz,
  CHECK(response_text IS NOT NULL OR storage_key IS NOT NULL),
  UNIQUE(assignment_id,student_id,revision_number),
  FOREIGN KEY(assignment_id,school_id) REFERENCES assignments(assignment_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(student_id,school_id) REFERENCES student_records(student_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(reviewed_by,school_id) REFERENCES teacher_records(teacher_id,school_id) ON DELETE RESTRICT
);
CREATE INDEX assignment_submissions_teacher_idx ON assignment_submissions(assignment_id,state,submitted_at);

-- Communication
CREATE TABLE conversations (
  conversation_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  conversation_kind text NOT NULL CHECK(conversation_kind IN ('direct','group')),
  created_by uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE conversation_members (
  conversation_id uuid NOT NULL REFERENCES conversations(conversation_id) ON DELETE CASCADE,
  user_id uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
  joined_at timestamptz NOT NULL DEFAULT now(),
  left_at timestamptz,
  PRIMARY KEY(conversation_id,user_id)
);
CREATE TABLE messages (
  message_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  conversation_id uuid NOT NULL REFERENCES conversations(conversation_id) ON DELETE CASCADE,
  sender_id uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  body text,
  message_kind text NOT NULL DEFAULT 'text' CHECK(message_kind IN ('text','voice_note','image','file')),
  created_at timestamptz NOT NULL DEFAULT now(),
  edited_at timestamptz,
  deleted_at timestamptz,
  CHECK(body IS NOT NULL OR message_kind<>'text')
);
CREATE INDEX messages_conversation_time_idx ON messages(conversation_id,created_at DESC);
CREATE TABLE message_attachments (
  attachment_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  message_id uuid NOT NULL REFERENCES messages(message_id) ON DELETE CASCADE,
  storage_key text NOT NULL,
  mime_type text NOT NULL,
  file_size_bytes bigint NOT NULL CHECK(file_size_bytes > 0),
  sha256 char(64),
  created_at timestamptz NOT NULL DEFAULT now()
);

-- Lesson-open tracking is informational, not a student score or evaluation.
CREATE TABLE lesson_view_events (
  view_event_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  student_id uuid NOT NULL REFERENCES student_records(student_id) ON DELETE RESTRICT,
  lesson_id uuid NOT NULL REFERENCES book_lessons(lesson_id) ON DELETE RESTRICT,
  opened_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX lesson_views_teacher_lookup_idx ON lesson_view_events(school_id,lesson_id,opened_at DESC);

CREATE TABLE class_schedules (
  schedule_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  academic_year_id uuid NOT NULL REFERENCES academic_years(academic_year_id) ON DELETE RESTRICT,
  class_id uuid NOT NULL,
  class_subject_id uuid NOT NULL,
  teacher_assignment_id uuid NOT NULL,
  weekday smallint NOT NULL CHECK(weekday BETWEEN 0 AND 6),
  starts_at time NOT NULL,
  ends_at time NOT NULL,
  room_label text,
  active boolean NOT NULL DEFAULT true,
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(class_subject_id,school_id) REFERENCES class_subjects(class_subject_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(class_subject_id,school_id,class_id) REFERENCES class_subjects(class_subject_id,school_id,class_id) ON DELETE RESTRICT,
  FOREIGN KEY(academic_year_id,school_id) REFERENCES academic_years(academic_year_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(class_id,school_id,academic_year_id) REFERENCES school_classes(class_id,school_id,academic_year_id) ON DELETE RESTRICT,
  FOREIGN KEY(teacher_assignment_id,school_id,class_subject_id)
    REFERENCES teacher_assignments(assignment_id,school_id,class_subject_id) ON DELETE RESTRICT,
  CHECK(ends_at > starts_at)
);
CREATE INDEX class_schedules_class_idx ON class_schedules(school_id,class_id,weekday,starts_at) WHERE active;
CREATE TABLE attendance_records (
  attendance_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  class_id uuid NOT NULL,
  student_id uuid NOT NULL REFERENCES student_records(student_id) ON DELETE RESTRICT,
  marked_by uuid NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT,
  attendance_date date NOT NULL,
  status text NOT NULL CHECK(status IN ('present','absent','late','excused')),
  note text,
  created_at timestamptz NOT NULL DEFAULT now(),
  FOREIGN KEY(class_id,school_id) REFERENCES school_classes(class_id,school_id) ON DELETE RESTRICT,
  FOREIGN KEY(student_id,school_id) REFERENCES student_records(student_id,school_id) ON DELETE RESTRICT,
  UNIQUE(class_id,student_id,attendance_date)
);
CREATE INDEX attendance_student_date_idx ON attendance_records(student_id,attendance_date DESC);

CREATE TABLE notifications (
  notification_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid REFERENCES schools(school_id) ON DELETE RESTRICT,
  recipient_user_id uuid NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
  notification_kind text NOT NULL CHECK(notification_kind IN
    ('school_message','assignment_update','book_available','book_update','download_complete','system')),
  title text NOT NULL,
  body text NOT NULL,
  target_type text,
  target_id uuid,
  state notification_state NOT NULL DEFAULT 'unread',
  created_at timestamptz NOT NULL DEFAULT now(),
  read_at timestamptz
);
CREATE INDEX notifications_recipient_idx ON notifications(recipient_user_id,state,created_at DESC);

-- Audit trail for privileged school administration actions.
CREATE TABLE school_audit_events (
  audit_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  school_id uuid NOT NULL REFERENCES schools(school_id) ON DELETE RESTRICT,
  actor_user_id uuid REFERENCES users(user_id) ON DELETE SET NULL,
  action_key text NOT NULL,
  target_type text NOT NULL,
  target_id uuid,
  details jsonb NOT NULL DEFAULT '{}'::jsonb,
  created_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX school_audit_timeline_idx ON school_audit_events(school_id,created_at DESC);

-- Session identity contract. The trusted API layer sets app.user_id transaction-locally
-- after validating the authentication token. Never accept this setting from an untrusted client.
CREATE FUNCTION current_app_user_id() RETURNS uuid
LANGUAGE sql STABLE
AS $$ SELECT nullif(current_setting('app.user_id', true),'')::uuid $$;

CREATE FUNCTION is_school_member(p_school_id uuid) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path=study_master,pg_temp
AS $$ SELECT EXISTS (
  SELECT 1 FROM school_memberships m
  JOIN users u ON u.user_id=m.user_id
  WHERE m.school_id=p_school_id AND m.user_id=current_app_user_id()
    AND m.state='active' AND u.state='active'
) $$;

CREATE FUNCTION has_school_role(p_school_id uuid, p_roles school_member_role[]) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path=study_master,pg_temp
AS $$ SELECT EXISTS (
  SELECT 1 FROM school_memberships m
  WHERE m.school_id=p_school_id AND m.user_id=current_app_user_id()
    AND m.state='active' AND m.role=ANY(p_roles)
) $$;

-- SECURITY DEFINER avoids recursive RLS evaluation when student visibility
-- depends on active class enrollment and teacher assignment.
CREATE FUNCTION is_teacher_assigned_to_student(p_student_id uuid, p_school_id uuid) RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path=study_master,pg_temp
AS $$ SELECT EXISTS (
  SELECT 1
  FROM student_class_enrollments sce
  JOIN class_subjects cs
    ON cs.class_id=sce.class_id AND cs.school_id=sce.school_id
  JOIN teacher_assignments ta
    ON ta.class_subject_id=cs.class_subject_id AND ta.school_id=cs.school_id
  JOIN teacher_records tr
    ON tr.teacher_id=ta.teacher_id AND tr.school_id=ta.school_id
  JOIN school_memberships tm ON tm.membership_id=tr.membership_id
  WHERE sce.student_id=p_student_id AND sce.school_id=p_school_id
    AND sce.active AND ta.active
    AND tm.user_id=current_app_user_id()
    AND tm.state='active' AND tm.role='teacher'
) $$;

CREATE FUNCTION is_platform_admin() RETURNS boolean
LANGUAGE sql STABLE SECURITY DEFINER SET search_path=study_master,pg_temp
AS $$ SELECT EXISTS (
  SELECT 1 FROM user_system_roles ur
  JOIN system_roles sr ON sr.role_id=ur.role_id
  WHERE ur.user_id=current_app_user_id() AND sr.role_key='platform_admin'
) $$;

-- System role assignments are security-sensitive. Runtime users may read their own
-- assignments, but only an existing platform administrator may grant/revoke roles.
CREATE POLICY system_roles_platform_read ON system_roles FOR SELECT
  USING (is_platform_admin());
CREATE POLICY user_system_roles_read ON user_system_roles FOR SELECT
  USING (user_id=current_app_user_id() OR is_platform_admin());
CREATE POLICY user_system_roles_platform_manage ON user_system_roles FOR ALL
  USING (is_platform_admin())
  WITH CHECK (is_platform_admin());

-- RLS: deny by default, then grant scoped access.
DO $$
DECLARE t text;
BEGIN
  FOREACH t IN ARRAY ARRAY[
    'system_roles','user_system_roles','schools','school_memberships','student_records','teacher_records','school_join_requests',
    'academic_years','school_classes','class_subjects','teacher_assignments','student_class_enrollments',
    'school_library_items','teacher_materials','material_publications','study_groups','study_group_members','assignments',
    'conversations','lesson_view_events','class_schedules','attendance_records','notifications','school_audit_events'
  ] LOOP
    EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY',t);
  END LOOP;
END $$;

-- School administrators/supervisors can manage their own tenant. Members can read their school.
CREATE POLICY schools_read_member ON schools FOR SELECT
  USING (state='active' OR is_school_member(school_id) OR is_platform_admin());
CREATE POLICY schools_admin_update ON schools FOR UPDATE
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());

CREATE POLICY memberships_read_scope ON school_memberships FOR SELECT
  USING (user_id=current_app_user_id() OR has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin());
CREATE POLICY memberships_admin_manage ON school_memberships FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());

CREATE POLICY student_records_read ON student_records FOR SELECT
  USING (
    is_platform_admin()
    OR EXISTS (
      SELECT 1 FROM school_memberships m
      WHERE m.membership_id=student_records.membership_id
        AND (m.user_id=current_app_user_id()
          OR has_school_role(m.school_id,ARRAY['school_admin','supervisor']::school_member_role[]))
    )
    OR is_teacher_assigned_to_student(student_records.student_id,student_records.school_id)
  );
CREATE POLICY student_records_admin_manage ON student_records FOR ALL
  USING (EXISTS (SELECT 1 FROM school_memberships m WHERE m.membership_id=student_records.membership_id
    AND has_school_role(m.school_id,ARRAY['school_admin']::school_member_role[])) OR is_platform_admin())
  WITH CHECK (EXISTS (SELECT 1 FROM school_memberships m WHERE m.membership_id=student_records.membership_id
    AND has_school_role(m.school_id,ARRAY['school_admin']::school_member_role[])) OR is_platform_admin());

CREATE POLICY teacher_records_read ON teacher_records FOR SELECT
  USING (EXISTS (SELECT 1 FROM school_memberships m WHERE m.membership_id=teacher_records.membership_id
    AND (m.user_id=current_app_user_id() OR has_school_role(m.school_id,ARRAY['school_admin','supervisor']::school_member_role[])))
    OR is_platform_admin());
CREATE POLICY teacher_records_admin_manage ON teacher_records FOR ALL
  USING (EXISTS (SELECT 1 FROM school_memberships m WHERE m.membership_id=teacher_records.membership_id
    AND has_school_role(m.school_id,ARRAY['school_admin']::school_member_role[])) OR is_platform_admin())
  WITH CHECK (EXISTS (SELECT 1 FROM school_memberships m WHERE m.membership_id=teacher_records.membership_id
    AND has_school_role(m.school_id,ARRAY['school_admin']::school_member_role[])) OR is_platform_admin());

CREATE POLICY join_requests_read ON school_join_requests FOR SELECT
  USING (user_id=current_app_user_id() OR has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());
CREATE POLICY join_requests_create ON school_join_requests FOR INSERT
  WITH CHECK (user_id=current_app_user_id() AND EXISTS(SELECT 1 FROM schools s WHERE s.school_id=school_id AND s.state='active'));
CREATE POLICY join_requests_admin_review ON school_join_requests FOR UPDATE
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());

-- Generic tenant policies for school-scoped academic and content tables.
CREATE POLICY academic_years_scope ON academic_years FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor','teacher','student']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());
CREATE POLICY classes_scope ON school_classes FOR ALL
  USING (is_school_member(school_id) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());
CREATE POLICY class_subjects_scope ON class_subjects FOR ALL
  USING (is_school_member(school_id) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());
CREATE POLICY teacher_assignments_scope ON teacher_assignments FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor','teacher']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin());
CREATE POLICY enrollments_scope ON student_class_enrollments FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor','teacher']::school_member_role[]) OR is_platform_admin()
    OR EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=student_class_enrollments.student_id AND sm.user_id=current_app_user_id()));
CREATE POLICY enrollments_admin_manage ON student_class_enrollments FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());

CREATE POLICY library_read ON school_library_items FOR SELECT
  USING (state='published' AND is_school_member(school_id) OR has_school_role(school_id,ARRAY['school_admin','teacher']::school_member_role[]) OR is_platform_admin());
CREATE POLICY library_manage ON school_library_items FOR INSERT
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin','teacher']::school_member_role[]) OR is_platform_admin());
CREATE POLICY library_update ON school_library_items FOR UPDATE
  USING (has_school_role(school_id,ARRAY['school_admin','teacher']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin','teacher']::school_member_role[]) OR is_platform_admin());

CREATE POLICY materials_read ON teacher_materials FOR SELECT
  USING (state='published' AND is_school_member(school_id)
    OR has_school_role(school_id,ARRAY['school_admin','teacher']::school_member_role[]) OR is_platform_admin());
CREATE POLICY materials_teacher_manage ON teacher_materials FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR
    (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      WHERE tr.teacher_id=teacher_materials.teacher_id AND sm.user_id=current_app_user_id() AND sm.school_id=teacher_materials.school_id))
    OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR
    (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      WHERE tr.teacher_id=teacher_materials.teacher_id AND sm.user_id=current_app_user_id() AND sm.school_id=teacher_materials.school_id))
    OR is_platform_admin());
CREATE POLICY publications_scope ON material_publications FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin()
    OR (student_id IS NOT NULL AND EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=material_publications.student_id AND sm.user_id=current_app_user_id() AND sm.state='active'))
    OR (class_id IS NOT NULL AND EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      JOIN student_class_enrollments sce ON sce.student_id=sr.student_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active' AND sce.class_id=material_publications.class_id AND sce.active))
    OR (group_id IS NOT NULL AND EXISTS(SELECT 1 FROM study_group_members gm JOIN student_records sr ON sr.student_id=gm.student_id
      JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE gm.group_id=material_publications.group_id AND gm.student_id=sr.student_id
        AND sm.user_id=current_app_user_id() AND sm.state='active')));
CREATE POLICY publications_manage ON material_publications FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR EXISTS(SELECT 1 FROM teacher_materials tm JOIN teacher_records tr ON tr.teacher_id=tm.teacher_id
      JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      WHERE tm.material_id=material_publications.material_id AND tm.school_id=material_publications.school_id
        AND sm.user_id=current_app_user_id() AND sm.state='active'))
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR EXISTS(SELECT 1 FROM teacher_materials tm JOIN teacher_records tr ON tr.teacher_id=tm.teacher_id
      JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      WHERE tm.material_id=material_publications.material_id AND tm.school_id=material_publications.school_id
        AND sm.user_id=current_app_user_id() AND sm.state='active'));

ALTER TABLE study_group_members ENABLE ROW LEVEL SECURITY;
CREATE POLICY groups_read ON study_groups FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor','teacher']::school_member_role[])
    OR is_platform_admin()
    OR EXISTS(SELECT 1 FROM study_group_members gm JOIN student_records sr ON sr.student_id=gm.student_id
      JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE gm.group_id=study_groups.group_id AND gm.school_id=study_groups.school_id
        AND sm.user_id=current_app_user_id() AND sm.state='active'));
CREATE POLICY group_members_read ON study_group_members FOR SELECT
  USING (EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=study_group_members.student_id AND sm.user_id=current_app_user_id() AND sm.state='active')
    OR has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin());
CREATE POLICY group_members_manage ON study_group_members FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      JOIN student_class_enrollments sce ON sce.class_id=cs.class_id AND sce.student_id=study_group_members.student_id
      WHERE tr.school_id=study_group_members.school_id AND sm.user_id=current_app_user_id()
        AND ta.active AND sce.active)))
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      JOIN student_class_enrollments sce ON sce.class_id=cs.class_id AND sce.student_id=study_group_members.student_id
      WHERE tr.school_id=study_group_members.school_id AND sm.user_id=current_app_user_id()
        AND ta.active AND sce.active)));
CREATE POLICY groups_manage ON study_groups FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND created_by=current_app_user_id()))
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND created_by=current_app_user_id()));
CREATE POLICY assignments_read ON assignments FOR SELECT
  USING (
    has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[])
    OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['student']::school_member_role[]) AND (
      (class_id IS NOT NULL AND EXISTS(
        SELECT 1 FROM student_records sr JOIN student_class_enrollments sce ON sce.student_id=sr.student_id
        WHERE sr.school_id=assignments.school_id AND sr.student_id IN (
          SELECT sr2.student_id FROM student_records sr2 JOIN school_memberships sm ON sm.membership_id=sr2.membership_id
          WHERE sm.user_id=current_app_user_id() AND sm.state='active')
          AND sce.class_id=assignments.class_id AND sce.active))
      OR (group_id IS NOT NULL AND EXISTS(
        SELECT 1 FROM study_group_members gm JOIN student_records sr ON sr.student_id=gm.student_id
        JOIN school_memberships sm ON sm.membership_id=sr.membership_id
        WHERE gm.group_id=assignments.group_id AND gm.school_id=assignments.school_id
          AND sm.user_id=current_app_user_id() AND sm.state='active'))
    ))
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE tr.school_id=assignments.school_id AND sm.user_id=current_app_user_id()
        AND ta.active AND ((assignments.class_id IS NOT NULL AND cs.class_id=assignments.class_id)
          OR (assignments.group_id IS NOT NULL AND EXISTS(
            SELECT 1 FROM study_group_members gm JOIN student_class_enrollments sce ON sce.student_id=gm.student_id
            WHERE gm.group_id=assignments.group_id AND sce.class_id=cs.class_id AND sce.active))))
  ));
CREATE POLICY assignments_teacher_manage ON assignments FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE tr.teacher_id=assignments.teacher_id AND tr.school_id=assignments.school_id
        AND sm.user_id=current_app_user_id() AND sm.state='active' AND ta.school_id=assignments.school_id
        AND ta.active AND ((assignments.class_id IS NOT NULL AND cs.class_id=assignments.class_id)
          OR (assignments.group_id IS NOT NULL AND EXISTS(
            SELECT 1 FROM study_group_members gm JOIN student_class_enrollments sce
              ON sce.student_id=gm.student_id AND sce.school_id=gm.school_id
            WHERE gm.group_id=assignments.group_id AND gm.school_id=assignments.school_id
              AND sce.class_id=cs.class_id AND sce.active))))))
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE tr.teacher_id=assignments.teacher_id AND tr.school_id=assignments.school_id
        AND sm.user_id=current_app_user_id() AND sm.state='active' AND ta.school_id=assignments.school_id
        AND ta.active AND ((assignments.class_id IS NOT NULL AND cs.class_id=assignments.class_id)
          OR (assignments.group_id IS NOT NULL AND EXISTS(
            SELECT 1 FROM study_group_members gm JOIN student_class_enrollments sce
              ON sce.student_id=gm.student_id AND sce.school_id=gm.school_id
            WHERE gm.group_id=assignments.group_id AND gm.school_id=assignments.school_id
              AND sce.class_id=cs.class_id AND sce.active))))));

-- Submissions are visible to the submitting student and the assigned teacher/admin.
ALTER TABLE assignment_submissions ENABLE ROW LEVEL SECURITY;
CREATE POLICY submissions_read ON assignment_submissions FOR SELECT
  USING (EXISTS(SELECT 1 FROM assignments a WHERE a.assignment_id=assignment_submissions.assignment_id
    AND (has_school_role(a.school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin()
      OR (has_school_role(a.school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
        SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
        JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
        JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
        WHERE tr.teacher_id=a.teacher_id AND tr.school_id=a.school_id
          AND sm.user_id=current_app_user_id() AND sm.state='active' AND ta.active
          AND ((a.class_id IS NOT NULL AND cs.class_id=a.class_id)
            OR (a.group_id IS NOT NULL AND EXISTS(
              SELECT 1 FROM study_group_members gm JOIN student_class_enrollments sce
                ON sce.student_id=gm.student_id AND sce.school_id=gm.school_id
              WHERE gm.group_id=a.group_id AND gm.school_id=a.school_id
                AND sce.class_id=cs.class_id AND sce.active)))))))
    OR EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=assignment_submissions.student_id AND sm.user_id=current_app_user_id() AND sm.state='active'));
CREATE POLICY submissions_student_create ON assignment_submissions FOR INSERT
  WITH CHECK (EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
    JOIN assignments a ON a.assignment_id=assignment_submissions.assignment_id
    WHERE sr.student_id=assignment_submissions.student_id AND sr.school_id=a.school_id
      AND sm.user_id=current_app_user_id() AND sm.state='active'
      AND ((a.class_id IS NOT NULL AND EXISTS(SELECT 1 FROM student_class_enrollments sce
        WHERE sce.student_id=sr.student_id AND sce.class_id=a.class_id AND sce.school_id=a.school_id AND sce.active))
        OR (a.group_id IS NOT NULL AND EXISTS(SELECT 1 FROM study_group_members gm
          WHERE gm.student_id=sr.student_id AND gm.group_id=a.group_id)))));
CREATE POLICY submissions_teacher_review ON assignment_submissions FOR UPDATE
  USING (
    is_platform_admin()
    OR EXISTS (
      SELECT 1 FROM assignments a
      WHERE a.assignment_id=assignment_submissions.assignment_id
        AND has_school_role(a.school_id,ARRAY['school_admin']::school_member_role[])
    )
    OR EXISTS (
      SELECT 1
      FROM assignments a
      JOIN teacher_records tr ON tr.teacher_id=a.teacher_id AND tr.school_id=a.school_id
      JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id AND ta.school_id=tr.school_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id AND cs.school_id=ta.school_id
      WHERE a.assignment_id=assignment_submissions.assignment_id
        AND has_school_role(a.school_id,ARRAY['teacher']::school_member_role[])
        AND sm.user_id=current_app_user_id() AND sm.state='active'
        AND ta.active
        AND (
          (a.class_id IS NOT NULL AND cs.class_id=a.class_id)
          OR (a.group_id IS NOT NULL AND EXISTS (
            SELECT 1
            FROM study_group_members gm
            JOIN student_class_enrollments sce
              ON sce.student_id=gm.student_id AND sce.school_id=gm.school_id
            WHERE gm.group_id=a.group_id AND gm.school_id=a.school_id
              AND sce.class_id=cs.class_id AND sce.active
          ))
        )
    )
  )
  WITH CHECK (
    is_platform_admin()
    OR EXISTS (
      SELECT 1 FROM assignments a
      WHERE a.assignment_id=assignment_submissions.assignment_id
        AND has_school_role(a.school_id,ARRAY['school_admin']::school_member_role[])
    )
    OR EXISTS (
      SELECT 1
      FROM assignments a
      JOIN teacher_records tr ON tr.teacher_id=a.teacher_id AND tr.school_id=a.school_id
      JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id AND ta.school_id=tr.school_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id AND cs.school_id=ta.school_id
      WHERE a.assignment_id=assignment_submissions.assignment_id
        AND has_school_role(a.school_id,ARRAY['teacher']::school_member_role[])
        AND sm.user_id=current_app_user_id() AND sm.state='active'
        AND ta.active
        AND (
          (a.class_id IS NOT NULL AND cs.class_id=a.class_id)
          OR (a.group_id IS NOT NULL AND EXISTS (
            SELECT 1
            FROM study_group_members gm
            JOIN student_class_enrollments sce
              ON sce.student_id=gm.student_id AND sce.school_id=gm.school_id
            WHERE gm.group_id=a.group_id AND gm.school_id=a.school_id
              AND sce.class_id=cs.class_id AND sce.active
          ))
        )
    )
  );

-- Conversation membership gates message access.
ALTER TABLE conversations ENABLE ROW LEVEL SECURITY;
ALTER TABLE conversation_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE message_attachments ENABLE ROW LEVEL SECURITY;
CREATE POLICY conversations_member_read ON conversations FOR SELECT
  USING (EXISTS(SELECT 1 FROM conversation_members cm WHERE cm.conversation_id=conversations.conversation_id
    AND cm.user_id=current_app_user_id() AND cm.left_at IS NULL) OR is_platform_admin());
CREATE POLICY conversations_admin_create ON conversations FOR INSERT
  WITH CHECK (is_school_member(school_id) AND created_by=current_app_user_id());
CREATE POLICY conversation_members_read ON conversation_members FOR SELECT
  USING (user_id=current_app_user_id() OR EXISTS(SELECT 1 FROM conversations c
    WHERE c.conversation_id=conversation_members.conversation_id AND has_school_role(c.school_id,ARRAY['school_admin']::school_member_role[])));
-- Only the conversation creator or a school administrator may add members.
-- Every target must already be an active member of the same school.
CREATE POLICY conversation_members_manage ON conversation_members FOR INSERT
  WITH CHECK (EXISTS(SELECT 1 FROM conversations c
    JOIN school_memberships target_membership
      ON target_membership.school_id=c.school_id
     AND target_membership.user_id=conversation_members.user_id
     AND target_membership.state='active'
    WHERE c.conversation_id=conversation_members.conversation_id
      AND (c.created_by=current_app_user_id()
        OR has_school_role(c.school_id,ARRAY['school_admin']::school_member_role[]))));
CREATE POLICY messages_member_read ON messages FOR SELECT
  USING (EXISTS(SELECT 1 FROM conversation_members cm WHERE cm.conversation_id=messages.conversation_id
    AND cm.user_id=current_app_user_id() AND cm.left_at IS NULL) OR is_platform_admin());
CREATE POLICY messages_member_send ON messages FOR INSERT
  WITH CHECK (sender_id=current_app_user_id() AND EXISTS(SELECT 1 FROM conversation_members cm
    WHERE cm.conversation_id=messages.conversation_id AND cm.user_id=current_app_user_id() AND cm.left_at IS NULL));
CREATE POLICY attachments_member_read ON message_attachments FOR SELECT
  USING (EXISTS(SELECT 1 FROM messages msg JOIN conversation_members cm ON cm.conversation_id=msg.conversation_id
    WHERE msg.message_id=message_attachments.message_id AND cm.user_id=current_app_user_id() AND cm.left_at IS NULL));
CREATE POLICY attachments_member_create ON message_attachments FOR INSERT
  WITH CHECK (EXISTS(SELECT 1 FROM messages msg JOIN conversation_members cm ON cm.conversation_id=msg.conversation_id
    WHERE msg.message_id=message_attachments.message_id AND cm.user_id=current_app_user_id() AND cm.left_at IS NULL
      AND msg.sender_id=current_app_user_id()));

CREATE POLICY lesson_views_teacher_read ON lesson_view_events FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR
    EXISTS(SELECT 1 FROM teacher_assignments ta JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      JOIN student_class_enrollments sce ON sce.class_id=cs.class_id
      WHERE ta.school_id=lesson_view_events.school_id AND sce.student_id=lesson_view_events.student_id
        AND ta.active AND has_school_role(ta.school_id,ARRAY['teacher']::school_member_role[]))
    OR EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=lesson_view_events.student_id AND sm.user_id=current_app_user_id())
    OR is_platform_admin());
CREATE POLICY lesson_views_student_create ON lesson_view_events FOR INSERT
  WITH CHECK (EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
    WHERE sr.student_id=lesson_view_events.student_id AND sm.user_id=current_app_user_id() AND sm.school_id=lesson_view_events.school_id));

CREATE POLICY schedules_read ON class_schedules FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['student']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      JOIN student_class_enrollments sce ON sce.student_id=sr.student_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active'
        AND sr.school_id=class_schedules.school_id AND sce.school_id=class_schedules.school_id
        AND sce.class_id=class_schedules.class_id AND sce.active))
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active'
        AND tr.school_id=class_schedules.school_id AND ta.school_id=class_schedules.school_id
        AND ta.assignment_id=class_schedules.teacher_assignment_id AND ta.active))
  );
CREATE POLICY schedules_admin_manage ON class_schedules FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin())
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin());
CREATE POLICY attendance_read ON attendance_records FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR
    (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active' AND ta.active
        AND tr.school_id=attendance_records.school_id AND cs.class_id=attendance_records.class_id))
    OR EXISTS(SELECT 1 FROM student_records sr JOIN school_memberships sm ON sm.membership_id=sr.membership_id
      WHERE sr.student_id=attendance_records.student_id AND sm.user_id=current_app_user_id())
    OR is_platform_admin());
CREATE POLICY attendance_staff_manage ON attendance_records FOR ALL
  USING (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active' AND tr.school_id=attendance_records.school_id
        AND ta.school_id=attendance_records.school_id AND ta.active AND cs.class_id=attendance_records.class_id)))
  WITH CHECK (has_school_role(school_id,ARRAY['school_admin','supervisor']::school_member_role[]) OR is_platform_admin()
    OR (has_school_role(school_id,ARRAY['teacher']::school_member_role[]) AND EXISTS(
      SELECT 1 FROM teacher_records tr JOIN school_memberships sm ON sm.membership_id=tr.membership_id
      JOIN teacher_assignments ta ON ta.teacher_id=tr.teacher_id
      JOIN class_subjects cs ON cs.class_subject_id=ta.class_subject_id
      WHERE sm.user_id=current_app_user_id() AND sm.state='active' AND tr.school_id=attendance_records.school_id
        AND ta.school_id=attendance_records.school_id AND ta.active AND cs.class_id=attendance_records.class_id)));

CREATE POLICY notifications_recipient_read ON notifications FOR SELECT
  USING (recipient_user_id=current_app_user_id() OR is_platform_admin());
CREATE POLICY notifications_recipient_update ON notifications FOR UPDATE
  USING (recipient_user_id=current_app_user_id() OR is_platform_admin())
  WITH CHECK (recipient_user_id=current_app_user_id() OR is_platform_admin());
CREATE POLICY audit_admin_read ON school_audit_events FOR SELECT
  USING (has_school_role(school_id,ARRAY['school_admin']::school_member_role[]) OR is_platform_admin());
CREATE POLICY audit_admin_insert ON school_audit_events FOR INSERT
  WITH CHECK (actor_user_id=current_app_user_id() AND is_school_member(school_id));

-- Public curriculum catalogue is readable; writes are restricted to platform administrators.
ALTER TABLE curriculum_regions ENABLE ROW LEVEL SECURITY;
ALTER TABLE curricula ENABLE ROW LEVEL SECURITY;
ALTER TABLE education_stages ENABLE ROW LEVEL SECURITY;
ALTER TABLE grade_levels ENABLE ROW LEVEL SECURITY;
ALTER TABLE subjects ENABLE ROW LEVEL SECURITY;
ALTER TABLE curriculum_subjects ENABLE ROW LEVEL SECURITY;
CREATE POLICY curriculum_regions_read ON curriculum_regions FOR SELECT USING (true);
CREATE POLICY curricula_read ON curricula FOR SELECT USING (state='published' OR is_platform_admin());
CREATE POLICY stages_read ON education_stages FOR SELECT USING (EXISTS(SELECT 1 FROM curricula c WHERE c.curriculum_id=education_stages.curriculum_id AND c.state='published') OR is_platform_admin());
CREATE POLICY grades_read ON grade_levels FOR SELECT USING (EXISTS(SELECT 1 FROM education_stages es JOIN curricula c ON c.curriculum_id=es.curriculum_id WHERE es.stage_id=grade_levels.stage_id AND c.state='published') OR is_platform_admin());
CREATE POLICY subjects_read ON subjects FOR SELECT USING (active OR is_platform_admin());
CREATE POLICY curriculum_subjects_read ON curriculum_subjects FOR SELECT USING (true);

-- Published central book catalogue is readable by signed-in users; only platform admins publish it.
ALTER TABLE books ENABLE ROW LEVEL SECURITY;
ALTER TABLE book_versions ENABLE ROW LEVEL SECURITY;
ALTER TABLE book_lessons ENABLE ROW LEVEL SECURITY;
ALTER TABLE lesson_assets ENABLE ROW LEVEL SECURITY;
CREATE POLICY books_read_published ON books FOR SELECT USING (state='published' OR is_platform_admin());
CREATE POLICY book_versions_read_published ON book_versions FOR SELECT USING (state='published' OR is_platform_admin());
CREATE POLICY book_lessons_read_published ON book_lessons FOR SELECT USING (state='published' OR is_platform_admin());
CREATE POLICY lesson_assets_read_published ON lesson_assets FOR SELECT USING (state='published' OR is_platform_admin());

-- System roles are not writable from normal application sessions.
ALTER TABLE system_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE user_system_roles ENABLE ROW LEVEL SECURITY;
CREATE POLICY system_roles_platform_read ON system_roles FOR SELECT USING (is_platform_admin());
CREATE POLICY user_system_roles_platform_read ON user_system_roles FOR SELECT USING (is_platform_admin());

-- Prevent a client session from granting itself platform roles through normal table access.
REVOKE ALL ON system_roles, user_system_roles FROM PUBLIC;

COMMIT;

-- IMPORTANT DEPLOYMENT NOTES:
-- 1) The API must set SET LOCAL app.user_id = '<verified UUID>' inside each transaction.
--    Never allow a mobile client to set this value directly or use a shared database credential.
-- 2) Create a non-owner runtime DB role, grant only required table privileges, and keep schema ownership
--    with a separate migration role. RLS is not a substitute for SQL GRANT privileges.
-- 3) Review policies with adversarial tests before production. In particular, assignment target membership,
--    teacher-to-class checks, join-request approval transactions and cross-school foreign-key consistency
--    require API/service validation and dedicated integration tests.
-- 4) No SQL in this file touches the Android Room database or its version/migrations.
