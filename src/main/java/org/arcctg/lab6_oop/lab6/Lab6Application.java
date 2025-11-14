package org.arcctg.lab6_oop.lab6;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Lab6Application extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("Lab6View.fxml"));
        Scene scene = new Scene(loader.load(), 600, 400);

        Lab6Controller controller = loader.getController();
        controller.setPrimaryStage(stage);

        stage.setTitle("Lab6 - Менеджер");
        stage.setX(50);
        stage.setY(50);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            controller.cleanup();
            Platform.exit();
        });
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}