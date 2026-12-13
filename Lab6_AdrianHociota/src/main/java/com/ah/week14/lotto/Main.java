
package com.ah.week14.lotto;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Create the Lotto Controller
        LottoController controller = new LottoController();

        // Build the interface
        Scene scene = new Scene(
                controller.createContent(),
                650,
                650
        );

        // Configure the application window
        primaryStage.setTitle("Lotto Number Generator");

        primaryStage.setScene(scene);

        primaryStage.setMinWidth(550);
        primaryStage.setMinHeight(600);

        primaryStage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
