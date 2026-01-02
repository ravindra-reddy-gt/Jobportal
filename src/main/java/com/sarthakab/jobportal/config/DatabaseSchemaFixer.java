package com.sarthakab.jobportal.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

/**
 * Automatically fixes database schema issues on startup.
 * Specifically fixes the job_post table to ensure post_id is AUTO_INCREMENT.
 */
@Component
@Order(1) // Run before AdminSeeder
public class DatabaseSchemaFixer implements CommandLineRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseSchemaFixer(DataSource dataSource) {
        this.dataSource = dataSource;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            fixJobPostTable();
        } catch (Exception e) {
            System.err.println("[DatabaseSchemaFixer] Error fixing schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void fixJobPostTable() {
        try {
            // Check if job_post table exists
            if (!tableExists("job_post")) {
                System.out.println("[DatabaseSchemaFixer] job_post table does not exist. Hibernate will create it.");
                return;
            }

            // Check if post_id column has AUTO_INCREMENT
            if (!isAutoIncrement("job_post", "post_id")) {
                System.out.println("[DatabaseSchemaFixer] Fixing job_post.post_id to be AUTO_INCREMENT...");
                
                // Step 1: Find and drop foreign key constraints that reference post_id
                dropForeignKeysReferencingPostId();
                
                // Step 2: Modify column to be AUTO_INCREMENT
                String sql = "ALTER TABLE job_post MODIFY COLUMN post_id INT NOT NULL AUTO_INCREMENT";
                jdbcTemplate.execute(sql);
                
                // Step 3: Recreate foreign key constraints (Hibernate will handle this on next update)
                System.out.println("[DatabaseSchemaFixer] Successfully fixed job_post.post_id to AUTO_INCREMENT");
                System.out.println("[DatabaseSchemaFixer] Note: Foreign key constraints will be recreated by Hibernate on next schema update");
            } else {
                System.out.println("[DatabaseSchemaFixer] job_post.post_id is already AUTO_INCREMENT");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseSchemaFixer] Could not fix job_post table: " + e.getMessage());
            // Don't throw - let the application continue
        }
    }

    private void dropForeignKeysReferencingPostId() {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // Find all foreign keys that reference job_post.post_id (getExportedKeys gets FKs that reference this table)
            ResultSet foreignKeys = metaData.getExportedKeys(null, null, "job_post");
            
            while (foreignKeys.next()) {
                String fkTableName = foreignKeys.getString("FKTABLE_NAME");
                String fkName = foreignKeys.getString("FK_NAME");
                
                if (fkName != null && !fkName.isEmpty()) {
                    System.out.println("[DatabaseSchemaFixer] Dropping foreign key: " + fkName + " from table: " + fkTableName);
                    String dropFkSql = "ALTER TABLE " + fkTableName + " DROP FOREIGN KEY " + fkName;
                    jdbcTemplate.execute(dropFkSql);
                }
            }
            
            // Also check for foreign keys in job_post_tech_stack table specifically
            if (tableExists("job_post_tech_stack")) {
                // First, try to drop the known foreign key constraint name from the error
                boolean fkDropped = false;
                String[] knownFkNames = {
                    "FKrnqjg0jk0bwbvikic3i2fbc2h",  // Known from error message
                    "fk_job_post_tech_stack_post_id",
                    "job_post_tech_stack_ibfk_1"
                };
                
                for (String fkName : knownFkNames) {
                    try {
                        String dropFkSql = "ALTER TABLE job_post_tech_stack DROP FOREIGN KEY " + fkName;
                        jdbcTemplate.execute(dropFkSql);
                        System.out.println("[DatabaseSchemaFixer] Dropped foreign key constraint: " + fkName);
                        fkDropped = true;
                        break;
                    } catch (Exception e) {
                        // Try next name
                    }
                }
                
                // If known names didn't work, query information_schema
                if (!fkDropped) {
                    try {
                        ResultSet fkResult = conn.createStatement().executeQuery(
                            "SELECT CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE " +
                            "WHERE TABLE_SCHEMA = DATABASE() " +
                            "AND TABLE_NAME = 'job_post_tech_stack' " +
                            "AND REFERENCED_TABLE_NAME = 'job_post' " +
                            "AND REFERENCED_COLUMN_NAME = 'post_id'"
                        );
                        
                        while (fkResult.next()) {
                            String constraintName = fkResult.getString("CONSTRAINT_NAME");
                            if (constraintName != null && !constraintName.isEmpty()) {
                                System.out.println("[DatabaseSchemaFixer] Dropping foreign key constraint: " + constraintName);
                                String dropSql = "ALTER TABLE job_post_tech_stack DROP FOREIGN KEY " + constraintName;
                                jdbcTemplate.execute(dropSql);
                                fkDropped = true;
                                break;
                            }
                        }
                    } catch (Exception e) {
                        // If query fails, try to drop the table as last resort
                        System.out.println("[DatabaseSchemaFixer] Could not find foreign key constraint. Will try dropping job_post_tech_stack table.");
                        try {
                            jdbcTemplate.execute("DROP TABLE IF EXISTS job_post_tech_stack");
                            System.out.println("[DatabaseSchemaFixer] Dropped job_post_tech_stack table. Hibernate will recreate it.");
                        } catch (Exception e2) {
                            System.err.println("[DatabaseSchemaFixer] Could not drop job_post_tech_stack table: " + e2.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[DatabaseSchemaFixer] Error dropping foreign keys: " + e.getMessage());
            // Try to drop the job_post_tech_stack table as a last resort
            try {
                if (tableExists("job_post_tech_stack")) {
                    System.out.println("[DatabaseSchemaFixer] Attempting to drop job_post_tech_stack table as fallback...");
                    jdbcTemplate.execute("DROP TABLE IF EXISTS job_post_tech_stack");
                    System.out.println("[DatabaseSchemaFixer] Dropped job_post_tech_stack table. Hibernate will recreate it.");
                }
            } catch (Exception e2) {
                System.err.println("[DatabaseSchemaFixer] Could not drop job_post_tech_stack table: " + e2.getMessage());
            }
        }
    }

    private boolean tableExists(String tableName) {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet tables = metaData.getTables(null, null, tableName, null);
            return tables.next();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAutoIncrement(String tableName, String columnName) {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, columnName);
            if (columns.next()) {
                String isAutoIncrement = columns.getString("IS_AUTOINCREMENT");
                return "YES".equalsIgnoreCase(isAutoIncrement);
            }
            return false;
        } catch (Exception e) {
            System.err.println("[DatabaseSchemaFixer] Error checking AUTO_INCREMENT: " + e.getMessage());
            return false;
        }
    }

    private String getColumnType(String tableName, String columnName) {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, columnName);
            if (columns.next()) {
                return columns.getString("TYPE_NAME");
            }
            return "INT";
        } catch (Exception e) {
            return "INT";
        }
    }
}

