package com.example.concursorobotica;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

public class TerminosController {

    @FXML
    private TextArea txtTerminos;

    @FXML
    public void initialize() {
        txtTerminos.setText("""
                Bienvenido al Concurso de Robótica.

                Estos son los términos y condiciones del sistema.
                Puedes modificar este texto según lo que necesites.

                • El usuario acepta registrar solo información verdadera.
                • El sistema almacenará los datos del registro para fines administrativos.
                • Cualquier comportamiento indebido podrá causar sanciones.

                Gracias por participar.
                """);
    }

    @FXML
    private void handleVolver() {
        SceneNavigator.cambiarEscena("register-view.fxml");
    }
}
