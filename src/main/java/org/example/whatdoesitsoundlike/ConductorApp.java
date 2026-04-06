package org.example.whatdoesitsoundlike;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ConductorApp extends Application {
    
    private ConductorController controller;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConductorApp.class.getResource("conductor-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        scene.getStylesheets().add(ConductorApp.class.getResource("style.css").toExternalForm());
        
        controller = fxmlLoader.getController();

        stage.setTitle("Real-Time Algorithmic Music Conductor");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            if (controller != null) {
                controller.shutdown();
            }
            Platform.exit();
            System.exit(0);
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
