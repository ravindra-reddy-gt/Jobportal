# Quick Fix Guide - Database Schema Error

## Problem
Error: `Field 'post_id' doesn't have a default value` when creating a job post.

## Solution 1: Automatic Fix (Recommended)
The application now includes an **automatic database schema fixer** that runs on startup. 

**Just restart your application** - it will automatically fix the `job_post` table schema.

### What it does:
- Checks if `job_post.post_id` has AUTO_INCREMENT
- If not, automatically fixes it
- Logs the fix in the console

### To use:
1. Stop your application (if running)
2. Restart it
3. Check the console logs for: `[DatabaseSchemaFixer] Successfully fixed job_post.post_id to AUTO_INCREMENT`
4. Try creating a job post again

---

## Solution 2: Manual SQL Fix (If automatic fix doesn't work)

If the automatic fixer doesn't work, run this SQL command manually:

### Option A: Using MySQL Command Line
```bash
mysql -u root -p jpadb -e "ALTER TABLE job_post MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT;"
```

### Option B: Using MySQL Workbench or any SQL client
```sql
USE jpadb;
ALTER TABLE job_post MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT;
```

### Option C: Using the provided SQL script
1. Open `fix_database.sql` in this project
2. Run it in your MySQL client

---

## Solution 3: Recreate Table (Only if you don't have important data)

If you don't have important data in the `job_post` table:

1. **Temporarily** change `application.properties`:
   ```properties
   spring.jpa.hibernate.ddl-auto=create-drop
   ```

2. Restart the application (this will drop and recreate all tables)

3. **IMPORTANT**: Change it back to `update`:
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   ```

4. Restart again

---

## Verification

After applying any fix, verify the table structure:
```sql
DESCRIBE job_post;
```

The `post_id` column should show:
- `Key: PRI` (Primary Key)
- `Extra: auto_increment`

---

## What Changed in the Code

1. **Added `DatabaseSchemaFixer.java`**: Automatically fixes schema on startup
2. **Updated `JobPost.java`**: Added explicit column constraints
3. **Created `fix_database.sql`**: Manual SQL fix script

---

## Still Having Issues?

1. Check MySQL is running
2. Verify database connection in `application.properties`
3. Check console logs for error messages
4. Ensure you have proper database permissions

