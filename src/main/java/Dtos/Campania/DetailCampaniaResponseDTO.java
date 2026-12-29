package Dtos.Campania;

import Dtos.Jornada.DetailJornadaResponseDTO;
import Dtos.ReferenciaDTO;

import java.time.LocalDate;
import java.util.List;

public record DetailCampaniaResponseDTO(
        Long id,
        String nombre,
        Boolean activa,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        ReferenciaDTO barrio,
        ReferenciaDTO organizacionSocial,
        List<ReferenciaDTO> encuestadores,
        List<DetailJornadaResponseDTO> jornadas
) {}
