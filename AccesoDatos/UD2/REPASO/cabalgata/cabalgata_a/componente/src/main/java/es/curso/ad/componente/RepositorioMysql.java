package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioCabalgata {
    private final String url;
    private final String usuario;
    private final String clave;

    public RepositorioMysql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    @Override
    public List<VoluntarioTurno> voluntariosPorTurno(String turno) throws SQLException {
        // CONTROL DE ERRORES(
        if (turno == null || (turno != "MANANA" && turno != "TARDE")) {
            throw new SQLException("El turno solo puede ser 'MANANA' o 'TARDE'");
        }

        String consulta = "SELECT v.id AS id, v.nombre AS nombre, v.turno AS turno, c.nombre AS carroza FROM voluntario v JOIN carroza c ON c.id = v.carroza_id WHERE v.turno = ? ORDER BY c.nombre, v.nombre";
        List<VoluntarioTurno> voluntarios = new ArrayList<>();
        try (Connection conexion = abrir(); PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, turno);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    voluntarios.add(leerVoluntario(filas));
                }
            }
        }

        return voluntarios;
    }

    private VoluntarioTurno leerVoluntario(ResultSet filas) throws SQLException {
        return new VoluntarioTurno(filas.getInt("id"), filas.getString("nombre"), filas.getString("turno"),
                filas.getString("carroza"));
    }

    @Override
    public List<Carroza> carrozasSinVoluntarios() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
