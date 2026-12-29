package Persistencia;

import Modelo.EncuestaPersona;
import Modelo.GeoPoint;
import Dtos.Encuesta.FiltroEncuestas;

import java.util.List;

/** Consultas de lectura sobre las encuestas, todas con los mismos filtros. */
public interface ConsultaEncuestasDao {

    long contarViviendas(FiltroEncuestas f);

    long contarPersonas(FiltroEncuestas f);

    List<EncuestaPersona> personas(FiltroEncuestas f, int desde, int cantidad);

    /** Una por vivienda; null si no tiene coordenadas. */
    List<GeoPoint> ubicaciones(FiltroEncuestas f);

    /** Filas {id de zona, nombre, cantidad}; id y nombre null si no tiene zona. */
    List<Object[]> viviendasPorZona(FiltroEncuestas f);

    List<Object[]> personasPorZona(FiltroEncuestas f);

    /** Filas {valor, cantidad}. */
    List<Object[]> viviendasPorAguaPotable(FiltroEncuestas f);

    List<Object[]> personasPorEdad(FiltroEncuestas f);

    List<Object[]> personasPorGenero(FiltroEncuestas f);

    List<Object[]> personasPorCobertura(FiltroEncuestas f);

    List<Object[]> personasPorEnfermedad(FiltroEncuestas f);
}
