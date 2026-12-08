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
        if (unidades <= 0 || origenId == destinoId)
            throw new SQLException("Unidades inválidas o almacenes iguales");

        try (Connection conexion = abrir()) {
            conexion.setAutoCommit(false);
            try {
                String restaUnidades = "UPDATE existencia SET unidades = unidades - ? WHERE regalo_id = ? AND almacen_id = ? AND unidades >= ?";
                try (PreparedStatement sentenciaRestar = conexion.prepareStatement(restaUnidades)) {
                    sentenciaRestar.setInt(1, unidades);
                    sentenciaRestar.setInt(2, regaloId);
                    sentenciaRestar.setInt(3, origenId);
                    sentenciaRestar.setInt(4, unidades);

                    if (sentenciaRestar.executeUpdate() != 1)
                        throw new SQLException("Existencias insuficientes o almacen y/o regalo inexistentes");
                }

                String sumarUnidades = "UPDATE existencia SET unidades = unidades + ? WHERE regalo_id = ? AND almacen_id = ?";
                try (PreparedStatement sentenciaSumar = conexion.prepareStatement(sumarUnidades)) {
                    sentenciaSumar.setInt(1, unidades);
                    sentenciaSumar.setInt(2, regaloId);
                    sentenciaSumar.setInt(3, destinoId);
                    if (sentenciaSumar.executeUpdate() != 1)
                        throw new SQLException("No existe fila de destino");
                }

                int id;
                String registrar = "INSERT INTO traslado(regalo_id, origen_id, destino_id, unidades) VALUES(?, ?, ?, ?)";
                try (PreparedStatement sentenciaRegistrarMovimiento = conexion.prepareStatement(registrar,
                        Statement.RETURN_GENERATED_KEYS)) {
                    sentenciaRegistrarMovimiento.setInt(1, regaloId);
                    sentenciaRegistrarMovimiento.setInt(2, origenId);
                    sentenciaRegistrarMovimiento.setInt(3, destinoId);
                    sentenciaRegistrarMovimiento.setInt(4, unidades);
                    sentenciaRegistrarMovimiento.executeUpdate();
                    try (ResultSet filas = sentenciaRegistrarMovimiento.getGeneratedKeys()) {
                        if (!filas.next())
                            throw new SQLException("No se ha generado el ID");
                        id = filas.getInt(1);
                    }
                }
                conexion.commit();
                return id;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    public Optional<Integer> consultarExistencia(int regaloId, int almacenId) throws SQLException {
        String sql = "SELECT unidades FROM existencia WHERE regalo_id = ? AND almacen_id = ?";
        try (Connection con = abrir(); PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, regaloId);
            st.setInt(2, almacenId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next())
                    return Optional.of(rs.getInt("unidades"));
                return Optional.empty();
            }
        }
    }

    public int contarTraslados() throws SQLException {
        try (Connection con = abrir();
                PreparedStatement st = con.prepareStatement("SELECT COUNT(*) FROM traslado");
                ResultSet rs = st.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public int totalUnidadesAlmacen(int almacenId) throws SQLException {
        String consulta = "{call total_unidades_almacen(?, ?)}";
        try (Connection conexion = abrir(); CallableStatement sentencia = conexion.prepareCall(consulta)) {
            sentencia.setInt(1, almacenId);
            sentencia.registerOutParameter(2, Types.INTEGER);
            sentencia.execute();
            return sentencia.getInt(2);
        }
    }
}
