package com.expensetracker.desktop;

import com.expensetracker.desktop.api.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private VBox root;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        statusLabel.setText("");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            statusLabel.setText("Email and password are required");
            return;
        }
        try {
            authService.login(email, password);
            Stage stage = (Stage) root.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/expenses.fxml"));
            Scene scene = new Scene(loader.load());
            MainApp.applyStyles(scene);
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (com.expensetracker.desktop.api.ApiException ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = "Login failed";
            }
            System.err.println("Login error: " + message);
            if (message.length() > 60) {
                message = message.substring(0, 60);
            }
            statusLabel.setText(message);
        } catch (Exception ex) {
            Throwable cause = ex;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            String message = cause.getMessage();
            if (message == null || message.isBlank()) {
                message = cause.toString();
            }
            System.err.println("Login unexpected error: " + message);
            if (message.length() > 80) {
                message = message.substring(0, 80);
            }
            statusLabel.setText(message);
        }
    }

    @FXML
    private void handleShowRegister(ActionEvent event) {
        try {
            Stage stage = (Stage) root.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/register.fxml"));
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception ex) {
            statusLabel.setText("Unable to load register screen");
        }
    }
}
