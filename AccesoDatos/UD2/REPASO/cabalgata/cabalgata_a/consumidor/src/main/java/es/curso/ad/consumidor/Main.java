package es.curso.ad.consumidor;

import java.sql.*;
import java.util.*;

import es.curso.ad.componente.Carroza;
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
            System.out.println("=========== CARROZAS SIN VOLUNTARIOS ============");
            List<Carroza> carrozas = repo.carrozasSinVoluntarios();
            System.out.println("Carrozas sin voluntarios: " + carrozas.size());
            boolean baltasar = false;
            boolean nieve = false;
            for (Carroza carroza : carrozas) {
                System.out.println(carroza);
                if (carroza.nombre().equals("Baltasar")) {
                    baltasar = true;
                }
                if (carroza.nombre().equals("Nieve")) {
                    nieve = true;
                }
            }
            if (baltasar && nieve) {
                System.out.println("Baltasar y Nieve APARECEN, todo está correcto");
            } else {
                System.err.println("Revisa la consulta, no aparece Baltasar y Nieve");
            }
        } catch (SQLException e) {
            System.err.println("SQL ERROR: " + e.getMessage());
        }
    }
}
