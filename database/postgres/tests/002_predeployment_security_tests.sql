-- STUDY MASTER AI — pre-deployment schema/security gate
-- PostgreSQL 15+. Run ONLY in a disposable database after 001_main_schema.sql.
-- This file intentionally raises exceptions when required safeguards are absent.
-- It does not create or modify application data.
BEGIN;

DO $$
DECLARE
  missing text;
  tbl text;
BEGIN
  -- Every tenant-sensitive table must have RLS enabled.
  FOREACH tbl IN ARRAY ARRAY[
    'users','schools','school_memberships','student_records','teacher_records','school_join_requests',
    'academic_years','school_classes','class_subjects','teacher_assignments','student_class_enrollments',
    'school_library_items','teacher_materials','material_publications','study_groups','study_group_members',
    'assignments','assignment_submissions','conversations','conversation_members','messages',
    'message_attachments','lesson_view_events','class_schedules','attendance_records',
    'notifications','school_audit_events'
  ] LOOP
    IF NOT EXISTS (
      SELECT 1 FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
      WHERE n.nspname='study_master' AND c.relname=tbl AND c.relrowsecurity
    ) THEN
      RAISE EXCEPTION 'RLS is not enabled on study_master.%', tbl;
    END IF;
  END LOOP;

  -- Do not accidentally introduce prohibited exam/grade subsystems.
  SELECT string_agg(c.relname, ', ') INTO missing
  FROM pg_class c JOIN pg_namespace n ON n.oid=c.relnamespace
  WHERE n.nspname='study_master' AND c.relkind='r'
    AND c.relname ~* '(exam|quiz|grade_result|score|assessment_result)';
  IF missing IS NOT NULL THEN
    RAISE EXCEPTION 'Out-of-scope exam/grade tables found: %', missing;
  END IF;

  -- A pending school join request must not point to an unrelated school class.
  IF NOT EXISTS (
    SELECT 1
    FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='school_join_requests'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%requested_class_id%'
  ) THEN
    RAISE EXCEPTION 'Missing FK for school_join_requests.requested_class_id';
  END IF;

  -- Enforce same-school relationship for teacher assignment.
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='teacher_assignments'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%teacher_id%'
      AND pg_get_constraintdef(con.oid) ILIKE '%school_id%'
  ) THEN
    RAISE EXCEPTION 'Missing composite same-school FK for teacher_assignments.teacher_id';
  END IF;

  -- Students must not receive school-wide group visibility.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='study_groups'
      AND policyname='groups_read' AND qual ILIKE '%study_group_members%'
  ) THEN
    RAISE EXCEPTION 'Study group SELECT policy is not membership-scoped';
  END IF;

  -- Teacher attendance management must be bound to active class assignments.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='attendance_records'
      AND policyname='attendance_staff_manage'
      AND qual ILIKE '%teacher_assignments%' AND qual ILIKE '%class_subjects%'
  ) THEN
    RAISE EXCEPTION 'Attendance teacher policy is not assignment-scoped';
  END IF;

  -- Teacher schedule reads must be limited to assigned schedules.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='class_schedules'
      AND policyname='schedules_read' AND qual ILIKE '%teacher_assignments%'
  ) THEN
    RAISE EXCEPTION 'Schedule read policy is not assignment-scoped';
  END IF;

  -- Conversation members can only be added by the creator or a school admin,
  -- and the target must already be an active member of that same school.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='conversation_members'
      AND policyname='conversation_members_manage'
      AND with_check ILIKE '%target_membership%'
      AND with_check ILIKE '%created_by%'
      AND with_check ILIKE '%school_admin%'
  ) THEN
    RAISE EXCEPTION 'Conversation member insertion is not sufficiently restricted';
  END IF;

  -- Runtime role must not receive blanket DELETE on tenant tables.
  IF EXISTS (
    SELECT 1 FROM information_schema.role_table_grants
    WHERE grantee='study_master_runtime' AND table_schema='study_master'
      AND privilege_type='DELETE'
  ) THEN
    RAISE EXCEPTION 'Runtime role has blanket DELETE privileges';
  END IF;

  -- Teachers may manage only groups they created; school admins retain tenant control.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='study_groups'
      AND policyname='groups_manage'
      AND qual ILIKE '%created_by%' AND with_check ILIKE '%created_by%'
  ) THEN
    RAISE EXCEPTION 'Teacher group management is not creator-scoped';
  END IF;

  -- Teachers may publish only their own teacher materials.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='material_publications'
      AND policyname='publications_manage'
      AND qual ILIKE '%teacher_materials%' AND with_check ILIKE '%teacher_materials%'
  ) THEN
    RAISE EXCEPTION 'Teacher publication management is not material-owner-scoped';
  END IF;

  -- Teacher submission visibility must follow active class/group assignment.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='assignment_submissions'
      AND policyname='submissions_read'
      AND qual ILIKE '%teacher_assignments%' AND qual ILIKE '%class_subjects%'
  ) THEN
    RAISE EXCEPTION 'Submission visibility is not limited to assigned teachers';
  END IF;

  -- A schedule must reference a teacher assignment for its exact class subject,
  -- and the class must belong to the referenced academic year.
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='class_schedules'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%teacher_assignment_id%'
      AND pg_get_constraintdef(con.oid) ILIKE '%class_subject_id%'
      AND pg_get_constraintdef(con.oid) ILIKE '%school_id%'
  ) THEN
    RAISE EXCEPTION 'Schedule teacher assignment is not constrained to its class subject and school';
  END IF;

  -- Review policy must not accept an unconditional WITH CHECK.
  IF EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master'
      AND tablename='assignment_submissions'
      AND policyname='submissions_teacher_review'
      AND (with_check IS NULL OR regexp_replace(lower(with_check), '[()[:space:]]', '', 'g')='true')
  ) THEN
    RAISE EXCEPTION 'Unsafe unconditional WITH CHECK on submissions_teacher_review';
  END IF;

  -- These tables must have policies that scope student reads beyond school membership.
  FOREACH tbl IN ARRAY ARRAY['class_schedules','assignments','material_publications'] LOOP
    IF NOT EXISTS (
      SELECT 1 FROM pg_policies
      WHERE schemaname='study_master' AND tablename=tbl AND cmd='SELECT'
        AND (qual ILIKE '%student_class_enrollments%' OR qual ILIKE '%study_group_members%'
             OR qual ILIKE '%student_id%')
    ) THEN
      RAISE EXCEPTION 'No visible student-targeting SELECT policy found for %', tbl;
    END IF;
  END LOOP;
