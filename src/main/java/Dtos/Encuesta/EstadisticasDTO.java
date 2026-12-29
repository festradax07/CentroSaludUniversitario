package Dtos.Encuesta;

import java.util.List;

/** Conteos para los gráficos. Una persona puede tener varias coberturas o enfermedades: esos grupos no suman el total. */
public record EstadisticasDTO(long viviendas, long personas, List<PorZona> zonas, List<Conteo> aguaPotable,
                              List<Conteo> edades, List<Conteo> generos, List<Conteo> coberturas,
                              List<Conteo> enfermedades) {

    /** clave es null cuando no hay dato. */
    public record Conteo(String clave, long cantidad) {}

    /** id y nombre son null para las viviendas sin zona. */
    public record PorZona(Long id, String nombre, long viviendas, long personas) {}
}
