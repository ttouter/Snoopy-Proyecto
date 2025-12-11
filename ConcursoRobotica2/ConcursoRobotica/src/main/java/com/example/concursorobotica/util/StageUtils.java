package com.example.concursorobotica.util;

import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

public class StageUtils {

    /**
     * Cambia la escena manteniendo el tamaño y posición actual de la ventana
     */
    public static void cambiarEscenaManteniendoTamanio(Stage stage, String fxmlPath, String titulo) throws IOException {
        // Guardar el estado actual de la ventana
        boolean maximizada = stage.isMaximized();
        double ancho = stage.getWidth();
        double alto = stage.getHeight();
        double x = stage.getX();
        double y = stage.getY();

        // Cargar la nueva escena
        FXMLLoader loader = new FXMLLoader(StageUtils.class.getResource(fxmlPath));
        Parent root = loader.load();
        Scene nuevaEscena = new Scene(root);

        // Aplicar la nueva escena
        stage.setScene(nuevaEscena);
        stage.setTitle(titulo);

        // Restaurar el tamaño y posición si no estaba maximizada
        if (!maximizada) {
            stage.setWidth(ancho);
            stage.setHeight(alto);
            stage.setX(x);
            stage.setY(y);
        }

        // Restaurar estado maximizado
        stage.setMaximized(maximizada);
    }

    /**
     * Abre una nueva ventana con el mismo tamaño que la ventana actual
     */
    public static Stage abrirVentanaConMismoTamanio(Window owner, String fxmlPath, String titulo) throws IOException {
        Stage nuevaStage = new Stage();

        // Si hay un owner, usar su tamaño
        if (owner != null && owner instanceof Stage) {
            Stage ownerStage = (Stage) owner;

            // Configurar como ventana hija
            nuevaStage.initOwner(owner);

            // Si el owner está maximizado, la nueva ventana no debe maximizarse
            // pero sí tomar un tamaño proporcional
            if (ownerStage.isMaximized()) {
                nuevaStage.setWidth(ownerStage.getWidth() * 0.8);
                nuevaStage.setHeight(ownerStage.getHeight() * 0.8);
                nuevaStage.centerOnScreen();
            } else {
                nuevaStage.setWidth(ownerStage.getWidth());
                nuevaStage.setHeight(ownerStage.getHeight());
                nuevaStage.setX(ownerStage.getX() + 20);
                nuevaStage.setY(ownerStage.getY() + 20);
            }
        } else {
            // Tamaño por defecto si no hay owner
            nuevaStage.setWidth(800);
            nuevaStage.setHeight(600);
            nuevaStage.centerOnScreen();
        }

        // Cargar y mostrar la escena
        FXMLLoader loader = new FXMLLoader(StageUtils.class.getResource(fxmlPath));
        Parent root = loader.load();
        Scene scene = new Scene(root);

        nuevaStage.setScene(scene);
        nuevaStage.setTitle(titulo);
        nuevaStage.show();

        return nuevaStage;
    }

    /**
     * Método para navegar entre ventanas principales
     */
    public static void navegarA(Stage stageActual, String fxmlPath, String titulo) {
        try {
            cambiarEscenaManteniendoTamanio(stageActual, fxmlPath, titulo);
        } catch (IOException e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error de Navegación",
                    "No se pudo cargar la vista: " + e.getMessage(), stageActual);
        }
    }
}