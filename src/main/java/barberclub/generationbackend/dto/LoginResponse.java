package barberclub.generationbackend.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        UsuarioResponse usuario
) {
}
