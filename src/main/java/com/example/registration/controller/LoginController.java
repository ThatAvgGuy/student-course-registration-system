package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Student;
import com.example.registration.service.RegistrationService;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Control;

import java.util.List;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label usernameError;
    @FXML private Label passwordError;
    @FXML private Label messageLabel;
    @FXML private Button loginBtn;

    @FXML
    public void initialize() {
        // Real-time validation listeners
        usernameField.textProperty().addListener((obs, old, neu) -> validateUsername());
        passwordField.textProperty().addListener((obs, old, neu) -> validatePassword());

        // Disable login until both fields are non-empty and no field-level errors
        BooleanBinding ready = new BooleanBinding() {
            {
                super.bind(usernameField.textProperty(),
                        passwordField.textProperty(),
                        usernameError.textProperty(),
                        passwordError.textProperty());
            }
            @Override
            protected boolean computeValue() {
                return !usernameField.getText().trim().isEmpty()
                        && !passwordField.getText().isEmpty()
                        && usernameError.getText().isEmpty()
                        && passwordError.getText().isEmpty();
            }
        };
        loginBtn.disableProperty().bind(ready.not());
    }

    private void validateUsername() {
        String txt = usernameField.getText().trim();
        if (txt.isEmpty()) {
            usernameError.setText("Required.");
            setInvalid(usernameField);
        } else {
            usernameError.setText("");
            setValid(usernameField);
        }
    }

    private void validatePassword() {
        String txt = passwordField.getText();
        if (txt.isEmpty()) {
            passwordError.setText("Required.");
            setInvalid(passwordField);
        } else {
            passwordError.setText("");
            setValid(passwordField);
        }
    }

    @FXML
    protected void handleLogin() {
        messageLabel.setText("");
        validateUsername();
        validatePassword();
        if (!usernameError.getText().isEmpty() || !passwordError.getText().isEmpty()) {
            return;
        }

        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        try {
            List<Student> students = RegistrationService.loadStudents();
            for (Student s : students) {
                if (s.getUsername().equals(username) && s.getPassword().equals(password)) {
                    Main.currentStudent = s;
                    Main.switchScene("/com/example/registration/fxml/dashboard.fxml");
                    return;
                }
            }
            messageLabel.setText("Invalid username or password.");
        } catch (Exception e) {
            messageLabel.setText("Error reading users.");
            e.printStackTrace();
        }
    }

    @FXML
    protected void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit");
        alert.setHeaderText("Do you want to exit?");
        alert.setContentText("Are you sure you want to close the application?");
        alert.showAndWait().ifPresent(btn -> {
            if (btn.getButtonData().isDefaultButton() || btn.getText().equals("OK")) {
                System.exit(0);
            }
        });
    }

    @FXML
    protected void openRegisterStudent() throws Exception {
        Main.switchScene("/com/example/registration/fxml/register_student.fxml");
    }

    // Helpers to toggle CSS classes for visual feedback
    private void setInvalid(Control c) {
        c.getStyleClass().remove("valid");
        if (!c.getStyleClass().contains("invalid")) {
            c.getStyleClass().add("invalid");
        }
    }

    private void setValid(Control c) {
        c.getStyleClass().remove("invalid");
        if (!c.getStyleClass().contains("valid")) {
            c.getStyleClass().add("valid");
        }
    }
}
