package es.curso.ad.componente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepositorioMysql implements RepositorioClubes, RepositorioJugadores, RepositorioMovimientoClub {
    private final String url;
    private final String usuario;
    private final String clave;

    public RepositorioMysql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    @Override
    public List<Club> listar() throws SQLException {
        List<Club> resultado = new ArrayList<>();
        try (Connection con = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement st = con.prepareStatement(
                        "SELECT id, nombre, ciudad, presupuesto FROM club ORDER BY id");
                ResultSet filas = st.executeQuery()) {
            while (filas.next()) {
                resultado.add(construir(filas));
            }
        }
        return resultado;
    }

    @Override
    public Optional<Club> buscar(int id) throws SQLException {
        try (Connection con = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement st = con.prepareStatement(
                        "SELECT id, nombre, ciudad, presupuesto FROM club WHERE id = ?")) {
            st.setInt(1, id);
            try (ResultSet filas = st.executeQuery()) {
                if (filas.next())
                    return Optional.of(construir(filas));
            }
        }
        return Optional.empty();
    }

    private Club construir(ResultSet filas) throws SQLException {
        return new Club(filas.getInt("id"),
                filas.getString("nombre"), filas.getString("ciudad"), filas.getBigDecimal("presupuesto"));
    }

    @Override
    public List<Club> clubesPorPresupuesto(BigDecimal minimo, BigDecimal maximo) throws SQLException {
        // Compruebo los límites
        if (minimo == null || maximo == null || minimo.signum() < 0 || maximo.signum() < 0
                || minimo.compareTo(maximo) > 0) {
            throw new IllegalArgumentException(
                    "Los límites no deben ser nulos, ni negativos, y el límite inferior no puede ser mayor al superior");
        }

        // BUSCA CLUBES EN EL LIMITE
        List<Club> resultado = new ArrayList<>();
        String clubesEnLimite = "SELECT id, nombre, ciudad, presupuesto FROM club WHERE presupuesto BETWEEN ? AND ?";
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement sentencia = conexion.prepareStatement(clubesEnLimite)) {
            sentencia.setBigDecimal(1, minimo);
            sentencia.setBigDecimal(2, maximo);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    resultado.add(construir(filas));
                }
            }
        }
        return resultado;
    }

    private Jugador construirJugador(ResultSet filas) throws SQLException {
        return new Jugador(filas.getInt("id"),
                filas.getString("nombre"), filas.getInt("dorsal"), filas.getInt("club_id"));
    }

    @Override
    public List<Jugador> listarPlantilla(int clubId) throws SQLException {
        List<Jugador> resultado = new ArrayList<>();

        // Hace la query
        String jugadoresEnClub = "SELECT id, nombre, dorsal, club_id FROM jugador WHERE club_id = ? ORDER BY dorsal ASC";
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement sentencia = conexion.prepareStatement(jugadoresEnClub)) {
            sentencia.setInt(1, clubId);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    resultado.add(construirJugador(filas));
                }
            }
        }
        return resultado;
    }

    private MovimientoClub construirMovimiento(ResultSet filas) throws SQLException {
        return new MovimientoClub(
                filas.getLong("id"),
                filas.getString("origen"),
                filas.getString("destino"),
                filas.getBigDecimal("importe"));
    }

    @Override
    public List<MovimientoClub> historialMovimientos(int clubId) throws SQLException {
        List<MovimientoClub> resultado = new ArrayList<>();

        String sql = """
                SELECT m.id, co.nombre AS origen, cd.nombre AS destino, m.importe
                FROM movimiento m
                JOIN club co ON co.id = m.club_origen_id
                JOIN club cd ON cd.id = m.club_destino_id
                WHERE m.club_origen_id = ? OR m.club_destino_id = ?
                ORDER BY m.fecha DESC, m.id DESC
                """;

        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, clubId);
            sentencia.setInt(2, clubId);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    resultado.add(construirMovimiento(filas));
                }
            }
        }
        return resultado;
    }

    @Override
    public int registrarClubConPlantilla(String nombre, String ciudad, BigDecimal presupuesto,
            List<AltaJugador> plantilla) throws SQLException {
        // Control errores
        if (nombre == null || nombre.isBlank()) {
            throw new SQLException("El nombre del club no puede estar vacío");
        }
        if (ciudad == null || ciudad.isBlank()) {
            throw new SQLException("La ciudad no puede estar vacía");
        }
        if (presupuesto == null || presupuesto.signum() < 0
                || presupuesto.stripTrailingZeros().scale() > 2) {
            throw new SQLException(
                    "El presupuesto debe ser no negativo y tener como máximo 2 decimales");
        }
        if (plantilla == null || plantilla.isEmpty()) {
            throw new SQLException("La plantilla no puede ser nula ni estar vacía");
        }
        for (AltaJugador j : plantilla) {
            if (j == null) {
                throw new SQLException("La plantilla no puede contener jugadores nulos");
            }
            if (j.nombre() == null || j.nombre().isBlank()) {
                throw new SQLException("El nombre de un jugador no puede estar vacío");
            }
            if (j.dorsal() <= 0) {
                throw new SQLException("El dorsal debe ser positivo");
            }
        }
        String insertClub = "INSERT INTO club (nombre, ciudad, presupuesto) VALUES (?, ?, ?)";
        String selectId = "SELECT id FROM club WHERE nombre = ?";
        String insertJugador = "INSERT INTO jugador (nombre, dorsal, club_id) VALUES (?, ?, ?)";

        try (Connection conexion = DriverManager.getConnection(url, usuario, clave)) {
            conexion.setAutoCommit(false);
            try {
                // 1. Inserta el club
                try (PreparedStatement stClub = conexion.prepareStatement(insertClub)) {
                    stClub.setString(1, nombre);
                    stClub.setString(2, ciudad);
                    stClub.setBigDecimal(3, presupuesto);
                    stClub.executeUpdate();
                }

                // 2. Recupera su ID
                int clubId;
                try (PreparedStatement stId = conexion.prepareStatement(selectId)) {
                    stId.setString(1, nombre);
                    try (ResultSet filas = stId.executeQuery()) {
                        if (!filas.next()) {
                            throw new SQLException("No se obtuvo el ID generado del club");
                        }
                        clubId = filas.getInt("id");
                    }
                }

                // 3. Inserta cada jugador con ese club_id
                try (PreparedStatement stJugador = conexion.prepareStatement(insertJugador)) {
                    for (AltaJugador j : plantilla) {
                        stJugador.setString(1, j.nombre());
                        stJugador.setInt(2, j.dorsal());
                        stJugador.setInt(3, clubId);
                        stJugador.executeUpdate();
                    }
                }

                // 4. Todo correcto: un único commit
                conexion.commit();
                return clubId;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

}
