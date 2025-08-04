package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Student;
import com.example.registration.service.RegistrationService;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.control.*;

import java.util.Map;
import java.util.regex.Pattern;

public class DashboardController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> programBox;
    @FXML private ComboBox<String> semesterBox;
    @FXML private Button saveProfileBtn;
    @FXML private Label profileStatus;
    @FXML private Label welcomeLabel;


    @FXML private Label nameError;
    @FXML private Label emailError;
    @FXML private Label programError;
    @FXML private Label semesterError;

    @FXML private BarChart<String, Number> barChart;
    @FXML private CategoryAxis xAxis;
    @FXML private Button exitBtn;

    // improved name pattern: multi-word names with spaces
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]+(?: [A-Za-z]+)*$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @FXML
    public void initialize() {
        if (Main.currentStudent == null) {
            try {
                Main.switchScene("/com/example/registration/fxml/login.fxml");
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }

        // fill program/semester options
        programBox.getItems().addAll("BCS", "BHM", "BCA");
        semesterBox.getItems().addAll("1", "2", "3", "4", "5", "6", "7", "8");

        Student s = Main.currentStudent;
        welcomeLabel.setText("Welcome, " + s.getName() + "!");
        nameField.setText(s.getName());
        emailField.setText(s.getEmail());
        programBox.setValue(s.getProgram());
        semesterBox.setValue(s.getSemester());

        // lock program if already set (immutable after initial)
        if (s.getProgram() != null && !s.getProgram().isBlank()) {
            programBox.setDisable(true);
        }

        // validation listeners
        nameField.textProperty().addListener((obs, o, n) -> validateName());
        emailField.textProperty().addListener((obs, o, n) -> validateEmail());
        semesterBox.valueProperty().addListener((obs, o, n) -> validateSemester());

        // Save button enabling logic
        BooleanBinding allValid = new BooleanBinding() {
            {
                super.bind(nameField.textProperty(), emailField.textProperty(), semesterBox.valueProperty());
            }

            @Override
            protected boolean computeValue() {
                return isNameValid() && isEmailValid() && isSemesterSelected()
                        && hasChanges(s);
            }
        };
        saveProfileBtn.disableProperty().bind(allValid.not());

        saveProfileBtn.setOnAction(e -> {
            profileStatus.setText("");
            if (!isNameValid()) { nameError.setText("Only letters and spaces allowed."); }
            if (!isEmailValid()) { emailError.setText("Invalid email."); }
            if (!isSemesterSelected()) { semesterError.setText("Required."); }

            if (!isNameValid() || !isEmailValid() || !isSemesterSelected()) {
                return;
            }

            try {
                s.setName(nameField.getText().trim());
                s.setEmail(emailField.getText().trim());
                s.setSemester(semesterBox.getValue());
                var students = RegistrationService.loadStudents();
                for (int i = 0; i < students.size(); i++) {
                    if (students.get(i).getId().equals(s.getId())) {
                        students.set(i, s);
                        break;
                    }
                }
                RegistrationService.saveStudents(students);
                Main.currentStudent = s;
                profileStatus.setText("Profile saved.");
                // lock program if not already
                programBox.setDisable(true);
            } catch (Exception ex) {
                profileStatus.setText("Save failed.");
                ex.printStackTrace();
            }
        });

        exitBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Exit");
            alert.setHeaderText("Do you want to exit?");
            alert.setContentText("Are you sure you want to close the application?");
            alert.showAndWait().ifPresent(btn -> {
                if (btn.getButtonData().isDefaultButton() || btn.getText().equals("OK")) {
                    System.exit(0);
                }
            });
        });

        // load chart (last 6 months)
        try {
            Map<String, Long> monthly = RegistrationService.getMonthlyRegistrationCounts(s.getId(), 6);
            barChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Registrations");
            monthly.forEach((month, count) -> series.getData().add(new XYChart.Data<>(month, count)));
            barChart.getData().add(series);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean hasChanges(Student original) {
        return !nameField.getText().trim().equals(original.getName())
                || !emailField.getText().trim().equals(original.getEmail())
                || !semesterBox.getValue().equals(original.getSemester());
    }

    private boolean isNameValid() {
        return NAME_PATTERN.matcher(nameField.getText().trim()).matches();
    }

    private boolean isEmailValid() {
        return EMAIL_PATTERN.matcher(emailField.getText().trim()).matches();
    }

    private boolean isSemesterSelected() {
        return semesterBox.getValue() != null && !semesterBox.getValue().isBlank();
    }

    private void validateName() {
        if (nameField.getText().trim().isEmpty()) {
            nameError.setText("Required.");
        } else if (!isNameValid()) {
            nameError.setText("Only letters and spaces allowed.");
        } else {
            nameError.setText("");
        }
    }

    private void validateEmail() {
        if (emailField.getText().trim().isEmpty()) {
            emailError.setText("Required.");
        } else if (!isEmailValid()) {
            emailError.setText("Invalid format.");
        } else {
            emailError.setText("");
        }
    }

    private void validateSemester() {
        if (!isSemesterSelected()) {
            semesterError.setText("Required.");
        } else {
            semesterError.setText("");
        }
    }

    @FXML
    protected void openRegister() throws Exception {
        Main.switchScene("/com/example/registration/fxml/register_course.fxml");
    }

    @FXML
    protected void openRegistered() throws Exception {
        Main.switchScene("/com/example/registration/fxml/registered.fxml");
    }

    @FXML
    protected void handleLogout() throws Exception {
        Main.currentStudent = null;
        Main.switchScene("/com/example/registration/fxml/login.fxml");
    }
}
