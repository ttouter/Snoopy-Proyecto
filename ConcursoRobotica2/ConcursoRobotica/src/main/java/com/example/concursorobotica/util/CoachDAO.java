package com.example.concursorobotica.util;

import com.example.concursorobotica.DatabaseConnection;
import com.example.concursorobotica.model.Coach;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CoachDAO {

    public List<Coach> obtenerCoachesParaPromocion() {
        List<Coach> lista = new ArrayList<>();

        System.out.println("DAO: Buscando coaches en la BD..."); // Debug

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL Sp_ListarCoachesParaPromocion()}")) {

            ResultSet rs = cs.executeQuery();

            while (rs.next()) {
                // Mapear datos de la BD al objeto Coach
                Coach c = new Coach(
                        rs.getInt("id_usuario"),
                        rs.getString("nombre_completo"),
                        rs.getString("email"),
                        rs.getString("escuela_proc")
                );
                lista.add(c);
                System.out.println("DAO: Encontrado -> " + c.getNombre()); // Debug
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("DAO Error: " + e.getMessage());
        }
        return lista;
    }
}