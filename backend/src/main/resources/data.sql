-- ==============================================================================
-- LMS Canonical Seed Data (Project P2)
-- Baseline Roles and Initial Demo Seed
-- ==============================================================================

-- 1. Baseline Roles
MERGE INTO roles (id, name, description) KEY(name) VALUES 
(1, 'ROLE_ADMIN', 'Administrator with full system privileges and reporting'),
(2, 'ROLE_TRAINER', 'Trainer capable of creating courses, content, and assessments'),
(3, 'ROLE_LEARNER', 'Learner who can enroll, study, take assessments, and review');
