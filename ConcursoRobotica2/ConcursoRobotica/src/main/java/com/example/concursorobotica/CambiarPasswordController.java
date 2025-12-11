package com.example.concursorobotica;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class CambiarPasswordController implements Initializable {

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private VBox passwordStrengthBox;

    @FXML
    private Label strengthLabel;

    @FXML
    private ProgressBar strengthProgress;

    @FXML
    private VBox infoBox;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Mostrar información de recomendaciones
        infoBox.setVisible(true);

        // Configurar listeners para validación en tiempo real
        setupPasswordValidation();
    }

    private void setupPasswordValidation() {
        newPasswordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                validatePasswordStrength(newValue);
                passwordStrengthBox.setVisible(true);
            } else {
                passwordStrengthBox.setVisible(false);
            }
        });
    }

    private void validatePasswordStrength(String password) {
        int strength = calculatePasswordStrength(password);

        switch (strength) {
            case 0: // Débil
                strengthLabel.setText("Débil");
                strengthLabel.setStyle("-fx-text-fill: #FF4444;");
                strengthProgress.setProgress(0.3);
                strengthProgress.setStyle("-fx-accent: #FF4444;");
                break;
            case 1: // Media
                strengthLabel.setText("Media");
                strengthLabel.setStyle("-fx-text-fill: #FFAA00;");
                strengthProgress.setProgress(0.6);
                strengthProgress.setStyle("-fx-accent: #FFAA00;");
                break;
            case 2: // Fuerte
                strengthLabel.setText("Fuerte");
                strengthLabel.setStyle("-fx-text-fill: #00C851;");
                strengthProgress.setProgress(0.9);
                strengthProgress.setStyle("-fx-accent: #00C851;");
                break;
        }
    }

    private int calculatePasswordStrength(String password) {
        int score = 0;

        // Longitud mínima
        if (password.length() >= 8) score++;

        // Contiene mayúsculas y minúsculas
        if (password.matches(".*[A-Z].*") && password.matches(".*[a-z].*")) score++;

        // Contiene números
        if (password.matches(".*\\d.*")) score++;

        // Contiene caracteres especiales
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score++;

        if (score >= 4) return 2; // Fuerte
        if (score >= 2) return 1; // Media
        return 0; // Débil
    }

    @FXML
    private void handleCambiarPassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validaciones
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Error", "Por favor complete todos los campos.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            showAlert("Error", "Las contraseñas nuevas no coinciden.");
            return;
        }

        if (newPassword.length() < 8) {
            showAlert("Error", "La nueva contraseña debe tener al menos 8 caracteres.");
            return;
        }

        if (currentPassword.equals(newPassword)) {
            showAlert("Error", "La nueva contraseña debe ser diferente a la actual.");
            return;
        }

        // Aquí iría la lógica real de cambio de contraseña
        boolean cambioExitoso = cambiarPasswordEnSistema(currentPassword, newPassword);

        if (cambioExitoso) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION,
                    "¡Contraseña cambiada exitosamente!\n\n" +
                            "Tu contraseña ha sido actualizada. Por favor, inicia sesión nuevamente con tu nueva contraseña.",
                    ButtonType.OK);
            alert.setTitle("Éxito");
            alert.setHeaderText(null);
            alert.showAndWait();

            // Cerrar ventana
            Stage stage = (Stage) currentPasswordField.getScene().getWindow();
            stage.close();
        } else {
            showAlert("Error", "La contraseña actual es incorrecta.");
        }
    }

    @FXML
    private void handleCancelar() {
        // Confirmar cancelación
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Cancelación");
        alert.setHeaderText("¿Estás seguro de que quieres cancelar?");
        alert.setContentText("Los cambios no guardados se perderán.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            Stage stage = (Stage) currentPasswordField.getScene().getWindow();
            stage.close();
        }
    }

    private boolean cambiarPasswordEnSistema(String currentPassword, String newPassword) {
        // Simulación de cambio de contraseña
        // En una aplicación real, aquí se conectaría con la base de datos o servicio de autenticación
        return !currentPassword.isEmpty() && !newPassword.isEmpty();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}