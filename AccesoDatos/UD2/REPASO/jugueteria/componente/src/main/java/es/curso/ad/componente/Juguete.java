package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public record Juguete(int id, String nombre, BigDecimal precio, int stock, int categoriaId) {}
