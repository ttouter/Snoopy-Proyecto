package com.example.concursorobotica;

import com.example.concursorobotica.model.Coach;
import com.example.concursorobotica.model.Evento;
import com.example.concursorobotica.model.Juez;
import com.example.concursorobotica.util.CoachDAO;
import com.example.concursorobotica.util.StageManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;

public class AdminController {

    // --- SECCIÓN 1: EVENTOS ---
    @FXML private ComboBox<Evento> eventoComboBox;
    @FXML private TextField nombreEventoField;
    @FXML private DatePicker fechaEventoPicker;
    @FXML private TextField lugarEventoField;

    // --- SECCIÓN 2: ASIGNACIÓN DE JUECES ---
    @FXML private ComboBox<Juez> juezComboBox;
    @FXML private ComboBox<String> categoriaComboBox;
    @FXML private TableView<JuezRow> tablaJuecesAsignados;
    @FXML private TableColumn<JuezRow, String> colJuezNombre;
    @FXML private TableColumn<JuezRow, String> colJuezEscuela;
    @FXML private TableColumn<JuezRow, String> colJuezCategoria;
    @FXML private TableColumn<JuezRow, Button> colJuezAccion;

    // --- SECCIÓN 3: PROMOCIÓN DE COACHES (TABLA NUEVA) ---
    @FXML private TableView<Coach> tablaCoaches;
    @FXML private TableColumn<Coach, String> colCoachNombre;
    @FXML private TableColumn<Coach, String> colCoachCorreo;
    @FXML private TableColumn<Coach, String> colCoachEscuela;
    @FXML private Button btnConvertir;

    @FXML private Label mensajeLabel;
    @FXML private Button btnVolverDashboard;

    private final CoachDAO coachDAO = new CoachDAO();
    private StageManager stageManager;
    private Evento eventoSeleccionado;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        System.out.println("Inicializando AdminController...");

        // 1. Configurar columnas Jueces Asignados
        if (colJuezNombre != null) {
            colJuezNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
            colJuezEscuela.setCellValueFactory(new PropertyValueFactory<>("escuela"));
            colJuezCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
            colJuezAccion.setCellValueFactory(new PropertyValueFactory<>("botonEliminar"));
        }

        // 2. Configurar columnas Coaches (Promoción)
        if (tablaCoaches != null) {
            System.out.println("Configurando tabla de Coaches...");
            colCoachNombre.setCellValueFactory(data -> data.getValue().nombreProperty());
            colCoachCorreo.setCellValueFactory(data -> data.getValue().correoProperty());
            colCoachEscuela.setCellValueFactory(data -> data.getValue().escuelaProperty());

            // ¡IMPORTANTE! Cargar datos inmediatamente
            cargarTablaCoaches();
        } else {
            System.err.println("ERROR CRÍTICO: tablaCoaches es NULL. Verifica el FXML.");
        }