END $$;


-- Runtime privilege boundaries: identity and platform-role fields are not writable.
DO $$
BEGIN
  IF has_table_privilege('study_master_runtime','study_master.user_system_roles','INSERT')
     OR has_table_privilege('study_master_runtime','study_master.user_system_roles','UPDATE')
     OR has_table_privilege('study_master_runtime','study_master.user_system_roles','DELETE')
     OR has_table_privilege('study_master_runtime','study_master.system_roles','INSERT')
     OR has_table_privilege('study_master_runtime','study_master.system_roles','UPDATE')
     OR has_table_privilege('study_master_runtime','study_master.system_roles','DELETE') THEN
    RAISE EXCEPTION 'Runtime role can mutate platform role tables';
  END IF;

  IF NOT has_column_privilege('study_master_runtime','study_master.assignment_submissions','teacher_feedback','UPDATE')
     OR NOT has_column_privilege('study_master_runtime','study_master.assignment_submissions','reviewed_by','UPDATE') THEN
    RAISE EXCEPTION 'Runtime role is missing intended submission review column grants';
  END IF;

  IF has_column_privilege('study_master_runtime','study_master.users','auth_subject','UPDATE')
     OR has_column_privilege('study_master_runtime','study_master.users','state','UPDATE') THEN
    RAISE EXCEPTION 'Runtime role can rewrite protected user identity or account state';
  END IF;

  IF has_column_privilege('study_master_runtime','study_master.assignment_submissions','student_id','UPDATE')
     OR has_column_privilege('study_master_runtime','study_master.assignment_submissions','assignment_id','UPDATE')
     OR has_column_privilege('study_master_runtime','study_master.assignment_submissions','response_text','UPDATE')
     OR has_column_privilege('study_master_runtime','study_master.assignment_submissions','storage_key','UPDATE') THEN
    RAISE EXCEPTION 'Runtime role can rewrite protected submission identity/content fields';
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='messages'
      AND policyname='messages_member_send' AND cmd='INSERT'
      AND with_check ILIKE '%sender_id%' AND with_check ILIKE '%conversation_members%'
  ) THEN
    RAISE EXCEPTION 'Message creation is not restricted to the authenticated conversation member';
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='messages'
      AND policyname='messages_member_read' AND cmd='SELECT'
      AND qual ILIKE '%conversation_members%'
  ) THEN
    RAISE EXCEPTION 'Message reads are not restricted to conversation membership';
  END IF;

  IF EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='user_system_roles'
      AND cmd IN ('INSERT','UPDATE','DELETE','ALL')
  ) THEN
    RAISE EXCEPTION 'Client-facing write policy exists for user_system_roles';
  END IF;
END $$;


-- Runtime-facing account isolation and tenant isolation checks.
INSERT INTO study_master.users(user_id,auth_subject,display_name,state)
VALUES
 ('10000000-0000-0000-0000-000000000001','security-test-user-a','Security Test A','active'),
 ('10000000-0000-0000-0000-000000000002','security-test-user-b','Security Test B','active'),
 ('10000000-0000-0000-0000-000000000003','security-test-user-suspended','Security Test Suspended','suspended');
