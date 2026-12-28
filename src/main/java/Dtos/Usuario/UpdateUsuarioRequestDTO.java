package Dtos.Usuario;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

// Actualizar usuario (parcial: campos que vengan != null se aplican)
public record UpdateUsuarioRequestDTO(
        String nombre,
        String apellido,
        Long dni,
        Long telefono,
        String username,
        @Email String email,
        Boolean enabled,
        @Pattern(regexp = "ADMIN|SALUD|REFERENTE|VISITANTE", message = "Rol no válido") String rol,
        Long organizacionSocialId,   // obligatorio si el rol es REFERENTE
        Long matricula,
        @Size(min = 8) String password // opcional; si viene, se hashea
) {}
