package Dtos.Encuesta;

import java.time.LocalDate;
import java.util.List;

public record ResultadoImportacionDTO(
        int leidas,                 // filas del archivo de viviendas
        int importadas,
        int personasImportadas,
        int noRealizadas,           // no hubo entrevista
        int repetidas,              // ya estaban cargadas
        int sinZona,                // importadas, pero sin coordenadas o fuera de las zonas del barrio
        List<SinJornada> sinJornada // no importadas: hay que crear la jornada y volver a subir los archivos
) {
    public record SinJornada(LocalDate fecha, int cantidad) {}
}
