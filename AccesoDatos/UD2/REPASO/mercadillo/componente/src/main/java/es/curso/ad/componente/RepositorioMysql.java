package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class RepositorioMysql implements RepositorioMercadillo {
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
    public List<Oferta> ofertasPorZona(String zona, BigDecimal precioMaximo) throws SQLException {
        if (zona == null || zona.isBlank()) {
            throw new SQLException("La zona no debe ser null ni estar vacía.");
        }
        if (precioMaximo == null || !(precioMaximo.signum() > 0)) {
            throw new SQLException("El precio máximo debe ser positivo no nulo.");
        }

        List<Oferta> ofertas = new ArrayList<>();
        String consulta = "SELECT a.id AS id, a.nombre AS articulo, a.precio AS precio, p.nombre AS puesto, p.zona AS zona FROM articulo a JOIN puesto p ON p.id = a.puesto_id WHERE p.zona = ? AND a.precio <= ? AND a.disponible = true ORDER BY a.precio ASC, a.nombre";

        try (Connection conexion = abrir(); PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
            sentencia.setString(1, zona);
            sentencia.setBigDecimal(2, precioMaximo);
            try (ResultSet filas = sentencia.executeQuery()) {
                while (filas.next()) {
                    ofertas.add(leerOferta(filas));
                }
            }
        }
        return ofertas;
    }

    private Oferta leerOferta(ResultSet filas) throws SQLException {
        return new Oferta(filas.getInt("id"), filas.getString("articulo"), filas.getBigDecimal("precio"),
                filas.getString("puesto"), filas.getString("zona"));
    }

    @Override
    public boolean retirarArticulo(int articuloId) throws SQLException {
        String retira = "UPDATE articulo SET disponible = false WHERE id = ? AND disponible = true";
        try (Connection conexion = abrir(); PreparedStatement sentencia = conexion.prepareStatement(retira)) {
            sentencia.setInt(1, articuloId);
            return sentencia.executeUpdate() > 0;
        }
    }
}
