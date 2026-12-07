package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public record Oferta(int id, String articulo, BigDecimal precio, String puesto, String zona) {}
