package com.example.concursorobotica.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.sql.SQLException;
import java.util.Optional;

public class ErrorHandler {

    public static void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void mostrarError(String titulo, String mensaje, Window owner) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        // Configurar como diálogo modal si hay owner
        if (owner != null) {
            alert.initOwner(owner);

            // Posicionar el diálogo cerca del centro de la ventana owner
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            if (owner instanceof Stage) {
                Stage ownerStage = (Stage) owner;
                stage.setX(ownerStage.getX() + ownerStage.getWidth()/2 - 200);
                stage.setY(ownerStage.getY() + ownerStage.getHeight()/2 - 100);
            }
        }

        alert.showAndWait();
    }

    public static void manejarErrorSQL(String operacion, SQLException e) {
        String mensaje = "Error en " + operacion + ": ";

        if (e.getErrorCode() == 1062) {
            mensaje += "Ya existe un registro con esos datos.";
        } else if (e.getErrorCode() == 1452) {
            mensaje += "El dato relacionado no existe.";
        } else if (e.getErrorCode() == 1045) {
            mensaje += "Credenciales incorrectas.";
        } else if (e.getErrorCode() == 1142) {
            mensaje += "Permisos insuficientes.";
        } else {
            mensaje += e.getMessage();
        }

        mostrarError("Error de Base de Datos", mensaje);
    }

    public static void manejarErrorSQL(String operacion, SQLException e, Window owner) {
        String mensaje = "Error en " + operacion + ": ";

        if (e.getErrorCode() == 1062) {
            mensaje += "Ya existe un registro con esos datos.";
        } else if (e.getErrorCode() == 1452) {
            mensaje += "El dato relacionado no existe.";
        } else if (e.getErrorCode() == 1045) {
            mensaje += "Credenciales incorrectas.";
        } else if (e.getErrorCode() == 1142) {
            mensaje += "Permisos insuficientes.";
        } else {
            mensaje += e.getMessage();
        }

        mostrarError("Error de Base de Datos", mensaje, owner);
    }

    public static void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void mostrarInfo(String titulo, String mensaje, Window owner) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        // Configurar como diálogo modal si hay owner
        if (owner != null) {
            alert.initOwner(owner);

            // Posicionar el diálogo cerca del centro de la ventana owner
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            if (owner instanceof Stage) {
                Stage ownerStage = (Stage) owner;
                stage.setX(ownerStage.getX() + ownerStage.getWidth()/2 - 200);
                stage.setY(ownerStage.getY() + ownerStage.getHeight()/2 - 100);
            }
        }

        alert.showAndWait();
    }

    public static void mostrarExito(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText("✓ " + titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void mostrarExito(String titulo, String mensaje, Window owner) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText("✓ " + titulo);
        alert.setContentText(mensaje);

        // Configurar como diálogo modal si hay owner
        if (owner != null) {
            alert.initOwner(owner);

            // Posicionar el diálogo cerca del centro de la ventana owner
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            if (owner instanceof Stage) {
                Stage ownerStage = (Stage) owner;
                stage.setX(ownerStage.getX() + ownerStage.getWidth()/2 - 200);
                stage.setY(ownerStage.getY() + ownerStage.getHeight()/2 - 100);
            }
        }

        alert.showAndWait();
    }

    public static boolean mostrarConfirmacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

    public static boolean mostrarConfirmacion(String titulo, String mensaje, Window owner) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);

        // Configurar como diálogo modal si hay owner
        if (owner != null) {
            alert.initOwner(owner);

            // Posicionar el diálogo cerca del centro de la ventana owner
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            if (owner instanceof Stage) {
                Stage ownerStage = (Stage) owner;
                stage.setX(ownerStage.getX() + ownerStage.getWidth()/2 - 200);
                stage.setY(ownerStage.getY() + ownerStage.getHeight()/2 - 100);
            }
        }

        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }
}