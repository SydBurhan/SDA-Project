package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Notification;
import com.trimanagepro.domain.UserSession;
import com.trimanagepro.service.NotificationService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotificationController {

    @FXML private ListView<Notification> notificationListView;
    @FXML private Button markAllReadButton;

    private NotificationService notificationService;
    private Stage popupStage;

    @FXML
    public void initialize() {
        notificationService = new NotificationService();
        
        // Set custom cell factory for notifications
        notificationListView.setCellFactory(listView -> new NotificationCell());
        
        // Load notifications
        loadNotifications();
        
        // Handle click on notification to mark as read
        notificationListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                Notification selected = notificationListView.getSelectionModel().getSelectedItem();
                if (selected != null && !selected.isRead()) {
                    notificationService.markAsRead(selected.getId());
                    loadNotifications(); // Refresh
                }
            }
        });
    }

    private void loadNotifications() {
        Long userId = UserSession.getInstance().getCurrentUser().getId();
        List<Notification> notifications = notificationService.getNotifications(userId);
        notificationListView.getItems().setAll(notifications);
        
        // Disable "Mark All Read" if no unread notifications
        boolean hasUnread = notifications.stream().anyMatch(n -> !n.isRead());
        markAllReadButton.setDisable(!hasUnread);
    }

    @FXML
    private void onMarkAllRead() {
        Long userId = UserSession.getInstance().getCurrentUser().getId();
        notificationService.markAllAsRead(userId);
        loadNotifications();
    }

    @FXML
    private void onClose() {
        if (popupStage != null) {
            popupStage.close();
        }
    }

    public void setStage(Stage stage) {
        this.popupStage = stage;
    }

    // Custom ListCell for notifications
    private class NotificationCell extends ListCell<Notification> {
        @Override
        protected void updateItem(Notification notification, boolean empty) {
            super.updateItem(notification, empty);

            if (empty || notification == null) {
                setGraphic(null);
                setText(null);
                setStyle("");
            } else {
                VBox container = new VBox(8);
                container.setPadding(new Insets(12));
                
                // Highlight unread notifications
                if (!notification.isRead()) {
                    container.setStyle("-fx-background-color: #EEF2FF; -fx-background-radius: 8px;");
                } else {
                    container.setStyle("-fx-background-color: transparent;");
                }

                // Message
                Label messageLabel = new Label(notification.getMessage());
                messageLabel.setWrapText(true);
                messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #1f2937;");
                if (!notification.isRead()) {
                    messageLabel.setStyle(messageLabel.getStyle() + " -fx-font-weight: bold;");
                }

                // Timestamp
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
                String timeText = notification.getCreatedAt().format(formatter);
                Label timeLabel = new Label(timeText);
                timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

                // Status indicator
                HBox statusBox = new HBox(8);
                statusBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                
                if (!notification.isRead()) {
                    Label unreadDot = new Label("●");
                    unreadDot.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 16px;");
                    statusBox.getChildren().add(unreadDot);
                }
                
                statusBox.getChildren().add(timeLabel);

                container.getChildren().addAll(messageLabel, statusBox);
                setGraphic(container);
                setText(null);
            }
        }
    }
}
