package Dtos.Jornada;

import Dtos.ReferenciaDTO;

import java.time.LocalDate;
import java.util.List;

public record DetailJornadaResponseDTO(
        Long id,
        ReferenciaDTO campania,
        LocalDate fecha,
        String horaInicio,
        String horaFin,
        List<ReferenciaDTO> zonas,
        List<ReferenciaDTO> encuestadores,
        int cantidadEncuestas
) {}
