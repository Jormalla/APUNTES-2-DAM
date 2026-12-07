package es.curso.ad.componente;

import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public interface RepositorioMercadillo {
    List<Oferta> ofertasPorZona(String zona, BigDecimal precioMaximo) throws SQLException;
    boolean retirarArticulo(int articuloId) throws SQLException;
}
