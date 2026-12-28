package Dtos.Usuario;

import jakarta.validation.constraints.*;

/** Registro público. No permite pedir ADMIN: ese rol solo lo asigna otro administrador. */
public record RegistroRequestDTO(
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotNull Long dni,
        @NotNull Long telefono,
        @NotBlank @Size(min = 3, max = 30) String username,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "SALUD|REFERENTE", message = "Rol no válido") String rol,
        Long matricula
) {}
