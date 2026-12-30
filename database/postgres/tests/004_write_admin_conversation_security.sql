-- STUDY MASTER AI — write isolation, school-admin and conversation authorization tests.
-- PostgreSQL 15+. Run after 001_main_schema.sql and 002_roles_and_grants.sql.
-- All fixtures and permitted test writes are rolled back.

BEGIN;

INSERT INTO study_master.users (user_id,auth_subject,display_name,state) VALUES
('10000000-0000-4000-8000-000000000001','isolation-student-a','Student A','active'),
('10000000-0000-4000-8000-000000000002','isolation-teacher-a','Teacher A','active'),
('20000000-0000-4000-8000-000000000001','isolation-student-b','Student B','active'),
('20000000-0000-4000-8000-000000000002','isolation-teacher-b','Teacher B','active'),
('30000000-0000-4000-8000-000000000001','isolation-admin-a','School Admin A','active'),
('30000000-0000-4000-8000-000000000002','isolation-extra-a','Extra Member A','active');

INSERT INTO study_master.schools (school_id,slug,name,school_type,governorate) VALUES
('a0000000-0000-4000-8000-000000000001','write-test-school-a','Write Test School A','government','Amanat Alasimah'),
('b0000000-0000-4000-8000-000000000001','write-test-school-b','Write Test School B','government','Aden');

INSERT INTO study_master.school_memberships
  (membership_id,school_id,user_id,role,state,joined_at) VALUES
('a1000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000001','student','active',now()),
('a1000000-0000-4000-8000-000000000002','a0000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002','teacher','active',now()),
('b1000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000001','student','active',now()),
('b1000000-0000-4000-8000-000000000002','b0000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000002','teacher','active',now()),
('c1000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','30000000-0000-4000-8000-000000000001','school_admin','active',now()),
('c1000000-0000-4000-8000-000000000002','a0000000-0000-4000-8000-000000000001','30000000-0000-4000-8000-000000000002','student','active',now());

INSERT INTO study_master.student_records (student_id,membership_id,school_id,student_code) VALUES
('a2000000-0000-4000-8000-000000000001','a1000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','A-STUDENT'),
('b2000000-0000-4000-8000-000000000001','b1000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','B-STUDENT');

INSERT INTO study_master.teacher_records (teacher_id,membership_id,school_id,staff_code) VALUES
('a3000000-0000-4000-8000-000000000001','a1000000-0000-4000-8000-000000000002','a0000000-0000-4000-8000-000000000001','A-TEACHER'),
('b3000000-0000-4000-8000-000000000001','b1000000-0000-4000-8000-000000000002','b0000000-0000-4000-8000-000000000001','B-TEACHER');

INSERT INTO study_master.academic_years
  (academic_year_id,school_id,label,starts_on,ends_on,state) VALUES
('a4000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','Write Test Year','2026-01-01','2027-12-31','active'),
('b4000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','Write Test Year','2026-01-01','2027-12-31','active');

INSERT INTO study_master.school_classes
  (class_id,school_id,academic_year_id,class_code,display_name) VALUES
('a5000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a4000000-0000-4000-8000-000000000001','A-1','Class A'),
('b5000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b4000000-0000-4000-8000-000000000001','B-1','Class B');

INSERT INTO study_master.subjects (subject_id,subject_code,name_ar) VALUES
('a6000000-0000-4000-8000-000000000001','WRITE-TEST-SUBJECT','مادة اختبار الكتابة');

INSERT INTO study_master.class_subjects (class_subject_id,school_id,class_id,subject_id) VALUES
('a7000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a5000000-0000-4000-8000-000000000001','a6000000-0000-4000-8000-000000000001'),
('b7000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b5000000-0000-4000-8000-000000000001','a6000000-0000-4000-8000-000000000001');

INSERT INTO study_master.teacher_assignments
  (assignment_id,school_id,teacher_id,class_subject_id,starts_on,active) VALUES
('a8000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a3000000-0000-4000-8000-000000000001','a7000000-0000-4000-8000-000000000001',current_date,true),
('b8000000-0000-4000-8000-000000000001','b00000000-0000-4000-8000-000000000001','b3000000-0000-4000-8000-000000000001','b7000000-0000-4000-8000-000000000001',current_date,true);

INSERT INTO study_master.system_roles (role_id,role_key,title) VALUES
('c2000000-0000-4000-8000-000000000001','platform_admin','Platform administrator test role');

INSERT INTO study_master.conversations (conversation_id,school_id,conversation_kind,created_by) VALUES
('c3000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','group','10000000-0000-4000-8000-000000000002');

INSERT INTO study_master.conversation_members (conversation_id,user_id) VALUES
('c3000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000001'),
('c3000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002');

INSERT INTO study_master.messages (message_id,conversation_id,sender_id,body) VALUES
('c4000000-0000-4000-8000-000000000001','c3000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002','Seeded private conversation message');

INSERT INTO study_master.school_audit_events
  (audit_id,school_id,actor_user_id,action_key,target_type) VALUES
('c5000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','30000000-0000-4000-8000-000000000001','test.school_a','test'),
('c5000000-0000-4000-8000-000000000002','b0000000-0000-4000-8000-000000000002','20000000-0000-4000-8000-000000000002','test.school_b','test');

-- 1. Student A cannot create a message as another user.
SET LOCAL ROLE study_master_runtime;
SELECT set_config('app.user_id','10000000-0000-4000-8000-000000000001',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.messages) <> 1 THEN
    RAISE EXCEPTION 'Conversation member should see the one seeded message';
  END IF;
  BEGIN
    INSERT INTO study_master.messages (conversation_id,sender_id,body)
    VALUES ('c3000000-0000-4000-8000-000000000001',
            '10000000-0000-4000-8000-000000000002','Spoofed sender');
    RAISE EXCEPTION 'A member inserted a message as another user';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
  BEGIN
    INSERT INTO study_master.conversation_members (conversation_id,user_id)
    VALUES ('c3000000-0000-4000-8000-000000000001',
            '30000000-0000-4000-8000-000000000001');
    RAISE EXCEPTION 'A non-creator member added another conversation member';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
