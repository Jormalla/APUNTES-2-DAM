package es.curso.ad.consumidor;

import es.curso.ad.componente.AltaJugador;
import es.curso.ad.componente.Club;
import es.curso.ad.componente.Jugador;
import es.curso.ad.componente.MovimientoClub;
import es.curso.ad.componente.RepositorioClubes;
import es.curso.ad.componente.RepositorioMysql;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

            System.out.println("======== EJERCICIO 2 ========");
            AltaJugador jugadorNuevo1 = new AltaJugador("Eric Munrai", 12);
            AltaJugador jugadorNuevo2 = new AltaJugador("Benito Camela", 5);
            AltaJugador jugadorNuevo3 = new AltaJugador("Cristiano Islámico", 7);

            List<AltaJugador> plantilla = new ArrayList<>(Arrays.asList(jugadorNuevo1, jugadorNuevo2, jugadorNuevo3));

            int idClub = repositorio.registrarClubConPlantilla("Equipo Microsoft", "Vice City",
                    BigDecimal.valueOf(10000),
                    plantilla);
            System.out.println("Id del club generado: " + idClub);
            System.out.println(repositorio.buscar(idClub));

            System.out.println("========= EJERCICIO 3 PRUEBAS ========");
            PruebasRepositorio.probarEjercicio2(repositorio);

        } catch (SQLException e) {
            System.err.println("Error del componente: " + e.getMessage());
        }
    }
}
