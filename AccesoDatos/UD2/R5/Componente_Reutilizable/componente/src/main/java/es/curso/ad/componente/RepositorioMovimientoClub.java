package es.curso.ad.componente;

import java.sql.SQLException;
import java.util.List;

public interface RepositorioMovimientoClub {
    List<MovimientoClub> historialMovimientos(int clubId) throws SQLException;
}
