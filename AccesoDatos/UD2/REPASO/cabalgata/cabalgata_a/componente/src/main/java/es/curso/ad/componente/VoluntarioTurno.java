package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public record VoluntarioTurno(int id, String nombre, String turno, String carroza) {}
