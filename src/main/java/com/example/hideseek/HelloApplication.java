package com.example.hideseek;

import com.example.hideseek.ui.SetupView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new SetupView(), 800, 600);
        scene.getStylesheets().add(Objects.requireNonNull(
                HelloApplication.class.getResource("setup.css")
        ).toExternalForm());
        stage.setTitle("Hide & Seek Setup");
        stage.setFullScreen(true);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}