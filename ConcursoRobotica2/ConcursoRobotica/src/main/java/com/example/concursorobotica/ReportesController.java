package com.example.concursorobotica;

import com.example.concursorobotica.util.ErrorHandler;
import com.example.concursorobotica.util.StageManager;
import com.example.concursorobotica.util.PDFExporter;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
// IMPORTANTE: Estas importaciones de beans son necesarias para las tablas
import javafx.beans.property.*;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.ResultSet;

public class ReportesController {

    // ===== REFERENCIAS FXML =====
    @FXML private TabPane tabPane;
    @FXML private TableView<Top3Data> tablaTopTres;
    @FXML private TableView<EquipoData> tablaEquiposCategoria;
    @FXML private TableView<EstadisticaData> tablaEstadisticas;

    @FXML private ComboBox<String> comboEventoTab1;
    @FXML private ComboBox<String> comboEventoTab2;
    @FXML private ComboBox<String> comboCategoriaTab2;

    @FXML private Label totalEquiposLabel;
    @FXML private Label totalParticipantesLabel;
    @FXML private Label equiposEvaluadosLabel;
    @FXML private Label eventosActivosLabel;

    // --- COLUMNAS TOP 3 ---
    @FXML private TableColumn<Top3Data, Integer> colPos;
    @FXML private TableColumn<Top3Data, String> colEvento;
    @FXML private TableColumn<Top3Data, String> colCategoria;
    @FXML private TableColumn<Top3Data, String> colEquipo;
    @FXML private TableColumn<Top3Data, String> colProyecto;
    @FXML private TableColumn<Top3Data, Integer> colPuntuacion;
    @FXML private TableColumn<Top3Data, String> colCoach;

    // --- COLUMNAS EQUIPOS ---
    @FXML private TableColumn<EquipoData, String> colCatCategoria;
    @FXML private TableColumn<EquipoData, String> colCatEvento;
    @FXML private TableColumn<EquipoData, String> colCatEquipo;
    @FXML private TableColumn<EquipoData, String> colCatProyecto;
    @FXML private TableColumn<EquipoData, String> colCatEstado;
    @FXML private TableColumn<EquipoData, String> colCatCoach;
    @FXML private TableColumn<EquipoData, Integer> colCatIntegrantes;

