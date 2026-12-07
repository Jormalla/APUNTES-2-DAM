package es.curso.ad.componente;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface RepositorioClubes {
    List<Club> listar() throws SQLException;

    Optional<Club> buscar(int id) throws SQLException;

    List<Club> clubesPorPresupuesto(BigDecimal minimo, BigDecimal maximo) throws SQLException;

    int registrarClubConPlantilla(String nombre, String ciudad, BigDecimal presupuesto, List<AltaJugador> plantilla)
            throws SQLException;
}
