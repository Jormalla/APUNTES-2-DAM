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

    public List<VoluntarioTurno> voluntariosPorTurno(String turno) throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public List<Carroza> carrozasSinVoluntarios() throws SQLException {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
