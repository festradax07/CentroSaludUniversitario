package Persistencia;

import Modelo.Jornada;

import java.time.LocalDate;
import java.util.List;

public interface JornadaDao extends GenericDao<Jornada, Long> {

    List<Jornada> findByDate(LocalDate fecha);

    List<Jornada> findByCampania(Long campaniaId);
}