        // 3. Cargar Combos
        if (eventoComboBox != null) {
            cargarEventosComboBox();
            cargarCategoriasComboBox();
            cargarJuecesDisponibles();

            eventoComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) handleSeleccionarEvento();
            });
        }
    }

    // --- LÓGICA DE PROMOCIÓN ---

    private void cargarTablaCoaches() {
        if (tablaCoaches != null) {
            List<Coach> coaches = coachDAO.obtenerCoachesParaPromocion();
            System.out.println("Coaches cargados en tabla: " + coaches.size());
            tablaCoaches.setItems(FXCollections.observableArrayList(coaches));
        }
    }

    @FXML
    private void handleConvertirEnJuez() {
        Coach seleccionado = tablaCoaches.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("⚠️ Selecciona un usuario de la lista para promoverlo.", "error");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Convertir a " + seleccionado.getNombre() + " en Juez?\n\n" +
                        "Podrá evaluar proyectos y mantendrá su cuenta actual.",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try (Connection conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall("{CALL PromoverCoachAJuez(?, ?)}")) {

                cstmt.setInt(1, seleccionado.getId());
                cstmt.registerOutParameter(2, Types.VARCHAR);
                cstmt.execute();

                String resultado = cstmt.getString(2);
                if (resultado != null && resultado.startsWith("ÉXITO")) {
                    mostrarMensaje("✅ Usuario promovido. Ahora puede ser asignado como juez.", "success");

                    // Actualizar listas:
                    cargarTablaCoaches();       // Desaparece de "Solo Coaches"
                    cargarJuecesDisponibles();  // Aparece en el combo de "Jueces"

                } else {
                    mostrarMensaje(resultado, "error");
                }
            } catch (Exception e) {
                e.printStackTrace();
                mostrarMensaje("Error: " + e.getMessage(), "error");
            }
        }
    }

    // --- MÉTODOS DE EVENTOS (Resumidos, igual que antes) ---

    @FXML private void handleSeleccionarEvento() {
        eventoSeleccionado = eventoComboBox.getValue();
        if (eventoSeleccionado != null) {
            mensajeLabel.setText("Gestionando: " + eventoSeleccionado.getNombre());
            mensajeLabel.setStyle("-fx-text-fill: #2c3e50; -fx-background-color: #e3f2fd; -fx-padding: 5;");
            cargarTablaAsignaciones(eventoSeleccionado.getId());
        }
    }

    // (Aquí van cargarEventosComboBox, cargarCategoriasComboBox, etc. Mismos de tu versión anterior)
    // Solo me aseguro de incluir los métodos necesarios para que compile.

    private void cargarEventosComboBox() {
        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_AdminListarEventos()}");
            ObservableList<Evento> eventos = FXCollections.observableArrayList();
            while (rs != null && rs.next()) {
                Date f = rs.getDate("fecha_evento");
                eventos.add(new Evento(rs.getInt("id_evento"), rs.getString("nombre_evento"), f!=null?f.toLocalDate():null, rs.getString("lugar")));
            }
            if(rs!=null) rs.close();
            eventoComboBox.setItems(eventos);
        } catch(Exception e){}
    }

    private void cargarCategoriasComboBox() {
        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_ListarNombresCategorias()}");
            ObservableList<String> cats = FXCollections.observableArrayList();
            while (rs != null && rs.next()) cats.add(rs.getString("nombre_categoria"));
            if(rs!=null) rs.close();
            categoriaComboBox.setItems(cats);
        } catch(Exception e){}
    }

    private void cargarJuecesDisponibles() {
        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL ListarJuecesDisponibles()}");
            ObservableList<Juez> jueces = FXCollections.observableArrayList();
            while (rs != null && rs.next()) {
                jueces.add(new Juez(rs.getInt("id_usuario"), rs.getString("nombre_completo")));
            }
            if(rs!=null) rs.close();
            juezComboBox.setItems(jueces);
        } catch(Exception e){}
    }

    private void cargarTablaAsignaciones(int idEvento) {
        if(tablaJuecesAsignados == null) return;
        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL Sp_ListarJuecesDeEvento(?)}", idEvento);
            ObservableList<JuezRow> filas = FXCollections.observableArrayList();
            while (rs != null && rs.next()) {
                int idJuez = rs.getInt("id_usuario");
                String cat = rs.getString("nombre_categoria");
                Button btn = new Button("X");
                btn.setStyle("-fx-background-color: #ffcdd2; -fx-text-fill: #c62828; -fx-font-weight: bold; -fx-cursor: hand;");
                btn.setOnAction(e -> eliminarAsignacion(idJuez, cat));
                filas.add(new JuezRow(rs.getString("nombres")+" "+rs.getString("apellidos"), rs.getString("escuela_proc"), cat, btn));
            }
            if(rs!=null) rs.close();
            tablaJuecesAsignados.setItems(filas);
        } catch(Exception e){}
    }

    private void eliminarAsignacion(int idJuez, String nombreCat) {
        if (eventoSeleccionado == null) return;
        try {
            int idCat = obtenerIdCategoria(nombreCat);
            DatabaseConnection.executeUpdate("{CALL QuitarJuezEvento(?, ?, ?)}", eventoSeleccionado.getId(), idJuez, idCat);
            mostrarMensaje("Juez removido", "success");
            cargarTablaAsignaciones(eventoSeleccionado.getId());
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleAsignarJuez() {
        if (eventoSeleccionado == null || juezComboBox.getValue() == null || categoriaComboBox.getValue() == null) {
            mostrarMensaje("Seleccione todo", "error"); return;
        }
        try {
            int idCat = obtenerIdCategoria(categoriaComboBox.getValue());
            try (Connection conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall("{CALL AsignarJuezEvento(?, ?, ?, ?)}")) {
                cstmt.setInt(1, eventoSeleccionado.getId());
                cstmt.setInt(2, juezComboBox.getValue().getId());
                cstmt.setInt(3, idCat);
                cstmt.registerOutParameter(4, Types.VARCHAR);
                cstmt.execute();
                String res = cstmt.getString(4);
                if (res.startsWith("ÉXITO")) { mostrarMensaje("Asignado", "success"); cargarTablaAsignaciones(eventoSeleccionado.getId()); }
                else mostrarMensaje(res, "error");
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML private void handleCrearEvento() { /* Tu lógica existente */ }
    @FXML private void handleEliminarEvento() { /* Tu lógica existente */ }
    @FXML private void handleVolverDashboard() { stageManager.navegarA("admin-dashboard-view.fxml", "Dashboard Admin"); }

    private int obtenerIdCategoria(String n) throws Exception {
        ResultSet rs = DatabaseConnection.executeQuery("{CALL ObtenerIdCategoriaPorNombre(?)}", n);
        int id = rs.next() ? rs.getInt(1) : 0; rs.close(); return id;
    }

    private void mostrarMensaje(String msg, String tipo) {
        if(mensajeLabel != null) {
            mensajeLabel.setText(msg);
            String color = tipo.equals("success") ? "#e8f5e9; -fx-text-fill: #2e7d32;" : "#ffebee; -fx-text-fill: #c62828;";
            mensajeLabel.setStyle(color + " -fx-padding: 8; -fx-background-radius: 5;");
        }
    }

    public static class JuezRow {
        private final SimpleStringProperty nombre, escuela, categoria;
        private final Button botonEliminar;
        public JuezRow(String n, String e, String c, Button b) {
            this.nombre = new SimpleStringProperty(n); this.escuela = new SimpleStringProperty(e);
            this.categoria = new SimpleStringProperty(c); this.botonEliminar = b;
        }
        public SimpleStringProperty nombreProperty() { return nombre; }
        public SimpleStringProperty escuelaProperty() { return escuela; }
        public SimpleStringProperty categoriaProperty() { return categoria; }
        public Button getBotonEliminar() { return botonEliminar; }
    }
}