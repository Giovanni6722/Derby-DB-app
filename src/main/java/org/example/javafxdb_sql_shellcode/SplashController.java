package org.example.javafxdb_sql_shellcode;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashController {

    @FXML private ProgressBar progressBar;
    @FXML private Label loadingLabel;

    @FXML
    public void initialize() {
        final double[] progress = {0.0};

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(50), e -> {
                    progress[0] += 0.017;
                    progressBar.setProgress(progress[0]);

                    if (progress[0] > 0.3)  loadingLabel.setText("Connecting to database...");
                    if (progress[0] > 0.6)  loadingLabel.setText("Loading user data...");
                    if (progress[0] > 0.85) loadingLabel.setText("Almost ready...");
                })
        );

        timeline.setCycleCount(60);
        timeline.setOnFinished(e -> goToLogin());
        timeline.play();
    }

    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("login.fxml")
            );
            Scene loginScene = new Scene(loader.load(), 500, 400);
            Stage stage = (Stage) progressBar.getScene().getWindow();
            stage.setScene(loginScene);
            stage.setTitle("Login");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
