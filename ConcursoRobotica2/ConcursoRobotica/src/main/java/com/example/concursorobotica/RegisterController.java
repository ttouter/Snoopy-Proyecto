package com.example.concursorobotica;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import java.sql.*;
import java.util.regex.Pattern;

public class RegisterController {

    @FXML private TextField nombresField;
    @FXML private TextField apellidosField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Label strengthLabel;
    @FXML private ProgressBar strengthProgress;
    @FXML private Button togglePasswordBtn;
    @FXML private CheckBox termsCheckbox;
    @FXML private TextField tipoUsuarioField;

    @FXML private TextField escuelaProcField; // NUEVO: Campo para la escuela de procedencia

    private Connection connection;

    private static final String DB_URL = "jdbc:mysql://localhost:3307/concurso_robotica";
    private static final String DB_USER = "app_robotica";
    private static final String DB_PASSWORD = "AppRobotica2025!";

    @FXML
    public void initialize() {
        passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());

        passwordField.textProperty().addListener((o, oldV, newV) -> evaluarFuerzaPassword(newV));
        passwordVisibleField.textProperty().addListener((o, oldV, newV) -> evaluarFuerzaPassword(newV));

        configurarEstilosValidacion();
        inicializarConexionBD();
    }

    private void inicializarConexionBD() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (Exception ignored) {}
    }

    private void configurarEstilosValidacion() {
        // Asegurarse de incluir el nuevo campo en las validaciones de estilo
        TextField[] campos = {nombresField, apellidosField, emailField, tipoUsuarioField, escuelaProcField};

        for (TextField campo : campos) {
            if (campo != null) {
                campo.focusedProperty().addListener((obs, oldVal, newVal) -> {
                    if (newVal) {
                        campo.setStyle("-fx-background-color: #ffffff; -fx-border-color: #52C5CB; -fx-border-radius: 6; -fx-border-width: 2;");
                    } else {
                        campo.setStyle(campo.getText().isEmpty() ?
                                "-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0;" :
                                "-fx-background-color: #ffffff; -fx-border-color: #cbd5e0;");
                    }
                });
            }
        }
    }

    @FXML
    private void togglePasswordVisibility() {
        boolean mostrar = !passwordVisibleField.isVisible();

        passwordVisibleField.setVisible(mostrar);
        passwordVisibleField.setManaged(mostrar);

        passwordField.setVisible(!mostrar);
        passwordField.setManaged(!mostrar);

        togglePasswordBtn.setText(mostrar ? "OCULTAR" : "MOSTRAR");
    }

    private void evaluarFuerzaPassword(String password) {
        if (password == null || password.isEmpty()) {
            strengthProgress.setProgress(0);
            strengthLabel.setText("Muy débil");
            strengthLabel.setStyle("-fx-text-fill: #e53e3e;");
            return;
        }

        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) score++;

        strengthProgress.setProgress(score / 5.0);

        switch (score) {
            case 0, 1 -> {
                strengthLabel.setText("Muy débil");
                strengthLabel.setStyle("-fx-text-fill: #e53e3e;");
            }
            case 2 -> {
                strengthLabel.setText("Débil");
                strengthLabel.setStyle("-fx-text-fill: #ed8936;");
            }
            case 3 -> {
                strengthLabel.setText("Media");
                strengthLabel.setStyle("-fx-text-fill: #ecc94b;");
            }
            case 4 -> {
                strengthLabel.setText("Buena");
                strengthLabel.setStyle("-fx-text-fill: #48bb78;");
            }
            case 5 -> {
                strengthLabel.setText("Excelente");
                strengthLabel.setStyle("-fx-text-fill: #38a169;");
            }
        }
    }

    @FXML
    private void mostrarTerminos() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Términos y Condiciones");
        alert.setHeaderText("CONCURSO NACIONAL DE ROBÓTICA 2025");
        alert.setContentText("""
            ARTÍCULO 1 - PARTICIPACIÓN
            • El concurso está abierto a estudiantes de instituciones educativas reconocidas.
            • Cada participante debe registrarse con información veraz y completa.
            
            ARTÍCULO 2 - REQUISITOS TÉCNICOS
            • Los robots deben cumplir con las especificaciones técnicas publicadas.
            • Todo equipo debe pasar inspección técnica antes de la competencia.
            
            ARTÍCULO 3 - PROPIEDAD INTELECTUAL
            • Los participantes conservan los derechos de sus diseños y código.
            • La organización puede utilizar fotografías y videos para fines promocionales.
            
            ARTÍCULO 4 - PREMIOS
            • Los premios serán otorgados según el fallo del jurado calificador.
            • Las decisiones del jurado son definitivas e inapelables.
            
            ARTÍCULO 5 - RESPONSABILIDAD
            • Los participantes son responsables de su equipo durante todo el evento.
            • La organización no se hace responsable por daños o pérdidas de equipos personales.
            
            ARTÍCULO 6 - PRIVACIDAD
            • Los datos personales serán utilizados exclusivamente para fines del concurso.
            • No se compartirá información con terceros sin consentimiento expreso.
            
            Para más información, contacte al comité organizador.
            """);
        alert.getDialogPane().setPrefSize(600, 500);
        alert.showAndWait();
    }

    /**
     * Valida que el nombre o apellido:
     * 1. Solo contenga letras, espacios, acentos y ñ.
     * 2. No sea una cadena corta de caracteres aleatorios (ej. "GBRSBRBHDRGB").
     * Se requiere un mínimo de 3 letras distintas para considerar que no es un garabato.
     */
    private boolean validarNombre(String nombre) {
        String texto = nombre.trim();
        // 1. Verificar caracteres válidos (letras, espacios, acentos, ñ)
        if (!texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            return false;
        }

        // 2. Verificar si es un "garabato" (subjetivo, pero mejor que nada).
        // Si tiene al menos 5 caracteres, exigimos un mínimo de 3 vocales/consonantes diferentes.
        if (texto.length() >= 5) {
            // Eliminar espacios y convertir a minúsculas para el análisis de garabato
            String cleanText = texto.replaceAll("\\s+", "").toLowerCase();

            // Requerir una variedad mínima de 3 caracteres diferentes para evitar repeticiones extremas (AAAAAA) o garabatos cortos (asdf)
            if (cleanText.chars().distinct().count() < 3) {
                return false;
            }
        }

        return true;
    }

    /**
     * Verifica si ya existe un usuario activo con la misma combinación de nombres y apellidos.
     */
    private boolean nombreYApellidoExiste(String nombres, String apellidos) {
        try {
            String sql = "SELECT email FROM usuarios WHERE nombres = ? AND apellidos = ? AND activo = TRUE";
            ResultSet rs = DatabaseConnection.executeQuery(sql, nombres, apellidos);
            // Cita: la función executeQuery de DatabaseConnection devuelve un ResultSet si tiene éxito, sino retorna null.
            return rs != null && rs.next();

        } catch (Exception ignored) {
            return false;
        }
    }


    @FXML
    private void registrarUsuario() {
        // AHORA INCLUYE EL CAMPO DE ESCUELA EN LA VALIDACIÓN OBLIGATORIA
        if (!validarCamposObligatorios()) {
            mostrarAlerta("Campos Incompletos", "Por favor complete todos los campos obligatorios.", AlertType.ERROR);
            return;
        }

        String nombres = nombresField.getText().trim();
        String apellidos = apellidosField.getText().trim();
        String escuela = escuelaProcField.getText().trim(); // OBTENER VALOR DE LA ESCUELA

        // 1. VALIDACIÓN DE CARACTERES
        if (!validarNombre(nombres) || !validarNombre(apellidos)) {
            mostrarAlerta("Datos Inválidos", "El nombre o apellido no cumplen con el formato requerido. Deben contener letras y una mínima variedad de caracteres.", AlertType.ERROR);
            return;
        }

        if (!validarCorreo(emailField.getText())) {
            mostrarAlerta("Correo inválido", "Ingrese un correo válido.", AlertType.ERROR);
            return;
        }

        // 2. VALIDACIÓN DE DUPLICIDAD DE PERSONAS (Nombre y Apellido)
        if (nombreYApellidoExiste(nombres, apellidos)) {
            mostrarAlerta("Usuario Existente", "Ya existe un usuario activo registrado con ese nombre y apellido.", AlertType.WARNING);
            return;
        }

        if (!termsCheckbox.isSelected()) {
            mostrarAlerta("Términos", "Debe aceptar los términos.", AlertType.WARNING);
            return;
        }

        if (correoExiste(emailField.getText())) {
            mostrarAlerta("Correo existente", "El correo ya está registrado.", AlertType.WARNING);
            return;
        }

        if (!registrarEnBaseDatos()) {
            mostrarAlerta("Error", "No se pudo registrar al usuario. Revise la conexión o el log de errores.", AlertType.ERROR);
            return;
        }

        mostrarAlerta("Registro exitoso", "La cuenta ha sido creada correctamente.", AlertType.INFORMATION);
        limpiarFormulario();
        SceneNavigator.cambiarEscena("login-view.fxml");
    }

    private boolean validarCamposObligatorios() {
        // AHORA INCLUYE el campo de escuelaProcField en la lista de campos obligatorios
        return !(nombresField.getText().isEmpty() ||
                apellidosField.getText().isEmpty() ||
                emailField.getText().isEmpty() ||
                passwordField.getText().isEmpty() ||
                escuelaProcField.getText().isEmpty());
    }

    private boolean validarCorreo(String correo) {
        return correo.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Usa el procedimiento almacenado ObtenerUsuarioPorEmail para verificar existencia.
     */
    private boolean correoExiste(String correo) {
        try {
            // SP: ObtenerUsuarioPorEmail(IN p_email VARCHAR(100))
            String sql = "{CALL ObtenerUsuarioPorEmail(?)}";
            ResultSet rs = DatabaseConnection.executeQuery(sql, correo);
            return rs != null && rs.next();
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Usa el procedimiento almacenado RegistrarUsuario y pasa la escuela de procedencia.
     */
    private boolean registrarEnBaseDatos() {
        try {
            // SP: RegistrarUsuario(p_email, p_password_hash, p_nombres, p_apellidos, p_tipo_usuario, p_escuela_proc, OUT p_resultado, OUT p_usuario_id)
            String call = "{CALL RegistrarUsuario(?, ?, ?, ?, ?, ?, ?, ?)}";

            String escuelaProc = escuelaProcField.getText().trim(); // OBTENER LA ESCUELA

            try (Connection conn = DatabaseConnection.getConnection();
                 CallableStatement cstmt = conn.prepareCall(call)) {

                cstmt.setString(1, emailField.getText().trim());
                cstmt.setString(2, PasswordUtils.hashPassword(passwordField.getText()));
                cstmt.setString(3, nombresField.getText().trim());
                cstmt.setString(4, apellidosField.getText().trim());
                cstmt.setString(5, tipoUsuarioField.getText()); // 'COACH'
                cstmt.setString(6, escuelaProc); // PASAR LA ESCUELA
                cstmt.registerOutParameter(7, Types.VARCHAR); // p_resultado
                cstmt.registerOutParameter(8, Types.INTEGER); // p_usuario_id

                cstmt.execute();

                String resultado = cstmt.getString(7);
                return resultado != null && resultado.startsWith("ÉXITO");
            }
        } catch (Exception e) {
            System.err.println("Error al registrar en BD: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void limpiarFormulario() {
        nombresField.clear();
        apellidosField.clear();
        emailField.clear();
        passwordField.clear();
        passwordVisibleField.clear();
        escuelaProcField.clear(); // LIMPIAR EL NUEVO CAMPO
        termsCheckbox.setSelected(false);
    }

    private void mostrarAlerta(String titulo, String mensaje, AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }


    @FXML
    private void irALogin() {
        SceneNavigator.cambiarEscena("login-view.fxml");
    }
}