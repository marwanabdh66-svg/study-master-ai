-- STUDY MASTER AI — database role bootstrap template
-- Run as a cluster/database administrator in a controlled deployment.
-- Roles are NOLOGIN groups; grant study_master_runtime to the API's dedicated login.
-- Never grant this role to mobile clients or end users.
BEGIN;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname='study_master_owner') THEN
    CREATE ROLE study_master_owner NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname='study_master_migrator') THEN
    CREATE ROLE study_master_migrator NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname='study_master_runtime') THEN
    CREATE ROLE study_master_runtime NOLOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;
  END IF;
END $$;

-- Run this file as the designated schema owner/migration administrator.
GRANT USAGE ON SCHEMA study_master TO study_master_runtime;
GRANT SELECT, INSERT ON ALL TABLES IN SCHEMA study_master TO study_master_runtime;
-- Users may update only their own non-security profile fields; account state and auth subject remain protected.
GRANT UPDATE (display_name, email, phone_e164, preferred_language)
  ON study_master.users TO study_master_runtime;
-- Platform role assignment is controlled only by the separate STUDY MASTER AI admin app.
-- Runtime may read role metadata, but cannot grant or revoke platform roles.
REVOKE INSERT, UPDATE, DELETE ON study_master.system_roles, study_master.user_system_roles
  FROM study_master_runtime;
-- DELETE is intentionally not granted globally. Add table-specific DELETE only after
-- an endpoint and its RLS policy have been reviewed and tested.

-- Default-deny writes; explicitly grant only the operations required by API routes.
-- UPDATE is deliberately column-limited on submissions so runtime cannot rewrite
-- assignment_id, student_id, response_text, storage_key, revision_number or submitted_at.
GRANT UPDATE (state, teacher_feedback, reviewed_by, reviewed_at)
  ON study_master.assignment_submissions TO study_master_runtime;
GRANT UPDATE (state, read_at)
  ON study_master.notifications TO study_master_runtime;

-- Runtime must not own objects, alter schema, bypass RLS, create roles, or create databases.
REVOKE CREATE ON SCHEMA study_master FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA study_master FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA study_master FROM PUBLIC;
REVOKE ALL ON ALL FUNCTIONS IN SCHEMA study_master FROM PUBLIC;

-- Functions used by RLS predicates. SECURITY DEFINER functions remain owned by a
-- tightly controlled migration/owner role, not by the runtime login.
GRANT EXECUTE ON FUNCTION study_master.current_app_user_id() TO study_master_runtime;
GRANT EXECUTE ON FUNCTION study_master.is_school_member(uuid) TO study_master_runtime;
GRANT EXECUTE ON FUNCTION study_master.has_school_role(uuid,study_master.school_member_role[]) TO study_master_runtime;
GRANT EXECUTE ON FUNCTION study_master.is_platform_admin() TO study_master_runtime;

-- Future objects must not become runtime-writable by default.
ALTER DEFAULT PRIVILEGES IN SCHEMA study_master
  REVOKE ALL ON TABLES FROM PUBLIC;
ALTER DEFAULT PRIVILEGES IN SCHEMA study_master
  REVOKE ALL ON FUNCTIONS FROM PUBLIC;

COMMIT;

-- Deployment operator checklist:
-- 1) Assign schema ownership to study_master_owner and run migrations as a separate
--    controlled login that is a member of study_master_migrator.
-- 2) Grant study_master_runtime to one dedicated API login only; do not expose its
--    credentials or direct database connectivity to Android clients.
-- 3) Verify INSERT/DELETE/UPDATE grants per API endpoint; tighten this starter template
--    further before production. RLS still applies to the runtime role.
-- 4) The API must set SET LOCAL app.user_id = '<verified UUID>' inside each transaction
--    after token verification. Never accept app.user_id from a request body/header.
-- 5) Review SECURITY DEFINER ownership and search_path, and revoke EXECUTE from PUBLIC.
-- 6) Test with a non-owner runtime login. Table owners and BYPASSRLS roles are not
--    representative test identities.
