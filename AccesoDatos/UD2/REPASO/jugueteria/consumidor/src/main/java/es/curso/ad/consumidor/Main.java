package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;

import es.curso.ad.componente.Juguete;
import es.curso.ad.componente.RepositorioMysql;
import es.curso.ad.componente.ResumenCategoria;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws SQLException {
        // Crea el repositorio y realiza las comprobaciones del enunciado.
        try {
            String url = "jdbc:mysql://localhost:3306/navidad_modelo_01?useUnicode=true&characterEncoding=utf8";
            RepositorioMysql repositorio = new RepositorioMysql(url, "ad_user", "ad_pass");

            // ========= EJERCICIO 1 JUGUETES DISPONIBLES =========
            System.out.println("========= EJERCICIO 1 JUGUETES DISPONIBLES =========");
            List<Juguete> juguetes = repositorio.juguetesDisponibles(5, BigDecimal.valueOf(25));
            for (Juguete juguete : juguetes) {
                System.out.println(juguete);
            }

            System.out.println("========= EJERCICIO 1 CATEGORÍAS =========");
            List<ResumenCategoria> resumenes = repositorio.resumenCategorias();
            for (ResumenCategoria resumen : resumenes) {
                System.out.println(resumen);
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL: " + e.getMessage());
        }

    }
}
