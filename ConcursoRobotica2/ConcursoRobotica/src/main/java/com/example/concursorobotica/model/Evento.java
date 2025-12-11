package com.example.concursorobotica.model;

import java.time.LocalDate;

public class Evento {
    private int id;
    private String nombre;
    private LocalDate fecha;
    private String lugar;

    public Evento(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public Evento(int id, String nombre, LocalDate fecha, String lugar) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.lugar = lugar;
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    @Override
    public String toString() {
        return nombre + " (" + (fecha != null ? fecha.toString() : "Sin fecha") + ")";
    }
}