package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public interface RepositorioJuguetes {
    List<Juguete> juguetesDisponibles(int stockMinimo, BigDecimal precioMaximo) throws SQLException;
    List<ResumenCategoria> resumenCategorias() throws SQLException;
}
