-- ============================================
-- FIX FOR: Field 'post_id' doesn't have a default value
-- ============================================
-- This script fixes the job_post table schema issue
-- Run this in your MySQL database if the automatic fixer doesn't work

USE jpadb;

-- Check current table structure
DESCRIBE job_post;

-- Step 1: Drop foreign key constraint from job_post_tech_stack
-- (This is needed because you can't modify a column that's referenced by a foreign key)
ALTER TABLE job_post_tech_stack DROP FOREIGN KEY FKrnqjg0jk0bwbvikic3i2fbc2h;

-- If the above fails, try finding the constraint name:
-- SELECT CONSTRAINT_NAME 
-- FROM information_schema.KEY_COLUMN_USAGE 
-- WHERE TABLE_SCHEMA = 'jpadb' 
-- AND TABLE_NAME = 'job_post_tech_stack' 
-- AND REFERENCED_TABLE_NAME = 'job_post';

-- Step 2: Fix: Make post_id AUTO_INCREMENT
ALTER TABLE job_post 
MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT;

-- Step 3: Recreate the foreign key constraint (Hibernate will handle this automatically)
-- Or you can recreate it manually:
-- ALTER TABLE job_post_tech_stack 
-- ADD CONSTRAINT FKrnqjg0jk0bwbvikic3i2fbc2h 
-- FOREIGN KEY (post_id) REFERENCES job_post(post_id);

-- Verify the fix
DESCRIBE job_post;

-- Expected output: post_id should show "Extra: auto_increment"

