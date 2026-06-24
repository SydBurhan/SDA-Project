package com.trimanagepro.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {

    public static void init() {
        try (Connection conn = DbConnectionManager.getInstance().getConnection()) {
            createUsersTable(conn);
            alterUsersTable(conn);
            alterTasksTable(conn);
            createNotificationsTable(conn);
            createTaskHistoryTable(conn);
            createDefaultAdmin(conn);
            System.out.println("✅ Database schema initialized successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database initialization failed: " + e.getMessage());
        }
    }

    private static void createUsersTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                role VARCHAR(20) NOT NULL
            )
        """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private static void alterUsersTable(Connection conn) throws SQLException {
        // Add avatar_path column for profile pictures
        if (!columnExists(conn, "users", "avatar_path")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE users ADD COLUMN avatar_path VARCHAR(255) DEFAULT NULL");
                System.out.println("✅ Added avatar_path column to users table.");
            }
        }
    }

    private static void alterTasksTable(Connection conn) throws SQLException {
        // Check if column exists
        if (!columnExists(conn, "tasks", "assignee_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN assignee_id INT");
                stmt.execute("ALTER TABLE tasks ADD CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES users(user_id)");
                System.out.println("✅ Added assignee_id to tasks table.");
            }
        }

        if (!columnExists(conn, "tasks", "supervisor_id")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN supervisor_id INT");
                stmt.execute("ALTER TABLE tasks ADD CONSTRAINT fk_tasks_supervisor FOREIGN KEY (supervisor_id) REFERENCES users(user_id)");
                System.out.println("✅ Added supervisor_id to tasks table.");
            }
        }
        
        // Ensure priority column exists with proper constraints
        if (!columnExists(conn, "tasks", "priority")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'");
                System.out.println("✅ Added priority column to tasks table with default value 'MEDIUM'.");
            }
        } else {
            // If column exists, ensure NULL values are set to MEDIUM
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("UPDATE tasks SET priority = 'MEDIUM' WHERE priority IS NULL OR priority = ''");
                System.out.println("✅ Updated NULL priority values to 'MEDIUM'.");
            }
        }

        // Add is_deleted column for soft delete functionality
        if (!columnExists(conn, "tasks", "is_deleted")) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE tasks ADD COLUMN is_deleted BOOLEAN DEFAULT FALSE");
                System.out.println("✅ Added is_deleted column to tasks table for soft delete.");
            }
        }
    }

    private static void createNotificationsTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS notifications (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT NOT NULL,
                message VARCHAR(255),
                is_read BOOLEAN DEFAULT FALSE,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
            )
        """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("✅ Created notifications table.");
        }
    }

    private static void createTaskHistoryTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS task_history (
                history_id INT AUTO_INCREMENT PRIMARY KEY,
                task_id INT,
                changed_by_user_id INT,
                change_type VARCHAR(50),
                old_value TEXT,
                new_value TEXT,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE SET NULL,
                FOREIGN KEY (changed_by_user_id) REFERENCES users(user_id) ON DELETE SET NULL
            )
        """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("✅ Created task_history table.");
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) throws SQLException {
        try (ResultSet rs = conn.getMetaData().getColumns(null, null, tableName, columnName)) {
            return rs.next();
        }
    }

    private static void createDefaultAdmin(Connection conn) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             ResultSet rs = checkStmt.executeQuery()) {
            if (rs.next() && rs.getInt(1) == 0) {
                // TODO: Use a real hasher later. For now, plain text or simple hash as per existing pattern (if any).
                // Assuming plain text for initial setup as per user request context (will implement hashing in Service).
                String insertSql = "INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN')";
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(insertSql);
                    System.out.println("✅ Created default admin user.");
                }
            }
        }
    }
}
