package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;

import es.curso.ad.componente.RepositorioCabalgata;
import es.curso.ad.componente.RepositorioMysql;
import es.curso.ad.componente.VoluntarioTurno;

import java.math.BigDecimal;

public class Main {
    // Crea el repositorio y realiza las comprobaciones del enunciado.
    static String url = "jdbc:mysql://localhost:3306/navidad_modelo_03?useUnicode=true&characterEncoding=utf8";
    static RepositorioCabalgata repo = new RepositorioMysql(url, "ad_user", "ad_pass");

    public static void imprimirVoluntarios(String turno) throws SQLException {
        List<VoluntarioTurno> voluntarios = repo.voluntariosPorTurno(turno);
        System.out.println("Cantidad de voluntarios en el turno de " + turno + ": " + voluntarios.size());
        for (VoluntarioTurno voluntario : voluntarios) {
            System.out.println(voluntario);
        }
    }

    public static void main(String[] args) throws SQLException {

        try {
            System.out.println("=========== VOLUNTARIOS TURNOS MAÑANA ============");
            imprimirVoluntarios("MANANA");
            System.out.println();
            System.out.println("=========== VOLUNTARIOS TURNOS TARDE ============");
            imprimirVoluntarios("TARDE");

        } catch (SQLException e) {
            System.err.println("SQL ERROR: " + e.getMessage());
        }
    }
}
