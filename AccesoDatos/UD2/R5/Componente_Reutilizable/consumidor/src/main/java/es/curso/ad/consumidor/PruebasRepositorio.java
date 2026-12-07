package es.curso.ad.consumidor;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import es.curso.ad.componente.AltaJugador;
import es.curso.ad.componente.Club;
import es.curso.ad.componente.Jugador;
import es.curso.ad.componente.RepositorioClubes;
import es.curso.ad.componente.RepositorioMysql;

public class PruebasRepositorio {
    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws SQLException;
    }

    public static void probarEjercicio2(RepositorioMysql repo) throws SQLException {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);

        probarArgumentosInvalidos(repo, sufijo);
        probarAltaCorrecta(repo, sufijo);
        probarDorsalRepetido(repo, sufijo);

        System.out.println("Ejercicio 2: todas las comprobaciones correctas");
    }

    // ---------- Argumentos inválidos ----------
    private static void probarArgumentosInvalidos(RepositorioMysql repo, String sufijo) {
        String nombre = "Invalido-" + sufijo;
        List<AltaJugador> valida = List.of(new AltaJugador("Jugador A", 1));
        BigDecimal pres = new BigDecimal("100.00");

        esperaIllegalArgument("nombre nulo",
                () -> repo.registrarClubConPlantilla(null, "Granada", pres, valida));
        esperaIllegalArgument("nombre vacío",
                () -> repo.registrarClubConPlantilla("  ", "Granada", pres, valida));
        esperaIllegalArgument("ciudad nula",
                () -> repo.registrarClubConPlantilla(nombre, null, pres, valida));
        esperaIllegalArgument("ciudad vacía",
                () -> repo.registrarClubConPlantilla(nombre, "", pres, valida));
        esperaIllegalArgument("presupuesto nulo",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", null, valida));
        esperaIllegalArgument("presupuesto negativo",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", new BigDecimal("-1"), valida));
        esperaIllegalArgument("presupuesto con 3 decimales",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", new BigDecimal("1.234"), valida));
        esperaIllegalArgument("plantilla nula",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres, null));
        esperaIllegalArgument("plantilla vacía",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres, List.of()));
        esperaIllegalArgument("jugador nulo",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres,
                        Arrays.asList(new AltaJugador("Jugador A", 1), null)));
        esperaIllegalArgument("nombre de jugador vacío",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres,
                        List.of(new AltaJugador(" ", 1))));
        esperaIllegalArgument("dorsal cero",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres,
                        List.of(new AltaJugador("Jugador A", 0))));
        esperaIllegalArgument("dorsal negativo",
                () -> repo.registrarClubConPlantilla(nombre, "Granada", pres,
                        List.of(new AltaJugador("Jugador A", -5))));
    }

    // ---------- Alta correcta ----------
    private static void probarAltaCorrecta(RepositorioMysql repo, String sufijo) throws SQLException {
        String nombre = "Club prueba " + sufijo;
        String ciudad = "Ciudad " + sufijo;
        BigDecimal presupuesto = new BigDecimal("1234.50");
        List<AltaJugador> plantilla = List.of(
                new AltaJugador("Jugador 1 " + sufijo, 1),
                new AltaJugador("Jugador 2 " + sufijo, 2),
                new AltaJugador("Jugador 3 " + sufijo, 3));

        int id = repo.registrarClubConPlantilla(nombre, ciudad, presupuesto, plantilla);

        comprueba(id > 0, "El ID devuelto debe ser positivo, pero fue " + id);

        // El ID permite recuperar el club
        Optional<Club> recuperado = repo.buscar(id);
        comprueba(recuperado.isPresent(), "buscar(" + id + ") no encontró el club");
        Club club = recuperado.get();
        comprueba(club.id() == id, "El id del club recuperado no coincide");
        comprueba(nombre.equals(club.nombre()), "Nombre distinto: " + club.nombre());
        comprueba(ciudad.equals(club.ciudad()), "Ciudad distinta: " + club.ciudad());
        comprueba(presupuesto.compareTo(club.presupuesto()) == 0,
                "Presupuesto distinto: " + club.presupuesto());

        // Los tres jugadores tienen el club_id correcto
        List<Jugador> jugadores = repo.listarPlantilla(id);
        comprueba(jugadores.size() == 3, "Se esperaban 3 jugadores, pero hay " + jugadores.size());
        for (int i = 0; i < jugadores.size(); i++) {
            Jugador j = jugadores.get(i);
            AltaJugador esperado = plantilla.get(i);
            comprueba(j.idClub() == id, "El jugador " + j.nombre() + " tiene club_id " + j.idClub()
                    + " en vez de " + id);
            comprueba(esperado.nombre().equals(j.nombre()), "Nombre de jugador distinto: " + j.nombre());
            comprueba(esperado.dorsal() == j.dorsal(), "Dorsal distinto: " + j.dorsal());
        }
    }

    // ---------- Dorsal repetido: debe hacer rollback ----------
    private static void probarDorsalRepetido(RepositorioMysql repo, String sufijo) throws SQLException {
        String nombre = "Club dorsal repetido " + sufijo;
        List<AltaJugador> plantilla = List.of(
                new AltaJugador("Repetido A " + sufijo, 7),
                new AltaJugador("Repetido B " + sufijo, 7));

        try {
            repo.registrarClubConPlantilla(nombre, "Ciudad " + sufijo, new BigDecimal("500.00"), plantilla);
            throw new AssertionError("Dorsal repetido: se esperaba SQLException y no se lanzó nada");
        } catch (SQLException esperada) {
            // correcto
        }

        boolean existe = repo.listar().stream().anyMatch(c -> nombre.equals(c.nombre()));
        comprueba(!existe, "El club '" + nombre + "' quedó en la BD: no se hizo rollback");
    }

    // ---------- Utilidades ----------
    private static void comprueba(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void esperaIllegalArgument(String caso, Accion accion) {
        try {
            accion.ejecutar();
        } catch (IllegalArgumentException esperada) {
            return;
        } catch (SQLException e) {
            throw new AssertionError(caso + ": se esperaba IllegalArgumentException y llegó SQLException", e);
        }
        throw new AssertionError(caso + ": se esperaba IllegalArgumentException y no se lanzó nada");
    }
}
