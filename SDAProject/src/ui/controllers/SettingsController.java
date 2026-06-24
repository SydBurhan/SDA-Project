package ui.controllers;

import com.trimanagepro.app.Main;
import com.trimanagepro.service.SettingsManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ui.Navigation;

import java.util.Properties;

public class SettingsController {

    @FXML private Label userLabel;
    @FXML private ComboBox<String> themeBox;
    @FXML private CheckBox notificationsBox;
    @FXML private Slider fontSizeSlider;
    @FXML private ComboBox<String> defaultSortBox;

    private Properties settings;

    @FXML
    public void initialize() {

        // Display current user
        com.trimanagepro.domain.UserSession session = com.trimanagepro.domain.UserSession.getInstance();
        if (session.isLoggedIn()) {
            String username = session.getCurrentUser().getUsername();
            String role = session.getCurrentUser().getRole().name();
            userLabel.setText(username + " (" + role + ")");
        }

        // Supported UI themes
        themeBox.getItems().addAll("Light", "Dark");

        // If you later add custom CSS files, we can map "Blue" → blue.css, etc.

        settings = SettingsManager.load();

        // Load stored properties
        themeBox.setValue(settings.getProperty("theme", "Light"));
        notificationsBox.setSelected(Boolean.parseBoolean(settings.getProperty("notifications", "true")));
        fontSizeSlider.setValue(Double.parseDouble(settings.getProperty("fontSize", "14")));
    }
    
    @FXML
    public void onLightTheme() {
        Navigation.setTheme("light");
    }
    
    @FXML
    public void onDarkTheme() {
        Navigation.setTheme("dark");
    }

    @FXML
    public void onSave() {

        // Save to file
        settings.setProperty("theme", themeBox.getValue());
        settings.setProperty("notifications", String.valueOf(notificationsBox.isSelected()));
        settings.setProperty("fontSize", String.valueOf((int) fontSizeSlider.getValue()));

        SettingsManager.save(settings);

        // Apply theme immediately via Navigation
        String selectedTheme = themeBox.getValue();
        if ("Dark".equalsIgnoreCase(selectedTheme)) {
            Navigation.setTheme("dark");
        } else {
            Navigation.setTheme("light");
        }

        // Update SystemController for consistency
        Main.systemController.setTheme(selectedTheme);
        Main.systemController.setNotifications(notificationsBox.isSelected());
        Main.systemController.setFontSize(fontSizeSlider.getValue());

        // Show success message
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings Saved");
        alert.setHeaderText(null);
        alert.setContentText("Settings have been saved successfully!\nTheme: " + selectedTheme + "\nFont Size: " + (int)fontSizeSlider.getValue());
        alert.showAndWait();

        // Reload screen to apply changes
        Navigation.navigate("SettingsView.fxml");
    }

    @FXML
    public void onReset() {

        settings = SettingsManager.defaultSettings();

        themeBox.setValue(settings.getProperty("theme"));
        notificationsBox.setSelected(Boolean.parseBoolean(settings.getProperty("notifications")));
        fontSizeSlider.setValue(Double.parseDouble(settings.getProperty("fontSize")));

        // Apply default theme via Navigation
        String defaultTheme = settings.getProperty("theme");
        if ("Dark".equalsIgnoreCase(defaultTheme)) {
            Navigation.setTheme("dark");
        } else {
            Navigation.setTheme("light");
        }

        // Update controller too
        Main.systemController.setTheme(defaultTheme);
        Main.systemController.setNotifications(Boolean.parseBoolean(settings.getProperty("notifications")));
        Main.systemController.setFontSize(Double.parseDouble(settings.getProperty("fontSize")));

        // Show confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings Reset");
        alert.setHeaderText(null);
        alert.setContentText("Settings have been reset to defaults.");
        alert.showAndWait();

        Navigation.navigate("SettingsView.fxml");
    }

    @FXML
    public void onBack() {
        Navigation.navigate("DashboardView.fxml");
    }
}
