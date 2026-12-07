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
        String nombreArticulo = "";

        try {
            RepositorioMercadillo repo = new RepositorioMysql(url, "ad_user", "ad_pass");

            System.out.println("=========== OFERTAS POR ZONA ===========");
            List<Oferta> ofertas = repo.ofertasPorZona("Centro", BigDecimal.valueOf(10));
            System.out.println("Número de artículos: " + ofertas.size());
            for (Oferta oferta : ofertas) {
                System.out.println(oferta);
                if (oferta.id() == 1) {
                    nombreArticulo = oferta.articulo();
                }
            }

            System.out.println("=========== RETIRAR ARTICULO ===========");
            String mensajeRetirado = "Se retiro el artículo 1 " + nombreArticulo;
            if (repo.retirarArticulo(1)) {
                System.out.println(mensajeRetirado);
            } else {
                System.out.println("El artículo 1 ya fue retirado previamente");
            }

            List<Oferta> ofertasConRetiro = repo.ofertasPorZona("Centro", BigDecimal.valueOf(10));
            System.out.println("Número de artículos: " + ofertasConRetiro.size());
            for (Oferta oferta : ofertasConRetiro) {
                System.out.println(oferta);
                if (oferta.id() == 1) {
                    nombreArticulo = oferta.articulo();
                }
            }

            if (!repo.retirarArticulo(1)) {
                System.out.println("El artículo 1 ya había sido retirado previamente");
            } else {
                System.out.println("Se retiró el artículo 1");
            }

            if (repo.retirarArticulo(203)) {
                System.out.println("Se retiro el artículo con id 203");
            } else {
                System.out.println("Este artículo no existe");
            }

            System.out.println("======== ZONA INEXISTENTE =======");
            List<Oferta> ofertasInexistentes = repo.ofertasPorZona("Mi casa", BigDecimal.valueOf(1000));
            for (Oferta oferta : ofertasInexistentes) {
                System.out.println(oferta);
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL: " + e.getMessage());
        }

    }
}
