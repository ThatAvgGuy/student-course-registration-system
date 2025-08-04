package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Course;
import com.example.registration.model.RegistrationRecord;
import com.example.registration.service.RegistrationService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.*;

public class RegisterCourseController {
    @FXML private ListView<CheckBox> courseListView;
    @FXML private Label messageLabel;
    @FXML private Button updateBtn;

    private List<Course> allCourses;
    private Map<String, List<RegistrationRecord>> registrations;
    private Set<String> originalCodes;

    @FXML
    public void initialize() {
        if (Main.currentStudent == null) {
            try { Main.switchScene("/com/example/registration/fxml/login.fxml"); } catch (Exception e) { e.printStackTrace(); }
            return;
        }
        try {
            allCourses = RegistrationService.loadCourses();
            registrations = RegistrationService.loadRegistrations();
            String sid = Main.currentStudent.getId();
            List<RegistrationRecord> recs = new ArrayList<>(registrations.getOrDefault(sid, List.of()));
            originalCodes = new HashSet<>();
            for (RegistrationRecord r : recs) originalCodes.add(r.getCourseCode());

            for (Course c : allCourses) {
                CheckBox cb = new CheckBox(c.getCode() + " - " + c.getName() + " (" + c.getCredits() + " cr)");
                if (originalCodes.contains(c.getCode())) cb.setSelected(true);
                cb.selectedProperty().addListener((obs, old, nw) -> refreshButtonState());
                courseListView.getItems().add(cb);
            }

            refreshButtonState();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshButtonState() {
        Set<String> current = new HashSet<>();
        for (int i = 0; i < allCourses.size(); i++) {
            if (courseListView.getItems().get(i).isSelected()) {
                current.add(allCourses.get(i).getCode());
            }
        }
        updateBtn.setDisable(current.equals(originalCodes));
    }

    @FXML
    protected void handleRegister() {
        try {
            String sid = Main.currentStudent.getId();
            registrations = RegistrationService.loadRegistrations();
            List<RegistrationRecord> userRegs = new ArrayList<>(registrations.getOrDefault(sid, List.of()));
            Set<String> newSelection = new HashSet<>();
            for (int i = 0; i < allCourses.size(); i++) {
                if (courseListView.getItems().get(i).isSelected()) {
                    newSelection.add(allCourses.get(i).getCode());
                }
            }
            // Add new
            for (String code : newSelection) {
                boolean exists = userRegs.stream().anyMatch(r -> r.getCourseCode().equals(code));
                if (!exists) {
                    userRegs.add(new RegistrationRecord(code, LocalDate.now().toString()));
                }
            }
            // Remove deselected
            userRegs.removeIf(r -> !newSelection.contains(r.getCourseCode()));

            registrations.put(sid, userRegs);
            RegistrationService.saveRegistrations(registrations);
            originalCodes = new HashSet<>(newSelection);
            messageLabel.setText("Registration updated.");

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setTitle("Success");
            success.setHeaderText("Course Registration");
            success.setContentText("Courses updated successfully.");
            success.showAndWait();

            refreshButtonState();
        } catch (Exception e) {
            messageLabel.setText("Error updating.");
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error");
            error.setHeaderText("Registration failed");
            error.setContentText("There was a problem updating your courses.");
            error.showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    protected void goBack() throws Exception {
        Main.switchScene("/com/example/registration/fxml/dashboard.fxml");
    }
}
