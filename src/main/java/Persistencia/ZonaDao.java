package Persistencia;

import Modelo.Zona;

import java.util.List;

public interface ZonaDao extends GenericDao<Zona,Long> {


    List<Zona> findByNombre(String nombre);

    List<Zona> findByBarrio(Long barrioId);
}
