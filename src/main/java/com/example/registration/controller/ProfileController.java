package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Student;
import com.example.registration.service.RegistrationService;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class ProfileController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField programField;
    @FXML private TextField semesterField;
    @FXML private Label statusLabel;
    @FXML private Button saveBtn;

    private Student original;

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

        Student s = Main.currentStudent;
        original = new Student(
                s.getId(), s.getUsername(), s.getPassword(),
                s.getName(), s.getEmail(), s.getProgram(), s.getSemester()
        );
        nameField.setText(s.getName());
        emailField.setText(s.getEmail());
        programField.setText(s.getProgram());
        semesterField.setText(s.getSemester());

        // disable save unless something changed
        saveBtn.disableProperty().bind(
                Bindings.createBooleanBinding(() ->
                                nameField.getText().trim().equals(original.getName().trim()) &&
                                        emailField.getText().trim().equals(original.getEmail().trim()) &&
                                        programField.getText().trim().equals(original.getProgram().trim()) &&
                                        semesterField.getText().trim().equals(original.getSemester().trim()),
                        nameField.textProperty(), emailField.textProperty(),
                        programField.textProperty(), semesterField.textProperty()
                )
        );
    }

    @FXML
    protected void handleSave() {
        try {
            List<Student> students = RegistrationService.loadStudents();
            Student current = Main.currentStudent;
            for (int i = 0; i < students.size(); i++) {
                if (students.get(i).getId().equals(current.getId())) {
                    students.get(i).setName(nameField.getText().trim());
                    students.get(i).setEmail(emailField.getText().trim());
                    students.get(i).setProgram(programField.getText().trim());
                    students.get(i).setSemester(semesterField.getText().trim());
                    Main.currentStudent = students.get(i);
                    RegistrationService.saveStudents(students);
                    statusLabel.setText("Saved.");
                    return;
                }
            }
            statusLabel.setText("Student not found.");
        } catch (Exception e) {
            statusLabel.setText("Error saving.");
            e.printStackTrace();
        }
    }

    @FXML
    protected void goBack() throws Exception {
        Main.switchScene("/com/example/registration/fxml/dashboard.fxml");
    }
}
