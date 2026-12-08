package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RegaloDao {
    private Connection abrir() throws SQLException {
        return Conexion.abrir();
    }

    public int crearRegalo(String nombre, BigDecimal peso) throws SQLException {
        if (nombre == null || nombre.isBlank()) {
            throw new SQLException("El nombre no debe estar vacío");
        }
        if (peso == null || !(peso.signum() > 0) || peso.scale() > 2) {
            throw new SQLException("El peso debe ser positivo y con un máximo de 2 decimales");
        }

        String creaRegao = "INSERT INTO regalo (nombre, peso) VALUES (?, ?)";
        try (Connection conexion = abrir();
                PreparedStatement subida = conexion.prepareStatement(creaRegao, Statement.RETURN_GENERATED_KEYS)) {
            subida.setString(1, nombre);
            subida.setBigDecimal(2, peso);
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
        String consulta = "SELECT id, nombre, peso FROM regalo ORDER BY id";
        List<Regalo> regalos = new ArrayList<>();
        try (Connection conexion = abrir();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                regalos.add(leerRegalo(filas));
            }

        }
        return regalos;
    }

    public Optional<Regalo> buscarRegalo(int id) throws SQLException {
        String sql = "SELECT id, nombre, peso FROM regalo WHERE id = ?";
        try (Connection conexion = Conexion.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (filas.next()) {
                    return Optional.of(leerRegalo(filas));
                }
            }
        }
        return Optional.empty();
    }

    private Regalo leerRegalo(ResultSet filas) throws SQLException {
        return new Regalo(filas.getInt("id"), filas.getString("nombre"), filas.getBigDecimal("peso"));
    }

    public boolean cambiarPeso(int id, BigDecimal peso) throws SQLException {
        if (peso == null || peso.signum() <= 0 || peso.scale() > 2)
            throw new SQLException("Peso inválido");
        String sql = "UPDATE regalo SET peso = ? WHERE id = ?";
        try (Connection conexion = abrir(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setBigDecimal(1, peso);
            sentencia.setInt(2, id);
            return sentencia.executeUpdate() == 1;
        }
    }

    public boolean borrarRegalo(int id) throws SQLException {
        String sql = "SELECT referencia FROM regalo WHERE id = ?";
        try (Connection conexion = abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (filas.next()) {
                    String referencia = filas.getString("referencia");
                    if (referencia != null && !referencia.isBlank()) {
                        throw new SQLException("No se puede borrar un regalo con referencia");
                    }
                }
            }

            String borrar = "DELETE FROM regalo WHERE id = ?";
            try (PreparedStatement sentenciaBorrar = conexion.prepareStatement(borrar)) {
                sentenciaBorrar.setInt(1, id);
                return sentenciaBorrar.executeUpdate() == 1;
            }
        }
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
