package ui.controllers;

import com.trimanagepro.domain.UserSession;
import com.trimanagepro.service.NotificationService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import ui.Navigation;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private VBox addTaskCard;
    @FXML private VBox adminCard;
    
    // Notification components
    @FXML private Button notificationButton;
    @FXML private Label notificationBadge;
    
    private NotificationService notificationService;

    @FXML
    public void initialize() {
        notificationService = new NotificationService();
        
        UserSession session = UserSession.getInstance();
        
        // Set welcome message and role
        if (session.isLoggedIn()) {
            String username = session.getCurrentUser().getUsername();
            String role = session.getCurrentUser().getRole().name();
            
            welcomeLabel.setText("Welcome, " + username + "!");
            roleLabel.setText("Role: " + role);
            
            // Update window title
            javafx.application.Platform.runLater(() -> {
                Stage stage = (Stage) welcomeLabel.getScene().getWindow();
                if (stage != null) {
                    stage.setTitle("TriManage Pro - " + username + " (" + role + ")");
                }
            });
        }
        
        // Role-based card visibility
        if (session.isEmployee()) {
            addTaskCard.setVisible(false);
            addTaskCard.setManaged(false);
        }
        
        if (session.isAdmin()) {
            addTaskCard.setVisible(false);
            addTaskCard.setManaged(false);
            adminCard.setVisible(true);
            adminCard.setManaged(true);
        }
        
        // Load notification count
        updateNotificationBadge();
    }
    
    private void updateNotificationBadge() {
        if (notificationService != null && UserSession.getInstance().isLoggedIn()) {
            Long userId = UserSession.getInstance().getCurrentUser().getId();
            int unreadCount = notificationService.getUnreadCount(userId);
            
            if (unreadCount > 0) {
                notificationBadge.setText(String.valueOf(unreadCount));
                notificationBadge.setVisible(true);
                notificationBadge.setManaged(true);
            } else {
                notificationBadge.setVisible(false);
                notificationBadge.setManaged(false);
            }
        }
    }
    
    @FXML
    private void onShowNotifications() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/views/NotificationPopup.fxml"));
            Parent root = loader.load();
            
            NotificationController controller = loader.getController();
            
            Stage popupStage = new Stage();
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.initStyle(StageStyle.UTILITY);
            popupStage.setTitle("Notifications");
            popupStage.setScene(new Scene(root));
            popupStage.setResizable(false);
            
            controller.setStage(popupStage);
            
            popupStage.showAndWait();
            
            // Refresh badge after closing popup
            updateNotificationBadge();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error showing notifications: " + e.getMessage());
        }
    }

    @FXML
    private void onViewTasks() {
        Navigation.navigate("TaskListView.fxml");
    }

    @FXML
    private void onAddTask() {
        Navigation.navigate("AddTaskView.fxml");
    }

    @FXML
    private void onAdminPanel() {
        Navigation.navigate("AdminView.fxml");
    }

    @FXML
    private void onStatistics() {
        Navigation.navigate("StatisticsView.fxml");
    }

    @FXML
    private void onExport() {
        Navigation.navigate("ExportView.fxml");
    }

    @FXML
    private void onSettings() {
        System.out.println("Settings clicked - Feature coming soon!");
    }

    @FXML
    private void onLightTheme() {
        Navigation.setTheme("light");
    }

    @FXML
    private void onDarkTheme() {
        Navigation.setTheme("dark");
    }
}