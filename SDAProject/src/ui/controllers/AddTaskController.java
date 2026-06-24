package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatus;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ui.Navigation;

import java.time.LocalDate;
import java.util.List;

import com.trimanagepro.domain.User;
import com.trimanagepro.domain.UserSession;
import com.trimanagepro.repository.JdbcUserRepository;
import com.trimanagepro.service.UserService;
import javafx.scene.layout.VBox;

public class AddTaskController {

    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private TextField categoryField;
    @FXML private ComboBox<Priority> priorityBox;
    @FXML private ComboBox<TaskStatus> statusBox;
    @FXML private DatePicker deadlinePicker;
    
    @FXML private VBox assigneeContainer;
    @FXML private ListView<User> assigneeListView;

    private final UserService userService;

    public AddTaskController() {
        this.userService = new UserService(new JdbcUserRepository());
    }

    @FXML
    public void initialize() {

        // Load enums only
        priorityBox.getItems().setAll(Priority.values());
        statusBox.getItems().setAll(TaskStatus.values());
        
        // Supervisor Logic - Multi-select ListView
        if (UserSession.getInstance().isSupervisor()) {
            assigneeContainer.setVisible(true);
            assigneeContainer.setManaged(true);
            
            // Enable multiple selection
            assigneeListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
            assigneeListView.getItems().setAll(userService.getEmployees());
            
            // Custom cell factory to display username
            assigneeListView.setCellFactory(param -> new ListCell<User>() {
                @Override
                protected void updateItem(User user, boolean empty) {
                    super.updateItem(user, empty);
                    if (empty || user == null) {
                        setText(null);
                    } else {
                        setText(user.getUsername() + " (" + user.getRole() + ")");
                    }
                }
            });
        }
    }

    @FXML
    private void onSave() {

        String title = titleField.getText();
        String desc = descriptionField.getText();
        String category = categoryField.getText();
        Priority priority = priorityBox.getValue();
        TaskStatus status = statusBox.getValue();
        LocalDate deadline = deadlinePicker.getValue();
        
        // Validation
        if (title == null || title.isBlank() || priority == null || status == null) {
            showAlert("Please fill in all required fields (Title, Priority, Status).");
            return;
        }
        
        // Handle multi-assign for Supervisors
        if (UserSession.getInstance().isSupervisor()) {
            List<User> selectedUsers = assigneeListView.getSelectionModel().getSelectedItems();
            
            // Validation: Max 3 employees
            if (selectedUsers.size() > 3) {
                showAlert("You can assign a task to a maximum of 3 employees at a time.");
                return;
            }
            
            // Create task for each selected employee
            if (selectedUsers.isEmpty()) {
                // No assignee selected - create unassigned task
                createTask(title, desc, category, priority, deadline, status, null);
            } else {
                // Create separate task instance for each assignee
                for (User user : selectedUsers) {
                    createTask(title, desc, category, priority, deadline, status, user.getId());
                }
            }
        } else if (UserSession.getInstance().isEmployee()) {
            // Employee assigns to self
            Long assigneeId = UserSession.getInstance().getCurrentUser().getId();
            createTask(title, desc, category, priority, deadline, status, assigneeId);
        } else {
            // Admin or unassigned
            createTask(title, desc, category, priority, deadline, status, null);
        }

        Navigation.navigate("TaskListView.fxml");
    }
    
    private void createTask(String title, String desc, String category, Priority priority, 
                           LocalDate deadline, TaskStatus status, Long assigneeId) {
        Task task = new Task(
                null,
                title,
                desc,
                category,
                priority,
                deadline,
                status,
                assigneeId,
                null, // Supervisor ID handled in Service
                false // isDeleted - new tasks are not deleted
        );

        AppContext.system().createTask(task);
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void onBack() {
        Navigation.navigate("TaskListView.fxml");
    }
}
