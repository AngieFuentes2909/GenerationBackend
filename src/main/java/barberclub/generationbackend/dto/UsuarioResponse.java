package barberclub.generationbackend.dto;

import barberclub.generationbackend.entity.Usuario;

import java.time.LocalDateTime;

/**
 * Representacion publica de un usuario. Nunca incluye la contrasena.
 */
public record UsuarioResponse(
        Long idUsuario,
        String nombre,
        String email,
        String telefono,
        String rol,
        LocalDateTime fechaRegistro
) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol(),
                usuario.getFechaRegistro()
        );
    }
}
