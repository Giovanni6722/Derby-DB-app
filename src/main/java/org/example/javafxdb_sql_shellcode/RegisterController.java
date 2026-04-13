package org.example.javafxdb_sql_shellcode;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.javafxdb_sql_shellcode.db.ConnDbOps;

public class RegisterController {

    @FXML private TextField     firstNameField;
    @FXML private TextField     lastNameField;
    @FXML private TextField     emailField;
    @FXML private TextField     phoneField;
    @FXML private TextField     addressField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Label         successLabel;

    private final ConnDbOps db = new ConnDbOps();

    @FXML
    public void initialize() {
        db.connectToDatabase();
    }

    @FXML
    private void handleRegister() {
        String firstName = firstNameField.getText().trim();
        String email     = emailField.getText().trim();
        String password  = passwordField.getText().trim();

        if (firstName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("First name, email, and password are required.");
            return;
        }

        Person p = new Person(
                firstName,
                lastNameField.getText().trim(),
                email,
                phoneField.getText().trim(),
                addressField.getText().trim(),
                password
        );

        if (db.insertPerson(p)) {
            successLabel.setText("Account created! You can now log in.");
            errorLabel.setText("");
        } else {
            errorLabel.setText("Registration failed. Email may already exist.");
        }
    }

    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("login.fxml")
            );
            Scene scene = new Scene(loader.load(), 500, 400);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
