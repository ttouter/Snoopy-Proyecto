package com.example.concursorobotica;

import com.example.concursorobotica.util.StageManager;
import com.example.concursorobotica.util.ErrorHandler;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.ResultSet;

public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button btnGestionEventos;
    @FXML private Button btnReportes;
    @FXML private Button btnCerrarSesion;
    @FXML private Label lblEventosActivos;
    @FXML private Label lblEquiposRegistrados;
    @FXML private Label lblUsuariosActivos;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        String nombreUsuario = SessionManager.getNombreUsuario();
        welcomeLabel.setText("Bienvenido, " + (nombreUsuario != null ? nombreUsuario : "Administrador"));

        cargarEstadisticas();
        aplicarEstilos();
    }

    private void cargarEstadisticas() {
        try {
            if (lblEventosActivos != null) {
                String sqlEventos = "SELECT COUNT(*) as total FROM eventos WHERE activo = true";
                ResultSet rsEventos = DatabaseConnection.executeQuery(sqlEventos);
                if (rsEventos.next()) {
                    lblEventosActivos.setText(String.valueOf(rsEventos.getInt("total")));
                }
            }

            if (lblEquiposRegistrados != null) {
                String sqlEquipos = "SELECT COUNT(*) as total FROM equipos WHERE activo = true";
                ResultSet rsEquipos = DatabaseConnection.executeQuery(sqlEquipos);
                if (rsEquipos.next()) {
                    lblEquiposRegistrados.setText(String.valueOf(rsEquipos.getInt("total")));
                }
            }

            if (lblUsuariosActivos != null) {
                String sqlUsuarios = "SELECT COUNT(*) as total FROM usuarios WHERE activo = true";
                ResultSet rsUsuarios = DatabaseConnection.executeQuery(sqlUsuarios);
                if (rsUsuarios.next()) {
                    lblUsuariosActivos.setText(String.valueOf(rsUsuarios.getInt("total")));
                }
            }

        } catch (Exception e) {
            System.err.println("Error al cargar estadísticas: " + e.getMessage());
        }
    }

    private void aplicarEstilos() {
        System.out.println(" Dashboard cargado correctamente");
    }

    @FXML
    private void handleGestionEventos() {
        stageManager.navegarA("admin-view.fxml", "Concurso de Robótica - Gestión de Eventos");
    }

    @FXML
    private void handleReportes() {
        stageManager.navegarA("reportes-view.fxml", "Concurso de Robótica - Reportes del Sistema");
    }

    @FXML
    private void handleCerrarSesion() {
        try {
            SessionManager.cerrarSesion();
            stageManager.navegarA("login-view.fxml", "Concurso de Robótica - Sistema de Login");
        } catch (Exception e) {
            System.err.println("Error al cerrar sesión: " + e.getMessage());
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo cerrar sesión");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        alert.initOwner(stageManager.getPrimaryStage());
        alert.showAndWait();
    }
}