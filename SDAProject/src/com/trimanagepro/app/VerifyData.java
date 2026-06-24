package com.trimanagepro.app;

import com.trimanagepro.persistence.DbConnectionManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class VerifyData {
    public static void main(String[] args) {
        // Initialize DB
        DbConnectionManager.init("jdbc:mysql://localhost:3306/trimanage", "root", "Burhan");

        System.out.println("\n=== LATEST 5 TASKS FROM DATABASE ===");
        String sql = "SELECT id, title, status, assignee_id, supervisor_id FROM tasks ORDER BY id DESC LIMIT 5";

        try (Connection conn = DbConnectionManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s %-30s %-15s %-15s %-15s%n", "ID", "TITLE", "STATUS", "ASSIGNEE_ID", "SUPERVISOR_ID");
            System.out.println("-----------------------------------------------------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-5d %-30s %-15s %-15s %-15s%n",
                        rs.getInt("id"),
                        truncate(rs.getString("title"), 30),
                        rs.getString("status"),
                        rs.getObject("assignee_id"), // Use getObject to handle NULLs
                        rs.getObject("supervisor_id")
                );
            }
            System.out.println("-----------------------------------------------------------------------------------------\n");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String truncate(String str, int width) {
        if (str != null && str.length() > width) {
            return str.substring(0, width - 3) + "...";
        }
        return str;
    }
}