    // --- COLUMNAS ESTADÍSTICAS ---
    @FXML private TableColumn<EstadisticaData, String> colEstEvento;
    @FXML private TableColumn<EstadisticaData, String> colEstLugar;
    @FXML private TableColumn<EstadisticaData, String> colEstFecha;
    @FXML private TableColumn<EstadisticaData, Integer> colEstEquipos;
    @FXML private TableColumn<EstadisticaData, Integer> colEstParticipantes;
    @FXML private TableColumn<EstadisticaData, Integer> colEstEvaluados;
    @FXML private TableColumn<EstadisticaData, Integer> colEstPendientes;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        configurarColumnas();
        cargarDatosIniciales();
    }

    private void configurarColumnas() {
        // Configuración Top 3
        colPos.setCellValueFactory(d -> d.getValue().posicionProperty().asObject());
        colEvento.setCellValueFactory(d -> d.getValue().eventoProperty());
        colCategoria.setCellValueFactory(d -> d.getValue().categoriaProperty());
        colEquipo.setCellValueFactory(d -> d.getValue().equipoProperty());
        colProyecto.setCellValueFactory(d -> d.getValue().proyectoProperty());
        colPuntuacion.setCellValueFactory(d -> d.getValue().puntuacionProperty().asObject());
        colCoach.setCellValueFactory(d -> d.getValue().coachProperty());

        // Configuración Equipos
        colCatCategoria.setCellValueFactory(d -> d.getValue().categoriaProperty());
        colCatEvento.setCellValueFactory(d -> d.getValue().eventoProperty());
        colCatEquipo.setCellValueFactory(d -> d.getValue().equipoProperty());
        colCatProyecto.setCellValueFactory(d -> d.getValue().proyectoProperty());
        colCatEstado.setCellValueFactory(d -> d.getValue().estadoProperty());
        colCatCoach.setCellValueFactory(d -> d.getValue().coachProperty());
        colCatIntegrantes.setCellValueFactory(d -> d.getValue().integrantesProperty().asObject());

        // Configuración Estadísticas
        colEstEvento.setCellValueFactory(d -> d.getValue().eventoProperty());
        colEstLugar.setCellValueFactory(d -> d.getValue().lugarProperty());
        colEstFecha.setCellValueFactory(d -> d.getValue().fechaProperty());
        colEstEquipos.setCellValueFactory(d -> d.getValue().equiposProperty().asObject());
        colEstParticipantes.setCellValueFactory(d -> d.getValue().participantesProperty().asObject());
        colEstEvaluados.setCellValueFactory(d -> d.getValue().evaluadosProperty().asObject());
        colEstPendientes.setCellValueFactory(d -> d.getValue().pendientesProperty().asObject());
    }

    private void cargarDatosIniciales() {
        cargarComboBoxes();
        handleActualizar();
    }

    @FXML
    private void handleActualizar() {
        cargarDatosEquipos();
        cargarDatosTop3();
        cargarEstadisticas();
        cargarResumenEstadisticas();
    }

    // --- MÉTODOS DE CARGA DE DATOS ---

    private void cargarDatosEquipos() {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL Sp_ReporteEquipos(?, ?)}")) {

            String ev = comboEventoTab2.getValue();
            String cat = comboCategoriaTab2.getValue();

            cs.setString(1, ev);
            cs.setString(2, cat);

            ResultSet rs = cs.executeQuery();
            ObservableList<EquipoData> lista = FXCollections.observableArrayList();

            while (rs.next()) {
                lista.add(new EquipoData(
                        rs.getString("nombre_categoria"),
                        rs.getString("nombre_evento"),
                        rs.getString("nombre_equipo"),
                        rs.getString("nombre_proyecto"),
                        rs.getString("estado_proyecto"),
                        rs.getString("nombre_coach"),
                        rs.getInt("total_integrantes")
                ));
            }
            tablaEquiposCategoria.setItems(lista);

        } catch (Exception e) {
            e.printStackTrace();
            //ErrorHandler.mostrarError("Error", "No se pudieron cargar los equipos: " + e.getMessage(), stageManager.getPrimaryStage());
        }
    }

    private void cargarDatosTop3() {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL Sp_ReporteTop3(?)}")) {

            cs.setString(1, comboEventoTab1.getValue());
            ResultSet rs = cs.executeQuery();
            ObservableList<Top3Data> lista = FXCollections.observableArrayList();
            while (rs.next()) {
                lista.add(new Top3Data(
                        rs.getInt("posicion"),
                        rs.getString("nombre_evento"),
                        rs.getString("nombre_categoria"),
                        rs.getString("nombre_equipo"),
                        rs.getString("nombre_proyecto"),
                        rs.getInt("puntuacion_total"),
                        rs.getString("nombre_coach")
                ));
            }
            tablaTopTres.setItems(lista);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void cargarEstadisticas() {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL Sp_ReporteEstadisticas()}")) {
            ResultSet rs = cs.executeQuery();
            ObservableList<EstadisticaData> lista = FXCollections.observableArrayList();
            while (rs.next()) {
                lista.add(new EstadisticaData(
                        rs.getString("nombre_evento"),
                        rs.getString("lugar"),
                        rs.getString("fecha_evento"),
                        rs.getInt("total_equipos"),
                        rs.getInt("total_participantes"),
                        rs.getInt("equipos_evaluados"),
                        rs.getInt("equipos_pendientes")
                ));
            }
            tablaEstadisticas.setItems(lista);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void cargarResumenEstadisticas() {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL Sp_ObtenerResumenGeneral()}")) {
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                totalEquiposLabel.setText(String.valueOf(rs.getInt("total_equipos")));
                totalParticipantesLabel.setText(String.valueOf(rs.getInt("total_participantes")));
                equiposEvaluadosLabel.setText(String.valueOf(rs.getInt("evaluados")));
                eventosActivosLabel.setText(String.valueOf(rs.getInt("eventos_activos")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void cargarComboBoxes() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            ObservableList<String> evs = FXCollections.observableArrayList("Todos los eventos");
            try(CallableStatement cs = conn.prepareCall("{CALL Sp_ListarNombresEventos()}")) {
                ResultSet rs = cs.executeQuery();
                while(rs.next()) evs.add(rs.getString("nombre_evento"));
            }
            comboEventoTab1.setItems(evs); comboEventoTab2.setItems(evs);

            ObservableList<String> cats = FXCollections.observableArrayList("Todas las categorías");
            try(CallableStatement cs = conn.prepareCall("{CALL Sp_ListarNombresCategorias()}")) {
                ResultSet rs = cs.executeQuery();
                while(rs.next()) cats.add(rs.getString("nombre_categoria"));
            }
            comboCategoriaTab2.setItems(cats);
        } catch(Exception e){}
    }

    // --- ACCIONES ---

    @FXML private void handleLimpiarFiltros() {
        comboEventoTab1.getSelectionModel().clearSelection();
        comboEventoTab2.getSelectionModel().clearSelection();
        comboCategoriaTab2.getSelectionModel().clearSelection();
        handleActualizar();
    }

    @FXML private void handleVolverAlDashboard() {
        String rol = SessionManager.getTipoUsuario();
        String vista = "login-view.fxml";
        if("ADMIN".equals(rol)) vista = "admin-dashboard-view.fxml";
        else if("JUEZ".equals(rol)) vista = "juez-dashboard-view.fxml";
        else if("COACH".equals(rol)) vista = "coach-view.fxml";
        stageManager.navegarA(vista, "Dashboard");
    }

    @FXML private void handleExportarPDF() {
        PDFExporter.exportarReporteEquiposCompleto(stageManager.getPrimaryStage());
    }

    // =========================================================================
    // CLASES DE DATOS (MODELOS) - AQUÍ ESTÁ LA SOLUCIÓN
    // =========================================================================

    public static class EquipoData {
        private final StringProperty categoria;
        private final StringProperty evento;
        private final StringProperty equipo;
        private final StringProperty proyecto;
        private final StringProperty estado;
        private final StringProperty coach;
        private final IntegerProperty integrantes;

        public EquipoData(String c, String ev, String eq, String pr, String st, String co, int in) {
            this.categoria = new SimpleStringProperty(c);
            this.evento = new SimpleStringProperty(ev);
            this.equipo = new SimpleStringProperty(eq);
            this.proyecto = new SimpleStringProperty(pr);
            this.estado = new SimpleStringProperty(st);
            this.coach = new SimpleStringProperty(co);
            this.integrantes = new SimpleIntegerProperty(in);
        }

        // Estos son los métodos que JavaFX busca para llenar la tabla
        public StringProperty categoriaProperty() { return categoria; }
        public StringProperty eventoProperty() { return evento; }
        public StringProperty equipoProperty() { return equipo; }
        public StringProperty proyectoProperty() { return proyecto; }
        public StringProperty estadoProperty() { return estado; }
        public StringProperty coachProperty() { return coach; }
        public IntegerProperty integrantesProperty() { return integrantes; }

        // Getters normales
        public String getCategoria() { return categoria.get(); }
        public String getEquipo() { return equipo.get(); }
    }

    public static class Top3Data {
        private final IntegerProperty posicion;
        private final StringProperty evento, categoria, equipo, proyecto, coach;
        private final IntegerProperty puntuacion;

        public Top3Data(int p, String ev, String cat, String eq, String pro, int pts, String co) {
            this.posicion = new SimpleIntegerProperty(p);
            this.evento = new SimpleStringProperty(ev);
            this.categoria = new SimpleStringProperty(cat);
            this.equipo = new SimpleStringProperty(eq);
            this.proyecto = new SimpleStringProperty(pro);
            this.puntuacion = new SimpleIntegerProperty(pts);
            this.coach = new SimpleStringProperty(co);
        }

        public IntegerProperty posicionProperty() { return posicion; }
        public StringProperty eventoProperty() { return evento; }
        public StringProperty categoriaProperty() { return categoria; }
        public StringProperty equipoProperty() { return equipo; }
        public StringProperty proyectoProperty() { return proyecto; }
        public IntegerProperty puntuacionProperty() { return puntuacion; }
        public StringProperty coachProperty() { return coach; }
    }

    public static class EstadisticaData {
        private final StringProperty evento, lugar, fecha;
        private final IntegerProperty equipos, participantes, evaluados, pendientes;

        public EstadisticaData(String ev, String lu, String fe, int eq, int part, int eval, int pend) {
            this.evento = new SimpleStringProperty(ev);
            this.lugar = new SimpleStringProperty(lu);
            this.fecha = new SimpleStringProperty(fe);
            this.equipos = new SimpleIntegerProperty(eq);
            this.participantes = new SimpleIntegerProperty(part);
            this.evaluados = new SimpleIntegerProperty(eval);
            this.pendientes = new SimpleIntegerProperty(pend);
        }

        public StringProperty eventoProperty() { return evento; }
        public StringProperty lugarProperty() { return lugar; }
        public StringProperty fechaProperty() { return fecha; }
        public IntegerProperty equiposProperty() { return equipos; }
        public IntegerProperty participantesProperty() { return participantes; }
        public IntegerProperty evaluadosProperty() { return evaluados; }
        public IntegerProperty pendientesProperty() { return pendientes; }
    }
}