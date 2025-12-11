package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class EvaluarProyectoController {

    @FXML private Label categoriaTitleLabel;
    @FXML private Label proyectoTitleLabel;

    // El ComboBox debe usar la clase interna ProyectoOption
    @FXML private ComboBox<ProyectoOption> proyectosComboBox;
    @FXML private Label categoriaActualLabel;

    @FXML private VBox proyectoInfoBox;
    @FXML private Label nombreProyectoLabel;
    @FXML private Label descripcionLabel;
    @FXML private Label equipoDetalleLabel;
    @FXML private Label coachLabel;

    @FXML private VBox formularioEvaluacionBox;
    @FXML private VBox sinProyectoBox;

    // CHECKBOXES (Asegúrate que coincidan con los fx:id de tu FXML)
    @FXML private CheckBox checkRegistroFechas, checkJustificacionCambios, checkDiagramasImagenes, checkOrtografiaRedaccion, checkPresentacion;
    @FXML private CheckBox checkVideoAnimacion, checkDisenoInventor, checkAnalisisElementos, checkEnsamblePrototipo, checkModeloAcorde, checkSimulacionCalculos, checkRestriccionesMovimientos;

    @FXML private CheckBox checkSoftwareRobotC, checkUsoFunciones, checkComplejidad, checkJustificacionSecuencias, checkConocimientoEstructuras;
    @FXML private CheckBox checkDocAutonomo, checkVinculoAutonomo, checkSensoresProg, checkDocDriver;
    @FXML private CheckBox checkDemostracion, checkCumpleObjetivo, checkExplicacionRutina;

    @FXML private CheckBox checkPrototipoEstetico, checkEstructurasEstables, checkComponentesVex, checkProcesador, checkCentroGravedad;
    @FXML private CheckBox checkSistemasTransmision, checkUsoSensoresConst, checkSistemaNeumatico, checkVinculoJoystick, checkHabilidadJoystick, checkConocimientoAlcance;

    @FXML private Label puntuacionCalculadaLabel;
    @FXML private Label nivelLabel;
    @FXML private Button btnGuardar;

    private StageManager stageManager;
    private int equipoActualId = 0;
    private boolean modoLectura = false;
    private final Map<CheckBox, Integer> mapaPuntos = new HashMap<>();

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        String cat = SessionManager.getCategoriaEvaluacion();
        categoriaTitleLabel.setText(cat != null ? cat : "General");
        categoriaActualLabel.setText(cat != null ? cat : "-");

        inicializarMapaCriterios();
        cargarProyectos();
    }

    private void inicializarMapaCriterios() {
        CheckBox[] todos = {
                checkRegistroFechas, checkJustificacionCambios, checkDiagramasImagenes, checkOrtografiaRedaccion, checkPresentacion,
                checkVideoAnimacion, checkDisenoInventor, checkAnalisisElementos, checkEnsamblePrototipo, checkModeloAcorde, checkSimulacionCalculos, checkRestriccionesMovimientos,
                checkSoftwareRobotC, checkUsoFunciones, checkComplejidad, checkJustificacionSecuencias, checkConocimientoEstructuras,
                checkDocAutonomo, checkVinculoAutonomo, checkSensoresProg, checkDocDriver, checkDemostracion, checkCumpleObjetivo, checkExplicacionRutina,
                checkPrototipoEstetico, checkEstructurasEstables, checkComponentesVex, checkProcesador, checkCentroGravedad,
                checkSistemasTransmision, checkUsoSensoresConst, checkSistemaNeumatico, checkVinculoJoystick, checkHabilidadJoystick, checkConocimientoAlcance
        };

        for (CheckBox cb : todos) {
            if (cb != null) {
                mapaPuntos.put(cb, 1);
                cb.selectedProperty().addListener((obs, old, nev) -> calcularPuntuacion());
            }
        }
    }

    private void cargarProyectos() {
        proyectosComboBox.getItems().clear();
        String categoria = SessionManager.getCategoriaEvaluacion();
        int idJuez = SessionManager.getIdUsuario();

        try {
            // Llamada al SP permisivo
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_Juez_ListarProyectos(?, ?)}", idJuez, categoria);

            while (rs != null && rs.next()) {
                proyectosComboBox.getItems().add(new ProyectoOption(
                        rs.getInt("id_equipo"),
                        rs.getString("nombre_equipo"),
                        rs.getString("nombre_prototipo"),
                        rs.getString("estado_proyecto")
                ));
            }
            if (rs != null) rs.close();

            proyectosComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) cargarDetalleProyecto(newVal);
                else mostrarPanelVacio();
            });

        } catch (Exception e) {
            e.printStackTrace();
            // No mostramos alerta bloqueante aquí para no interrumpir la navegación si la BD está vacía
            System.err.println("Error cargando proyectos: " + e.getMessage());
        }
    }

    private void cargarDetalleProyecto(ProyectoOption proyecto) {
        this.equipoActualId = proyecto.id;
        sinProyectoBox.setVisible(false);
        proyectoInfoBox.setVisible(true);
        formularioEvaluacionBox.setVisible(true);

        nombreProyectoLabel.setText(proyecto.prototipo);
        equipoDetalleLabel.setText(proyecto.equipo);

        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_ObtenerDetalleProyecto(?)}", proyecto.id);
            if (rs != null && rs.next()) {
                descripcionLabel.setText("Institución: " + rs.getString("escuela_procedencia"));
                coachLabel.setText(rs.getString("coach"));
            }
            if(rs!=null) rs.close();
        } catch (Exception e) { e.printStackTrace(); }

        if ("EVALUADO".equals(proyecto.estado)) {
            activarModoLectura(true);
        } else {
            activarModoLectura(false);
            limpiarFormulario();
        }
    }

    private void limpiarFormulario() {
        for (CheckBox cb : mapaPuntos.keySet()) if (cb != null) cb.setSelected(false);
        calcularPuntuacion();
    }

    private void activarModoLectura(boolean activo) {
        this.modoLectura = activo;
        for (CheckBox cb : mapaPuntos.keySet()) if (cb != null) cb.setDisable(activo);
        btnGuardar.setDisable(activo);
        btnGuardar.setText(activo ? "PROYECTO YA EVALUADO" : "GUARDAR EVALUACIÓN");
        if(activo) ErrorHandler.mostrarInfo("Modo Lectura", "Este proyecto ya fue calificado.");
    }

    private void calcularPuntuacion() {
        if (mapaPuntos.isEmpty()) return;
        long cumplidos = mapaPuntos.keySet().stream().filter(cb -> cb != null && cb.isSelected()).count();
        double porcentaje = (double) cumplidos / mapaPuntos.size() * 100;

        int puntos;
        String nivel;

        if (porcentaje >= 95) { puntos = 10; nivel = "EXCELENTE"; }
        else if (porcentaje >= 80) { puntos = 8; nivel = "MUY BUENO"; }
        else if (porcentaje >= 60) { puntos = 6; nivel = "BUENO"; }
        else if (porcentaje >= 40) { puntos = 4; nivel = "REGULAR"; }
        else { puntos = 2; nivel = "DEFICIENTE"; }

        puntuacionCalculadaLabel.setText(String.valueOf(puntos));
        nivelLabel.setText(nivel);
    }

    @FXML
    private void handleGuardarEvaluacion() {
        if (modoLectura) return;
        if (!ErrorHandler.mostrarConfirmacion("Confirmar", "¿Guardar evaluación?")) return;

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement stmt = conn.prepareCall("{CALL Sp_EvaluarProyecto(?, ?, ?, ?, ?)}")) {

            stmt.setInt(1, equipoActualId);
            stmt.setInt(2, SessionManager.getIdUsuario());
            stmt.setInt(3, Integer.parseInt(puntuacionCalculadaLabel.getText()));
            stmt.registerOutParameter(4, Types.VARCHAR);
            stmt.registerOutParameter(5, Types.BOOLEAN);
            stmt.execute();

            if (stmt.getBoolean(5)) {
                ErrorHandler.mostrarExito("Guardado", stmt.getString(4));
                cargarProyectos(); // Recargar lista
            } else {
                ErrorHandler.mostrarError("Error", stmt.getString(4));
            }
        } catch (Exception e) {
            e.printStackTrace();
            ErrorHandler.mostrarError("Error", e.getMessage());
        }
    }

    @FXML private void handleCambiarCategoria() { stageManager.navegarA("seleccionar-categoria-view.fxml", "Seleccionar Categoría"); }
    @FXML private void handleSiguienteProyecto() { /* Lógica opcional de siguiente */ }

    private void mostrarPanelVacio() {
        sinProyectoBox.setVisible(true);
        proyectoInfoBox.setVisible(false);
        formularioEvaluacionBox.setVisible(false);
    }

    // CLASE INTERNA PARA EL COMBOBOX (IMPORTANTE PARA QUE NO DE ERROR)
    private static class ProyectoOption {
        int id;
        String equipo, prototipo, estado;
        public ProyectoOption(int id, String eq, String pro, String est) {
            this.id = id; this.equipo = eq; this.prototipo = pro; this.estado = est;
        }
        @Override public String toString() {
            return (estado.equals("EVALUADO") ? "✓ " : "○ ") + equipo + " - " + prototipo;
        }
    }
}