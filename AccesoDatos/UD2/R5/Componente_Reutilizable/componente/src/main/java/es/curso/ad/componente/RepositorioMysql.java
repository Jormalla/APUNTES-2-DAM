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
        String nombreCiudad = "SELECT nombre FROM club WHERE id = ?";
        // CLUB ORIGEN
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement sentencia = conexion.prepareStatement(nombreCiudad)) {
            sentencia.setInt(1, filas.getInt("club_origen_id"));
            try (ResultSet respuesta = sentencia.executeQuery()) {
                if (respuesta.next()) {
                    String clubOrigen = respuesta.getString("nombre");
                } else {
                    throw new SQLException("El club de origen no existe");
                }
            }
        }

        // CLUB DESTINO
        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);
                PreparedStatement sentencia = conexion.prepareStatement(nombreCiudad)) {
            sentencia.setInt(1, filas.getInt("club_destino_id"));
            try (ResultSet respuesta = sentencia.executeQuery()) {
                if (respuesta.next()) {
                    String clubDestino = respuesta.getString("nombre");
                } else {
                    throw new SQLException("El club de destino no existe");
                }
            }
        }

        return new MovimientoClub(filas.getLong("id"), clubOrigen, clubDestino, );

    }

    @Override
    public List<MovimientoClub> historialMovimientos(int clubId) throws SQLException {
        List<MovimientoClub> resultado = new ArrayList<>();

        return resultado;
    }

}
