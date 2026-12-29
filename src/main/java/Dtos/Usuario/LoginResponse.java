package Dtos.Usuario;

public record LoginResponse(
        String accessToken,
        long expiresIn,      // segundos
        String tokenType,
        DetailUsuarioResponseDTO usuario
) {}
