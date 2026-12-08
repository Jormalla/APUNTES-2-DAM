package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws SQLException {
        try {
            System.out.println("========== CREA NUEVO REGALO =========");
            RegaloDao dao = new RegaloDao();
            int temporal = dao.crearRegalo("Regalo de prueba", new BigDecimal("1.20"));
            System.out.println("Creado: " + dao.buscarRegalo(temporal));
            System.out.println("======== LISTA LOS REGALOS ==========");
            List<Regalo> regalos = dao.listarRegalos();
            System.out.println("Cantidad de regalos: " + regalos.size());
            for (Regalo regalo : regalos) {
                System.out.println(regalo);
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL: " + e.getMessage());
        }
    }
}
