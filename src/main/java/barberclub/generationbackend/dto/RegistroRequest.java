package barberclub.generationbackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos del registro publico. No incluye rol: todo registro publico es CLIENTE.
 */
public record RegistroRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres.")
        String nombre,

        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato valido.")
        @Size(max = 100, message = "El email no puede superar los 100 caracteres.")
        String email,

        @NotBlank(message = "El telefono es obligatorio.")
        @Size(min = 7, max = 15, message = "El telefono debe tener entre 7 y 15 caracteres.")
        String telefono,

        @NotBlank(message = "La contrasena es obligatoria.")
        @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres.")
        String password
) {
}
