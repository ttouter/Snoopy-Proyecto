package com.example.concursorobotica;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
// AÑADE ESTA IMPORTACIÓN
import java.util.Arrays;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/concurso_robotica";
    private static final String USER = "app_robotica";
    private static final String PASSWORD = "AppRobotica2025!";

    private static Connection connection = null;

    static {
        try {
            // Intenta cargar el driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Si no encuentra el driver, muestra ayuda
            System.err.println("ERROR: Driver MySQL no encontrado.");
            System.err.println("Solución: Añade mysql-connector-java.jar al proyecto");
        }
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Intenta conectar
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Conexión establecida exitosamente.");
            }
            return connection;
        } catch (Exception e) {
            // IMPORTANTE: Imprimir el error para saber qué pasó
            System.err.println("❌ ERROR CRÍTICO DE CONEXIÓN:");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (Exception e) {
            // Manejo silencioso
        }
    }

    // En DatabaseConnection.java, modifica los métodos para incluir logs:
    public static ResultSet executeQuery(String sql, Object... params) {
        try {
            Connection conn = getConnection();
            if (conn == null) {
                System.err.println("ERROR: Conexión nula en executeQuery: " + sql);
                return null;
            }

            System.out.println("Ejecutando query: " + sql);
            if (params.length > 0) {
                System.out.println("Parámetros: " + Arrays.toString(params));
            }

            PreparedStatement stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            ResultSet rs = stmt.executeQuery();
            System.out.println("Query ejecutada exitosamente");
            return rs;
        } catch (Exception e) {
            System.err.println("ERROR en executeQuery: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static int executeUpdate(String sql, Object... params) {
        try {
            Connection conn = getConnection();
            if (conn == null) {
                return -1;
            }

            PreparedStatement stmt = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }

            return stmt.executeUpdate();
        } catch (Exception e) {
            return -1;
        }
    }

    public static boolean testConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            if (conn != null) {
                conn.close();
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }
}