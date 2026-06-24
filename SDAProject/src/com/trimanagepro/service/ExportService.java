package com.trimanagepro.service;

import com.trimanagepro.domain.Task;

import java.io.FileWriter;
import java.util.List;

public class ExportService {

    // ============================
    // EXPORT TO CSV
    // ============================
    public static void exportCSV(List<Task> tasks, String filePath) throws Exception {

        try (FileWriter writer = new FileWriter(filePath)) {

            writer.write("ID,Title,Description,Category,Priority,Deadline,Status\n");

            for (Task t : tasks) {
                writer.write(
                        t.getId() + "," +
                        escape(t.getTitle()) + "," +
                        escape(t.getDescription()) + "," +
                        escape(t.getCategory()) + "," +
                        t.getPriority().name() + "," +
                        (t.getDeadline() != null ? t.getDeadline() : "") + "," +
                        t.getStatus().name() +
                        "\n"
                );
            }
        }
    }

    private static String escape(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "'") + "\"";
    }

    // ============================
    // EXPORT TO TXT
    // ============================
    public static void exportTXT(List<Task> tasks, String filePath) throws Exception {

        try (FileWriter writer = new FileWriter(filePath)) {

            for (Task t : tasks) {
                writer.write("Task ID: " + safe(t.getId()) + "\n");
                writer.write("Title: " + safe(t.getTitle()) + "\n");
                writer.write("Description: " + safe(t.getDescription()) + "\n");
                writer.write("Category: " + safe(t.getCategory()) + "\n");
                writer.write("Priority: " + t.getPriority().name() + "\n");
                writer.write("Deadline: " + (t.getDeadline() != null ? t.getDeadline() : "None") + "\n");
                writer.write("Status: " + t.getStatus().name() + "\n");
                writer.write("-------------------------------------\n\n");
            }
        }
    }

    private static String safe(Object o) {
        return o == null ? "" : o.toString();
    }

    // ============================
    // EXPORT TO JSON
    // ============================
    public static void exportJSON(List<Task> tasks, String filePath) throws Exception {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("{\n");
            writer.write("  \"tasks\": [\n");
            
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                writer.write("    {\n");
                writer.write("      \"id\": " + t.getId() + ",\n");
                writer.write("      \"title\": " + jsonString(t.getTitle()) + ",\n");
                writer.write("      \"description\": " + jsonString(t.getDescription()) + ",\n");
                writer.write("      \"category\": " + jsonString(t.getCategory()) + ",\n");
                writer.write("      \"priority\": \"" + t.getPriority().name() + "\",\n");
                writer.write("      \"deadline\": " + jsonString(t.getDeadline() != null ? t.getDeadline().toString() : null) + ",\n");
                writer.write("      \"status\": \"" + t.getStatus().name() + "\"\n");
                writer.write("    }" + (i < tasks.size() - 1 ? "," : "") + "\n");
            }
            
            writer.write("  ],\n");
            writer.write("  \"exportDate\": \"" + java.time.LocalDateTime.now() + "\",\n");
            writer.write("  \"totalTasks\": " + tasks.size() + "\n");
            writer.write("}\n");
        }
    }

    private static String jsonString(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    // ============================
    // EXPORT TO PDF (Simple Text-Based)
    // ============================
    public static void exportPDF(List<Task> tasks, String filePath) throws Exception {
        // Note: This creates a simple text file with .pdf extension
        // For true PDF, you'd need a library like iText or Apache PDFBox
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("==============================================\n");
            writer.write("         TRIMANAGE PRO - TASK REPORT         \n");
            writer.write("==============================================\n\n");
            writer.write("Export Date: " + java.time.LocalDateTime.now() + "\n");
            writer.write("Total Tasks: " + tasks.size() + "\n\n");
            writer.write("==============================================\n\n");
            
            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                writer.write("Task #" + (i + 1) + "\n");
                writer.write("----------------------------------------\n");
                writer.write("ID:          " + t.getId() + "\n");
                writer.write("Title:       " + safe(t.getTitle()) + "\n");
                writer.write("Description: " + safe(t.getDescription()) + "\n");
                writer.write("Category:    " + safe(t.getCategory()) + "\n");
                writer.write("Priority:    " + t.getPriority().name() + "\n");
                writer.write("Deadline:    " + (t.getDeadline() != null ? t.getDeadline() : "None") + "\n");
                writer.write("Status:      " + t.getStatus().name() + "\n");
                writer.write("\n");
            }
            
            writer.write("==============================================\n");
            writer.write("              END OF REPORT                  \n");
            writer.write("==============================================\n");
        }
    }
}
