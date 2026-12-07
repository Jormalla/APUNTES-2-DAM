package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;

import es.curso.ad.componente.Oferta;
import es.curso.ad.componente.RepositorioMercadillo;
import es.curso.ad.componente.RepositorioMysql;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws SQLException {
        // Crea el repositorio y realiza las comprobaciones del enunciado.
        String url = "jdbc:mysql://localhost:3306/navidad_modelo_02?useUnicode=true&characterEncoding=utf8";

        try {
            RepositorioMercadillo repo = new RepositorioMysql(url, "ad_user", "ad_pass");

            System.out.println("=========== OFERTAS POR ZONA ===========");
            List<Oferta> ofertas = repo.ofertasPorZona("Centro", BigDecimal.valueOf(10));
            System.out.println("Número de artículos: " + ofertas.size());
            for (Oferta oferta : ofertas) {
                System.out.println(oferta);
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL: " + e.getMessage());
        }

    }
}
