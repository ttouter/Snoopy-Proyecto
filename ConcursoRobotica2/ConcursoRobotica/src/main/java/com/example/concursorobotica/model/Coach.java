package com.example.concursorobotica.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Coach {
    private final int id;
    private final StringProperty nombre;
    private final StringProperty correo;
    private final StringProperty escuela;

    public Coach(int id, String nombre, String correo, String escuela) {
        this.id = id;
        this.nombre = new SimpleStringProperty(nombre);
        this.correo = new SimpleStringProperty(correo);
        this.escuela = new SimpleStringProperty(escuela);
    }

    // Getters y Properties (Necesarios para el TableView)
    public int getId() { return id; }

    public String getNombre() { return nombre.get(); }
    public StringProperty nombreProperty() { return nombre; }

    public String getCorreo() { return correo.get(); }
    public StringProperty correoProperty() { return correo; }

    public String getEscuela() { return escuela.get(); }
    public StringProperty escuelaProperty() { return escuela; }

    @Override
    public String toString() { return getNombre(); }
}