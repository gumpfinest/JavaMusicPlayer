package com.musicplayer;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main application class for the Music Player.
 * Entry point for the JavaFX application.
 */
public class MusicPlayerApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create the main player view
        MusicPlayerController controller = new MusicPlayerController(primaryStage);
        
        // Create the scene
        Scene scene = new Scene(controller.getView(), 800, 600);
        
        // Load CSS stylesheet
        String css = getClass().getResource("/styles/style.css").toExternalForm();
        scene.getStylesheets().add(css);
        
        // Configure the stage
        primaryStage.setTitle("Music Player");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(400);
        
        // Handle application close
        primaryStage.setOnCloseRequest(e -> {
            controller.cleanup();
        });
        
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
