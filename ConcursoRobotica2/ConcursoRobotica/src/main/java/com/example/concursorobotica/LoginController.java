package com.example.concursorobotica;

import com.example.concursorobotica.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> profileComboBox;
    @FXML private Label mensajeLabel;

    private StageManager stageManager;

    @FXML
    public void initialize() {
        stageManager = StageManager.getInstance();

        // Cargar perfiles
        profileComboBox.getItems().addAll("Administrador", "Juez", "Coach");
        profileComboBox.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #52C5CB; -fx-border-width: 1.5; -fx-padding: 8; -fx-font-size: 14;");

        ocultarMensaje();
    }

    @FXML
    private void handleLoginAction() {
        String usuarioInput = usernameField.getText().trim();
        String contrasena = passwordField.getText();
        String perfil = profileComboBox.getValue();

        if (usuarioInput.isEmpty() || contrasena.isEmpty() || perfil == null) {
            mostrarMensaje("Por favor complete todos los campos", true);
            return;
        }

        try {
            if (validarCredencialesPorMetodo(usuarioInput, contrasena, perfil)) {
                mostrarMensaje("✓ Inicio de sesión exitoso", false);
                redirectToDashboard();
            } else {
                mostrarMensaje("Credenciales incorrectas o usuario inactivo", true);
            }
        } catch (Exception e) {
            mostrarMensaje("Error de conexión o validación. Verifique el servidor.", true);
            e.printStackTrace();
        }
    }

    private boolean validarCredencialesPorMetodo(String usuarioInput, String contrasena, String perfil) {
        String tipoUsuarioBD = convertirPerfilABD(perfil);
        // Usamos el procedimiento almacenado
        String llamadaProcedimiento = "{CALL sp_ObtenerDatosLogin(?, ?)}";

        Connection conn = null;
        CallableStatement cstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            cstmt = conn.prepareCall(llamadaProcedimiento);

            cstmt.setString(1, usuarioInput);
            cstmt.setString(2, tipoUsuarioBD);

            rs = cstmt.executeQuery();

            if (rs.next()) {
                boolean activo = rs.getBoolean("activo");
                if (!activo) return false;

                String passwordHash = rs.getString("password_hash");
                // Verificar contraseña
                boolean passwordCorrecta = PasswordUtils.verifyPassword(contrasena, passwordHash);

                if (passwordCorrecta) {
                    // === AQUÍ ESTABA EL ERROR: AHORA USAMOS UN SOLO MÉTODO CON 4 PARÁMETROS ===
                    SessionManager.setUsuarioActual(
                            rs.getString("nombres") + " " + rs.getString("apellidos"), // 1. Nombre
                            rs.getString("email"),       // 2. Email
                            rs.getString("tipo_usuario"),// 3. Rol
                            rs.getInt("id_usuario")      // 4. ID (Antes esto daba error)
                    );
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;

        } finally {
            // Cerrar recursos
            try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
            try { if (cstmt != null) cstmt.close(); } catch (SQLException ignored) {}
            try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        }

        return false;
    }

    private String convertirPerfilABD(String perfil) {
        if (perfil == null) return "";
        return switch (perfil.toLowerCase()) {
            case "administrador" -> "ADMIN";
            case "juez" -> "JUEZ";
            case "coach" -> "COACH";
            default -> "";
        };
    }

    private void redirectToDashboard() {
        String tipoReal = SessionManager.getTipoUsuario(); // Rol real de BD

        if ("ADMIN".equals(tipoReal)) {
            stageManager.navegarA("admin-dashboard-view.fxml", "Panel de Administración");
            return;
        }

        // Lógica para el ROL HÍBRIDO (Coach que es Juez)
        if ("COACH_JUEZ".equals(tipoReal)) {
            mostrarDialogoSeleccionRol();
            return;
        }

        // Usuarios normales
        if ("JUEZ".equals(tipoReal)) {
            SessionManager.setRolVisualizacion("JUEZ");
            stageManager.navegarA("juez-dashboard-view.fxml", "Panel de Juez");
        } else if ("COACH".equals(tipoReal)) {
            SessionManager.setRolVisualizacion("COACH");
            stageManager.navegarA("coach-view.fxml", "Panel de Coach");
        } else {
            stageManager.navegarA("login-view.fxml", "Login");
        }
    }

    // Diálogo para que el usuario híbrido elija dónde entrar
    private void mostrarDialogoSeleccionRol() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Selección de Perfil");
        alert.setHeaderText("Tienes acceso doble (Coach y Juez)");
        alert.setContentText("¿A qué panel deseas acceder?");

        ButtonType btnCoach = new ButtonType("Entrar como Coach");
        ButtonType btnJuez = new ButtonType("Entrar como Juez");
        ButtonType btnCancel = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(btnCoach, btnJuez, btnCancel);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == btnCoach) {
                SessionManager.setRolVisualizacion("COACH");
                stageManager.navegarA("coach-view.fxml", "Panel de Coach");
            } else if (result.get() == btnJuez) {
                SessionManager.setRolVisualizacion("JUEZ");
                stageManager.navegarA("juez-dashboard-view.fxml", "Panel de Juez");
            }
        }
    }

    @FXML
    private void handleIrARegistro() {
        stageManager.navegarA("register-view.fxml", "Registro de Usuario");
    }

    @FXML
    private void handleHelpAction() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda");
        alert.setHeaderText("Soporte Técnico");
        alert.setContentText("Contacte al administrador para soporte.");
        alert.initOwner(stageManager.getPrimaryStage());
        alert.showAndWait();
    }

    @FXML
    private void handleLimpiarCampos() {
        usernameField.clear();
        passwordField.clear();
        profileComboBox.setValue(null);
        ocultarMensaje();
    }

    @FXML
    private void handleEnterKey() {
        handleLoginAction();
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        if (mensajeLabel != null) {
            mensajeLabel.setText(mensaje);
            mensajeLabel.setStyle(esError ?
                    "-fx-text-fill: #d32f2f; -fx-font-weight: bold; -fx-font-size: 13; -fx-background-color: #ffebee; -fx-background-radius: 8; -fx-padding: 8 12; -fx-border-color: #ffcdd2; -fx-border-radius: 8;"
                    :
                    "-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 13; -fx-background-color: #e8f5e9; -fx-background-radius: 8; -fx-padding: 8 12; -fx-border-color: #c8e6c9; -fx-border-radius: 8;"
            );
            VBox parent = (VBox) mensajeLabel.getParent();
            if (parent != null) parent.setVisible(true);
        }
    }

    private void ocultarMensaje() {
        if (mensajeLabel != null) {
            mensajeLabel.setText("");
            VBox parent = (VBox) mensajeLabel.getParent();
            if (parent != null) parent.setVisible(false);
        }
    }
}