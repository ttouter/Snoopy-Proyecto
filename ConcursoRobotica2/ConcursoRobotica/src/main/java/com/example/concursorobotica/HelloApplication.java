package com.example.concursorobotica;

import com.example.concursorobotica.util.StageManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        StageManager stageManager = StageManager.getInstance();
        stageManager.setPrimaryStage(stage);

        //  Necesario para navegación
        SceneNavigator.setStage(stage);

        URL fxmlUrl = getClass().getResource("login-view.fxml");
        if (fxmlUrl == null) {
            System.err.println("ERROR: No se pudo encontrar login-view.fxml");
            throw new IOException("No se pudo encontrar login-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(loader.load());

        stage.setTitle("Concurso de Robótica - Sistema de Login");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
        stage.show();

        Platform.runLater(() -> {
            stage.sizeToScene();
            stage.centerOnScreen();
        });
    }

    public static void main(String[] args) {
        launch();
    }
}
