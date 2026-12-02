package es.curso.ad.componente;

import java.sql.SQLException;
import java.util.List;

public interface RepositorioJugadores {
    List<Jugador> listarPlantilla(int clubId) throws SQLException;
}
