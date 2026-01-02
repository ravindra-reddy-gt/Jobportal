# Fix for "Field 'post_id' doesn't have a default value" Error

## Problem
The `job_post` table in your MySQL database has a `post_id` column that is not set to AUTO_INCREMENT, causing insert failures.

## Solution 1: Fix Database Schema (Recommended - Preserves Data)

Run this SQL command in your MySQL database:

```sql
USE jpadb;
ALTER TABLE job_post MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT;
```

### How to run:
1. Open MySQL command line or MySQL Workbench
2. Connect to your database
3. Run the SQL command above
4. Restart your Spring Boot application

## Solution 2: Recreate Table (Only if you don't have important data)

If you don't have important data in the `job_post` table, you can temporarily change the DDL mode:

1. In `application.properties`, change:
   ```
   spring.jpa.hibernate.ddl-auto = update
   ```
   to:
   ```
   spring.jpa.hibernate.ddl-auto = create-drop
   ```

2. Restart the application (this will drop and recreate all tables)

3. **IMPORTANT**: Change it back to `update` after the first run:
   ```
   spring.jpa.hibernate.ddl-auto = update
   ```

## Solution 3: Drop and Recreate Only job_post Table

If you want to keep other tables but recreate `job_post`:

```sql
USE jpadb;
DROP TABLE IF EXISTS job_post_tech_stack;
DROP TABLE IF EXISTS job_post;
```

Then restart your application - Hibernate will recreate the table with the correct schema.

## Verification

After applying the fix, verify the table structure:
```sql
DESCRIBE job_post;
```

The `post_id` column should show `Extra: auto_increment`.

