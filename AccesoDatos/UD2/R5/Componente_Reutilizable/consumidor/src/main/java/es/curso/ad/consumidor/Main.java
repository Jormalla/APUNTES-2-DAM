package es.curso.ad.consumidor;

import es.curso.ad.componente.Club;
import es.curso.ad.componente.Jugador;
import es.curso.ad.componente.MovimientoClub;
import es.curso.ad.componente.RepositorioClubes;
import es.curso.ad.componente.RepositorioMysql;

import java.math.BigDecimal;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3307/ad_ud2?connectionTimeZone=UTC";
        RepositorioMysql repositorio = new RepositorioMysql(url, "ad_user", "ad_pass");
        try {
            for (Club club : repositorio.listar()) {
                System.out.println(club);
            }
            System.out.println("ID 2: " + repositorio.buscar(2).orElse(null));
            // ========== Ejercicio 1 ============
            System.out.println("========== EJERCICIO 1 CLUBES POR PRESUPUESTO ========");
            for (Club club : repositorio.clubesPorPresupuesto(BigDecimal.valueOf(1000), BigDecimal.valueOf(1500))) {
                System.out.println(club);
            }

            System.out.println("========== EJERCICIO 1 LISTAR PLANTILLA =========");
            for (Jugador jugador : repositorio.listarPlantilla(1)) {
                System.out.println(jugador);
            }

            System.out.println("========= EJERCICIO 1 HISTORIAL MOVIMIENTOS =========");
            if (repositorio.historialMovimientos(1).isEmpty()) {
                System.out.println("No hay movimientos");
            } else {
                for (MovimientoClub movimiento : repositorio.historialMovimientos(1)) {
                    System.out.println(movimiento);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error del componente: " + e.getMessage());
        }
    }
}
