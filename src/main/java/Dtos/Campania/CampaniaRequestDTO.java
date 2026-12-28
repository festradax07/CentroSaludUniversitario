package Dtos.Campania;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CampaniaRequestDTO(
        @NotBlank String nombre,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin,
        @NotNull Long barrioId,
        Long organizacionSocialId,   // opcional
        List<Long> encuestadorIds    // en un PUT, null deja los que estaban
) {}
