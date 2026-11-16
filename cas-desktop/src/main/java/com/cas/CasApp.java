package com.cas;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Application entry point for the Computerized Accounting System desktop client.
 *
 * Runs with:  mvn clean javafx:run
 */
public class CasApp extends Application {

    public static final String APP_TITLE = "Computerized Accounting System";

    @Override
    public void init() {
        // Global safety net: log and show a friendly dialog instead of failing silently.
        // TODO: replace printStackTrace with SLF4J logging and a rotating log file.
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            throwable.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Unexpected Error");
            alert.setHeaderText("Something went wrong");
            alert.setContentText("The error has been logged. Please contact the system administrator.");
            alert.showAndWait();
        });
    }

    @Override
    public void start(Stage stage) throws Exception {
        // Enterprise theming (AtlantaFX). Swap for PrimerDark or a custom CSS theme if preferred.
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Parent root = FXMLLoader.load(Objects.requireNonNull(
                getClass().getResource("/com/cas/view/JournalEntryView.fxml"),
                "JournalEntryView.fxml not found on classpath"));

        Scene scene = new Scene(root, 1200, 750);
        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
