package org.example.javafxdb_sql_shellcode;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter email and password.");
            return;
        }

        goToMain();
    }

    @FXML
    private void goToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("register.fxml")
            );
            Scene scene = new Scene(loader.load(), 500, 500);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Register");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void goToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("main.fxml")
            );
            Scene scene = new Scene(loader.load(), 900, 700);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Person Manager");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
