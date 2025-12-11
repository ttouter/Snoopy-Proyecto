package com.example.concursorobotica;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Button;

public class CoachData {
    private final SimpleStringProperty nombre;
    private final SimpleObjectProperty<Button> boton;

    public CoachData(String nombre, Button boton) {
        this.nombre = new SimpleStringProperty(nombre);
        this.boton = new SimpleObjectProperty<>(boton);
    }

    public SimpleStringProperty nombreProperty() {
        return nombre;
    }

    public SimpleObjectProperty<Button> botonProperty() {
        return boton;
    }
}
