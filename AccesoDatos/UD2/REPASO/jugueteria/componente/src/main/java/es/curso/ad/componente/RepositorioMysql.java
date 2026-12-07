package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioJuguetes {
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
    public List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException {
        // COMPROBACIONES
        if (stockMinimo < 1 || precioMaximo == null || !(precioMaximo.signum() > 0)) {
            throw new SQLException("El stock mínimo debe ser al menos 1 y el precio máximo positivo y no nulo");
        }

        String consulta = "SELECT id, nombre, precio, stock, categoria_id FROM producto WHERE stock >= ? AND precio <= ? ORDER BY precio ASC, nombre";
        List<Juguete> juguetes = new ArrayList<>();
        try (Connection conexion = abrir(); PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setInt(1, stockMinimo);
            sentencia.setBigDecimal(2, precioMaximo);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    juguetes.add(leerJuguete(filas));
                }
            }
        }
        return juguetes;
    }

    // Método para leer un juguete
    private Juguete leerJuguete(ResultSet filas) throws SQLException {
        return new Juguete(filas.getInt("id"), filas.getString("nombre"), filas.getBigDecimal("precio"),
                filas.getInt("stock"), filas.getInt("categoria_id"));
    }

    @Override
    public List<ResumenCategoria> resumenCategorias() throws SQLException {
        String consulta = "SELECT c.id as id, c.nombre as nombre, Count(p.id) as total_juguetes FROM categoria c LEFT JOIN producto p ON p.categoria_id = c.id GROUP BY c.id ORDER BY c.nombre";
        List<ResumenCategoria> resumenes = new ArrayList<>();
        try (Connection conexion = abrir();
                PreparedStatement sentencia = conexion.prepareStatement(consulta);
                ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                resumenes.add(leerResumen(filas));
            }
        }

        return resumenes;
    }

    private ResumenCategoria leerResumen(ResultSet filas) throws SQLException {
        return new ResumenCategoria(filas.getInt("id"), filas.getString("nombre"), filas.getInt("total_juguetes"));
    }
}
