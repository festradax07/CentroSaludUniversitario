package Persistencia;

import Modelo.Encuestador;

public interface EncuestadorDao extends GenericDao<Encuestador,Long>{

    /** @param exceptoId encuestador a ignorar en la búsqueda; null si es un alta */
    boolean existsByDni(Long dni, Long exceptoId);


}
