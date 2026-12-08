package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RegaloDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearRegalo(String nombre, BigDecimal peso) throws SQLException {
        if (nombre.isBlank() || nombre == null) {
            throw new SQLException("El nombre no debe estar vacío");
        }
        if (peso == null || !(peso.signum() > 0) || peso.scale() > 2) {
            throw new SQLException("El peso debe ser positivo y con un máximo de 2 decimales");
        }

        String creaRegao = "INSERT INTO regalo (id,nombre) VALUES (?, ?)";
        try (Connection conexion = abrir();
                PreparedStatement subida = conexion.prepareStatement(creaRegao, Statement.RETURN_GENERATED_KEYS)) {
            subida.setString(1, nombre);
            subida.setBigDecimal(1, peso);
            subida.executeUpdate();
            try (ResultSet filas = subida.getGeneratedKeys()) {
                if (filas.next()) {
                    return filas.getInt(1);
                }
            }
            throw new SQLException("No se ha podido recuperar el id del regalo generado");
        }
    }

    public List<Regalo> listarRegalos() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Regalo> buscarRegalo(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean cambiarPeso(int id, BigDecimal peso) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public boolean borrarRegalo(int id) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int trasladarRegalos(int regaloId, int origenId, int destinoId, int unidades) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Optional<Integer> consultarExistencia(int regaloId, int almacenId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int contarTraslados() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int totalUnidadesAlmacen(int almacenId) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
