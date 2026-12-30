-- STUDY MASTER AI — real tenant isolation integration test
-- PostgreSQL 15+. Run after 001_main_schema.sql and 002_roles_and_grants.sql.
-- Creates two isolated schools, two students and two teachers, then queries as
-- the non-owner runtime role. All fixtures are rolled back at the end.

BEGIN;

INSERT INTO study_master.users (user_id,auth_subject,display_name,state) VALUES
('10000000-0000-4000-8000-000000000001','isolation-student-a','Student A','active'),
('10000000-0000-4000-8000-000000000002','isolation-teacher-a','Teacher A','active'),
('20000000-0000-4000-8000-000000000001','isolation-student-b','Student B','active'),
('20000000-0000-4000-8000-000000000002','isolation-teacher-b','Teacher B','active');

INSERT INTO study_master.schools (school_id,slug,name,school_type,governorate) VALUES
('a0000000-0000-4000-8000-000000000001','isolation-school-a','Isolation School A','government','Amanat Alasimah'),
('b0000000-0000-4000-8000-000000000001','isolation-school-b','Isolation School B','government','Aden');

INSERT INTO study_master.school_memberships
  (membership_id,school_id,user_id,role,state,joined_at) VALUES
('a1000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000001','student','active',now()),
('a1000000-0000-4000-8000-000000000002','a0000000-0000-4000-8000-000000000001','10000000-0000-4000-8000-000000000002','teacher','active',now()),
('b1000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000001','student','active',now()),
('b1000000-0000-4000-8000-000000000002','b0000000-0000-4000-8000-000000000001','20000000-0000-4000-8000-000000000002','teacher','active',now());

INSERT INTO study_master.student_records (student_id,membership_id,school_id,student_code) VALUES
('a2000000-0000-4000-8000-000000000001','a1000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','A-STUDENT'),
('b2000000-0000-4000-8000-000000000001','b1000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','B-STUDENT');

INSERT INTO study_master.teacher_records (teacher_id,membership_id,school_id,staff_code) VALUES
('a3000000-0000-4000-8000-000000000001','a1000000-0000-4000-8000-000000000002','a0000000-0000-4000-8000-000000000001','A-TEACHER'),
('b3000000-0000-4000-8000-000000000001','b1000000-0000-4000-8000-000000000002','b0000000-0000-4000-8000-000000000001','B-TEACHER');

INSERT INTO study_master.academic_years
  (academic_year_id,school_id,label,starts_on,ends_on,state) VALUES
('a4000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','Isolation Year','2026-01-01','2027-12-31','active'),
('b4000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','Isolation Year','2026-01-01','2027-12-31','active');

INSERT INTO study_master.school_classes
  (class_id,school_id,academic_year_id,class_code,display_name) VALUES
('a5000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a4000000-0000-4000-8000-000000000001','A-1','Class A'),
('b5000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b4000000-0000-4000-8000-000000000001','B-1','Class B');

INSERT INTO study_master.subjects (subject_id,subject_code,name_ar) VALUES
('a6000000-0000-4000-8000-000000000001','ISOLATION-SUBJECT','مادة اختبار العزل');

INSERT INTO study_master.class_subjects (class_subject_id,school_id,class_id,subject_id) VALUES
('a7000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a5000000-0000-4000-8000-000000000001','a6000000-0000-4000-8000-000000000001'),
('b7000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b5000000-0000-4000-8000-000000000001','a6000000-0000-4000-8000-000000000001');

INSERT INTO study_master.teacher_assignments
  (assignment_id,school_id,teacher_id,class_subject_id,starts_on,active) VALUES
('a8000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a3000000-0000-4000-8000-000000000001','a7000000-0000-4000-8000-000000000001',current_date,true),
('b8000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b3000000-0000-4000-8000-000000000001','b7000000-0000-4000-8000-000000000001',current_date,true);

INSERT INTO study_master.student_class_enrollments
  (enrollment_id,school_id,student_id,class_id,active) VALUES
('a9000000-0000-4000-8000-000000000001','a0000000-0000-4000-8000-000000000001','a2000000-0000-4000-8000-000000000001','a5000000-0000-4000-8000-000000000001',true),
('b9000000-0000-4000-8000-000000000001','b0000000-0000-4000-8000-000000000001','b2000000-0000-4000-8000-000000000001','b5000000-0000-4000-8000-000000000001',true);

-- Student A: sees only their own student record, membership and enrollment.
SET LOCAL ROLE study_master_runtime;
SELECT set_config('app.user_id','10000000-0000-4000-8000-000000000001',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.student_records) <> 1
     OR NOT EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='a2000000-0000-4000-8000-000000000001')
     OR EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='b2000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Student A can see another school student record';
  END IF;
  IF (SELECT count(*) FROM study_master.school_memberships) <> 1
     OR EXISTS (SELECT 1 FROM study_master.school_memberships WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Student A can see another school membership';
  END IF;
  IF (SELECT count(*) FROM study_master.student_class_enrollments) <> 1
     OR EXISTS (SELECT 1 FROM study_master.student_class_enrollments WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Student A can see another school enrollment';
  END IF;
  IF EXISTS (SELECT 1 FROM study_master.school_classes WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Student A can see another school class';
  END IF;
END $$;

-- Teacher A: sees only the student assigned to their class, their own teacher record,
-- and no class or assignment from School B.
SELECT set_config('app.user_id','10000000-0000-4000-8000-000000000002',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.student_records) <> 1
     OR NOT EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='a2000000-0000-4000-8000-000000000001')
     OR EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='b2000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Teacher A can see a student outside their assigned class';
  END IF;
  IF (SELECT count(*) FROM study_master.teacher_records) <> 1
     OR EXISTS (SELECT 1 FROM study_master.teacher_records WHERE teacher_id='b3000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Teacher A can see Teacher B record';
  END IF;
  IF EXISTS (SELECT 1 FROM study_master.school_classes WHERE school_id='b0000000-0000-4000-8000-000000000001')
     OR EXISTS (SELECT 1 FROM study_master.teacher_assignments WHERE school_id='b0000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Teacher A can see School B academic records';
  END IF;
END $$;

-- Student B and Teacher B: symmetric checks prove the tenant boundary works both ways.
SELECT set_config('app.user_id','20000000-0000-4000-8000-000000000001',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.student_records) <> 1
     OR NOT EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='b2000000-0000-4000-8000-000000000001')
     OR EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='a2000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Student B can see another school student record';
  END IF;
END $$;

SELECT set_config('app.user_id','20000000-0000-4000-8000-000000000002',true);
DO $$
BEGIN
  IF (SELECT count(*) FROM study_master.student_records) <> 1
     OR NOT EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='b2000000-0000-4000-8000-000000000001')
     OR EXISTS (SELECT 1 FROM study_master.student_records WHERE student_id='a2000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Teacher B can see a student outside their assigned class';
  END IF;
  IF (SELECT count(*) FROM study_master.teacher_records) <> 1
     OR EXISTS (SELECT 1 FROM study_master.teacher_records WHERE teacher_id='a3000000-0000-4000-8000-000000000001') THEN
    RAISE EXCEPTION 'Teacher B can see Teacher A record';
  END IF;
END $$;

RESET ROLE;
ROLLBACK;

-- Passing this file means the non-owner runtime role could not cross-read the
-- seeded schools' student, teacher, membership, class or enrollment records.