INSERT INTO study_master.schools(school_id,slug,name,school_type,governorate)
VALUES
 ('20000000-0000-0000-0000-000000000001','security-school-a','Security School A','government','Sana''a'),
 ('20000000-0000-0000-0000-000000000002','security-school-b','Security School B','government','Aden');
INSERT INTO study_master.schools(school_id,slug,name,school_type,governorate)
VALUES ('20000000-0000-0000-0000-000000000003','security-school-c','Security School C','government','Taiz');
INSERT INTO study_master.school_memberships(membership_id,school_id,user_id,role,state,joined_at)
VALUES
 ('30000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','student','active',now()),
 ('30000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','student','active',now()),
 ('30000000-0000-0000-0000-000000000003','20000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000003','school_admin','active',now());
INSERT INTO study_master.student_records(student_id,membership_id,school_id)
VALUES
 ('40000000-0000-0000-0000-000000000001','30000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001'),
 ('40000000-0000-0000-0000-000000000002','30000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000002');
INSERT INTO study_master.system_roles(role_key,title)
VALUES ('platform_admin','Platform Administrator')
ON CONFLICT(role_key) DO NOTHING;
INSERT INTO study_master.user_system_roles(user_id,role_id)
SELECT '10000000-0000-0000-0000-000000000003',role_id
FROM study_master.system_roles WHERE role_key='platform_admin'
ON CONFLICT DO NOTHING;
SET LOCAL ROLE study_master_runtime;
SELECT set_config('app.user_id','10000000-0000-0000-0000-000000000001',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.users) <> 1 THEN
    RAISE EXCEPTION 'User A can read another user profile';
  END IF;
  IF (SELECT count(*) FROM study_master.school_memberships) <> 1 THEN
    RAISE EXCEPTION 'User A can read another school membership';
  END IF;
  IF (SELECT count(*) FROM study_master.student_records) <> 1 THEN
    RAISE EXCEPTION 'User A can read another school student record';
  END IF;
  IF study_master.has_school_role('20000000-0000-0000-0000-000000000002',
      ARRAY['school_admin']::study_master.school_member_role[]) THEN
    RAISE EXCEPTION 'User A has an administrative role in School B';
  END IF;
  IF study_master.is_platform_admin() THEN
    RAISE EXCEPTION 'User A unexpectedly has platform administrator access';
  END IF;
END $$;
DO $$
BEGIN
  BEGIN
    INSERT INTO study_master.users(user_id,auth_subject,display_name,state)
    VALUES ('10000000-0000-0000-0000-000000000004','security-test-user-forged','Forged User','active');
    RAISE EXCEPTION 'User A inserted a profile for another user';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
END $$;
UPDATE study_master.users SET display_name='Security Test A Updated'
WHERE user_id='10000000-0000-0000-0000-000000000001';
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM study_master.users
    WHERE user_id='10000000-0000-0000-0000-000000000001'
      AND display_name='Security Test A Updated') THEN
    RAISE EXCEPTION 'User A cannot update own permitted profile field';
  END IF;
END $$;
SELECT set_config('app.user_id','10000000-0000-0000-0000-000000000003',true);
DO $$
BEGIN
  IF study_master.is_school_member('20000000-0000-0000-0000-000000000003') THEN
    RAISE EXCEPTION 'Suspended user is treated as an active school member';
  END IF;
  IF study_master.has_school_role('20000000-0000-0000-0000-000000000003',
      ARRAY['school_admin']::study_master.school_member_role[]) THEN
    RAISE EXCEPTION 'Suspended user retains school administrator role';
  END IF;
  IF study_master.is_platform_admin() THEN
    RAISE EXCEPTION 'Suspended user retains platform administrator role';
  END IF;
END $$;
RESET ROLE;

ROLLBACK;

-- Manual integration test plan (requires two schools, two students, two teachers,
-- an admin, classes, group, assignments, and a non-owner runtime role):
-- 1. Student A cannot SELECT schedules/assignments/publications for Student B's class.
-- 2. Student A cannot read or submit to an assignment not targeting their class/group.
-- 3. Teacher A cannot manage attendance or review submissions outside assigned classes.
-- 4. Teacher A cannot insert teacher_materials with a teacher_id from School B.
-- 5. A School A admin cannot SELECT or mutate School B memberships, classes, messages, or audit rows.
-- 6. A member cannot add arbitrary users to a conversation they do not administer.
-- 7. A student cannot alter reviewed_by, teacher_feedback, or assignment/student identity in a submission.
-- 8. A normal runtime role cannot grant platform roles, disable RLS, create objects, or call privileged functions.
-- 9. Missing/invalid app.user_id yields no tenant data; the API sets it transaction-locally only.
-- 10. Cross-school composite FK violations are rejected for every tenant-owned relationship.
