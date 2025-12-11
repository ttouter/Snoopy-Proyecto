package com.example.concursorobotica;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // Configuración de la conexión
    private static final String URL = "jdbc:mysql://localhost:3306/concurso_robotica?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "app_robotica";
    private static final String PASS = "AppRobotica2025!";

    // Método estático para obtener la conexión
    public static Connection conectar() throws SQLException {
        try {
            // Cargar el driver (necesario en versiones antiguas de Java, opcional en nuevas pero recomendado)
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de MySQL", e);
        }
    }
}
