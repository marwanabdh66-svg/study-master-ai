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
    'system_roles','user_system_roles','schools','school_memberships','student_records','teacher_records','school_join_requests',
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

  -- A submission must reference an assignment and student in the same school.
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='assignment_submissions'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%assignment_id%'
      AND pg_get_constraintdef(con.oid) ILIKE '%school_id%'
  ) THEN
    RAISE EXCEPTION 'Submission assignment relationship is not school-scoped';
  END IF;
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='assignment_submissions'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%student_id%'
      AND pg_get_constraintdef(con.oid) ILIKE '%school_id%'
  ) THEN
    RAISE EXCEPTION 'Submission student relationship is not school-scoped';
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint con
    JOIN pg_class src ON src.oid=con.conrelid
    JOIN pg_namespace ns ON ns.oid=src.relnamespace
    WHERE ns.nspname='study_master' AND src.relname='assignment_submissions'
      AND con.contype='f'
      AND pg_get_constraintdef(con.oid) ILIKE '%reviewed_by%'
      AND pg_get_constraintdef(con.oid) ILIKE '%school_id%'
  ) THEN
    RAISE EXCEPTION 'Submission reviewer is not constrained to the same school';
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

  -- Student records must not be visible to every teacher in the school.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='student_records'
      AND policyname='student_records_read'
      AND qual ILIKE '%is_teacher_assigned_to_student%'
  ) THEN
    RAISE EXCEPTION 'Student record reads are not limited to active teachers assigned to the student class';
  END IF;

  -- The assigned-student helper must check enrollments and teacher assignments
  -- behind SECURITY DEFINER to avoid recursive RLS policy evaluation.
  IF NOT EXISTS (
    SELECT 1 FROM pg_proc p
    JOIN pg_namespace n ON n.oid=p.pronamespace
    WHERE n.nspname='study_master'
      AND p.proname='is_teacher_assigned_to_student'
      AND p.prosecdef
      AND pg_get_functiondef(p.oid) ILIKE '%student_class_enrollments%'
      AND pg_get_functiondef(p.oid) ILIKE '%teacher_assignments%'
  ) THEN
    RAISE EXCEPTION 'Assigned-student RLS helper is missing or not SECURITY DEFINER';
  END IF;

  -- Submission reviews require the teacher's active role and active class/group assignment.
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='assignment_submissions'
      AND policyname='submissions_teacher_review'
      AND qual ILIKE '%teacher_assignments%'
      AND qual ILIKE '%class_subjects%'
      AND qual ILIKE '%has_school_role%'
      AND with_check ILIKE '%teacher_assignments%'
      AND with_check ILIKE '%has_school_role%'
  ) THEN
    RAISE EXCEPTION 'Submission review is not limited to active assigned teachers';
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

  -- System role catalog and assignments must be protected by RLS.
  IF EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='user_system_roles'
      AND cmd IN ('INSERT','UPDATE','DELETE','ALL')
  ) THEN
    RAISE EXCEPTION 'Unexpected write policy on user_system_roles; role grants must be platform-controlled';
  END IF;

  -- Conversation policies must use non-recursive SECURITY DEFINER membership helpers.
  IF NOT EXISTS (
    SELECT 1 FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace
    WHERE n.nspname='study_master' AND p.proname='is_active_conversation_member'
      AND p.prosecdef AND pg_get_functiondef(p.oid) ILIKE '%conversation_members%'
  ) OR NOT EXISTS (
    SELECT 1 FROM pg_proc p JOIN pg_namespace n ON n.oid=p.pronamespace
    WHERE n.nspname='study_master' AND p.proname='is_conversation_school_admin'
      AND p.prosecdef AND pg_get_functiondef(p.oid) ILIKE '%school_memberships%'
  ) THEN
    RAISE EXCEPTION 'Non-recursive conversation authorization helpers are missing';
  END IF;
  IF NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='conversations'
      AND policyname='conversations_member_read'
      AND qual ILIKE '%is_active_conversation_member%'
  ) OR NOT EXISTS (
    SELECT 1 FROM pg_policies
    WHERE schemaname='study_master' AND tablename='conversation_members'
      AND policyname='conversation_members_read'
      AND qual ILIKE '%is_conversation_school_admin%'
  ) THEN
    RAISE EXCEPTION 'Conversation read policies do not use the non-recursive helpers';
  END IF;
  IF NOT has_function_privilege('study_master_runtime',
       'study_master.is_active_conversation_member(uuid,uuid)','EXECUTE')
     OR NOT has_function_privilege('study_master_runtime',
       'study_master.is_conversation_school_admin(uuid)','EXECUTE') THEN
    RAISE EXCEPTION 'Runtime role lacks required conversation helper EXECUTE grants';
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
