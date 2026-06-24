package ui.controllers;

import com.trimanagepro.domain.User;
import com.trimanagepro.domain.UserRole;
import com.trimanagepro.repository.JdbcUserRepository;
import com.trimanagepro.service.UserService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ui.Navigation;

public class AdminController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<UserRole> roleComboBox;
    @FXML private Label messageLabel;

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, UserRole> roleColumn;
    @FXML private TableColumn<User, Void> actionsColumn;

    private final UserService userService;

    public AdminController() {
        this.userService = new UserService(new JdbcUserRepository());
    }

    @FXML
    public void initialize() {
        roleComboBox.setItems(FXCollections.observableArrayList(UserRole.values()));
        
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        
        // Setup Actions column with Delete button
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("🗑️ Delete");
            
            {
                deleteButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold;");
                deleteButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    handleDeleteUser(user);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });

        loadUsers();
    }

    private void loadUsers() {
        userTable.setItems(FXCollections.observableArrayList(userService.getAllUsers()));
    }

    @FXML
    public void handleAddUser() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        UserRole role = roleComboBox.getValue();

        if (username.isBlank() || password.isBlank() || role == null) {
            showMessage("Please fill all fields.", true);
            return;
        }

        try {
            userService.registerUser(username, password, role);
            showMessage("User added successfully!", false);
            clearForm();
            loadUsers();
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), true);
        }
    }
    
    private void handleDeleteUser(User user) {
        // Show confirmation dialog
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete User");
        confirmAlert.setHeaderText("Are you sure you want to delete this user?");
        confirmAlert.setContentText("Username: " + user.getUsername() + "\nRole: " + user.getRole() + 
                                    "\n\nThis will unassign all their tasks.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    userService.deleteUser(user.getId());
                    showMessage("User deleted successfully!", false);
                    loadUsers(); // Refresh table
                } catch (Exception e) {
                    showMessage("Error deleting user: " + e.getMessage(), true);
                }
            }
        });
    }

    @FXML
    public void handleBack() {
        Navigation.navigate("DashboardView.fxml");
    }

    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        roleComboBox.getSelectionModel().clearSelection();
    }

    private void showMessage(String msg, boolean isError) {
        messageLabel.setText(msg);
        messageLabel.setVisible(true);
        if (isError) {
            messageLabel.setStyle("-fx-text-fill: -fx-accent-danger;");
        } else {
            messageLabel.setStyle("-fx-text-fill: -fx-accent-success;");
        }
    }
}
