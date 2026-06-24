package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Navigation {

    private static Stage mainStage;

    // current theme: "light" or "dark" - default to light
    private static String currentTheme = "light";

    public static void setStage(Stage stage) {
        mainStage = stage;
    }

    // call this from controllers to change theme
    public static void setTheme(String theme) {
        if ("dark".equalsIgnoreCase(theme)) {
            currentTheme = "dark";
        } else {
            currentTheme = "light";
        }

        // if a scene is already showing, re-apply stylesheets
        if (mainStage != null && mainStage.getScene() != null) {
            Scene scene = mainStage.getScene();
            scene.getStylesheets().clear();
            applyTheme(scene);
        }
    }

    private static void applyTheme(Scene scene) {
        if ("dark".equals(currentTheme)) {
            scene.getStylesheets().add(
                    Navigation.class.getResource("/ui/styles/dark.css").toExternalForm()
            );
        } else {
            scene.getStylesheets().add(
                    Navigation.class.getResource("/ui/styles/app.css").toExternalForm()
            );
        }
    }

    public static void navigate(String fxmlName) {
        try {
            Parent root = FXMLLoader.load(
                    Navigation.class.getResource("/ui/views/" + fxmlName)
            );

            // Get current scene dimensions if available
            Scene currentScene = mainStage.getScene();
            double width = 900;  // default width
            double height = 650; // default height
            
            if (currentScene != null) {
                width = currentScene.getWidth();
                height = currentScene.getHeight();
            }

            // Create new scene with same dimensions
            Scene scene = new Scene(root, width, height);

            // apply the current theme to the new scene
            applyTheme(scene);

            // Remember if stage was maximized
            boolean wasMaximized = mainStage.isMaximized();

            // Set the new scene
            mainStage.setScene(scene);

            // Restore maximized state if it was maximized before
            if (wasMaximized) {
                mainStage.setMaximized(true);
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("ERROR: Failed to load FXML: " + fxmlName);
        }
    }
}
