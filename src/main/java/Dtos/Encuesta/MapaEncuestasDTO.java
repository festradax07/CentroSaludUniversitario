package Dtos.Encuesta;

import java.util.List;

/** Viviendas agrupadas en celdas de "paso" grados. Las coordenadas exactas no salen de la API. */
public record MapaEncuestasDTO(double paso, List<Celda> celdas, long sinUbicacion) {

    /** latitud y longitud son las de la esquina sudoeste de la celda. */
    public record Celda(double latitud, double longitud, long viviendas) {}
}
