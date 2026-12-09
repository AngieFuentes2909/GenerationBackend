package barberclub.generationbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * Actualizacion de usuario (solo ADMIN). Todos los campos son opcionales.
 */
public record UsuarioUpdateRequest(

        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String nombre,

        @Email(message = "El email no tiene un formato valido.")
        @Size(max = 100, message = "El email no puede superar los 100 caracteres.")
        String email,

        @Size(min = 7, max = 15, message = "El telefono debe tener entre 7 y 15 caracteres.")
        String telefono,

        @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres.")
        String password,

        String rol
) {
}
