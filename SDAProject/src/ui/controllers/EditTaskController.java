package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.domain.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ui.Navigation;

public class EditTaskController {

    public static Task selectedTask;

    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private TextField categoryField;
    @FXML private ComboBox<Priority> priorityBox;
    @FXML private ComboBox<TaskStatus> statusBox;
    @FXML private DatePicker deadlinePicker;

    @FXML
    public void initialize() {

        // Load enums
        priorityBox.getItems().setAll(Priority.values());
        statusBox.getItems().setAll(TaskStatus.values());

        // Load selected task values
        if (selectedTask != null) {
            titleField.setText(selectedTask.getTitle());
            descriptionField.setText(selectedTask.getDescription());
            categoryField.setText(selectedTask.getCategory());
            priorityBox.setValue(selectedTask.getPriority());
            statusBox.setValue(selectedTask.getStatus());
            deadlinePicker.setValue(selectedTask.getDeadline());
            
            // Employee Restriction: Make fields read-only except Status
            UserSession session = UserSession.getInstance();
            if (session.isEmployee()) {
                // Make title and description read-only (not editable)
                titleField.setEditable(false);
                titleField.setStyle("-fx-opacity: 0.6;");
                
                descriptionField.setEditable(false);
                descriptionField.setStyle("-fx-opacity: 0.6;");
                
                // Disable other fields
                categoryField.setDisable(true);
                priorityBox.setDisable(true);
                deadlinePicker.setDisable(true);
                
                // Status remains enabled for employees
                // This is the ONLY field they can change
            }
        }
    }

    @FXML
    private void onSave() {
        // Update task object
        selectedTask.setTitle(titleField.getText());
        selectedTask.setDescription(descriptionField.getText());
        selectedTask.setCategory(categoryField.getText());
        selectedTask.setPriority(priorityBox.getValue());
        selectedTask.setStatus(statusBox.getValue());
        selectedTask.setDeadline(deadlinePicker.getValue());

        // Save through service layer (which enforces additional security)
        AppContext.system().updateTask(selectedTask);

        Navigation.navigate("TaskListView.fxml");
    }

    @FXML
    private void onBack() {
        Navigation.navigate("TaskListView.fxml");
    }
}
