package es.curso.ad.navidad03b;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) throws SQLException {
        RegaloDao dao = new RegaloDao();
        int temporal = dao.crearRegalo("Regalo de prueba", new BigDecimal("1.20"));
        System.out.println("Creado: " + dao.buscarRegalo(temporal));
        if (!dao.cambiarPeso(temporal, new BigDecimal("0.80"))
                || dao.buscarRegalo(temporal).orElseThrow().peso().compareTo(new BigDecimal("0.80")) != 0)
            throw new AssertionError("Peso incorrecto");
        if (!dao.borrarRegalo(temporal) || dao.buscarRegalo(temporal).isPresent())
            throw new AssertionError("No se borró");
        System.out.println("Regalos: " + dao.listarRegalos());
        int anteriores = dao.contarTraslados();
        int traslado = dao.trasladarRegalos(1, 1, 2, 3);
        System.out.println("Traslado generado: " + traslado);
        int origen = dao.consultarExistencia(1, 1).orElseThrow();
        int destino = dao.consultarExistencia(1, 2).orElseThrow();
        if (origen != 5 || destino != 5 || dao.contarTraslados() != anteriores + 1)
            throw new AssertionError("Traslado incorrecto");
        try {
            dao.trasladarRegalos(1, 1, 3, 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(dao.consultarExistencia(1, 1).orElseThrow() == origen
                && dao.consultarExistencia(1, 2).orElseThrow() == destino && dao.consultarExistencia(1, 3).isEmpty()
                && dao.contarTraslados() == anteriores + 1))
            throw new AssertionError("Rollback incorrecto");
        try {
            dao.trasladarRegalos(1, 1, 2, origen + 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        try {
            dao.trasladarRegalos(1, 1, 1, 1);
            throw new AssertionError("Se esperaba SQLException");
        } catch (SQLException e) {
            System.out.println("Error esperado: " + e.getMessage());
        }
        if (!(dao.totalUnidadesAlmacen(1) == 127 && dao.totalUnidadesAlmacen(2) == 122
                && dao.totalUnidadesAlmacen(3) == 0))
            throw new AssertionError("Totales incorrectos");
        System.out.println("Unidades por almacén: " + dao.totalUnidadesAlmacen(1) + ", " + dao.totalUnidadesAlmacen(2)
                + ", " + dao.totalUnidadesAlmacen(3));
    }
}
