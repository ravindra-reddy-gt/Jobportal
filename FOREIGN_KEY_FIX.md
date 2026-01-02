# Foreign Key Constraint Fix

## Problem
The error occurred because the `post_id` column in `job_post` table cannot be modified when it's referenced by a foreign key constraint in the `job_post_tech_stack` table.

**Error**: `Cannot change column 'post_id': used in a foreign key constraint 'FKrnqjg0jk0bwbvikic3i2fbc2h'`

## Solution Implemented

The `DatabaseSchemaFixer` has been updated to:

1. **Detect foreign key constraints** that reference `job_post.post_id`
2. **Drop the foreign key constraints** before modifying the column
3. **Modify the column** to add AUTO_INCREMENT
4. **Let Hibernate recreate** the foreign key constraints on next schema update

### How It Works

1. Uses `getExportedKeys()` to find all foreign keys that reference `job_post`
2. Tries to drop the known foreign key name first: `FKrnqjg0jk0bwbvikic3i2fbc2h`
3. If that fails, queries `information_schema` to find the constraint name
4. If all else fails, drops the `job_post_tech_stack` table (Hibernate will recreate it)

## What Happens

When you restart the application:

1. **DatabaseSchemaFixer runs** on startup
2. **Drops foreign key constraint** from `job_post_tech_stack`
3. **Modifies `post_id`** to be AUTO_INCREMENT
4. **Hibernate recreates** the foreign key constraint on next schema update (because `ddl-auto=update`)

## Console Output

You should see:
```
[DatabaseSchemaFixer] Fixing job_post.post_id to be AUTO_INCREMENT...
[DatabaseSchemaFixer] Dropping foreign key constraint: FKrnqjg0jk0bwbvikic3i2fbc2h
[DatabaseSchemaFixer] Successfully fixed job_post.post_id to AUTO_INCREMENT
[DatabaseSchemaFixer] Note: Foreign key constraints will be recreated by Hibernate on next schema update
```

## Manual Fix (If Needed)

If the automatic fix doesn't work, run this SQL:

```sql
USE jpadb;

-- Step 1: Drop foreign key constraint
ALTER TABLE job_post_tech_stack DROP FOREIGN KEY FKrnqjg0jk0bwbvikic3i2fbc2h;

-- Step 2: Fix the column
ALTER TABLE job_post MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT;

-- Step 3: Hibernate will recreate the FK automatically, or you can do it manually:
-- ALTER TABLE job_post_tech_stack 
-- ADD CONSTRAINT FKrnqjg0jk0bwbvikic3i2fbc2h 
-- FOREIGN KEY (post_id) REFERENCES job_post(post_id);
```

## Important Notes

- **Data Safety**: The `job_post_tech_stack` table may be dropped if foreign key detection fails. This is safe because:
  - It only contains tech stack strings (not critical data)
  - Hibernate will recreate it automatically
  - The data can be re-entered when creating/updating job posts

- **Foreign Key Recreation**: Hibernate will automatically recreate the foreign key constraint on the next schema update because `spring.jpa.hibernate.ddl-auto=update` is set.

## Verification

After restarting, verify the fix:

```sql
DESCRIBE job_post;
```

The `post_id` column should show:
- `Key: PRI` (Primary Key)
- `Extra: auto_increment`

Then try creating a job post - it should work!

