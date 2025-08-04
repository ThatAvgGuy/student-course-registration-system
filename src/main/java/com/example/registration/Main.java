package com.example.registration;

import com.example.registration.model.Student;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;

public class Main extends Application {
    private static Stage primaryStage;
    public static Student currentStudent;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/registration/fxml/login.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/com/example/registration/css/styles.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Student Course Registration");
        stage.setOnCloseRequest(e -> {
            e.consume();
            exitConfirm();
        });
        stage.show();
    }

    public static void switchScene(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(Main.class.getResource("/com/example/registration/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
    }

    private void exitConfirm() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Exit");
        a.setHeaderText("Are you sure you want to exit?");
        a.showAndWait().ifPresent(btn -> {
            if (btn.getText().equals("OK") || btn.getButtonData().isDefaultButton()) {
                primaryStage.close();
            }
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
