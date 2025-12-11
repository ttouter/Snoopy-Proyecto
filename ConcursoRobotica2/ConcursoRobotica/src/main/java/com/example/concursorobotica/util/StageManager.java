package com.example.concursorobotica.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.io.IOException;

public class StageManager {

    private static StageManager instance;
    private Stage primaryStage;

    private StageManager() {}

    public static StageManager getInstance() {
        if (instance == null) {
            instance = new StageManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void navegarA(String fxmlFileName, String titulo) {
        System.out.println(" Navegando a: " + fxmlFileName);

        try {
            // Cargar FXML
            String ruta = "/com/example/concursorobotica/" +
                    (fxmlFileName.endsWith(".fxml") ? fxmlFileName : fxmlFileName + ".fxml");

            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent root = loader.load();

            // ✅ NUEVO: Forzar layout ANTES de crear la escena
            forzarLayoutInmediato(root);

            // Crear nueva escena
            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle(titulo);

            // ✅ NUEVO: Método mejorado para restaurar estado
            restaurarYForzarLayout();

            System.out.println(" Vista cargada exitosamente: " + fxmlFileName);

        } catch (IOException e) {
            System.err.println(" ERROR al cargar " + fxmlFileName + ": " + e.getMessage());
            e.printStackTrace();

            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Error de Navegación");
            alert.setHeaderText("No se pudo cargar la vista");
            alert.setContentText("Archivo: " + fxmlFileName + "\nError: " + e.getMessage());

            if (primaryStage != null) {
                alert.initOwner(primaryStage);
            }
            alert.showAndWait();
        }
    }

    /**
     * ✅ NUEVO: Forzar layout inmediato del root
     */
    private void forzarLayoutInmediato(Parent root) {
        // 1. Aplicar CSS inmediatamente
        root.applyCss();

        // 2. Forzar cálculo de layout
        root.layout();

        // 3. Si es un contenedor, forzar layout de hijos
        if (root instanceof javafx.scene.layout.Region) {
            ((javafx.scene.layout.Region) root).requestLayout();
        }
    }

    /**
     * ✅ NUEVO: Método mejorado para restaurar estado y forzar layout
     */
    private void restaurarYForzarLayout() {
        // Guardar estado actual
        boolean estabaMaximizada = primaryStage.isMaximized();
        double anchoOriginal = primaryStage.getWidth();
        double altoOriginal = primaryStage.getHeight();
        double xOriginal = primaryStage.getX();
        double yOriginal = primaryStage.getY();

        // Si estaba maximizada, primero restaurar tamaño normal
        if (estabaMaximizada) {
            primaryStage.setMaximized(false);
        }

        // Forzar múltiples ciclos de layout
        Platform.runLater(() -> {
            // CICLO 1: Layout inicial
            Parent root = primaryStage.getScene().getRoot();
            forzarLayoutInmediato(root);

            // Ajustar tamaño al contenido
            primaryStage.sizeToScene();

            // Asegurar tamaño mínimo
            double nuevoAncho = Math.max(primaryStage.getWidth(), 800);
            double nuevoAlto = Math.max(primaryStage.getHeight(), 600);
            primaryStage.setWidth(nuevoAncho);
            primaryStage.setHeight(nuevoAlto);

            // CICLO 2: Layout después de ajustar tamaño
            Platform.runLater(() -> {
                forzarLayoutInmediato(root);

                // CICLO 3: Layout final
                Platform.runLater(() -> {
                    forzarLayoutInmediato(root);

                    // Restaurar posición original
                    primaryStage.setX(xOriginal);
                    primaryStage.setY(yOriginal);

                    // Restaurar estado maximizado si estaba
                    if (estabaMaximizada) {
                        primaryStage.setMaximized(true);

                        // Último ciclo de layout cuando está maximizada
                        Platform.runLater(() -> {
                            forzarLayoutInmediato(root);
                        });
                    }
                });
            });
        });
    }

    /**
     * ✅ NUEVO: Método público para forzar refresh si es necesario
     */
    public void forzarRefresh() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            Platform.runLater(() -> {
                Parent root = primaryStage.getScene().getRoot();
                if (root != null) {
                    forzarLayoutInmediato(root);

                    // Si está maximizada, toggle para forzar redibujo
                    if (primaryStage.isMaximized()) {
                        boolean temp = primaryStage.isMaximized();
                        primaryStage.setMaximized(!temp);
                        Platform.runLater(() -> {
                            primaryStage.setMaximized(temp);
                        });
                    }
                }
            });
        }
    }
}