
package com.ah.week12.application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void init() {
        System.out.println("STEP 1: JavaFX initialized");
    }

    @Override
    public void start(Stage stage) {
        System.out.println("STEP 2: Starting window");

        Label label = new Label("Hociota Hovers ATM");

        Scene scene = new Scene(label, 400, 300);

        stage.setTitle("Hociota Hovers ATM");
        stage.setScene(scene);
        stage.show();

        System.out.println("STEP 3: Window displayed");
    }

    public static void main(String[] args) {
        System.out.println("STEP 0: Main method started");
        launch(args);
    }
}
