package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Student;
import com.example.registration.service.RegistrationService;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class RegisterStudentController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> programBox;
    @FXML private ComboBox<String> semesterBox;
    @FXML private Label messageLabel;
    @FXML private Button registerBtn;

    @FXML private Label usernameError;
    @FXML private Label passwordError;
    @FXML private Label nameError;
    @FXML private Label emailError;
    @FXML private Label programError;
    @FXML private Label semesterError;

    // Validation patterns
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z]+$");
    // full name: words with spaces, at least one letter, no leading/trailing
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]+(?: [A-Za-z]+)*$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    // Password: at least 8 chars, one upper, one lower, one digit, one special
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");

    @FXML
    public void initialize() {
        // Prefill program and semester options
        programBox.getItems().addAll("BCS", "BHM", "BCA");
        semesterBox.getItems().addAll("1", "2", "3", "4", "5", "6", "7", "8");

        // Real-time validation listeners
        usernameField.textProperty().addListener((obs, o, n) -> validateUsername());
        nameField.textProperty().addListener((obs, o, n) -> validateName());
        passwordField.textProperty().addListener((obs, o, n) -> validatePassword());
        emailField.textProperty().addListener((obs, o, n) -> validateEmail());
        programBox.valueProperty().addListener((obs, o, n) -> validateProgram());
        semesterBox.valueProperty().addListener((obs, o, n) -> validateSemester());

        // Enable register button only if all valid
        BooleanBinding allValid = new BooleanBinding() {
            {
                super.bind(usernameField.textProperty(),
                        nameField.textProperty(),
                        passwordField.textProperty(),
                        emailField.textProperty(),
                        programBox.valueProperty(),
                        semesterBox.valueProperty());
            }

            @Override
            protected boolean computeValue() {
                return isUsernameValid() && isNameValid() && isPasswordValid()
                        && isEmailValid() && isProgramSelected() && isSemesterSelected();
            }
        };
        registerBtn.disableProperty().bind(allValid.not());

        registerBtn.setOnAction(e -> handleRegister());
    }

    private boolean isUsernameValid() {
        return USERNAME_PATTERN.matcher(usernameField.getText().trim()).matches();
    }

    private boolean isNameValid() {
        return NAME_PATTERN.matcher(nameField.getText().trim()).matches();
    }

    private boolean isPasswordValid() {
        return PASSWORD_PATTERN.matcher(passwordField.getText()).matches();
    }

    private boolean isEmailValid() {
        return EMAIL_PATTERN.matcher(emailField.getText().trim()).matches();
    }

    private boolean isProgramSelected() {
        return programBox.getValue() != null && !programBox.getValue().isBlank();
    }

    private boolean isSemesterSelected() {
        return semesterBox.getValue() != null && !semesterBox.getValue().isBlank();
    }

    private void validateUsername() {
        String txt = usernameField.getText().trim();
        if (txt.isBlank()) {
            usernameError.setText("Required.");
            setInvalid(usernameField);
        } else if (!isUsernameValid()) {
            usernameError.setText("Only letters allowed.");
            setInvalid(usernameField);
        } else {
            usernameError.setText("");
            setValid(usernameField);
        }
    }

    private void validateName() {
        String txt = nameField.getText().trim();
        if (txt.isBlank()) {
            nameError.setText("Required.");
            setInvalid(nameField);
        } else if (!isNameValid()) {
            nameError.setText("Only letters and spaces allowed.");
            setInvalid(nameField);
        } else {
            nameError.setText("");
            setValid(nameField);
        }
    }

    private void validatePassword() {
        String txt = passwordField.getText();
        if (txt.isBlank()) {
            passwordError.setText("Required.");
            setInvalid(passwordField);
        } else if (!isPasswordValid()) {
            passwordError.setText("Min 8, upper+lower+digit+symbol.");
            setInvalid(passwordField);
        } else {
            passwordError.setText("");
            setValid(passwordField);
        }
    }

    private void validateEmail() {
        String txt = emailField.getText().trim();
        if (txt.isBlank()) {
            emailError.setText("Required.");
            setInvalid(emailField);
        } else if (!isEmailValid()) {
            emailError.setText("Invalid format.");
            setInvalid(emailField);
        } else {
            emailError.setText("");
            setValid(emailField);
        }
    }

    private void validateProgram() {
        if (!isProgramSelected()) {
            programError.setText("Select program.");
            setInvalid(programBox);
        } else {
            programError.setText("");
            setValid(programBox);
        }
    }

    private void validateSemester() {
        if (!isSemesterSelected()) {
            semesterError.setText("Select semester.");
            setInvalid(semesterBox);
        } else {
            semesterError.setText("");
            setValid(semesterBox);
        }
    }

    private void handleRegister() {
        // final validation
        validateUsername();
        validateName();
        validatePassword();
        validateEmail();
        validateProgram();
        validateSemester();

        if (!isUsernameValid() || !isNameValid() || !isPasswordValid() || !isEmailValid()
                || !isProgramSelected() || !isSemesterSelected()) {
            messageLabel.setText("Fix errors before registering.");
            return;
        }

        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String program = programBox.getValue();
        String semester = semesterBox.getValue();

        try {
            List<Student> students = RegistrationService.loadStudents();
            boolean exists = students.stream().anyMatch(s -> s.getUsername().equalsIgnoreCase(username));
            if (exists) {
                messageLabel.setText("Username already taken.");
                return;
            }
            String id = UUID.randomUUID().toString();
            Student newStudent = new Student(id, username, password, name, email, program, semester);
            students.add(newStudent);
            RegistrationService.saveStudents(students);
            messageLabel.setText("Registered successfully. You can now login.");
        } catch (Exception e) {
            messageLabel.setText("Registration failed.");
            e.printStackTrace();
        }
    }

    // style helpers
    private void setInvalid(Control c) {
        c.getStyleClass().remove("valid");
        if (!c.getStyleClass().contains("invalid")) c.getStyleClass().add("invalid");
    }

    private void setValid(Control c) {
        c.getStyleClass().remove("invalid");
        if (!c.getStyleClass().contains("valid")) c.getStyleClass().add("valid");
    }

    @FXML
    protected void goBack() throws Exception {
        Main.switchScene("/com/example/registration/fxml/login.fxml");
    }
}
