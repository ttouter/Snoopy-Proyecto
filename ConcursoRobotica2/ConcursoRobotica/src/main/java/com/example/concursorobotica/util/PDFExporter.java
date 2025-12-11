package com.example.concursorobotica.util;

import com.aspose.pdf.*;
import com.example.concursorobotica.DatabaseConnection;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PDFExporter {

    // ========== MÉTODO AUXILIAR PARA COLORES RGB ==========
    private static Color crearColorRGB(int r, int g, int b) {
        // Convertir valores 0-255 a 0.0-1.0
        return Color.fromRgb(r / 255.0f, g / 255.0f, b / 255.0f);
    }

    public static void exportarTop3PDF(Stage stage) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar Reporte Top 3");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
            );

            String defaultName = "Top3_Robótica_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".pdf";
            fileChooser.setInitialFileName(defaultName);

            File file = fileChooser.showSaveDialog(stage);
            if (file == null) return;

            Document pdfDocument = new Document();
            Page page = pdfDocument.getPages().add();

            StringBuilder dataContent = new StringBuilder();
            int totalEquipos = 0;

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sqlTop3 = "SELECT * FROM reporte_top_tres WHERE posicion <= 3 ORDER BY posicion";

                try (PreparedStatement pstmt = conn.prepareStatement(sqlTop3);
                     ResultSet rs = pstmt.executeQuery()) {

                    while (rs.next()) {
                        dataContent.append("Posición: ").append(rs.getInt("posicion")).append("\n")
                                .append("Categoría: ").append(rs.getString("nombre_categoria")).append("\n")
                                .append("Equipo: ").append(rs.getString("nombre_equipo")).append("\n")
                                .append("Proyecto: ").append(rs.getString("nombre_proyecto")).append("\n")
                                .append("Puntuación: ").append(rs.getInt("puntuacion_total")).append("/10\n")
                                .append("Coach: ").append(rs.getString("nombre_coach")).append("\n")
                                .append("Integrantes: ").append(rs.getString("integrantes")).append("\n")
                                .append("Evento: ").append(rs.getString("nombre_evento")).append("\n")
                                .append("Lugar: ").append(rs.getString("lugar")).append("\n")
                                .append("Fecha: ").append(rs.getString("fecha_evento")).append("\n")
                                .append("-----------------------------------\n");
                        totalEquipos++;
                    }
                }

                if (totalEquipos == 0) {
                    String sqlEquiposEvaluados = "SELECT " +
                            "c.nombre_categoria, " +
                            "e.nombre_equipo, " +
                            "e.nombre_proyecto, " +
                            "eva.puntuacion_total, " +
                            "CONCAT(u.nombres, ' ', u.apellidos) AS coach, " +
                            "ev.nombre_evento " +
                            "FROM evaluaciones eva " +
                            "JOIN equipos e ON eva.id_equipo = e.id_equipo " +
                            "JOIN categorias c ON e.id_categoria = c.id_categoria " +
                            "JOIN usuarios u ON e.id_coach = u.id_usuario " +
                            "JOIN eventos ev ON e.id_evento = ev.id_evento " +
                            "WHERE eva.puntuacion_total IS NOT NULL " +
                            "ORDER BY eva.puntuacion_total DESC " +
                            "LIMIT 5";

                    try (PreparedStatement pstmt = conn.prepareStatement(sqlEquiposEvaluados);
                         ResultSet rs = pstmt.executeQuery()) {

                        dataContent.append("=== EQUIPOS EVALUADOS (Top 5) ===\n\n");
                        int pos = 1;
                        while (rs.next()) {
                            dataContent.append("Lugar: ").append(pos).append("\n")
                                    .append("Categoría: ").append(rs.getString("nombre_categoria")).append("\n")
                                    .append("Equipo: ").append(rs.getString("nombre_equipo")).append("\n")
                                    .append("Proyecto: ").append(rs.getString("nombre_proyecto")).append("\n")
                                    .append("Puntuación: ").append(rs.getInt("puntuacion_total")).append("/10\n")
                                    .append("Coach: ").append(rs.getString("coach")).append("\n")
                                    .append("Evento: ").append(rs.getString("nombre_evento")).append("\n")
                                    .append("-----------------------------------\n");
                            pos++;
                            totalEquipos++;
                        }
                    }
                }
            }

            // ========== TÍTULO PRINCIPAL ==========
            TextFragment title = new TextFragment("REPORTE TOP 3 - CONCURSO DE ROBÓTICA\n");
            title.getTextState().setFontSize(20);
            title.getTextState().setFontStyle(FontStyles.Bold);
            title.getTextState().setForegroundColor(crearColorRGB(82, 137, 203));
            title.setHorizontalAlignment(HorizontalAlignment.Center);
            page.getParagraphs().add(title);

            TextFragment fecha = new TextFragment("Generado: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()) + "\n\n");
            fecha.getTextState().setFontSize(10);
            fecha.setHorizontalAlignment(HorizontalAlignment.Center);
            page.getParagraphs().add(fecha);

            TextFragment stats = new TextFragment("Total de equipos en reporte: " + totalEquipos + "\n\n");
            stats.getTextState().setFontSize(11);
            stats.getTextState().setFontStyle(FontStyles.Italic);
            page.getParagraphs().add(stats);

            if (totalEquipos > 0) {
                TextFragment content = new TextFragment(dataContent.toString());
                content.getTextState().setFontSize(11);
                content.getTextState().setFont(FontRepository.findFont("Courier"));
                page.getParagraphs().add(content);
            } else {
                TextFragment noData = new TextFragment("No hay equipos evaluados en el sistema.\n");
                noData.getTextState().setFontSize(12);
                noData.getTextState().setFontStyle(FontStyles.Bold);
                noData.setHorizontalAlignment(HorizontalAlignment.Center);
                page.getParagraphs().add(noData);
            }

            TextFragment footer = new TextFragment("\n\n--- Sistema de Gestión de Concurso de Robótica ---\nReporte generado automáticamente");
            footer.getTextState().setFontSize(8);
            footer.getTextState().setForegroundColor(Color.getGray());
            footer.setHorizontalAlignment(HorizontalAlignment.Center);
            page.getParagraphs().add(footer);

            pdfDocument.save(file.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("✗ Error al exportar PDF Top 3: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void exportarReporteEquiposCompleto(Stage stage) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar Reporte Completo de Equipos");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

            String defaultName = "Equipos_Completo_" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf";
            fileChooser.setInitialFileName(defaultName);

            File file = fileChooser.showSaveDialog(stage);
            if (file == null) return;

            Document pdfDocument = new Document();
            Page page = pdfDocument.getPages().add();

            // ========== TÍTULO PRINCIPAL ==========
            TextFragment title = new TextFragment("REPORTE COMPLETO DE EQUIPOS EVALUADOS\nCONCURSO DE ROBÓTICA\n\n");
            title.getTextState().setFontSize(18);
            title.getTextState().setFontStyle(FontStyles.Bold);
            title.getTextState().setForegroundColor(crearColorRGB(82, 89, 203));
            title.setHorizontalAlignment(HorizontalAlignment.Center);
            page.getParagraphs().add(title);

            StringBuilder reporteCompleto = new StringBuilder();
            int totalEquipos = 0;
            int totalEvaluados = 0;
            int totalPendientes = 0;

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sqlStats = "SELECT " +
                        "(SELECT COUNT(*) FROM equipos WHERE activo = TRUE) AS total_equipos, " +
                        "(SELECT COUNT(*) FROM equipos WHERE estado_proyecto = 'EVALUADO' AND activo = TRUE) AS evaluados, " +
                        "(SELECT COUNT(*) FROM equipos WHERE estado_proyecto = 'PENDIENTE' AND activo = TRUE) AS pendientes";

                try (PreparedStatement pstmt = conn.prepareStatement(sqlStats);
                     ResultSet rs = pstmt.executeQuery()) {

                    if (rs.next()) {
                        totalEquipos = rs.getInt("total_equipos");
                        totalEvaluados = rs.getInt("evaluados");
                        totalPendientes = rs.getInt("pendientes");

                        reporteCompleto.append("=== ESTADÍSTICAS GENERALES ===\n")
                                .append("Total de equipos registrados: ").append(totalEquipos).append("\n")
                                .append("Equipos evaluados: ").append(totalEvaluados).append("\n")
                                .append("Equipos pendientes: ").append(totalPendientes).append("\n")
                                .append("Porcentaje evaluado: ").append(totalEquipos > 0 ?
                                        String.format("%.1f%%", (totalEvaluados * 100.0) / totalEquipos) : "0%")
                                .append("\n\n");
                    }
                }

                reporteCompleto.append("=== EQUIPOS POR CATEGORÍA ===\n");
                String sqlPorCategoria = "SELECT " +
                        "c.nombre_categoria, " +
                        "COUNT(e.id_equipo) AS total, " +
                        "SUM(CASE WHEN e.estado_proyecto = 'EVALUADO' THEN 1 ELSE 0 END) AS evaluados, " +
                        "SUM(CASE WHEN e.estado_proyecto = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes " +
                        "FROM categorias c " +
                        "LEFT JOIN equipos e ON c.id_categoria = e.id_categoria AND e.activo = TRUE " +
                        "GROUP BY c.id_categoria, c.nombre_categoria " +
                        "ORDER BY c.nombre_categoria";

                try (PreparedStatement pstmt = conn.prepareStatement(sqlPorCategoria);
                     ResultSet rs = pstmt.executeQuery()) {

                    while (rs.next()) {
                        reporteCompleto.append("\nCategoría: ").append(rs.getString("nombre_categoria")).append("\n")
                                .append("  Total equipos: ").append(rs.getInt("total")).append("\n")
                                .append("  Evaluados: ").append(rs.getInt("evaluados")).append("\n")
                                .append("  Pendientes: ").append(rs.getInt("pendientes")).append("\n");
                    }
                }

                reporteCompleto.append("\n\n=== DETALLE DE EQUIPOS EVALUADOS ===\n");
                String sqlEquiposDetalle = "SELECT " +
                        "c.nombre_categoria, " +
                        "e.nombre_equipo, " +
                        "e.nombre_proyecto, " +
                        "e.estado_proyecto, " +
                        "eva.puntuacion_total, " +
                        "CONCAT(u.nombres, ' ', u.apellidos) AS coach, " +
                        "ev.nombre_evento, " +
                        "DATE_FORMAT(eva.fecha_evaluacion, '%d/%m/%Y %H:%i') AS fecha_eval, " +
                        "(SELECT GROUP_CONCAT(i.nombre_completo SEPARATOR ', ') " +
                        " FROM integrantes i WHERE i.id_equipo = e.id_equipo) AS integrantes " +
                        "FROM equipos e " +
                        "JOIN categorias c ON e.id_categoria = c.id_categoria " +
                        "JOIN evaluaciones eva ON e.id_equipo = eva.id_equipo " +
                        "JOIN usuarios u ON e.id_coach = u.id_usuario " +
                        "JOIN eventos ev ON e.id_evento = ev.id_evento " +
                        "WHERE e.activo = TRUE AND e.estado_proyecto = 'EVALUADO' " +
                        "ORDER BY c.nombre_categoria, eva.puntuacion_total DESC";

                try (PreparedStatement pstmt = conn.prepareStatement(sqlEquiposDetalle);
                     ResultSet rs = pstmt.executeQuery()) {

                    int contador = 1;
                    while (rs.next()) {
                        reporteCompleto.append("\n").append(contador).append(". ").append(rs.getString("nombre_equipo")).append("\n")
                                .append("   Proyecto: ").append(rs.getString("nombre_proyecto")).append("\n")
                                .append("   Categoría: ").append(rs.getString("nombre_categoria")).append("\n")
                                .append("   Puntuación: ").append(rs.getInt("puntuacion_total")).append("/10\n")
                                .append("   Coach: ").append(rs.getString("coach")).append("\n")
                                .append("   Evento: ").append(rs.getString("nombre_evento")).append("\n")
                                .append("   Fecha evaluación: ").append(rs.getString("fecha_eval")).append("\n")
                                .append("   Integrantes: ").append(rs.getString("integrantes") != null ?
                                        rs.getString("integrantes") : "No registrados").append("\n");
                        contador++;
                    }
                }
            }

            TextFragment content = new TextFragment(reporteCompleto.toString());
            content.getTextState().setFontSize(10);
            content.getTextState().setFont(FontRepository.findFont("Arial"));
            page.getParagraphs().add(content);

            TextFragment firma = new TextFragment("\n\n--- Fin del Reporte ---\n" +
                    "Documento válido como constancia oficial\n" +
                    "Generado automáticamente por el Sistema de Concurso de Robótica");
            firma.getTextState().setFontSize(9);
            firma.getTextState().setFontStyle(FontStyles.Italic);
            firma.getTextState().setForegroundColor(Color.getDarkGray());
            firma.setHorizontalAlignment(HorizontalAlignment.Center);
            page.getParagraphs().add(firma);

            pdfDocument.save(file.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("✗ Error al exportar PDF Completo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void exportarCertificadoEquipo(int idEquipo, Stage stage) {
        try {
            String nombreEquipo = "";
            String nombreProyecto = "";
            int puntuacion = 0;

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT e.nombre_equipo, e.nombre_proyecto, eva.puntuacion_total, " +
                        "c.nombre_categoria, CONCAT(u.nombres, ' ', u.apellidos) AS coach " +
                        "FROM equipos e " +
                        "JOIN evaluaciones eva ON e.id_equipo = eva.id_equipo " +
                        "JOIN categorias c ON e.id_categoria = c.id_categoria " +
                        "JOIN usuarios u ON e.id_coach = u.id_usuario " +
                        "WHERE e.id_equipo = ?";

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, idEquipo);
                    ResultSet rs = pstmt.executeQuery();

                    if (rs.next()) {
                        nombreEquipo = rs.getString("nombre_equipo");
                        nombreProyecto = rs.getString("nombre_proyecto");
                        puntuacion = rs.getInt("puntuacion_total");

                        FileChooser fileChooser = new FileChooser();
                        fileChooser.setTitle("Guardar Certificado");
                        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

                        String defaultName = "Certificado_" + nombreEquipo + "_" +
                                new SimpleDateFormat("yyyyMMdd").format(new Date()) + ".pdf";
                        fileChooser.setInitialFileName(defaultName);

                        File file = fileChooser.showSaveDialog(stage);
                        if (file == null) return;

                        Document pdfDocument = new Document();
                        Page page = pdfDocument.getPages().add();

                        TextFragment titulo = new TextFragment("CERTIFICADO DE EVALUACIÓN\n\n");
                        titulo.getTextState().setFontSize(24);
                        titulo.getTextState().setFontStyle(FontStyles.Bold);
                        titulo.setHorizontalAlignment(HorizontalAlignment.Center);
                        page.getParagraphs().add(titulo);

                        TextFragment contenido = new TextFragment(
                                "Se certifica que el equipo:\n\n" +
                                        "«" + nombreEquipo + "»\n\n" +
                                        "Con el proyecto:\n" +
                                        "«" + nombreProyecto + "»\n\n" +
                                        "Ha obtenido una puntuación de:\n" +
                                        puntuacion + " / 10 puntos\n\n" +
                                        "En la categoría: " + rs.getString("nombre_categoria") + "\n" +
                                        "Coach: " + rs.getString("coach") + "\n\n" +
                                        "Fecha: " + new SimpleDateFormat("dd 'de' MMMM 'de' yyyy").format(new Date()) + "\n\n"
                        );
                        contenido.getTextState().setFontSize(14);
                        contenido.setHorizontalAlignment(HorizontalAlignment.Center);
                        page.getParagraphs().add(contenido);

                        pdfDocument.save(file.getAbsolutePath());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("✗ Error al exportar certificado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}