package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Task;
import com.trimanagepro.service.ExportService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.stage.FileChooser;
import ui.Navigation;

import java.io.File;
import java.util.List;

public class ExportController {

    @FXML
    private ComboBox<String> formatBox;

    @FXML
    public void initialize() {
        // Populate dropdown with simplified formats
        formatBox.getItems().addAll("CSV", "TXT");
        formatBox.setValue("CSV"); // default
    }

    @FXML
    private void onExport() {
        try {
            String format = formatBox.getValue();

            if (format == null) {
                showAlert("Please select a format.");
                return;
            }

            // Choose file to save
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Exported Tasks");
            fileChooser.setInitialFileName("tasks_export." + format.toLowerCase());

            // Set file extension based on format
            if (format.equals("CSV")) {
                fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("CSV files", "*.csv")
                );
            } else {
                fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("Text files", "*.txt")
                );
            }

            File file = fileChooser.showSaveDialog(null);
            if (file == null) return;

            // Role-based filtering is handled by TaskService.getAllTasks():
            // - Admin/Supervisor: exports ALL tasks
            // - Employee: exports only tasks assigned to them
            List<Task> tasks = AppContext.system().getAllTasks();

            if (tasks.isEmpty()) {
                showAlert("No tasks to export!\nPlease add some tasks first.");
                return;
            }

            // Export using correct format
            if (format.equals("CSV")) {
                ExportService.exportCSV(tasks, file.getAbsolutePath());
            } else {
                ExportService.exportTXT(tasks, file.getAbsolutePath());
            }

            // Show detailed success message
            showSuccessDialog(format, tasks.size(), file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Export failed:\n" + e.getMessage());
        }
    }

    @FXML
    private void onBack() {
        Navigation.navigate("DashboardView.fxml");
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Export Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showSuccessDialog(String format, int taskCount, String filePath) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export Successful");
        alert.setHeaderText("✅ Tasks Exported Successfully!");
        
        String message = String.format(
            "Format: %s\n" +
            "Tasks Exported: %d\n\n" +
            "File Location:\n%s\n\n" +
            "You can now open this file with any spreadsheet or text editor.",
            format, taskCount, filePath
        );
        
        alert.setContentText(message);
        alert.showAndWait();
    }
}
