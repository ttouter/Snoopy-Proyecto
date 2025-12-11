package com.example.concursorobotica;

import com.example.concursorobotica.util.StageManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.Types;

public class CoachController {

    @FXML private ScrollPane mainScrollPane;
    @FXML private ComboBox<String> eventoComboBox;
    @FXML private ComboBox<String> categoriaComboBox;
    @FXML private TextField nombreEquipoField;
    @FXML private TextField nombreProyectoField;
    @FXML private TextArea descripcionProyectoArea;

    @FXML private FlowPane contenedorEquipos;

    @FXML private TextField nombreIntegranteField;
    @FXML private TextField edadIntegranteField;
    @FXML private TextField gradoIntegranteField;
    @FXML private Button btnAgregar;

    @FXML private Label mensajeLabel;
    @FXML private Label contadorIntegrantesLabel;
    @FXML private ListView<String> integrantesListView;
    @FXML private Button btnVolverInicio;

    private ObservableList<String> integrantesData = FXCollections.observableArrayList();
    private int equipoActualId = 0;
    private int integrantesRegistrados = 0;
    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();
        configurarComboboxes();

        // La lista de abajo es opcional ahora, pero la mantenemos sincronizada
        integrantesListView.setItems(integrantesData);

        cargarEventosDesdeBD();
        cargarTarjetasEquipos();
        actualizarContadorIntegrantes();
    }

    private void cargarTarjetasEquipos() {
        if (contenedorEquipos == null) return;
        contenedorEquipos.getChildren().clear();

        try {
            int idCoach = SessionManager.getIdUsuario();
            ResultSet rs = DatabaseConnection.executeQuery("{CALL ListarDetalleEquiposPorCoach(?)}", idCoach);

            if (rs != null) {
                boolean hayEquipos = false;
                while (rs.next()) {
                    hayEquipos = true;
                    int id = rs.getInt("id_equipo");
                    String equipo = rs.getString("nombre_equipo");
                    String proyecto = rs.getString("nombre_prototipo");
                    String evento = rs.getString("nombre_evento");
                    String categoria = rs.getString("nombre_categoria");
                    String estado = rs.getString("estado_proyecto");
                    int totalIntegrantes = rs.getInt("total_integrantes");
                    // Obtenemos la lista de nombres desde la BD
                    String listaNombres = rs.getString("nombres_integrantes");

                    VBox tarjeta = crearTarjeta(id, equipo, proyecto, evento, categoria, estado, totalIntegrantes, listaNombres);
                    contenedorEquipos.getChildren().add(tarjeta);
                }
                rs.close();

                if (!hayEquipos) {
                    contenedorEquipos.getChildren().add(new Label("No tienes equipos registrados. Usa el formulario de arriba."));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- DISEÑO DE TARJETA CON LISTA DE INTEGRANTES ---
    private VBox crearTarjeta(int id, String equipo, String proyecto, String evento, String categoria, String estado, int totalInt, String listaNombres) {
        VBox card = new VBox(10);
        card.setPrefWidth(850); // Tarjeta ancha
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: #e0e0e0; -fx-border-radius: 12;");
        card.setEffect(new DropShadow(5, Color.rgb(0,0,0,0.05)));

        // --- 1. Encabezado ---
        HBox top = new HBox(15);
        top.setAlignment(Pos.CENTER_LEFT);
        Label lblNom = new Label(equipo);
        lblNom.setStyle("-fx-font-weight: bold; -fx-font-size: 20; -fx-text-fill: #2c3e50;");

        Label lblCat = new Label(categoria);
        lblCat.setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #1565c0; -fx-padding: 4 10; -fx-background-radius: 15; -fx-font-weight: bold; -fx-font-size: 11;");

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Label lblEstado = new Label(estado.equals("EVALUADO") ? "✓ EVALUADO" : "PENDIENTE");
        lblEstado.setStyle("-fx-text-fill: " + (estado.equals("EVALUADO")?"#2e7d32":"#f57c00") + "; -fx-font-weight: bold; -fx-font-size: 11;");

        top.getChildren().addAll(lblNom, lblCat, sp, lblEstado);

        // --- 2. Detalles ---
        Label lblDetalle = new Label("📍 Evento: " + evento + "  |  🚀 Proyecto: " + proyecto);
        lblDetalle.setStyle("-fx-text-fill: #78909c; -fx-font-size: 13;");

        // --- 3. Lista de Integrantes (Visual) ---
        VBox boxIntegrantes = new VBox(5);
        boxIntegrantes.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 10; -fx-background-radius: 8;");
        Label lblTituloInt = new Label("Integrantes (" + totalInt + "/3):");
        lblTituloInt.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #5289CB;");

        Label lblNombres;
        if (listaNombres != null && !listaNombres.isEmpty()) {
            lblNombres = new Label("👤 " + listaNombres);
            lblNombres.setStyle("-fx-text-fill: #37474f; -fx-font-size: 14;");
        } else {
            lblNombres = new Label("⚠️ Sin integrantes registrados");
            lblNombres.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
        }
        boxIntegrantes.getChildren().addAll(lblTituloInt, lblNombres);

        // --- 4. Botón de Acción ---
        HBox bot = new HBox();
        bot.setAlignment(Pos.CENTER_RIGHT);

        Button btnAccion = new Button();
        if (totalInt < 3) {
            btnAccion.setText("➕ Agregar Integrante");
            btnAccion.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 20; -fx-background-radius: 5;");

            // ACCIÓN: Seleccionar y llevar al formulario
            btnAccion.setOnAction(e -> {
                this.equipoActualId = id;
                cargarIntegrantesDelEquipo(id); // Cargar datos internos
                mostrarMensaje("✅ Agregando integrante a: " + equipo, false);

                // Scroll arriba
                if (mainScrollPane != null) mainScrollPane.setVvalue(0.35);
                nombreIntegranteField.requestFocus();
            });
        } else {
            btnAccion.setText("✅ Equipo Completo");
            btnAccion.setDisable(true);
            btnAccion.setStyle("-fx-background-color: #bdc3c7; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        }

        bot.getChildren().add(btnAccion);

        card.getChildren().addAll(top, lblDetalle, new Separator(), boxIntegrantes, bot);
        return card;
    }

    // --- LÓGICA DE REGISTRO INTEGRANTES ---
    @FXML
    private void handleAgregarIntegrante() {
        if (equipoActualId == 0) {
            mostrarMensaje("⚠️ Selecciona un equipo en la lista de abajo (Botón verde).", true);
            return;
        }
        if (integrantesRegistrados >= 3) {
            mostrarMensaje("Este equipo ya está completo.", true);
            return;
        }

        String nombre = nombreIntegranteField.getText().trim();
        String edadTexto = edadIntegranteField.getText().trim();
        String gradoTexto = gradoIntegranteField.getText().trim();

        if (nombre.isEmpty() || edadTexto.isEmpty() || gradoTexto.isEmpty()) {
            mostrarMensaje("Complete todos los campos del integrante.", true);
            return;
        }

        try {
            int edad = Integer.parseInt(edadTexto);
            int grado = Integer.parseInt(gradoTexto);

            // SP: AgregarIntegrante
            try (var conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall("{CALL AgregarIntegrante(?, ?, ?, ?, ?)}")) {

                cstmt.setInt(1, equipoActualId);
                cstmt.setString(2, nombre);
                cstmt.setInt(3, edad);
                cstmt.setInt(4, grado);
                cstmt.registerOutParameter(5, Types.VARCHAR);
                cstmt.execute();

                String resultado = cstmt.getString(5);

                if (resultado != null && resultado.startsWith("ÉXITO")) {
                    limpiarCamposIntegrante();
                    mostrarMensaje("Integrante agregado exitosamente.", false);

                    // REFRESCAR TODO: Lista interna y Tarjetas visuales
                    cargarIntegrantesDelEquipo(equipoActualId);
                    cargarTarjetasEquipos();

                    // Foco para el siguiente
                    if (integrantesRegistrados < 3) {
                        nombreIntegranteField.requestFocus();
                    } else {
                        mostrarMensaje("¡Equipo completado!", false);
                    }
                } else {
                    mostrarMensaje(resultado, true);
                }
            }
        } catch (Exception e) {
            mostrarMensaje("Error: " + e.getMessage(), true);
        }
    }

    // --- HELPERS (Sin cambios mayores) ---
    private void cargarIntegrantesDelEquipo(int idEquipo) {
        integrantesData.clear();
        integrantesRegistrados = 0;
        try {
            ResultSet rs = DatabaseConnection.executeQuery("{CALL ListarIntegrantesPorEquipo(?)}", idEquipo);
            while (rs != null && rs.next()) {
                String info = rs.getString("nombre_completo") + " (" + rs.getInt("edad") + " años)";
                integrantesData.add(info);
                integrantesRegistrados++;
            }
            if(rs!=null) rs.close();
            actualizarContadorIntegrantes();
            verificarEstadoEquipo();
        } catch (Exception e) {}
    }

    private void actualizarContadorIntegrantes() {
        if (contadorIntegrantesLabel != null) {
            contadorIntegrantesLabel.setText(integrantesRegistrados + "/3");
            String color = (integrantesRegistrados == 3) ? "#27ae60" : "#e74c3c";
            contadorIntegrantesLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-background-color: #ecf0f1; -fx-padding: 3 8; -fx-background-radius: 5;");
        }
    }

    private void verificarEstadoEquipo() {
        boolean lleno = (integrantesRegistrados >= 3);
        btnAgregar.setDisable(lleno);
        nombreIntegranteField.setDisable(lleno);
        edadIntegranteField.setDisable(lleno);
        gradoIntegranteField.setDisable(lleno);
    }

    private void limpiarCamposIntegrante() {
        nombreIntegranteField.clear(); edadIntegranteField.clear(); gradoIntegranteField.clear();
    }

    private void mostrarMensaje(String msj, boolean error) {
        mensajeLabel.setText(msj);
        mensajeLabel.setStyle("-fx-text-fill: " + (error ? "#e74c3c" : "#27ae60") + "; -fx-font-weight: bold;");
    }

    @FXML private void handleRegistrarEquipo() {
        String nombre = nombreEquipoField.getText().trim();
        String proyecto = nombreProyectoField.getText().trim();
        String cat = categoriaComboBox.getValue();
        String ev = eventoComboBox.getValue();

        if (nombre.isEmpty() || proyecto.isEmpty() || cat == null || ev == null) {
            mostrarMensaje("Complete todos los campos del equipo.", true); return;
        }

        try {
            int idEv = obtenerIdEventoPorNombre(ev);
            int idCat = obtenerIdCategoriaPorNombre(cat);
            int idCoach = SessionManager.getIdUsuario();

            try (var conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall("{CALL RegistrarEquipo(?, ?, ?, ?, ?, ?, ?)}")) {
                cstmt.setString(1, nombre); cstmt.setString(2, proyecto);
                cstmt.setInt(3, idEv); cstmt.setInt(4, idCat); cstmt.setInt(5, idCoach);
                cstmt.registerOutParameter(6, Types.VARCHAR); cstmt.registerOutParameter(7, Types.INTEGER);
                cstmt.execute();

                if (cstmt.getString(6).startsWith("ÉXITO")) {
                    mostrarMensaje("Equipo registrado. Agregue integrantes abajo.", false);
                    cargarTarjetasEquipos(); // Refrescar tarjetas
                    nombreEquipoField.clear(); nombreProyectoField.clear();
                } else {
                    mostrarMensaje(cstmt.getString(6), true);
                }
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    private void configurarComboboxes() { categoriaComboBox.getItems().addAll("PRIMARIA", "SECUNDARIA", "PREPARATORIA", "UNIVERSIDAD"); }
    private void cargarEventosDesdeBD() {
        try {
            eventoComboBox.getItems().clear();
            ResultSet rs = DatabaseConnection.executeQuery("{CALL ListarEventosActivos()}");
            while(rs!=null && rs.next()) eventoComboBox.getItems().add(rs.getString("nombre_evento"));
        } catch(Exception e){}
    }

    // Helpers SQL simples
    private int obtenerIdEventoPorNombre(String n) { try { ResultSet rs=DatabaseConnection.executeQuery("{CALL ObtenerIdEventoPorNombre(?)}",n); return rs.next()?rs.getInt(1):0; }catch(Exception e){return 0;} }
    private int obtenerIdCategoriaPorNombre(String n) { try { ResultSet rs=DatabaseConnection.executeQuery("{CALL ObtenerIdCategoriaPorNombre(?)}",n); return rs.next()?rs.getInt(1):0; }catch(Exception e){return 0;} }

    @FXML private void handleNuevoRegistro() {
        equipoActualId = 0; integrantesRegistrados = 0;
        nombreEquipoField.clear(); nombreProyectoField.clear();
        integrantesData.clear();
        actualizarContadorIntegrantes();
        verificarEstadoEquipo();
    }
    @FXML private void handleVolverInicio() { SessionManager.cerrarSesion(); stageManager.navegarA("login-view.fxml", "Login"); }
}