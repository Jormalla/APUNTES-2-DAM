package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public interface RepositorioCabalgata {
    List<VoluntarioTurno> voluntariosPorTurno(String turno) throws SQLException;
    List<Carroza> carrozasSinVoluntarios() throws SQLException;
}
