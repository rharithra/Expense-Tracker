package com.expensetracker.desktop;

import com.expensetracker.desktop.api.AuthService;
import com.expensetracker.desktop.api.ApiException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label statusLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void onRegisterClicked() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        if (name == null || name.isBlank() || email == null || email.isBlank() || password == null || password.isBlank()) {
            statusLabel.setText("All fields are required");
            return;
        }
        try {
            authService.register(name, email, password);
            statusLabel.setText("Registered successfully, go to login");
        } catch (ApiException e) {
            statusLabel.setText(e.getMessage());
        } catch (Exception e) {
            statusLabel.setText("Unexpected error");
        }
    }

    @FXML
    private void onBackToLoginClicked() {
        try {
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load());
            MainApp.applyStyles(scene);
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (Exception e) {
            statusLabel.setText("Unable to load login screen");
        }
    }
}
