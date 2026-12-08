package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws SQLException {
        try {
            RegaloDao dao = new RegaloDao();
            int temporal = dao.crearRegalo("Regalo de prueba", new BigDecimal("1.20"));
            System.out.println("Creado: " + dao.buscarRegalo(temporal));

        } catch (SQLException e) {
            System.err.println("ERROR SQL: " + e.getMessage());
        }
    }
}
