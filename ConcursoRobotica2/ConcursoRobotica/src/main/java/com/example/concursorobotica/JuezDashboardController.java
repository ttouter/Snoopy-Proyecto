package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;

public class JuezDashboardController {

    @FXML private Label welcomeLabel;
    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        String nombreJuez = SessionManager.getNombreUsuario();
        String rolVisualizacion = SessionManager.getRolVisualizacion();

        welcomeLabel.setText("Bienvenido, " + rolVisualizacion + " " + nombreJuez);
    }

    @FXML
    private void handleEvaluarProyectos() {
        // ✅ VERIFICAR PERMISOS ANTES DE PERMITIR EVALUACIÓN
        if (!SessionManager.puedeAccederComoJuez()) {
            ErrorHandler.mostrarError("Acceso Denegado",
                    "No tiene permisos para evaluar proyectos como juez.",
                    stageManager.getPrimaryStage());
            return;
        }

        stageManager.navegarA("seleccionar-categoria-view.fxml",
                "Concurso de Robótica - Seleccionar Categoría");
    }

    @FXML
    private void handleVerReportes() {
        // ✅ VERIFICAR PERMISOS
        if (!SessionManager.puedeAccederComoJuez()) {
            ErrorHandler.mostrarError("Acceso Denegado",
                    "No tiene permisos para ver reportes de juez.",
                    stageManager.getPrimaryStage());
            return;
        }

        stageManager.navegarA("reportes-view.fxml",
                "Concurso de Robótica - Reportes");
    }

    @FXML
    private void handleCerrarSesion() {
        try {
            SessionManager.cerrarSesion();
            stageManager.navegarA("login-view.fxml",
                    "Concurso de Robótica - Sistema de Login");
        } catch (Exception e) {
            ErrorHandler.mostrarError("Error al cerrar sesión",
                    "No se pudo cerrar sesión: " + e.getMessage(),
                    stageManager.getPrimaryStage());
        }
    }

    // Método auxiliar para mostrar alertas (opcional - puedes usar ErrorHandler en su lugar)
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.initOwner(stageManager.getPrimaryStage());
        alert.showAndWait();
    }
}