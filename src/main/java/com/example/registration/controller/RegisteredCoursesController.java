package com.example.registration.controller;

import com.example.registration.Main;
import com.example.registration.model.Course;
import com.example.registration.model.RegistrationRecord;
import com.example.registration.service.RegistrationService;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RegisteredCoursesController {
    @FXML private TableView<CourseRow> tableView;
    @FXML private TableColumn<CourseRow, String> codeCol;
    @FXML private TableColumn<CourseRow, String> nameCol;
    @FXML private TableColumn<CourseRow, Integer> creditsCol;
    @FXML private TableColumn<CourseRow, Button> actionCol;
    @FXML private Label messageLabel;

    public static class CourseRow {
        private final String code;
        private final String name;
        private final int credits;
        private final Button deleteButton;

        public CourseRow(String code, String name, int credits, Button deleteButton) {
            this.code = code;
            this.name = name;
            this.credits = credits;
            this.deleteButton = deleteButton;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public int getCredits() { return credits; }
        public Button getDeleteButton() { return deleteButton; }
    }

    @FXML
    public void initialize() {
        if (Main.currentStudent == null) {
            try { Main.switchScene("/com/example/registration/fxml/login.fxml"); } catch (Exception e) { e.printStackTrace(); }
            return;
        }

        codeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCode()));
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        creditsCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getCredits()));
        actionCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDeleteButton()));
        refreshTable();
    }

    private void refreshTable() {
        try {
            List<Course> courses = RegistrationService.loadCourses();
            Map<String, List<RegistrationRecord>> regs = RegistrationService.loadRegistrations();
            String sid = Main.currentStudent.getId();
            List<RegistrationRecord> userRegs = new ArrayList<>(regs.getOrDefault(sid, List.of()));
            tableView.getItems().clear();
            for (RegistrationRecord rec : userRegs) {
                Course c = courses.stream().filter(cc -> cc.getCode().equals(rec.getCourseCode())).findFirst().orElse(null);
                if (c != null) {
                    Button del = new Button("Delete");
                    del.getStyleClass().add("button-danger");
                    del.setOnAction(e -> {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Delete Course");
                        confirm.setHeaderText("Confirm deletion");
                        confirm.setContentText("Are you sure you want to delete " + c.getName() + "?");
                        confirm.showAndWait().ifPresent(btn2 -> {
                            if (btn2.getButtonData().isDefaultButton() || btn2.getText().equals("OK")) {
                                try {
                                    userRegs.removeIf(r -> r.getCourseCode().equals(c.getCode()));
                                    regs.put(sid, userRegs);
                                    RegistrationService.saveRegistrations(regs);
                                    refreshTable();
                                    messageLabel.setText("Deleted " + c.getName());
                                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                                    info.setTitle("Deleted");
                                    info.setHeaderText(null);
                                    info.setContentText(c.getName() + " has been removed from your registered courses.");
                                    info.showAndWait();
                                } catch (Exception ex) {
                                    messageLabel.setText("Error deleting");
                                    Alert err = new Alert(Alert.AlertType.ERROR);
                                    err.setTitle("Error");
                                    err.setHeaderText("Deletion failed");
                                    err.setContentText("Could not delete the course.");
                                    err.showAndWait();
                                    ex.printStackTrace();
                                }
                            }
                        });
                    });
                    tableView.getItems().add(new CourseRow(c.getCode(), c.getName(), c.getCredits(), del));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void goBack() throws Exception {
        Main.switchScene("/com/example/registration/fxml/dashboard.fxml");
    }
}
