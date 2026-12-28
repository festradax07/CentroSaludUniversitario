package Dtos.Jornada;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.util.List;

public record JornadaRequestDTO(
        @NotNull Long campaniaId,
        @NotNull LocalDate fecha,
        @NotBlank @Pattern(regexp = HORA, message = "Formato HH:mm") String horaInicio,
        @NotBlank @Pattern(regexp = HORA, message = "Formato HH:mm") String horaFin,
        List<Long> zonaIds,          // en un PUT, null deja las que estaban
        List<Long> encuestadorIds    // en un PUT, null deja los que estaban
) {
    private static final String HORA = "^([01][0-9]|2[0-3]):[0-5][0-9]$";
}
