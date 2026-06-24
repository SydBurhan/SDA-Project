package ui.controllers;

import com.trimanagepro.repository.JdbcUserRepository;
import com.trimanagepro.service.UserService;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ui.Navigation;

public class LoginController {

    @FXML private VBox loginBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;
    @FXML private Button togglePasswordButton;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;

    private final UserService userService;
    private boolean isPasswordVisible = false;
    private boolean isLoggingIn = false;

    public LoginController() {
        this.userService = new UserService(new JdbcUserRepository());
    }

    @FXML
    public void initialize() {
        // Fade-in animation on load
        Platform.runLater(this::playFadeInAnimation);
        
        // Sync password fields
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!isPasswordVisible) {
                passwordTextField.setText(newVal);
            }
        });
        
        passwordTextField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (isPasswordVisible) {
                passwordField.setText(newVal);
            }
        });
        
        // Add hover effect to login button
        addButtonHoverEffect();
    }
    
    private void playFadeInAnimation() {
        loginBox.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(600), loginBox);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
    
    private void addButtonHoverEffect() {
        loginButton.setOnMouseEntered(e -> {
            if (!isLoggingIn) {
                ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
                scale.setToX(1.02);
                scale.setToY(1.02);
                scale.play();
            }
        });
        
        loginButton.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), loginButton);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
    }

    @FXML
    public void onKeyPressed(KeyEvent event) {
        // Enter key support
        if (event.getCode() == KeyCode.ENTER && !isLoggingIn) {
            handleLogin();
        }
    }

    @FXML
    public void onTogglePassword() {
        isPasswordVisible = !isPasswordVisible;
        
        if (isPasswordVisible) {
            // Show password
            passwordTextField.setText(passwordField.getText());
            passwordTextField.setVisible(true);
            passwordTextField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordButton.setText("🙈");
            passwordTextField.requestFocus();
            passwordTextField.positionCaret(passwordTextField.getText().length());
        } else {
            // Hide password
            passwordField.setText(passwordTextField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordTextField.setVisible(false);
            passwordTextField.setManaged(false);
            togglePasswordButton.setText("👁");
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    @FXML
    public void handleLogin() {
        if (isLoggingIn) return; // Prevent double-click
        
        String username = usernameField.getText();
        String password = isPasswordVisible ? passwordTextField.getText() : passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            showError("Please enter both username and password.");
            return;
        }

        // Show loading state
        setLoadingState(true);

        // Simulate async login (in real app, this would be on a background thread)
        Platform.runLater(() -> {
            if (userService.authenticate(username, password)) {
                // Success - navigate to dashboard
                javafx.stage.Stage stage = (javafx.stage.Stage) usernameField.getScene().getWindow();
                stage.setResizable(true);
                stage.setMaximized(true);
                
                Navigation.navigate("DashboardView.fxml");
            } else {
                // Failed - show error
                setLoadingState(false);
                showError("Invalid credentials. Please try again.");
                
                // Shake animation on error
                playShakeAnimation();
            }
        });
    }
    
    private void setLoadingState(boolean loading) {
        isLoggingIn = loading;
        loginButton.setDisable(loading);
        usernameField.setDisable(loading);
        passwordField.setDisable(loading);
        passwordTextField.setDisable(loading);
        togglePasswordButton.setDisable(loading);
        
        if (loading) {
            loginButton.setText("Logging in...");
            loginButton.setStyle(loginButton.getStyle() + " -fx-opacity: 0.7;");
        } else {
            loginButton.setText("Login");
            loginButton.setStyle(loginButton.getStyle().replace("-fx-opacity: 0.7;", ""));
        }
    }
    
    private void playShakeAnimation() {
        // Simple shake effect for error
        double originalX = loginBox.getTranslateX();
        
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(Duration.millis(0), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX)),
            new javafx.animation.KeyFrame(Duration.millis(50), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX - 10)),
            new javafx.animation.KeyFrame(Duration.millis(100), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX + 10)),
            new javafx.animation.KeyFrame(Duration.millis(150), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX - 10)),
            new javafx.animation.KeyFrame(Duration.millis(200), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX + 10)),
            new javafx.animation.KeyFrame(Duration.millis(250), new javafx.animation.KeyValue(loginBox.translateXProperty(), originalX))
        );
        timeline.play();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        
        // Fade in error message
        errorLabel.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(300), errorLabel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}