END $$;

-- 2. A non-member from School B cannot read School A conversation messages.
SELECT set_config('app.user_id','20000000-0000-4000-8000-000000000001',true);
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM study_master.conversations
             WHERE conversation_id='c3000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'A non-member from School B can see School A conversation';
  END IF;
  IF EXISTS (SELECT 1 FROM study_master.messages
             WHERE message_id='c4000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'A non-member from School B can read School A message';
  END IF;
END $$;

-- 3. Conversation creator cannot add a member from a different school.
SELECT set_config('app.user_id','10000000-0000-4000-8000-000000000002',true);
DO $$
BEGIN
  BEGIN
    INSERT INTO study_master.conversation_members (conversation_id,user_id)
    VALUES ('c3000000-0000-4000-8000-000000000001',
            '20000000-0000-4000-8000-000000000001');
    RAISE EXCEPTION 'Conversation creator added a member from another school';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
END $$;

-- 4. School A admin can read/manage only School A, not School B.
SELECT set_config('app.user_id','30000000-0000-4000-8000-000000000001',true);
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM study_master.school_memberships
             WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'School A admin can read School B memberships';
  END IF;
  IF (SELECT count(*) FROM study_master.school_audit_events) <> 1
     OR EXISTS (SELECT 1 FROM study_master.school_audit_events
                WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'School A admin can read School B audit events';
  END IF;
  IF EXISTS (SELECT 1 FROM study_master.user_system_roles) THEN
    RAISE EXCEPTION 'Non-platform admin can read system role assignments';
  END IF;

  -- School A admin may add a same-school active member to a conversation.
  INSERT INTO study_master.conversation_members (conversation_id,user_id)
  VALUES ('c3000000-0000-4000-8000-000000000001',
          '30000000-0000-4000-8000-000000000001');

  -- School A admin cannot add a member from School B to a School A conversation.
  BEGIN
    INSERT INTO study_master.conversation_members (conversation_id,user_id)
    VALUES ('c3000000-0000-4000-8000-000000000001',
            '20000000-0000-4000-8000-000000000001');
    RAISE EXCEPTION 'School A admin added a School B user to School A conversation';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;

  -- School A admin cannot create a membership in School B.
  BEGIN
    INSERT INTO study_master.school_memberships
      (school_id,user_id,role,state)
    VALUES ('b0000000-0000-4000-8000-000000000001',
            '30000000-0000-4000-8000-000000000001','student','pending');
    RAISE EXCEPTION 'School A admin created a membership in School B';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;

  -- School A admin cannot insert an academic class in School B.
  BEGIN
    INSERT INTO study_master.school_classes
      (class_id,school_id,academic_year_id,class_code,display_name)
    VALUES ('c6000000-0000-4000-8000-000000000001',
            'b0000000-0000-4000-8000-000000000001',
            'b4000000-0000-4000-8000-000000000001','B-ADMIN-INJECT','Forbidden');
    RAISE EXCEPTION 'School A admin created a class in School B';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;

  -- School A admin cannot grant themselves a platform-wide role.
  BEGIN
    INSERT INTO study_master.user_system_roles (user_id,role_id,granted_by)
    VALUES ('30000000-0000-4000-8000-000000000001',
            'c2000000-0000-4000-8000-000000000001',
            '30000000-0000-4000-8000-000000000001');
    RAISE EXCEPTION 'School admin self-assigned platform_admin';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;

  -- School A admin cannot create audit events for School B.
  BEGIN
    INSERT INTO study_master.school_audit_events
      (school_id,actor_user_id,action_key,target_type)
    VALUES ('b0000000-0000-4000-8000-000000000001',
            '30000000-0000-4000-8000-000000000001','forged.audit','test');
    RAISE EXCEPTION 'School A admin inserted an audit event into School B';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
END $$;

-- 5. Teacher A cannot insert a teacher material for Teacher B / School B.
SELECT set_config('app.user_id','10000000-0000-4000-8000-000000000002',true);
DO $$
BEGIN
  BEGIN
    INSERT INTO study_master.teacher_materials
      (school_id,teacher_id,subject_id,title,body,material_kind)
    VALUES ('b0000000-0000-4000-8000-000000000001',
            'b3000000-0000-4000-8000-000000000001',
            'a6000000-0000-4000-8000-000000000001',
            'Cross tenant material','Forbidden','summary');
    RAISE EXCEPTION 'Teacher A inserted material for School B';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;

  -- Teacher A cannot create an assignment for Teacher B in School B.
  BEGIN
    INSERT INTO study_master.assignments
      (school_id,teacher_id,class_id,subject_id,title,instructions,state)
    VALUES ('b0000000-0000-4000-8000-000000000001',
            'b3000000-0000-4000-8000-000000000001',
            'b5000000-0000-4000-8000-000000000001',
            'a6000000-0000-4000-8000-000000000001',
            'Cross tenant assignment','Forbidden','draft');
    RAISE EXCEPTION 'Teacher A inserted assignment for School B';
  EXCEPTION WHEN insufficient_privilege THEN
    NULL;
  END;
END $$;

RESET ROLE;
ROLLBACK;

-- This integration test verifies runtime RLS for write attempts, school-admin
-- boundaries, conversation membership and message sender identity, and platform
-- role self-escalation prevention.
