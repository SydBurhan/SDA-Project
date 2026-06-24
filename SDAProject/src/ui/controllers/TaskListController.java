package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.SortOption;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatus;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.TableCell;
import ui.Navigation;
import ui.renderers.PriorityTableCell;

public class TaskListController {

    @FXML private TableView<Task> taskTable;

    @FXML private TableColumn<Task, String> titleCol;
    @FXML private TableColumn<Task, String> categoryCol;
    @FXML private TableColumn<Task, Priority> priorityCol;
    @FXML private TableColumn<Task, String> statusCol;

    @FXML private TextField searchField;

    @FXML private ComboBox<String> sortBox;

    @FXML private Label totalTasksLabel;
    @FXML private Label completedTasksLabel;
    @FXML private Label pendingTasksLabel;
    
    @FXML private Button addTaskButton;
    @FXML private Button editTaskButton;
    @FXML private Button deleteTaskButton;


    @FXML
    public void initialize() {

        System.out.println("DEBUG: TaskListController initialized");

        // ============================
        // SORT OPTIONS (UI)
        // ============================
        sortBox.getItems().addAll(
                "Title",
                "Priority",
                "Deadline",
                "Status",
                "Category"
        );
        sortBox.setValue("Title");


        // ============================
        // TABLE COLUMN SETUP
        // ============================
        titleCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getTitle())
        );

        categoryCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(
                        c.getValue().getCategory() != null ? c.getValue().getCategory() : "Uncategorized"
                )
        );

        // Priority column with custom color-coded cell renderer
        priorityCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getPriority())
        );
        priorityCol.setCellFactory(column -> new PriorityTableCell());

        statusCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus().name())
        );

        // Styled pill for status
        statusCol.setCellFactory(column -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);

                setText(null);
                if (empty || text == null) return;

                setText(text);
                setStyle("-fx-alignment: CENTER;");
                getStyleClass().removeAll(
                        "status-badge",
                        "status-PENDING",
                        "status-COMPLETED",
                        "status-OVERDUE",
                        "status-OTHER"
                );
                getStyleClass().add("status-badge");

                switch (text) {
                    case "COMPLETED" -> getStyleClass().add("status-COMPLETED");
                    case "PENDING" -> getStyleClass().add("status-PENDING");
                    case "OVERDUE" -> getStyleClass().add("status-OVERDUE");
                    default -> getStyleClass().add("status-OTHER");
                }
            }
        });

        loadTasks();
        
        // Employee role restrictions
        if (com.trimanagepro.domain.UserSession.getInstance().isEmployee()) {
            // Hide Add Task button for employees
            addTaskButton.setVisible(false);
            addTaskButton.setManaged(false);
            
            // Show Edit button (for status changes) but rename it
            editTaskButton.setText("📝 Change Status");
            editTaskButton.setVisible(true);
            editTaskButton.setManaged(true);
            
            // Hide Delete button for employees
            deleteTaskButton.setVisible(false);
            deleteTaskButton.setManaged(false);
        }
    }


    // ============================
    // LOAD ALL TASKS
    // ============================
    private void loadTasks() {
        ObservableList<Task> list =
                FXCollections.observableArrayList(AppContext.system().getAllTasks());

        taskTable.setItems(list);
        updateStatistics(list);
    }


    // ============================
    // SEARCH
    // ============================
    @FXML
    private void onSearch() {
        String q = searchField.getText().trim();

        if (q.isEmpty()) {
            showAlert("Type something to search.");
            return;
        }

        ObservableList<Task> results =
                FXCollections.observableArrayList(AppContext.system().searchTasks(q));

        taskTable.setItems(results);
        updateStatistics(results);
    }

    @FXML
    private void onClearSearch() {
        searchField.clear();
        loadTasks();
    }


    // ============================
    // SORT TASKS (Strategy Pattern)
    // ============================
    @FXML
    private void onSort() {
        String choice = sortBox.getValue();

        SortOption option = switch (choice) {
            case "Priority" -> SortOption.PRIORITY;
            case "Deadline" -> SortOption.DEADLINE;
            case "Status" -> SortOption.STATUS;
            case "Category" -> SortOption.CATEGORY;
            default -> SortOption.TITLE;
        };

        ObservableList<Task> sorted =
                FXCollections.observableArrayList(AppContext.system().sortTasks(option));

        taskTable.setItems(sorted);
        updateStatistics(sorted);
    }


    // ============================
    // UPDATE STATS
    // ============================
    private void updateStatistics(ObservableList<Task> tasks) {
        int total = tasks.size();
        int completed = 0;
        int pending = 0;

        for (Task t : tasks) {
            if (t.getStatus() == TaskStatus.COMPLETED) completed++;
            if (t.getStatus() == TaskStatus.PENDING) pending++;
        }

        totalTasksLabel.setText(String.valueOf(total));
        completedTasksLabel.setText(String.valueOf(completed));
        pendingTasksLabel.setText(String.valueOf(pending));
    }


    // ============================
    // NAVIGATION BUTTONS
    // ============================
    @FXML
    private void onBack() {
        Navigation.navigate("DashboardView.fxml");
    }

    @FXML
    private void onAddTask() {
        Navigation.navigate("AddTaskView.fxml");
    }

    @FXML
    private void onEditTask() {
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select a task to edit.");
            return;
        }

        EditTaskController.selectedTask = selected;
        Navigation.navigate("EditTaskView.fxml");
    }

    @FXML
    private void onDeleteTask() {
        // Employee Permission Check - Employees cannot delete tasks
        if (com.trimanagepro.domain.UserSession.getInstance().isEmployee()) {
            showAlert("Permission Denied: Employees cannot delete tasks.");
            return;
        }
        
        Task selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select a task to delete.");
            return;
        }

        // Confirmation dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Deletion");
        confirm.setHeaderText("Delete Task");
        confirm.setContentText("Are you sure you want to delete this task?\n\n" + selected.getTitle());
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            AppContext.system().deleteTask(selected.getId());
            loadTasks();
        }
    }


    // ============================
    // ALERT
    // ============================
    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
