package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class SeleccionarCategoriaController {

    @FXML private Button btnPrimaria;
    @FXML private Button btnSecundaria;
    @FXML private Button btnPreparatoria;
    @FXML private Button btnUniversidad;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        configurarPermisosBotones();
    }

    private void configurarPermisosBotones() {
        // 1. Deshabilitar todos por defecto
        btnPrimaria.setDisable(true);
        btnSecundaria.setDisable(true);
        btnPreparatoria.setDisable(true);
        btnUniversidad.setDisable(true);

        try {
            int idJuez = SessionManager.getIdUsuario();
            // Llamamos al SP que nos dice qué categorías tiene permitidas
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_Juez_ObtenerCategoriasAsignadas(?)}", idJuez);

            Set<String> categoriasPermitidas = new HashSet<>();
            while (rs != null && rs.next()) {
                categoriasPermitidas.add(rs.getString("nombre_categoria"));
            }
            if(rs != null) rs.close();

            // 2. Habilitar solo las asignadas
            if (categoriasPermitidas.contains("PRIMARIA")) btnPrimaria.setDisable(false);
            if (categoriasPermitidas.contains("SECUNDARIA")) btnSecundaria.setDisable(false);
            if (categoriasPermitidas.contains("PREPARATORIA")) btnPreparatoria.setDisable(false);
            if (categoriasPermitidas.contains("UNIVERSIDAD")) btnUniversidad.setDisable(false);

        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", "No se pudieron cargar los permisos del juez.");
        }
    }

    @FXML private void handleSeleccionarPrimaria() { navegarAEvaluacion("PRIMARIA"); }
    @FXML private void handleSeleccionarSecundaria() { navegarAEvaluacion("SECUNDARIA"); }
    @FXML private void handleSeleccionarPreparatoria() { navegarAEvaluacion("PREPARATORIA"); }
    @FXML private void handleSeleccionarUniversidad() { navegarAEvaluacion("UNIVERSIDAD"); }

    private void navegarAEvaluacion(String categoria) {
        SessionManager.setCategoriaEvaluacion(categoria);
        stageManager.navegarA("evaluarproyecto-view.fxml", "Evaluación - " + categoria);
    }

    @FXML
    private void handleVolverAlDashboard() {
        stageManager.navegarA("juez-dashboard-view.fxml", "Panel del Juez");
    }
}